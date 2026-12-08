package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundSynthesizer
import com.example.ui.theme.BalloonPinkMain
import com.example.ui.theme.BalloonPurpleMain
import com.example.ui.theme.BalloonRedMain
import com.example.ui.theme.BalloonYellowMain
import kotlin.math.min
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PlantKind(
  val displayName: String,
  val petalColor: Color,
  val centerColor: Color,
) {
  SUNFLOWER("Girasol", BalloonYellowMain, Color(0xFF6B3E1E)),
  TULIP("Tulipán", BalloonRedMain, Color(0xFFFFD54F)),
  DAISY("Margarita", Color(0xFFFFFFFF), BalloonYellowMain),
  LAVENDER("Lavanda", BalloonPurpleMain, Color(0xFFE9D8FD)),
  ROSE("Rosa", BalloonPinkMain, Color(0xFFFFF3B0)),
}

data class GardenPlant(
  val id: Long,
  val kind: PlantKind,
  val hydration: Float = 0f,
  val isBeingWatered: Boolean = false,
  val splashTimerSec: Float = 0f,
  val bloomBounce: Float = 0f,
) {
  val isBloomed: Boolean
    get() = hydration >= 1f
}

data class GardenUiState(
  val phase: GamePhase = GamePhase.PLAYING,
  val levelNumber: Int = 1,
  val score: Int = 0,
  val plants: List<GardenPlant> = emptyList(),
  val motivationalMessage: String = "Toca o mantén presionado sobre una planta para regarla",
  val isHintMessage: Boolean = false,
) {
  val bloomedCount: Int
    get() = plants.count { it.isBloomed }
  val totalPlants: Int
    get() = plants.size
}

