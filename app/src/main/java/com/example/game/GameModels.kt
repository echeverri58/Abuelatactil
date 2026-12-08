package com.example.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BalloonBlueDark
import com.example.ui.theme.BalloonBlueLight
import com.example.ui.theme.BalloonBlueMain
import com.example.ui.theme.BalloonGreenDark
import com.example.ui.theme.BalloonGreenLight
import com.example.ui.theme.BalloonGreenMain
import com.example.ui.theme.BalloonPinkDark
import com.example.ui.theme.BalloonPinkLight
import com.example.ui.theme.BalloonPinkMain
import com.example.ui.theme.BalloonPurpleDark
import com.example.ui.theme.BalloonPurpleLight
import com.example.ui.theme.BalloonPurpleMain
import com.example.ui.theme.BalloonRedDark
import com.example.ui.theme.BalloonRedLight
import com.example.ui.theme.BalloonRedMain
import com.example.ui.theme.BalloonYellowDark
import com.example.ui.theme.BalloonYellowLight
import com.example.ui.theme.BalloonYellowMain

enum class GameLevel(
  val number: Int,
  @param:StringRes val titleRes: Int,
  @param:StringRes val skillRes: Int,
  @param:StringRes val descriptionRes: Int,
  @param:StringRes val instructionRes: Int,
  val targetPops: Int,
  val maxConcurrentBalloons: Int,
  val spawnIntervalSec: Float,
  val baseSpeedPerSec: Float,
  val minRadiusFraction: Float,
  val maxRadiusFraction: Float,
  val pointsPerBalloon: Int,
  val requiresHold: Boolean,
  val minTaps: Int,
  val maxTaps: Int,
) {
  LEVEL_1(
    number = 1,
    titleRes = R.string.level_1_name,
    skillRes = R.string.level_1_skill,
    descriptionRes = R.string.level_1_desc,
    instructionRes = R.string.level_1_instruction,
    targetPops = 8,
    maxConcurrentBalloons = 2,
    spawnIntervalSec = 2.1f,
    baseSpeedPerSec = 0.055f,
    minRadiusFraction = 0.135f,
    maxRadiusFraction = 0.155f,
    pointsPerBalloon = 10,
    requiresHold = false,
    minTaps = 1,
    maxTaps = 1,
  ),
  LEVEL_2(
    number = 2,
    titleRes = R.string.level_2_name,
    skillRes = R.string.level_2_skill,
    descriptionRes = R.string.level_2_desc,
    instructionRes = R.string.level_2_instruction,
    targetPops = 10,
    maxConcurrentBalloons = 3,
    spawnIntervalSec = 1.65f,
    baseSpeedPerSec = 0.072f,
    minRadiusFraction = 0.105f,
    maxRadiusFraction = 0.138f,
    pointsPerBalloon = 20,
    requiresHold = false,
    minTaps = 2,
    maxTaps = 3,
  ),
  LEVEL_3(
    number = 3,
    titleRes = R.string.level_3_name,
    skillRes = R.string.level_3_skill,
    descriptionRes = R.string.level_3_desc,
    instructionRes = R.string.level_3_instruction,
    targetPops = 10,
    maxConcurrentBalloons = 4,
    spawnIntervalSec = 1.35f,
    baseSpeedPerSec = 0.090f,
    minRadiusFraction = 0.092f,
    maxRadiusFraction = 0.130f,
    pointsPerBalloon = 30,
    requiresHold = true,
    minTaps = 1,
    maxTaps = 1,
  );

  fun next(): GameLevel? =
    when (this) {
      LEVEL_1 -> LEVEL_2
      LEVEL_2 -> LEVEL_3
      LEVEL_3 -> null
    }
}

enum class BalloonColor(
  val main: Color,
  val highlight: Color,
  val shadow: Color,
  val labelOnBalloon: Color,
) {
  RED(BalloonRedMain, BalloonRedLight, BalloonRedDark, Color.White),
  BLUE(BalloonBlueMain, BalloonBlueLight, BalloonBlueDark, Color.White),
  GREEN(BalloonGreenMain, BalloonGreenLight, BalloonGreenDark, Color.White),
  YELLOW(BalloonYellowMain, BalloonYellowLight, BalloonYellowDark, Color(0xFF2B1C00)),
  PURPLE(BalloonPurpleMain, BalloonPurpleLight, BalloonPurpleDark, Color.White),
  PINK(BalloonPinkMain, BalloonPinkLight, BalloonPinkDark, Color.White),
}

data class Balloon(
  val id: Long,
  val xFraction: Float,
  val yFraction: Float,
  val radiusFraction: Float,
  val speedPerSec: Float,
  val swayPhase: Float,
  val swayAmplitude: Float,
  val color: BalloonColor,
  val requiredTaps: Int,
  val currentTaps: Int = 0,
  val requiresHold: Boolean = false,
  val holdDurationSec: Float = 0.65f,
  val holdProgress: Float = 0f,
  val isBeingHeld: Boolean = false,
  val bounceProgress: Float = 0f,
) {
  val remainingTaps: Int
    get() = (requiredTaps - currentTaps).coerceAtLeast(0)
}

data class Particle(
  val xPx: Float,
  val yPx: Float,
  val vxPx: Float,
  val vyPx: Float,
  val radiusPx: Float,
  val color: Color,
  val alpha: Float = 1f,
  val lifeSec: Float = 0f,
  val maxLifeSec: Float = 0.75f,
  val isStar: Boolean = false,
)

data class PopRing(
  val xPx: Float,
  val yPx: Float,
  val startRadiusPx: Float,
  val maxRadiusPx: Float,
  val color: Color,
  val lifeSec: Float = 0f,
  val maxLifeSec: Float = 0.45f,
)

data class FloatingFeedback(
  val id: Long,
  val xPx: Float,
  val yPx: Float,
  val text: String,
  val color: Color,
  val lifeSec: Float = 0f,
  val maxLifeSec: Float = 1.15f,
)

enum class GamePhase {
  WELCOME,
  PLAYING,
  PAUSED,
  LEVEL_COMPLETE,
  VICTORY,
}

data class GameUiState(
  val phase: GamePhase = GamePhase.WELCOME,
  val level: GameLevel = GameLevel.LEVEL_1,
  val score: Int = 0,
  val levelPoppedCount: Int = 0,
  val totalPoppedCount: Int = 0,
  val soundEnabled: Boolean = true,
  val motivationalMessage: String = "¡Toca un globo para comenzar!",
  val isMissMessage: Boolean = false,
  val messageSequence: Long = 0L,
  val balloons: List<Balloon> = emptyList(),
  val particles: List<Particle> = emptyList(),
  val popRings: List<PopRing> = emptyList(),
  val floatingFeedbacks: List<FloatingFeedback> = emptyList(),
  val activeHoldBalloonId: Long? = null,
)
