package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GamePhase
import com.example.game.GardenPlant
import com.example.game.GardenUiState
import com.example.game.PlantKind
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GardenScreen(
  uiState: GardenUiState,
  soundEnabled: Boolean,
  musicEnabled: Boolean,
  onPlantPressStart: (Long) -> Unit,
  onPlantPressEnd: (Long) -> Unit,
  onTogglePause: () -> Unit,
  onRestart: () -> Unit,
  onNextLevel: () -> Unit,
  onHome: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleMusic: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gardenTop = SkyTop
  val gardenBottom = Color(0xFFE4F8E8)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(gardenTop, gardenBottom)))
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Garden HUD
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
          shape = RoundedCornerShape(24.dp),
          color = Color.White.copy(alpha = 0.96f),
          shadowElevation = 6.dp,
          border = BorderStroke(1.5.dp, SoftOutline),
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = Icons.Rounded.LocalFlorist,
                  contentDescription = null,
                  tint = SuccessGreen,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.garden_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = DeepNavy,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              IconButton(
                onClick = onHome,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("garden_home_button"),
                colors =
                  IconButtonDefaults.iconButtonColors(
                    containerColor = SoftBlueContainer,
                    contentColor = PrimaryBlue,
                  ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Home,
                  contentDescription = stringResource(R.string.btn_back_home),
                  modifier = Modifier.size(26.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              GardenStatTile(
                label = stringResource(R.string.label_score),
                value = uiState.score.toString(),
                bg = SoftAmberContainer,
                accent = WarmAmber,
                modifier = Modifier.weight(1f),
              )
              GardenStatTile(
                label = stringResource(R.string.label_level),
                value = "${uiState.levelNumber} / 3",
                bg = SoftBlueContainer,
                accent = PrimaryBlue,
                modifier = Modifier.weight(1f),
              )
              GardenStatTile(
                label = stringResource(R.string.label_plants),
                value = "${uiState.bloomedCount} / ${uiState.totalPlants}",
                bg = SoftMintContainer,
                accent = SuccessGreen,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val bannerBg by
          animateColorAsState(
            targetValue = if (uiState.isHintMessage) SoftAmberContainer else SoftMintContainer,
            label = "garden_msg_bg",
          )
        Surface(
          modifier = Modifier.widthIn(max = 580.dp),
          shape = RoundedCornerShape(20.dp),
          color = bannerBg.copy(alpha = 0.96f),
          shadowElevation = 3.dp,
          border = BorderStroke(1.5.dp, SuccessGreen.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = SuccessGreen,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = uiState.motivationalMessage,
              style = MaterialTheme.typography.titleMedium,
              color = DeepNavy,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Plant Grid Area
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          modifier = Modifier.fillMaxSize().widthIn(max = 620.dp).padding(horizontal = 14.dp),
          contentPadding = PaddingValues(vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(uiState.plants, key = { it.id }) { plant ->
            GardenPlantCard(
              plant = plant,
              onPressStart = { onPlantPressStart(plant.id) },
              onPressEnd = { onPlantPressEnd(plant.id) },
            )
          }
        }
      }

      // Bottom Controls with Pause, Restart, Music, and Sound
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.97f),
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        border = BorderStroke(1.5.dp, SoftOutline),
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SoftMintContainer)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.WaterDrop,
              contentDescription = null,
              tint = PrimaryBlue,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.garden_instruction),
              style = MaterialTheme.typography.bodyLarge,
              color = DeepNavy,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val isPlaying = uiState.phase == GamePhase.PLAYING
            Button(
              onClick = onTogglePause,
              modifier = Modifier.weight(1.2f).heightIn(min = 56.dp).minimumInteractiveComponentSize(),
              shape = RoundedCornerShape(18.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (isPlaying) WarmAmber else SuccessGreen,
                  contentColor = Color.White,
                ),
            ) {
              Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text =
                  if (isPlaying) stringResource(R.string.btn_pause)
                  else stringResource(R.string.btn_resume),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
              )
            }

            OutlinedButton(
              onClick = onRestart,
              modifier = Modifier.weight(1f).heightIn(min = 56.dp).minimumInteractiveComponentSize(),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(2.dp, PrimaryBlue),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(24.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          AudioToggleRow(
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
          )
        }
      }
    }

    if (uiState.phase == GamePhase.PAUSED) {
      PausedOverlay(
        onResume = onTogglePause,
        onRestart = onRestart,
        onHome = onHome,
      )
    }

    if (uiState.phase == GamePhase.LEVEL_COMPLETE) {
      GardenCompleteOverlay(
        isFinalVictory = false,
        score = uiState.score,
        bloomedCount = uiState.bloomedCount,
        onPrimaryAction = onNextLevel,
        onHome = onHome,
      )
    }

    if (uiState.phase == GamePhase.VICTORY) {
      GardenCompleteOverlay(
        isFinalVictory = true,
        score = uiState.score,
        bloomedCount = uiState.bloomedCount,
        onPrimaryAction = onRestart,
        onHome = onHome,
      )
    }
  }
}