class GardenController(
  private val sound: SoundSynthesizer,
) {
  private val _uiState = MutableStateFlow(GardenUiState())
  val uiState: StateFlow<GardenUiState> = _uiState.asStateFlow()

  private var nextId = 1L
  private var waterSoundCooldown = 0f
  private var praiseIdx = 0

  private val praises =
    listOf(
      "¡Qué linda flor!",
      "¡Planta bien regada!",
      "¡Excelente cuidado!",
      "¡Tu jardín está hermoso!",
      "¡Muy bien!",
    )

  fun startLevel(levelNumber: Int = 1, resetScore: Boolean = true) {
    val count =
      when (levelNumber) {
        1 -> 4
        2 -> 6
        else -> 6
      }
    val kinds = PlantKind.entries
    val newPlants =
      List(count) { idx ->
        GardenPlant(
          id = nextId++,
          kind = kinds[(idx + levelNumber - 1) % kinds.size],
        )
      }
    _uiState.update { prev ->
      GardenUiState(
        phase = GamePhase.PLAYING,
        levelNumber = levelNumber,
        score = if (resetScore) 0 else prev.score,
        plants = newPlants,
        motivationalMessage = "Toca o mantén presionado sobre una planta para regarla",
        isHintMessage = false,
      )
    }
  }

  fun togglePause() {
    _uiState.update { s ->
      when (s.phase) {
        GamePhase.PLAYING ->
          s.copy(
            phase = GamePhase.PAUSED,
            plants = s.plants.map { it.copy(isBeingWatered = false) },
          )
        GamePhase.PAUSED -> s.copy(phase = GamePhase.PLAYING)
        else -> s
      }
    }
  }

  fun restartCurrentLevel() {
    val lvl = _uiState.value.levelNumber
    startLevel(lvl, resetScore = (lvl == 1))
  }

  fun nextLevel() {
    val next = _uiState.value.levelNumber + 1
    if (next <= 3) {
      startLevel(next, resetScore = false)
    } else {
      startLevel(1, resetScore = true)
    }
  }

  fun onPlantPressStart(plantId: Long) {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return

    val target = current.plants.firstOrNull { it.id == plantId } ?: return
    if (target.isBloomed) {
      _uiState.update {
        it.copy(
          motivationalMessage = "Esta ${target.kind.displayName.lowercase()} ya floreció. Busca otra con sed",
          isHintMessage = true,
        )
      }
      return
    }

    val tapBoost = if (current.levelNumber >= 3) 0.28f else 0.36f
    val newHydration = min(1f, target.hydration + tapBoost)
    val justBloomed = newHydration >= 1f && !target.isBloomed

    if (justBloomed) {
      sound.playPlantBloom()
    } else {
      sound.playWaterSplash()
      waterSoundCooldown = 0.24f
    }

    val updatedPlants =
      current.plants.map { p ->
        if (p.id == plantId) {
          p.copy(
            hydration = newHydration,
            isBeingWatered = !justBloomed,
            splashTimerSec = 0.35f,
            bloomBounce = if (justBloomed) 1f else p.bloomBounce,
          )
        } else {
          p.copy(isBeingWatered = false)
        }
      }

    finalizePlantUpdate(current, updatedPlants, justBloomed, target.kind.displayName)
  }

  fun onPlantPressEnd(plantId: Long) {
    _uiState.update { s ->
      s.copy(
        plants =
          s.plants.map { p ->
            if (p.id == plantId) p.copy(isBeingWatered = false) else p
          }
      )
    }
  }

  fun onFrameTick(deltaSec: Float) {
    val dt = deltaSec.coerceIn(0f, 0.05f)
    if (dt <= 0f) return
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return

    waterSoundCooldown = (waterSoundCooldown - dt).coerceAtLeast(0f)
    val holdFillRate = if (current.levelNumber >= 3) 0.55f else 0.72f
    var anyJustBloomed = false
    var bloomedName = ""

    val updatedPlants =
      current.plants.map { p ->
        val nextBounce = (p.bloomBounce - dt * 3.5f).coerceAtLeast(0f)
        val nextSplash = (p.splashTimerSec - dt).coerceAtLeast(0f)
        if (p.isBeingWatered && !p.isBloomed) {
          val nextHydration = min(1f, p.hydration + holdFillRate * dt)
          val bloomedNow = nextHydration >= 1f
          if (bloomedNow) {
            anyJustBloomed = true
            bloomedName = p.kind.displayName
          } else if (waterSoundCooldown <= 0f) {
            sound.playWaterSplash()
            waterSoundCooldown = 0.26f
          }
          p.copy(
            hydration = nextHydration,
            isBeingWatered = !bloomedNow,
            splashTimerSec = if (p.isBeingWatered) 0.28f else nextSplash,
            bloomBounce = if (bloomedNow) 1f else nextBounce,
          )
        } else {
          p.copy(
            splashTimerSec = nextSplash,
            bloomBounce = nextBounce,
          )
        }
      }

    if (anyJustBloomed) {
      sound.playPlantBloom()
    }

    if (updatedPlants != current.plants) {
      finalizePlantUpdate(current, updatedPlants, anyJustBloomed, bloomedName)
    }
  }

  private fun finalizePlantUpdate(
    previous: GardenUiState,
    updatedPlants: List<GardenPlant>,
    justBloomed: Boolean,
    plantName: String,
  ) {
    val allBloomed = updatedPlants.all { it.isBloomed }
    val nextPhase =
      if (!allBloomed) {
        GamePhase.PLAYING
      } else if (previous.levelNumber < 3) {
        GamePhase.LEVEL_COMPLETE
      } else {
        GamePhase.VICTORY
      }

    if (allBloomed) {
      if (nextPhase == GamePhase.VICTORY) sound.playVictory() else sound.playObjectiveComplete()
    }

    val msg =
      when {
        allBloomed -> "¡Todas las flores están radiantes!"
        justBloomed -> "${praises[praiseIdx++ % praises.size]} ($plantName)"
        else -> "Regando ${plantName.lowercase()}..."
      }

    val scoreDelta = if (justBloomed) 25 else 0
    _uiState.update {
      previous.copy(
        phase = nextPhase,
        score = previous.score + scoreDelta,
        plants = updatedPlants,
        motivationalMessage = msg,
        isHintMessage = false,
      )
    }
  }
}
