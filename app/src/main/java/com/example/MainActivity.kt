package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppActivity
import com.example.game.GameLevel
import com.example.game.GamePhase
import com.example.game.GameViewModel
import com.example.ui.BalloonPlayCanvas
import com.example.ui.BottomGameControls
import com.example.ui.GardenScreen
import com.example.ui.LevelCompleteOverlay
import com.example.ui.PausedOverlay
import com.example.ui.SupermarketScreen
import com.example.ui.TopGameHud
import com.example.ui.VictoryOverlay
import com.example.ui.WelcomeScreen
import com.example.ui.theme.ExplotaGlobitosTheme
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyTop

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ExplotaGlobitosTheme {
        ExplotaGlobitosApp()
      }
    }
  }
}

@Composable
fun ExplotaGlobitosApp(viewModel: GameViewModel = viewModel()) {
  val activeActivity by viewModel.activeActivity.collectAsStateWithLifecycle()
  val musicEnabled by viewModel.musicEnabled.collectAsStateWithLifecycle()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val gardenState by viewModel.gardenController.uiState.collectAsStateWithLifecycle()
  val marketState by viewModel.supermarketController.uiState.collectAsStateWithLifecycle()

  // Lifecycle-aware Flow Music control (pauses smoothly when app goes to background)
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> viewModel.onAppResume()
        Lifecycle.Event.ON_PAUSE -> viewModel.onAppPause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Handle Android system back button safely across all activities
  BackHandler(enabled = activeActivity != null) {
    when (activeActivity) {
      AppActivity.BALLOONS -> {
        if (uiState.phase == GamePhase.PLAYING) viewModel.togglePause()
        else viewModel.returnToWelcome()
      }
      AppActivity.GARDEN -> {
        if (gardenState.phase == GamePhase.PLAYING) viewModel.gardenController.togglePause()
        else viewModel.returnToWelcome()
      }
      AppActivity.SUPERMARKET -> {
        if (marketState.phase == GamePhase.PLAYING) viewModel.supermarketController.togglePause()
        else viewModel.returnToWelcome()
      }
      null -> Unit
    }
  }

  // Smooth display-synced animation loop for Balloons & Garden
  LaunchedEffect(activeActivity, uiState.phase, gardenState.phase) {
    val balloonsActive =
      activeActivity == AppActivity.BALLOONS &&
        (uiState.phase == GamePhase.PLAYING ||
          uiState.phase == GamePhase.LEVEL_COMPLETE ||
          uiState.phase == GamePhase.VICTORY)
    val gardenActive = activeActivity == AppActivity.GARDEN && gardenState.phase == GamePhase.PLAYING

    if (!balloonsActive && !gardenActive) return@LaunchedEffect

    var lastNanos = 0L
    while (true) {
      withFrameNanos { frameNanos ->
        if (lastNanos != 0L) {
          val dt = (frameNanos - lastNanos) / 1_000_000_000f
          if (balloonsActive) viewModel.onFrameTick(dt)
          if (gardenActive) viewModel.gardenController.onFrameTick(dt)
        }
        lastNanos = frameNanos
      }
    }
  }

  when (activeActivity) {
    null -> {
      WelcomeScreen(
        soundEnabled = uiState.soundEnabled,
        musicEnabled = musicEnabled,
        onStartLevel = { level -> viewModel.startSelectedLevelFresh(level) },
        onOpenGarden = { viewModel.openGarden() },
        onOpenSupermarket = { viewModel.openSupermarket() },
        onToggleSound = { viewModel.toggleSound() },
        onToggleMusic = { viewModel.toggleMusic() },
      )
    }

    AppActivity.BALLOONS -> {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom)))
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          TopGameHud(
            uiState = uiState,
            onHomeClick = { viewModel.returnToWelcome() },
          )

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            BalloonPlayCanvas(
              uiState = uiState,
              centerResolver = { viewModel.balloonCenterPx(it) },
              radiusResolver = { viewModel.balloonRadiusPx(it) },
              onCanvasSizeChanged = { w, h -> viewModel.onCanvasSizeChanged(w, h) },
              onPointerDown = { x, y -> viewModel.onPointerDown(x, y) },
              onPointerMove = { x, y -> viewModel.onPointerMove(x, y) },
              onPointerUp = { viewModel.onPointerUp() },
            )
          }

          BottomGameControls(
            uiState = uiState,
            musicEnabled = musicEnabled,
            onStartOrTogglePause = {
              if (uiState.phase == GamePhase.LEVEL_COMPLETE || uiState.phase == GamePhase.VICTORY) {
                viewModel.startSelectedLevelFresh(GameLevel.LEVEL_1)
              } else {
                viewModel.togglePause()
              }
            },
            onRestart = { viewModel.restartCurrentGame() },
            onToggleSound = { viewModel.toggleSound() },
            onToggleMusic = { viewModel.toggleMusic() },
          )
        }

        AnimatedVisibility(
          visible = uiState.phase == GamePhase.PAUSED,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          PausedOverlay(
            onResume = { viewModel.togglePause() },
            onRestart = { viewModel.restartCurrentGame() },
            onHome = { viewModel.returnToWelcome() },
          )
        }

        AnimatedVisibility(
          visible = uiState.phase == GamePhase.LEVEL_COMPLETE,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          LevelCompleteOverlay(
            uiState = uiState,
            onNextLevel = { viewModel.goToNextLevel() },
            onHome = { viewModel.returnToWelcome() },
          )
        }

        AnimatedVisibility(
          visible = uiState.phase == GamePhase.VICTORY,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          VictoryOverlay(
            uiState = uiState,
            onPlayAgain = { viewModel.startSelectedLevelFresh(GameLevel.LEVEL_1) },
            onHome = { viewModel.returnToWelcome() },
          )
        }
      }
    }

    AppActivity.GARDEN -> {
      GardenScreen(
        uiState = gardenState,
        soundEnabled = uiState.soundEnabled,
        musicEnabled = musicEnabled,
        onPlantPressStart = { id -> viewModel.gardenController.onPlantPressStart(id) },
        onPlantPressEnd = { id -> viewModel.gardenController.onPlantPressEnd(id) },
        onTogglePause = { viewModel.gardenController.togglePause() },
        onRestart = { viewModel.gardenController.restartCurrentLevel() },
        onNextLevel = { viewModel.gardenController.nextLevel() },
        onHome = { viewModel.returnToWelcome() },
        onToggleSound = { viewModel.toggleSound() },
        onToggleMusic = { viewModel.toggleMusic() },
      )
    }

    AppActivity.SUPERMARKET -> {
      SupermarketScreen(
        uiState = marketState,
        soundEnabled = uiState.soundEnabled,
        musicEnabled = musicEnabled,
        onDropInBasket = { id -> viewModel.supermarketController.onItemDroppedInBasket(id) },
        onDropOutside = { viewModel.supermarketController.onItemDroppedOutside() },
        onTogglePause = { viewModel.supermarketController.togglePause() },
        onRestart = { viewModel.supermarketController.restartCurrentLevel() },
        onNextLevel = { viewModel.supermarketController.nextLevel() },
        onHome = { viewModel.returnToWelcome() },
        onToggleSound = { viewModel.toggleSound() },
        onToggleMusic = { viewModel.toggleMusic() },
      )
    }
  }
}
