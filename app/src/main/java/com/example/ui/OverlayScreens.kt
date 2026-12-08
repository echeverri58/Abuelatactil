package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameLevel
import com.example.game.GameUiState
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.SoftLavenderContainer
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmAmber

@Composable
fun WelcomeScreen(
  soundEnabled: Boolean,
  musicEnabled: Boolean,
  onStartLevel: (GameLevel) -> Unit,
  onOpenGarden: () -> Unit,
  onOpenSupermarket: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleMusic: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom)))
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 620.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Music & Sound Effects Toggles
      AudioToggleRow(
        soundEnabled = soundEnabled,
        musicEnabled = musicEnabled,
        onToggleSound = onToggleSound,
        onToggleMusic = onToggleMusic,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Primary Hero Illustration Card: Explota Globitos
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, SoftOutline),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Image(
            painter = painterResource(id = R.drawable.img_welcome_balloons_1796741147031),
            contentDescription = stringResource(R.string.welcome_banner_desc),
            modifier = Modifier.fillMaxWidth().height(175.dp),
            contentScale = ContentScale.Crop,
          )
          Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.game_title),
              style = MaterialTheme.typography.displaySmall,
              color = PrimaryBlue,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.welcome_subtitle),
              style = MaterialTheme.typography.bodyLarge,
              color = SlateText,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = { onStartLevel(GameLevel.LEVEL_1) },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .heightIn(min = 62.dp)
                  .minimumInteractiveComponentSize()
                  .testTag("welcome_start_button"),
              shape = RoundedCornerShape(22.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = SuccessGreen,
                  contentColor = Color.White,
                ),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_start),
                style = MaterialTheme.typography.titleLarge,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.choose_activity_heading),
        style = MaterialTheme.typography.titleLarge,
        color = DeepNavy,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Activity Card 2: Mi Jardín (Regar las plantas)
      ActivityBannerCard(
        title = stringResource(R.string.garden_title),
        skill = stringResource(R.string.garden_card_skill),
        description = stringResource(R.string.garden_card_desc),
        imageRes = R.drawable.img_garden_banner_1796741585099,
        imageDesc = stringResource(R.string.garden_banner_desc),
        accentColor = SuccessGreen,
        containerColor = SoftMintContainer,
        icon = Icons.Rounded.LocalFlorist,
        onClick = onOpenGarden,
        testTag = "open_garden_button",
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Activity Card 3: El Supermercado (Arrastrar a la cesta)
      ActivityBannerCard(
        title = stringResource(R.string.market_title),
        skill = stringResource(R.string.market_card_skill),
        description = stringResource(R.string.market_card_desc),
        imageRes = R.drawable.img_market_banner_1796741584262,
        imageDesc = stringResource(R.string.market_banner_desc),
        accentColor = WarmAmber,
        containerColor = SoftAmberContainer,
        icon = Icons.Rounded.ShoppingBasket,
        onClick = onOpenSupermarket,
        testTag = "open_supermarket_button",
      )

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.choose_level_heading),
        style = MaterialTheme.typography.titleLarge,
        color = DeepNavy,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Three Large Accessible Level Cards for Explota Globitos
      LevelSelectCard(
        level = GameLevel.LEVEL_1,
        accentColor = SuccessGreen,
        containerColor = SoftMintContainer,
        icon = Icons.Rounded.TouchApp,
        onClick = { onStartLevel(GameLevel.LEVEL_1) },
        testTag = "select_level_1",
      )
      Spacer(modifier = Modifier.height(12.dp))

      LevelSelectCard(
        level = GameLevel.LEVEL_2,
        accentColor = PrimaryBlue,
        containerColor = SoftBlueContainer,
        icon = Icons.Rounded.TouchApp,
        onClick = { onStartLevel(GameLevel.LEVEL_2) },
        testTag = "select_level_2",
      )
      Spacer(modifier = Modifier.height(12.dp))

      LevelSelectCard(
        level = GameLevel.LEVEL_3,
        accentColor = WarmAmber,
        containerColor = SoftAmberContainer,
        icon = Icons.Rounded.PanToolAlt,
        onClick = { onStartLevel(GameLevel.LEVEL_3) },
        testTag = "select_level_3",
      )

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun ActivityBannerCard(
  title: String,
  skill: String,
  description: String,
  imageRes: Int,
  imageDesc: String,
  accentColor: Color,
  containerColor: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(26.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(26.dp),
    color = Color.White,
    shadowElevation = 5.dp,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
  ) {
    Column {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = imageDesc,
        modifier = Modifier.fillMaxWidth().height(140.dp),
        contentScale = ContentScale.Crop,
      )
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(containerColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = DeepNavy)
            Surface(shape = RoundedCornerShape(10.dp), color = containerColor) {
              Text(
                text = skill,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = description, style = MaterialTheme.typography.bodyLarge, color = SlateText)
        Spacer(modifier = Modifier.height(12.dp))
        Button(
          onClick = onClick,
          modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
        ) {
          Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.btn_play), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun LevelSelectCard(
  level: GameLevel,
  accentColor: Color,
  containerColor: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    shadowElevation = 4.dp,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(32.dp),
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(level.titleRes),
          style = MaterialTheme.typography.titleLarge,
          color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = containerColor,
        ) {
          Text(
            text = stringResource(level.skillRes),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(level.descriptionRes),
          style = MaterialTheme.typography.bodyMedium,
          color = SlateText,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(28.dp),
      )
    }
  }
}

@Composable
fun PausedOverlay(
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(DeepNavy.copy(alpha = 0.52f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
      shape = RoundedCornerShape(28.dp),
      color = Color.White,
      shadowElevation = 12.dp,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.msg_paused_title),
          style = MaterialTheme.typography.headlineMedium,
          color = DeepNavy,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.msg_paused_desc),
          style = MaterialTheme.typography.bodyLarge,
          color = SlateText,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))

        Button(
          onClick = onResume,
          modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).minimumInteractiveComponentSize().testTag("overlay_resume_button"),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.titleLarge)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).minimumInteractiveComponentSize().testTag("overlay_restart_button"),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(2.dp, PrimaryBlue),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = onHome,
          modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).minimumInteractiveComponentSize().testTag("overlay_home_button"),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.5.dp, SoftOutline),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SlateText),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_back_home), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
