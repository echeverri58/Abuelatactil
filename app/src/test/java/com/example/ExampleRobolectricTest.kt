package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.FlowMusicPlayer
import com.example.audio.SoundSynthesizer
import com.example.game.AppActivity
import com.example.game.GameLevel
import com.example.game.GamePhase
import com.example.game.GameViewModel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private fun createViewModel(): GameViewModel {
    val sound = SoundSynthesizer().apply { isEnabled = false }
    val music = FlowMusicPlayer().apply { setMusicEnabled(false) }
    return GameViewModel(sound = sound, musicPlayer = music, random = Random(42)).apply {
      onCanvasSizeChanged(1080f, 1600f)
    }
  }

  @Test
  fun `app name matches Explota Globitos`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Explota Globitos", appName)
  }

  @Test
  fun `level 1 single tap pops balloon and completes level at target`() {
    val vm = createViewModel()
    vm.startSelectedLevelFresh(GameLevel.LEVEL_1)

    assertEquals(AppActivity.BALLOONS, vm.activeActivity.value)
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)
    assertEquals(1, vm.uiState.value.balloons.size)

    repeat(GameLevel.LEVEL_1.targetPops) { idx ->
      val balloon = vm.uiState.value.balloons.first()
      val (cx, cy) = vm.balloonCenterPx(balloon)
      vm.onPointerDown(cx, cy)
      assertEquals(idx + 1, vm.uiState.value.levelPoppedCount)
      assertEquals((idx + 1) * GameLevel.LEVEL_1.pointsPerBalloon, vm.uiState.value.score)
      if (idx + 1 < GameLevel.LEVEL_1.targetPops) {
        vm.onFrameTick(0.03f)
      }
    }

    assertEquals(GamePhase.LEVEL_COMPLETE, vm.uiState.value.phase)
  }

  @Test
  fun `level 2 requires multiple taps before popping`() {
    val vm = createViewModel()
    vm.startSelectedLevelFresh(GameLevel.LEVEL_2)

    val balloon = vm.uiState.value.balloons.first()
    assertTrue(balloon.requiredTaps >= 2)
    val (cx, cy) = vm.balloonCenterPx(balloon)

    vm.onPointerDown(cx, cy)
    assertEquals(0, vm.uiState.value.levelPoppedCount)
    assertEquals(1, vm.uiState.value.balloons.first().currentTaps)

    repeat(balloon.requiredTaps - 1) {
      vm.onPointerDown(cx, cy)
    }
    assertEquals(1, vm.uiState.value.levelPoppedCount)
    assertEquals(GameLevel.LEVEL_2.pointsPerBalloon, vm.uiState.value.score)
  }

  @Test
  fun `level 3 requires holding finger for duration to pop`() {
    val vm = createViewModel()
    vm.startSelectedLevelFresh(GameLevel.LEVEL_3)

    val balloon = vm.uiState.value.balloons.first()
    assertTrue(balloon.requiresHold)
    val (cx, cy) = vm.balloonCenterPx(balloon)

    vm.onPointerDown(cx, cy)
    assertTrue(vm.uiState.value.balloons.first().isBeingHeld)

    vm.onFrameTick(0.04f)
    vm.onPointerUp()
    assertEquals(0, vm.uiState.value.levelPoppedCount)
    assertEquals(0, vm.uiState.value.score)
    assertTrue(vm.uiState.value.isMissMessage)

    val currentBalloon = vm.uiState.value.balloons.first()
    val (bx, by) = vm.balloonCenterPx(currentBalloon)
    vm.onPointerDown(bx, by)
    repeat(20) {
      vm.onFrameTick(0.04f)
    }

    assertEquals(1, vm.uiState.value.levelPoppedCount)
    assertEquals(GameLevel.LEVEL_3.pointsPerBalloon, vm.uiState.value.score)
  }

  @Test
  fun `empty area tap does not penalize score and gives friendly message`() {
    val vm = createViewModel()
    vm.startSelectedLevelFresh(GameLevel.LEVEL_1)

    vm.onPointerDown(1050f, 1550f)

    assertEquals(0, vm.uiState.value.score)
    assertTrue(vm.uiState.value.isMissMessage)
    assertFalse(vm.uiState.value.floatingFeedbacks.isEmpty())
  }

  @Test
  fun `flow music toggle and navigation work cleanly`() {
    val vm = createViewModel()
    assertTrue(vm.musicEnabled.value)
    vm.toggleMusic()
    assertFalse(vm.musicEnabled.value)
    vm.toggleMusic()
    assertTrue(vm.musicEnabled.value)

    vm.openGarden()
    assertEquals(AppActivity.GARDEN, vm.activeActivity.value)
    vm.returnToWelcome()
    assertNull(vm.activeActivity.value)
  }

  @Test
  fun `garden watering blooms plants via tap or hold and completes level`() {
    val vm = createViewModel()
    vm.openGarden()
    val garden = vm.gardenController

    assertEquals(4, garden.uiState.value.totalPlants)
    assertEquals(0, garden.uiState.value.bloomedCount)

    // Water every plant by pressing and holding frames until bloomed
    garden.uiState.value.plants.forEach { plant ->
      garden.onPlantPressStart(plant.id)
      repeat(25) {
        garden.onFrameTick(0.04f)
      }
      garden.onPlantPressEnd(plant.id)
    }

    assertEquals(4, garden.uiState.value.bloomedCount)
    assertEquals(100, garden.uiState.value.score)
    assertEquals(GamePhase.LEVEL_COMPLETE, garden.uiState.value.phase)
  }

  @Test
  fun `supermarket drag and drop handles needed items, non-list items, and outside drops`() {
    val vm = createViewModel()
    vm.openSupermarket()
    val market = vm.supermarketController

    // Level 2 has needed & non-needed items
    market.startLevel(2, resetScore = true)
    val state = market.uiState.value
    val neededItems = state.items.filter { it.isNeeded }
    val extraItem = state.items.first { !it.isNeeded }

    // Drop outside basket -> no penalty, helpful hint
    market.onItemDroppedOutside()
    assertEquals(0, market.uiState.value.score)
    assertTrue(market.uiState.value.isHintMessage)

    // Drop non-list item -> no penalty, helpful hint
    market.onItemDroppedInBasket(extraItem.id)
    assertEquals(0, market.uiState.value.score)
    assertTrue(market.uiState.value.isHintMessage)

    // Drop all needed items into basket -> level complete
    neededItems.forEach { item ->
      market.onItemDroppedInBasket(item.id)
    }
    assertEquals(neededItems.size, market.uiState.value.collectedCount)
    assertEquals(neededItems.size * 25, market.uiState.value.score)
    assertEquals(GamePhase.LEVEL_COMPLETE, market.uiState.value.phase)
  }
}
