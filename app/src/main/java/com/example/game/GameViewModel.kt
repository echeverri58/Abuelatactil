package com.example.game

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.audio.FlowMusicPlayer
import com.example.audio.SoundSynthesizer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppActivity {
  BALLOONS,
  GARDEN,
  SUPERMARKET,
}

class GameViewModel(
  private val sound: SoundSynthesizer = SoundSynthesizer(),
  private val musicPlayer: FlowMusicPlayer = FlowMusicPlayer(),
  private val random: Random = Random.Default,
) : ViewModel() {

  private val _activeActivity = MutableStateFlow<AppActivity?>(null)
  val activeActivity: StateFlow<AppActivity?> = _activeActivity.asStateFlow()

  private val _musicEnabled = MutableStateFlow(true)
  val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

  val gardenController = GardenController(sound)
  val supermarketController = SupermarketController(sound)

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var nextId = 1L
  private var canvasWidthPx = 0f
  private var canvasHeightPx = 0f
  private var elapsedSec = 0f
  private var spawnTimerSec = 0f
  private var praiseIndex = 0
  private var missIndex = 0

  private val praiseMessages =
    listOf(
      "¡Muy bien!",
      "¡Excelente trabajo!",
      "¡Lo estás haciendo genial!",
      "¡Otro globo explotado!",
      "¡Sigue practicando!",
      "¡Felicitaciones!",
    )

  private val missMessages =
    listOf(
      "Casi, toca sobre un globo",
      "¡Sigue intentando! Apunta al centro del globo",
    )

  fun onCanvasSizeChanged(widthPx: Float, heightPx: Float) {
    canvasWidthPx = widthPx
    canvasHeightPx = heightPx
  }

  fun startGame(startLevel: GameLevel = GameLevel.LEVEL_1) {
    elapsedSec = 0f
    spawnTimerSec = 0f
    val initialBalloon = createBalloon(startLevel, yFraction = 0.08f, existing = emptyList())
    _uiState.update { state ->
      state.copy(
        phase = GamePhase.PLAYING,
        level = startLevel,
        score = if (startLevel == GameLevel.LEVEL_1) 0 else state.score,
        levelPoppedCount = 0,
        totalPoppedCount = if (startLevel == GameLevel.LEVEL_1) 0 else state.totalPoppedCount,
        motivationalMessage = defaultPromptFor(startLevel),
        isMissMessage = false,
        messageSequence = state.messageSequence + 1,
        balloons = listOf(initialBalloon),
        particles = emptyList(),
        popRings = emptyList(),
        floatingFeedbacks = emptyList(),
        activeHoldBalloonId = null,
      )
    }
  }

  fun openGarden() {
    gardenController.startLevel(1, resetScore = true)
    _activeActivity.value = AppActivity.GARDEN
    musicPlayer.startIfNeeded()
  }

  fun openSupermarket() {
    supermarketController.startLevel(1, resetScore = true)
    _activeActivity.value = AppActivity.SUPERMARKET
    musicPlayer.startIfNeeded()
  }

  fun startSelectedLevelFresh(level: GameLevel) {
    _activeActivity.value = AppActivity.BALLOONS
    musicPlayer.startIfNeeded()
    elapsedSec = 0f
    spawnTimerSec = 0f
    val initialBalloon = createBalloon(level, yFraction = 0.08f, existing = emptyList())
    _uiState.update { state ->
      state.copy(
        phase = GamePhase.PLAYING,
        level = level,
        score = 0,
        levelPoppedCount = 0,
        totalPoppedCount = 0,
        motivationalMessage = defaultPromptFor(level),
        isMissMessage = false,
        messageSequence = state.messageSequence + 1,
        balloons = listOf(initialBalloon),
        particles = emptyList(),
        popRings = emptyList(),
        floatingFeedbacks = emptyList(),
        activeHoldBalloonId = null,
      )
    }
  }

  fun togglePause() {
    _uiState.update { state ->
      when (state.phase) {
        GamePhase.PLAYING ->
          state.copy(
            phase = GamePhase.PAUSED,
            activeHoldBalloonId = null,
            balloons = state.balloons.map { it.copy(isBeingHeld = false) },
          )
        GamePhase.PAUSED -> state.copy(phase = GamePhase.PLAYING)
        else -> state
      }
    }
  }

  fun restartCurrentGame() {
    val currentLevel = _uiState.value.level
    startSelectedLevelFresh(currentLevel)
  }

  fun goToNextLevel() {
    val next = _uiState.value.level.next()
    if (next != null) {
      startGame(next)
    } else {
      startSelectedLevelFresh(GameLevel.LEVEL_1)
    }
  }

  fun returnToWelcome() {
    _activeActivity.value = null
    _uiState.update { state ->
      state.copy(
        phase = GamePhase.WELCOME,
        balloons = emptyList(),
        particles = emptyList(),
        popRings = emptyList(),
        floatingFeedbacks = emptyList(),
        activeHoldBalloonId = null,
      )
    }
  }

  fun toggleSound() {
    val nextEnabled = !_uiState.value.soundEnabled
    sound.isEnabled = nextEnabled
    _uiState.update { it.copy(soundEnabled = nextEnabled) }
    if (nextEnabled) {
      sound.playPop(highPitch = true)
    }
  }

  fun toggleMusic() {
    val nextEnabled = !_musicEnabled.value
    _musicEnabled.value = nextEnabled
    musicPlayer.setMusicEnabled(nextEnabled)
  }

  fun onAppResume() {
    musicPlayer.onAppResume()
  }

  fun onAppPause() {
    musicPlayer.onAppPause()
  }

  fun onFrameTick(deltaSec: Float) {
    val dt = deltaSec.coerceIn(0f, 0.05f)
    if (dt <= 0f) return

    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING &&
      current.phase != GamePhase.LEVEL_COMPLETE &&
      current.phase != GamePhase.VICTORY
    ) {
      return
    }

    elapsedSec += dt

    // Always animate celebration particles & rings even during LEVEL_COMPLETE / VICTORY
    val updatedParticles =
      current.particles
        .mapNotNull { p ->
          val nextLife = p.lifeSec + dt
          if (nextLife >= p.maxLifeSec) {
            null
          } else {
            val progress = nextLife / p.maxLifeSec
            p.copy(
              xPx = p.xPx + p.vxPx * dt,
              yPx = p.yPx + p.vyPx * dt,
              vyPx = p.vyPx + 420f * dt,
              lifeSec = nextLife,
              alpha = (1f - progress).coerceIn(0f, 1f),
            )
          }
        }

    val updatedRings =
      current.popRings.mapNotNull { r ->
        val nextLife = r.lifeSec + dt
        if (nextLife >= r.maxLifeSec) null else r.copy(lifeSec = nextLife)
      }

    val updatedFeedbacks =
      current.floatingFeedbacks.mapNotNull { f ->
        val nextLife = f.lifeSec + dt
        if (nextLife >= f.maxLifeSec) {
          null
        } else {
          f.copy(yPx = f.yPx - 48f * dt, lifeSec = nextLife)
        }
      }

    if (current.phase != GamePhase.PLAYING) {
      _uiState.update {
        it.copy(
          particles = updatedParticles,
          popRings = updatedRings,
          floatingFeedbacks = updatedFeedbacks,
        )
      }
      return
    }

    // Move active balloons gently downward
    var completedHoldBalloon: Balloon? = null
    val movedBalloons =
      current.balloons.mapNotNull { b ->
        // Slow balloon descent significantly while user is holding it so seniors succeed comfortably
        val speedFactor = if (b.isBeingHeld) 0.22f else 1f
        val nextY = b.yFraction + b.speedPerSec * speedFactor * dt
        if (nextY > 1.14f) {
          null
        } else {
          val nextBounce = (b.bounceProgress - dt * 5f).coerceAtLeast(0f)
          val nextHoldProgress =
            if (b.requiresHold && b.isBeingHeld) {
              (b.holdProgress + dt / b.holdDurationSec).coerceAtMost(1f)
            } else if (b.requiresHold) {
              (b.holdProgress - dt * 1.8f).coerceAtLeast(0f)
            } else {
              0f
            }

          val updated =
            b.copy(
              yFraction = nextY,
              bounceProgress = nextBounce,
              holdProgress = nextHoldProgress,
            )
          if (updated.requiresHold && updated.isBeingHeld && updated.holdProgress >= 1f) {
            completedHoldBalloon = updated
            null
          } else {
            updated
          }
        }
      }

    var workingBalloons = movedBalloons
    var newParticles = updatedParticles
    var newRings = updatedRings
    var newFeedbacks = updatedFeedbacks
    var newScore = current.score
    var newLevelPopped = current.levelPoppedCount
    var newTotalPopped = current.totalPoppedCount
    var newMessage = current.motivationalMessage
    var newIsMiss = current.isMissMessage
    var newSeq = current.messageSequence
    var nextPhase = current.phase
    var nextActiveHoldId = current.activeHoldBalloonId

    // Check if a hold balloon completed its hold timer on this frame
    completedHoldBalloon?.let { popped ->
      nextActiveHoldId = null
      val center = balloonCenterPx(popped)
      val radiusPx = balloonRadiusPx(popped)
      val praise = nextPraise()
      newScore += current.level.pointsPerBalloon
      newLevelPopped += 1
      newTotalPopped += 1
      newMessage = praise
      newIsMiss = false
      newSeq += 1

      newParticles = newParticles + createBurstParticles(center.first, center.second, popped.color, 26)
      newRings =
        newRings +
          PopRing(
            xPx = center.first,
            yPx = center.second,
            startRadiusPx = radiusPx * 0.7f,
            maxRadiusPx = radiusPx * 2.1f,
            color = popped.color.main,
          )
      newFeedbacks =
        newFeedbacks +
          FloatingFeedback(
            id = nextId++,
            xPx = center.first,
            yPx = center.second - radiusPx * 0.4f,
            text = "+${current.level.pointsPerBalloon} $praise",
            color = SuccessGreen,
          )

      sound.playHoldComplete()

      if (newLevelPopped >= current.level.targetPops) {
        nextPhase = if (current.level.next() != null) GamePhase.LEVEL_COMPLETE else GamePhase.VICTORY
        newParticles = newParticles + createCelebrationConfetti()
        if (nextPhase == GamePhase.VICTORY) sound.playVictory() else sound.playObjectiveComplete()
      }
    }

    // Spawn new balloons smoothly if playing
    if (nextPhase == GamePhase.PLAYING) {
      spawnTimerSec += dt
      val shouldForceSpawn = workingBalloons.isEmpty()
      if (shouldForceSpawn ||
        (spawnTimerSec >= current.level.spawnIntervalSec &&
          workingBalloons.size < current.level.maxConcurrentBalloons)
      ) {
        spawnTimerSec = 0f
        workingBalloons = workingBalloons + createBalloon(current.level, -0.09f, workingBalloons)
      }
    }

    _uiState.update { state ->
      state.copy(
        phase = nextPhase,
        score = newScore,
        levelPoppedCount = newLevelPopped,
        totalPoppedCount = newTotalPopped,
        motivationalMessage = newMessage,
        isMissMessage = newIsMiss,
        messageSequence = newSeq,
        balloons = if (nextPhase == GamePhase.PLAYING) workingBalloons else emptyList(),
        particles = newParticles,
        popRings = newRings,
        floatingFeedbacks = newFeedbacks,
        activeHoldBalloonId = nextActiveHoldId,
      )
    }
  }

  fun onPointerDown(xPx: Float, yPx: Float) {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return
    if (canvasWidthPx <= 0f || canvasHeightPx <= 0f) return

    // Search top-most balloon first (reverse order) with generous hit radius (1.30x visual radius)
    val hitIndex =
      current.balloons.indexOfLast { balloon ->
        val (cx, cy) = balloonCenterPx(balloon)
        val rx = balloonRadiusPx(balloon) * 1.28f
        val ry = balloonRadiusPx(balloon) * 1.42f
        val dx = (xPx - cx) / rx
        val dy = (yPx - cy) / ry
        (dx * dx + dy * dy) <= 1.0f
      }

    if (hitIndex == -1) {
      // Gentle, non-punitive feedback on empty area tap
      val hint = missMessages[missIndex % missMessages.size]
      missIndex++
      sound.playGentleMiss()
      _uiState.update { state ->
        state.copy(
          motivationalMessage = hint,
          isMissMessage = true,
          messageSequence = state.messageSequence + 1,
          popRings =
            state.popRings +
              PopRing(
                xPx = xPx,
                yPx = yPx,
                startRadiusPx = 12f,
                maxRadiusPx = 76f,
                color = PrimaryBlue.copy(alpha = 0.55f),
                maxLifeSec = 0.40f,
              ),
          floatingFeedbacks =
            state.floatingFeedbacks +
              FloatingFeedback(
                id = nextId++,
                xPx = xPx,
                yPx = yPx - 24f,
                text = "Toca un globo",
                color = SlateText,
                maxLifeSec = 0.9f,
              ),
        )
      }
      return
    }

    val target = current.balloons[hitIndex]
    val (cx, cy) = balloonCenterPx(target)
    val radiusPx = balloonRadiusPx(target)

    if (target.requiresHold) {
      sound.playHoldStart()
      val updatedList =
        current.balloons.mapIndexed { idx, b ->
          b.copy(isBeingHeld = idx == hitIndex)
        }
      _uiState.update { state ->
        state.copy(
          balloons = updatedList,
          activeHoldBalloonId = target.id,
          motivationalMessage = "Mantén el dedo apoyado sobre el globo...",
          isMissMessage = false,
          messageSequence = state.messageSequence + 1,
        )
      }
      return
    }

    // Standard tap or Multi-tap balloon
    val newTaps = target.currentTaps + 1
    if (newTaps >= target.requiredTaps) {
      // POP!
      val remainingBalloons = current.balloons.toMutableList().apply { removeAt(hitIndex) }
      val praise = nextPraise()
      val newScore = current.score + current.level.pointsPerBalloon
      val newLevelPopped = current.levelPoppedCount + 1
      val newTotalPopped = current.totalPoppedCount + 1

      var particles = current.particles + createBurstParticles(cx, cy, target.color, 24)
      val rings =
        current.popRings +
          PopRing(
            xPx = cx,
            yPx = cy,
            startRadiusPx = radiusPx * 0.65f,
            maxRadiusPx = radiusPx * 2.0f,
            color = target.color.main,
          )
      val feedbacks =
        current.floatingFeedbacks +
          FloatingFeedback(
            id = nextId++,
            xPx = cx,
            yPx = cy - radiusPx * 0.35f,
            text = "+${current.level.pointsPerBalloon} $praise",
            color = SuccessGreen,
          )

      val reachedGoal = newLevelPopped >= current.level.targetPops
      val nextPhase =
        if (!reachedGoal) {
          GamePhase.PLAYING
        } else if (current.level.next() != null) {
          GamePhase.LEVEL_COMPLETE
        } else {
          GamePhase.VICTORY
        }

      if (reachedGoal) {
        particles = particles + createCelebrationConfetti()
        if (nextPhase == GamePhase.VICTORY) sound.playVictory() else sound.playObjectiveComplete()
      } else {
        sound.playPop(highPitch = newTotalPopped % 2 == 0)
      }

      _uiState.update { state ->
        state.copy(
          phase = nextPhase,
          score = newScore,
          levelPoppedCount = newLevelPopped,
          totalPoppedCount = newTotalPopped,
          motivationalMessage = praise,
          isMissMessage = false,
          messageSequence = state.messageSequence + 1,
          balloons = if (nextPhase == GamePhase.PLAYING) remainingBalloons else emptyList(),
          particles = particles,
          popRings = rings,
          floatingFeedbacks = feedbacks,
        )
      }
    } else {
      // Multi-tap intermediate step
      val remaining = target.requiredTaps - newTaps
      sound.playMultiTapStep(newTaps - 1)
      val updatedList =
        current.balloons.toMutableList().apply {
          this[hitIndex] = target.copy(currentTaps = newTaps, bounceProgress = 1f)
        }
      val hint =
        if (remaining == 1) "¡Muy bien! Falta 1 toque"
        else "¡Bien! Faltan $remaining toques"

      _uiState.update { state ->
        state.copy(
          balloons = updatedList,
          motivationalMessage = hint,
          isMissMessage = false,
          messageSequence = state.messageSequence + 1,
          particles = state.particles + createBurstParticles(cx, cy, target.color, 8),
          floatingFeedbacks =
            state.floatingFeedbacks +
              FloatingFeedback(
                id = nextId++,
                xPx = xPx,
                yPx = yPx - 20f,
                text = "¡Toca otra vez!",
                color = WarmAmber,
                maxLifeSec = 0.75f,
              ),
        )
      }
    }
  }

  fun onPointerMove(xPx: Float, yPx: Float) {
    val current = _uiState.value
    val activeId = current.activeHoldBalloonId ?: return
    if (current.phase != GamePhase.PLAYING) return

    val target = current.balloons.firstOrNull { it.id == activeId } ?: return
    val (cx, cy) = balloonCenterPx(target)
    val rx = balloonRadiusPx(target) * 1.55f
    val ry = balloonRadiusPx(target) * 1.65f
    val dx = (xPx - cx) / rx
    val dy = (yPx - cy) / ry
    val inside = (dx * dx + dy * dy) <= 1.0f
    if (!inside && target.isBeingHeld) {
      _uiState.update { state ->
        state.copy(
          activeHoldBalloonId = null,
          balloons = state.balloons.map { it.copy(isBeingHeld = false) },
          motivationalMessage = "Mantén el dedo apoyado sobre el globo",
          isMissMessage = true,
          messageSequence = state.messageSequence + 1,
        )
      }
    }
  }

  fun onPointerUp() {
    val current = _uiState.value
    val activeId = current.activeHoldBalloonId ?: return
    val heldBalloon = current.balloons.firstOrNull { it.id == activeId }
    val liftedEarly = heldBalloon != null && heldBalloon.holdProgress < 1f

    _uiState.update { state ->
      state.copy(
        activeHoldBalloonId = null,
        balloons = state.balloons.map { it.copy(isBeingHeld = false) },
        motivationalMessage =
          if (liftedEarly) "Mantén el dedo apoyado un momentito más" else state.motivationalMessage,
        isMissMessage = liftedEarly,
        messageSequence = if (liftedEarly) state.messageSequence + 1 else state.messageSequence,
      )
    }
  }

  fun balloonCenterPx(balloon: Balloon): Pair<Float, Float> {
    val swayOffset =
      sin(elapsedSec * 1.6f + balloon.swayPhase) * balloon.swayAmplitude * canvasWidthPx
    val cx = (balloon.xFraction * canvasWidthPx + swayOffset)
      .coerceIn(canvasWidthPx * 0.12f, canvasWidthPx * 0.88f)
    val cy = balloon.yFraction * canvasHeightPx
    return cx to cy
  }

  fun balloonRadiusPx(balloon: Balloon): Float {
    val base = min(canvasWidthPx, canvasHeightPx)
    return if (base > 0f) balloon.radiusFraction * base else 60f
  }

  private fun createBalloon(
    level: GameLevel,
    yFraction: Float,
    existing: List<Balloon>,
  ): Balloon {
    val minX = 0.17f
    val maxX = 0.83f
    var chosenX = random.nextFloat() * (maxX - minX) + minX
    // Try up to 6 times to space nicely away from existing balloons near the top
    for (attempt in 0 until 6) {
      val candidate = random.nextFloat() * (maxX - minX) + minX
      val tooClose =
        existing.any { other ->
          kotlin.math.abs(other.xFraction - candidate) < 0.24f && other.yFraction < 0.35f
        }
      if (!tooClose) {
        chosenX = candidate
        break
      }
    }

    val radiusFrac =
      level.minRadiusFraction +
        random.nextFloat() * (level.maxRadiusFraction - level.minRadiusFraction)
    val speed = level.baseSpeedPerSec * (0.90f + random.nextFloat() * 0.22f)
    val taps =
      if (level.minTaps == level.maxTaps) level.minTaps
      else random.nextInt(level.minTaps, level.maxTaps + 1)

    return Balloon(
      id = nextId++,
      xFraction = chosenX,
      yFraction = yFraction,
      radiusFraction = radiusFrac,
      speedPerSec = speed,
      swayPhase = random.nextFloat() * (2f * PI.toFloat()),
      swayAmplitude = if (level == GameLevel.LEVEL_1) 0.015f else 0.024f,
      color = BalloonColor.entries[random.nextInt(BalloonColor.entries.size)],
      requiredTaps = taps,
      requiresHold = level.requiresHold,
      holdDurationSec = 0.65f,
    )
  }

  private fun createBurstParticles(
    cx: Float,
    cy: Float,
    balloonColor: BalloonColor,
    count: Int,
  ): List<Particle> {
    val palette =
      listOf(
        balloonColor.main,
        balloonColor.highlight,
        Color(0xFFFFD54F),
        Color.White,
        BalloonColor.entries[random.nextInt(BalloonColor.entries.size)].main,
      )
    return List(count) { idx ->
      val angle = (2f * PI.toFloat() * idx / count) + random.nextFloat() * 0.35f
      val speed = 130f + random.nextFloat() * 260f
      Particle(
        xPx = cx,
        yPx = cy,
        vxPx = cos(angle) * speed,
        vyPx = sin(angle) * speed - 90f,
        radiusPx = 6f + random.nextFloat() * 9f,
        color = palette[idx % palette.size],
        maxLifeSec = 0.55f + random.nextFloat() * 0.35f,
        isStar = idx % 3 == 0,
      )
    }
  }

  private fun createCelebrationConfetti(): List<Particle> {
    if (canvasWidthPx <= 0f || canvasHeightPx <= 0f) return emptyList()
    val colors = BalloonColor.entries.map { it.main } + Color(0xFFFFD54F)
    return List(42) { idx ->
      val x = canvasWidthPx * (0.1f + random.nextFloat() * 0.8f)
      val y = canvasHeightPx * (0.15f + random.nextFloat() * 0.35f)
      val angle = random.nextFloat() * 2f * PI.toFloat()
      val speed = 160f + random.nextFloat() * 320f
      Particle(
        xPx = x,
        yPx = y,
        vxPx = cos(angle) * speed,
        vyPx = sin(angle) * speed - 180f,
        radiusPx = 8f + random.nextFloat() * 9f,
        color = colors[idx % colors.size],
        maxLifeSec = 1.15f + random.nextFloat() * 0.4f,
        isStar = idx % 2 == 0,
      )
    }
  }

  private fun nextPraise(): String {
    val msg = praiseMessages[praiseIndex % praiseMessages.size]
    praiseIndex++
    return msg
  }

  private fun defaultPromptFor(level: GameLevel): String =
    when (level) {
      GameLevel.LEVEL_1 -> "Toca un globo suavemente con un dedo"
      GameLevel.LEVEL_2 -> "Toca varias veces cada globo para explotarlo"
      GameLevel.LEVEL_3 -> "Apoya tu dedo y mantén presionado cada globo"
    }

  override fun onCleared() {
    super.onCleared()
    sound.release()
    musicPlayer.release()
  }
}