fun LevelCompleteOverlay(
  uiState: GameUiState,
  onNextLevel: () -> Unit,
  onHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val nextLevel = uiState.level.next()
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(DeepNavy.copy(alpha = 0.42f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
      shape = RoundedCornerShape(30.dp),
      color = Color.White,
      shadowElevation = 14.dp,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier.size(76.dp).clip(CircleShape).background(SoftMintContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Celebration,
            contentDescription = null,
            tint = SuccessGreen,
            modifier = Modifier.size(44.dp),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.level_complete_title),
          style = MaterialTheme.typography.headlineMedium,
          color = SuccessGreen,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.level_complete_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = SlateText,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SummaryBadge(
            label = stringResource(R.string.label_score),
            value = uiState.score.toString(),
            bgColor = SoftAmberContainer,
            valueColor = WarmAmber,
            modifier = Modifier.weight(1f),
          )
          SummaryBadge(
            label = stringResource(R.string.label_popped),
            value = uiState.totalPoppedCount.toString(),
            bgColor = SoftBlueContainer,
            valueColor = PrimaryBlue,
            modifier = Modifier.weight(1f),
          )
        }

        if (nextLevel != null) {
          Spacer(modifier = Modifier.height(16.dp))
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SoftLavenderContainer,
          ) {
            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = stringResource(nextLevel.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(nextLevel.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = SlateText,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
          onClick = onNextLevel,
          modifier =
            Modifier
              .fillMaxWidth()
              .heightIn(min = 62.dp)
              .minimumInteractiveComponentSize()
              .testTag("next_level_button"),
          shape = RoundedCornerShape(20.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = Color.White),
        ) {
          Text(stringResource(R.string.btn_next_level), style = MaterialTheme.typography.titleLarge)
          Spacer(Modifier.width(8.dp))
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(28.dp))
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
fun VictoryOverlay(
  uiState: GameUiState,
  onPlayAgain: () -> Unit,
  onHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(DeepNavy.copy(alpha = 0.44f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
      shape = RoundedCornerShape(30.dp),
      color = Color.White,
      shadowElevation = 14.dp,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier.size(84.dp).clip(CircleShape).background(SoftAmberContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = WarmAmber,
            modifier = Modifier.size(48.dp),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.victory_title),
          style = MaterialTheme.typography.displaySmall,
          color = PrimaryBlue,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.victory_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = SlateText,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SummaryBadge(
            label = stringResource(R.string.label_final_score),
            value = uiState.score.toString(),
            bgColor = SoftAmberContainer,
            valueColor = WarmAmber,
            modifier = Modifier.weight(1f),
          )
          SummaryBadge(
            label = stringResource(R.string.label_final_popped),
            value = uiState.totalPoppedCount.toString(),
            bgColor = SoftMintContainer,
            valueColor = SuccessGreen,
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
          onClick = onPlayAgain,
          modifier =
            Modifier
              .fillMaxWidth()
              .heightIn(min = 62.dp)
              .minimumInteractiveComponentSize()
              .testTag("victory_play_again_button"),
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(28.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_play_again), style = MaterialTheme.typography.titleLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = onHome,
          modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.5.dp, SoftOutline),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SlateText),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_back_home), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun SummaryBadge(
  label: String,
  value: String,
  bgColor: Color,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(bgColor)
        .padding(horizontal = 12.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = SlateText,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.headlineMedium,
      color = valueColor,
    )
  }
}