@Composable
private fun GardenStatTile(
  label: String,
  value: String,
  bg: Color,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(bg)
        .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = SlateText)
    Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent)
  }
}

@Composable
private fun GardenPlantCard(
  plant: GardenPlant,
  onPressStart: () -> Unit,
  onPressEnd: () -> Unit,
) {
  val borderColor =
    when {
      plant.isBloomed -> SuccessGreen
      plant.isBeingWatered -> PrimaryBlue
      else -> SoftOutline
    }
  val cardBg =
    when {
      plant.isBloomed -> Color(0xFFF3FDF8)
      plant.isBeingWatered -> Color(0xFFF0F8FF)
      else -> Color.White
    }

  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 210.dp)
        .testTag("garden_plant_${plant.id}")
        .pointerInput(plant.id) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            onPressStart()
            while (true) {
              val event = awaitPointerEvent(PointerEventPass.Main)
              val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
              if (change == null || !change.pressed) {
                onPressEnd()
                break
              }
            }
          }
        },
    shape = RoundedCornerShape(24.dp),
    color = cardBg,
    shadowElevation = if (plant.isBeingWatered) 8.dp else 4.dp,
    border = BorderStroke(if (plant.isBeingWatered || plant.isBloomed) 2.5.dp else 1.5.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(126.dp)) {
        drawPlantPotAndFlower(plant)
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = plant.kind.displayName,
        style = MaterialTheme.typography.titleMedium,
        color = DeepNavy,
        maxLines = 1,
      )

      Spacer(modifier = Modifier.height(6.dp))

      LinearProgressIndicator(
        progress = { plant.hydration.coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp)),
        color = if (plant.isBloomed) SuccessGreen else PrimaryBlue,
        trackColor = SoftBlueContainer,
        strokeCap = StrokeCap.Round,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (plant.isBloomed) SoftMintContainer else SoftBlueContainer,
      ) {
        Text(
          text =
            if (plant.isBloomed) stringResource(R.string.garden_plant_bloomed)
            else stringResource(R.string.garden_plant_thirsty),
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = if (plant.isBloomed) SuccessGreen else PrimaryBlue,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

private fun DrawScope.drawPlantPotAndFlower(plant: GardenPlant) {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val potTopY = h * 0.66f
  val potBottomY = h * 0.96f
  val potTopHalfW = w * 0.22f
  val potBottomHalfW = w * 0.15f

  // Terracotta pot body
  val potPath =
    Path().apply {
      moveTo(cx - potTopHalfW, potTopY)
      lineTo(cx + potTopHalfW, potTopY)
      lineTo(cx + potBottomHalfW, potBottomY)
      lineTo(cx - potBottomHalfW, potBottomY)
      close()
    }
  drawPath(path = potPath, color = Color(0xFFD66D45))
  // Pot rim
  drawRoundRect(
    color = Color(0xFFE3835B),
    topLeft = Offset(cx - potTopHalfW * 1.12f, potTopY - h * 0.06f),
    size = Size(potTopHalfW * 2.24f, h * 0.10f),
    cornerRadius = CornerRadius(8f, 8f),
  )

  // Stem grows taller and straighter as hydration increases
  val growth = 0.45f + 0.55f * plant.hydration.coerceIn(0f, 1f)
  val stemTopY = potTopY - h * 0.44f * growth
  val droopX = if (plant.isBloomed) 0f else (1f - plant.hydration) * w * 0.05f
  val stemPath =
    Path().apply {
      moveTo(cx, potTopY - 4f)
      quadraticTo(cx - droopX * 0.4f, (potTopY + stemTopY) / 2f, cx + droopX, stemTopY)
    }
  drawPath(
    path = stemPath,
    color = Color(0xFF28965A),
    style = Stroke(width = 8f, cap = StrokeCap.Round),
  )

  // Leaves
  val leafY = potTopY - (potTopY - stemTopY) * 0.45f
  drawOval(
    color = Color(0xFF34B36D),
    topLeft = Offset(cx - 32f, leafY - 8f),
    size = Size(30f, 16f),
  )
  drawOval(
    color = Color(0xFF34B36D),
    topLeft = Offset(cx + 4f, leafY - 12f),
    size = Size(30f, 16f),
  )

  // Flower head scales open with hydration & bloom bounce
  val flowerCenter = Offset(cx + droopX, stemTopY)
  val scale = (0.48f + 0.52f * plant.hydration) * (1f + plant.bloomBounce * 0.20f)
  val petalRadius = (h * 0.13f) * scale
  val petalOrbit = (h * 0.14f) * scale

  val petalCount = if (plant.kind == PlantKind.TULIP) 5 else 8
  for (i in 0 until petalCount) {
    val angle = (2.0 * PI * i / petalCount)
    val px = flowerCenter.x + (cos(angle) * petalOrbit).toFloat()
    val py = flowerCenter.y + (sin(angle) * petalOrbit).toFloat()
    drawCircle(
      color = plant.kind.petalColor,
      radius = petalRadius,
      center = Offset(px, py),
    )
    if (plant.kind == PlantKind.DAISY) {
      drawCircle(
        color = Color(0xFFD6E2F0),
        radius = petalRadius,
        center = Offset(px, py),
        style = Stroke(width = 2f),
      )
    }
  }
  drawCircle(
    color = plant.kind.centerColor,
    radius = petalRadius * 0.92f,
    center = flowerCenter,
  )

  // Animated water droplets when watering
  if (plant.isBeingWatered || plant.splashTimerSec > 0f) {
    val dropColor = Color(0xFF38A3FF)
    val offsets =
      listOf(
        Offset(cx - 26f, h * 0.12f),
        Offset(cx + 6f, h * 0.20f),
        Offset(cx + 28f, h * 0.14f),
        Offset(cx - 12f, h * 0.30f),
        Offset(cx + 18f, h * 0.34f),
      )
    offsets.forEach { pos ->
      drawCircle(color = dropColor, radius = 6.5f, center = pos)
      drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 2.5f, center = Offset(pos.x - 2f, pos.y - 2f))
    }
  }
}

@Composable
private fun GardenCompleteOverlay(
  isFinalVictory: Boolean,
  score: Int,
  bloomedCount: Int,
  onPrimaryAction: () -> Unit,
  onHome: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(DeepNavy.copy(alpha = 0.44f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
      shape = RoundedCornerShape(30.dp),
      color = Color.White,
      shadowElevation = 14.dp,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Rounded.LocalFlorist,
          contentDescription = null,
          tint = SuccessGreen,
          modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text =
            if (isFinalVictory) stringResource(R.string.victory_title)
            else stringResource(R.string.garden_complete_title),
          style = MaterialTheme.typography.headlineMedium,
          color = SuccessGreen,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text =
            if (isFinalVictory) stringResource(R.string.victory_subtitle)
            else stringResource(R.string.garden_complete_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = SlateText,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "${stringResource(R.string.label_score)}: $score · ${stringResource(R.string.label_plants)}: $bloomedCount",
          style = MaterialTheme.typography.titleMedium,
          color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
          onClick = onPrimaryAction,
          modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
        ) {
          Text(
            text =
              if (isFinalVictory) stringResource(R.string.btn_play_again)
              else stringResource(R.string.btn_next_level),
            style = MaterialTheme.typography.titleLarge,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onHome,
          modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.5.dp, SoftOutline),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SlateText),
        ) {
          Text(stringResource(R.string.btn_back_home), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
fun AudioToggleRow(
  soundEnabled: Boolean,
  musicEnabled: Boolean,
  onToggleSound: () -> Unit,
  onToggleMusic: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().widthIn(max = 600.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = onToggleMusic,
      modifier =
        Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .minimumInteractiveComponentSize()
          .testTag("music_toggle_button"),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(2.dp, if (musicEnabled) PrimaryBlue else CoralRed.copy(alpha = 0.7f)),
      colors =
        ButtonDefaults.outlinedButtonColors(
          containerColor = if (musicEnabled) SoftBlueContainer.copy(alpha = 0.7f) else Color(0xFFFFEFEF),
          contentColor = DeepNavy,
        ),
    ) {
      Icon(
        imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
        contentDescription = null,
        tint = if (musicEnabled) PrimaryBlue else CoralRed,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (musicEnabled) stringResource(R.string.music_on) else stringResource(R.string.music_off),
        style = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    OutlinedButton(
      onClick = onToggleSound,
      modifier =
        Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .minimumInteractiveComponentSize()
          .testTag("sound_toggle_button"),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(2.dp, if (soundEnabled) SuccessGreen else CoralRed.copy(alpha = 0.7f)),
      colors =
        ButtonDefaults.outlinedButtonColors(
          containerColor = if (soundEnabled) SoftMintContainer.copy(alpha = 0.7f) else Color(0xFFFFEFEF),
          contentColor = DeepNavy,
        ),
    ) {
      Icon(
        imageVector =
          if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp
          else Icons.AutoMirrored.Rounded.VolumeOff,
        contentDescription = null,
        tint = if (soundEnabled) SuccessGreen else CoralRed,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (soundEnabled) stringResource(R.string.sound_on) else stringResource(R.string.sound_off),
        style = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
