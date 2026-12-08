package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmAmber

@Composable
fun TopGameHud(
  uiState: GameUiState,
  onHomeClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
      shadowElevation = 6.dp,
      border = BorderStroke(1.5.dp, SoftOutline),
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
        // Title Bar + Home button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = WarmAmber,
              modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.game_title),
              style = MaterialTheme.typography.titleLarge,
              color = DeepNavy,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onHomeClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("home_button"),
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

        // Three clear stat tiles: Puntos | Nivel | Globos
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatTile(
            label = stringResource(R.string.label_score),
            value = uiState.score.toString(),
            containerColor = SoftAmberContainer,
            accentColor = WarmAmber,
            modifier = Modifier.weight(1f).testTag("hud_score"),
          )
          StatTile(
            label = stringResource(R.string.label_level),
            value = "${uiState.level.number} / 3",
            containerColor = SoftBlueContainer,
            accentColor = PrimaryBlue,
            modifier = Modifier.weight(1f).testTag("hud_level"),
          )
          StatTile(
            label = stringResource(R.string.label_popped),
            value = "${uiState.levelPoppedCount} / ${uiState.level.targetPops}",
            containerColor = SoftMintContainer,
            accentColor = SuccessGreen,
            modifier = Modifier.weight(1f).testTag("hud_popped"),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Level progress bar
        val progress =
          (uiState.levelPoppedCount.toFloat() / uiState.level.targetPops.toFloat()).coerceIn(0f, 1f)
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp)),
          color = SuccessGreen,
          trackColor = SoftMintContainer,
          strokeCap = StrokeCap.Round,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Positive Motivational Message Pill
    val bannerBg by
      animateColorAsState(
        targetValue = if (uiState.isMissMessage) SoftAmberContainer else SoftMintContainer,
        label = "feedback_bg",
      )
    val bannerContentColor = if (uiState.isMissMessage) DeepNavy else DeepNavy

    Surface(
      modifier = Modifier.widthIn(max = 580.dp).testTag("motivational_banner"),
      shape = RoundedCornerShape(20.dp),
      color = bannerBg.copy(alpha = 0.96f),
      shadowElevation = 3.dp,
      border =
        BorderStroke(
          1.5.dp,
          if (uiState.isMissMessage) WarmAmber.copy(alpha = 0.55f) else SuccessGreen.copy(alpha = 0.45f),
        ),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Star,
          contentDescription = null,
          tint = if (uiState.isMissMessage) WarmAmber else SuccessGreen,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = uiState.motivationalMessage,
          style = MaterialTheme.typography.titleMedium,
          color = bannerContentColor,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun StatTile(
  label: String,
  value: String,
  containerColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(containerColor)
        .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = SlateText,
      maxLines = 1,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = accentColor,
      maxLines = 1,
    )
  }
}

@Composable
fun BottomGameControls(
  uiState: GameUiState,
  musicEnabled: Boolean,
  onStartOrTogglePause: () -> Unit,
  onRestart: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleMusic: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
    shadowElevation = 12.dp,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    border = BorderStroke(1.5.dp, SoftOutline),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Large clear instruction box for the active level
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SoftBlueContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.TouchApp,
          contentDescription = null,
          tint = PrimaryBlue,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(uiState.level.instructionRes),
          style = MaterialTheme.typography.bodyLarge,
          color = DeepNavy,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Primary large accessible buttons
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val isPaused = uiState.phase == GamePhase.PAUSED
        val isPlaying = uiState.phase == GamePhase.PLAYING

        Button(
          onClick = onStartOrTogglePause,
          modifier =
            Modifier
              .weight(1.25f)
              .heightIn(min = 58.dp)
              .minimumInteractiveComponentSize()
              .testTag(if (isPlaying) "pause_button" else "start_resume_button"),
          shape = RoundedCornerShape(18.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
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
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              when {
                isPlaying -> stringResource(R.string.btn_pause)
                isPaused -> stringResource(R.string.btn_resume)
                else -> stringResource(R.string.btn_start)
              },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        OutlinedButton(
          onClick = onRestart,
          modifier =
            Modifier
              .weight(1f)
              .heightIn(min = 58.dp)
              .minimumInteractiveComponentSize()
              .testTag("restart_button"),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(2.dp, PrimaryBlue),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.btn_restart),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      AudioToggleRow(
        soundEnabled = uiState.soundEnabled,
        musicEnabled = musicEnabled,
        onToggleSound = onToggleSound,
        onToggleMusic = onToggleMusic,
      )
    }
  }
}
