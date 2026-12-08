package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GamePhase
import com.example.game.GroceryItem
import com.example.game.GroceryKind
import com.example.game.SupermarketUiState
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupermarketScreen(
  uiState: SupermarketUiState,
  soundEnabled: Boolean,
  musicEnabled: Boolean,
  onDropInBasket: (Long) -> Unit,
  onDropOutside: () -> Unit,
  onTogglePause: () -> Unit,
  onRestart: () -> Unit,
  onNextLevel: () -> Unit,
  onHome: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleMusic: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val marketTop = Color(0xFFFFF4E0)
  val marketBottom = Color(0xFFEAF4FF)

  var rootOrigin by remember { mutableStateOf(Offset.Zero) }
  var basketRect by remember { mutableStateOf(Rect.Zero) }
  val itemCentersInRoot = remember { mutableStateMapOf<Long, Offset>() }

  var draggedItem by remember { mutableStateOf<GroceryItem?>(null) }
  var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

  val generousPadPx = with(density) { 28.dp.toPx() }
  val expandedBasketRect =
    if (basketRect == Rect.Zero) Rect.Zero
    else
      Rect(
        left = basketRect.left - generousPadPx,
        top = basketRect.top - generousPadPx,
        right = basketRect.right + generousPadPx,
        bottom = basketRect.bottom + generousPadPx,
      )

  val isHoveringBasket =
    draggedItem != null &&
      expandedBasketRect != Rect.Zero &&
      expandedBasketRect.contains(dragPointerInRoot)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(marketTop, marketBottom)))
        .onGloballyPositioned { coords ->
          rootOrigin = coords.boundsInRoot().topLeft
        }
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Supermarket HUD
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
                  imageVector = Icons.Rounded.ShoppingBasket,
                  contentDescription = null,
                  tint = WarmAmber,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.market_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = DeepNavy,
                  maxLines = 1,
                )
              }

              IconButton(
                onClick = onHome,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("market_home_button"),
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
              MarketStatTile(
                label = stringResource(R.string.label_score),
                value = uiState.score.toString(),
                bg = SoftAmberContainer,
                accent = WarmAmber,
                modifier = Modifier.weight(1f),
              )
              MarketStatTile(
                label = stringResource(R.string.label_level),
                value = "${uiState.levelNumber} / 3",
                bg = SoftBlueContainer,
                accent = PrimaryBlue,
                modifier = Modifier.weight(1f),
              )
              MarketStatTile(
                label = stringResource(R.string.label_basket),
                value = "${uiState.collectedCount} / ${uiState.neededCount}",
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
            label = "market_msg_bg",
          )
        Surface(
          modifier = Modifier.widthIn(max = 580.dp),
          shape = RoundedCornerShape(20.dp),
          color = bannerBg.copy(alpha = 0.96f),
          shadowElevation = 3.dp,
          border = BorderStroke(1.5.dp, WarmAmber.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = WarmAmber,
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

      // Shelf + Basket Interactive Zone
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Grocery Shelf Cards
        FlowRow(
          modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          maxItemsInEachRow = 3,
        ) {
          uiState.items.forEach { item ->
            val isDraggingThis = draggedItem?.id == item.id
            GroceryShelfCard(
              item = item,
              isHiddenWhileDragged = isDraggingThis,
              onPositionedCenter = { center -> itemCentersInRoot[item.id] = center },
              onDragStart = { startInRoot ->
                if (!item.inBasket && uiState.phase == GamePhase.PLAYING) {
                  draggedItem = item
                  dragPointerInRoot = startInRoot
                }
              },
              onDragDelta = { delta ->
                dragPointerInRoot = dragPointerInRoot + delta
              },
              onDragEnd = {
                val active = draggedItem
                if (active != null) {
                  val inside =
                    expandedBasketRect != Rect.Zero && expandedBasketRect.contains(dragPointerInRoot)
                  if (inside) {
                    onDropInBasket(active.id)
                  } else {
                    onDropOutside()
                  }
                }
                draggedItem = null
              },
            )
          }
        }

        // Big Drop Target: Wicker Shopping Basket
        val basketScale by animateFloatAsState(
          targetValue = if (isHoveringBasket) 1.07f else 1f,
          label = "basket_scale",
        )
        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 560.dp)
              .padding(vertical = 8.dp)
              .scale(basketScale)
              .testTag("supermarket_basket")
              .onGloballyPositioned { coords ->
                basketRect = coords.boundsInRoot()
              },
          shape = RoundedCornerShape(28.dp),
          color = if (isHoveringBasket) SoftMintContainer else Color(0xFFFFF8EC),
          shadowElevation = if (isHoveringBasket) 10.dp else 5.dp,
          border =
            BorderStroke(
              width = if (isHoveringBasket) 3.5.dp else 2.dp,
              color = if (isHoveringBasket) SuccessGreen else WarmAmber.copy(alpha = 0.7f),
            ),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Canvas(modifier = Modifier.size(64.dp, 52.dp)) {
                drawWickerBasket()
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text =
                    if (isHoveringBasket) stringResource(R.string.market_basket_drop_hint)
                    else stringResource(R.string.market_basket_label),
                  style = MaterialTheme.typography.titleLarge,
                  color = if (isHoveringBasket) SuccessGreen else DeepNavy,
                )
                if (uiState.collectedItems.isNotEmpty()) {
                  Text(
                    text = uiState.collectedItems.joinToString(", ") { it.kind.displayName },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateText,
                    maxLines = 2,
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Controls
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
                .background(SoftAmberContainer)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.PanToolAlt,
              contentDescription = null,
              tint = WarmAmber,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.market_instruction),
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

    // Floating dragged grocery item rendered above everything
    draggedItem?.let { active ->
      val localOffset = dragPointerInRoot - rootOrigin
      val halfCardPx = with(density) { 54.dp.toPx() }
      Box(
        modifier =
          Modifier.offset {
            IntOffset(
              (localOffset.x - halfCardPx).roundToInt(),
              (localOffset.y - halfCardPx).roundToInt(),
            )
          }
      ) {
        Surface(
          modifier = Modifier.size(114.dp).scale(1.12f),
          shape = RoundedCornerShape(22.dp),
          color = Color.White,
          shadowElevation = 14.dp,
          border = BorderStroke(3.dp, if (isHoveringBasket) SuccessGreen else PrimaryBlue),
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Canvas(modifier = Modifier.size(62.dp)) {
              drawGroceryIllustration(active.kind)
            }
            Text(
              text = active.kind.displayName,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = DeepNavy,
            )
          }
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
      MarketCompleteOverlay(
        isFinalVictory = false,
        score = uiState.score,
        collectedCount = uiState.collectedCount,
        onPrimaryAction = onNextLevel,
        onHome = onHome,
      )
    }

    if (uiState.phase == GamePhase.VICTORY) {
      MarketCompleteOverlay(
        isFinalVictory = true,
        score = uiState.score,
        collectedCount = uiState.collectedCount,
        onPrimaryAction = onRestart,
        onHome = onHome,
      )
    }
  }
}

@Composable
private fun MarketStatTile(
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
private fun GroceryShelfCard(
  item: GroceryItem,
  isHiddenWhileDragged: Boolean,
  onPositionedCenter: (Offset) -> Unit,
  onDragStart: (Offset) -> Unit,
  onDragDelta: (Offset) -> Unit,
  onDragEnd: () -> Unit,
) {
  var cardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

  Surface(
    modifier =
      Modifier
        .size(width = 108.dp, height = 122.dp)
        .alpha(if (isHiddenWhileDragged) 0.28f else if (item.inBasket) 0.45f else 1f)
        .testTag("grocery_item_${item.kind.name.lowercase()}")
        .onGloballyPositioned { coords ->
          val bounds = coords.boundsInRoot()
          cardTopLeftInRoot = bounds.topLeft
          onPositionedCenter(bounds.center)
        }
        .pointerInput(item.id, item.inBasket) {
          if (item.inBasket) return@pointerInput
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            onDragStart(cardTopLeftInRoot + down.position)
            var lastPos = down.position
            while (true) {
              val event = awaitPointerEvent(PointerEventPass.Main)
              val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
              if (change == null || !change.pressed) {
                onDragEnd()
                break
              }
              change.consume()
              val delta = change.position - lastPos
              lastPos = change.position
              if (delta != Offset.Zero) {
                onDragDelta(delta)
              }
            }
          }
        },
    shape = RoundedCornerShape(22.dp),
    color = if (item.inBasket) SoftMintContainer else Color.White,
    shadowElevation = if (item.inBasket) 1.dp else 5.dp,
    border =
      BorderStroke(
        width = if (item.isNeeded && !item.inBasket) 2.5.dp else 1.5.dp,
        color =
          when {
            item.inBasket -> SuccessGreen
            item.isNeeded -> WarmAmber
            else -> SoftOutline
          },
      ),
  ) {
    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      if (item.isNeeded && !item.inBasket) {
        Surface(
          modifier = Modifier.align(Alignment.TopEnd),
          shape = CircleShape,
          color = SoftAmberContainer,
        ) {
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = stringResource(R.string.market_needed_badge),
            tint = WarmAmber,
            modifier = Modifier.padding(3.dp).size(18.dp),
          )
        }
      } else if (item.inBasket) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = SuccessGreen,
          modifier = Modifier.align(Alignment.TopEnd).size(22.dp),
        )
      }

      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Canvas(modifier = Modifier.size(60.dp)) {
          drawGroceryIllustration(item.kind)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.kind.displayName,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = DeepNavy,
          maxLines = 1,
        )
      }
    }
  }
}

private fun DrawScope.drawGroceryIllustration(kind: GroceryKind) {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  when (kind) {
    GroceryKind.APPLE -> {
      // Glossy red apple
      drawCircle(color = Color(0xFFE53935), radius = w * 0.34f, center = Offset(cx, cy + h * 0.06f))
      drawCircle(color = Color(0xFFFF8A80), radius = w * 0.10f, center = Offset(cx - w * 0.12f, cy - h * 0.04f))
      drawLine(
        color = Color(0xFF6D4C41),
        start = Offset(cx, cy - h * 0.24f),
        end = Offset(cx + w * 0.04f, cy - h * 0.38f),
        strokeWidth = 5f,
        cap = StrokeCap.Round,
      )
      drawOval(
        color = Color(0xFF43A047),
        topLeft = Offset(cx + w * 0.02f, cy - h * 0.38f),
        size = Size(w * 0.22f, h * 0.13f),
      )
    }
    GroceryKind.BREAD -> {
      // Golden loaf of bread
      drawRoundRect(
        color = Color(0xFFE09F3E),
        topLeft = Offset(w * 0.12f, h * 0.28f),
        size = Size(w * 0.76f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
      )
      drawLine(color = Color(0xFFF6D086), start = Offset(w * 0.30f, h * 0.36f), end = Offset(w * 0.38f, h * 0.56f), strokeWidth = 5f, cap = StrokeCap.Round)
      drawLine(color = Color(0xFFF6D086), start = Offset(w * 0.48f, h * 0.36f), end = Offset(w * 0.56f, h * 0.56f), strokeWidth = 5f, cap = StrokeCap.Round)
      drawLine(color = Color(0xFFF6D086), start = Offset(w * 0.66f, h * 0.36f), end = Offset(w * 0.74f, h * 0.56f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
    GroceryKind.MILK -> {
      // Milk bottle
      drawRoundRect(
        color = Color(0xFFE3F2FD),
        topLeft = Offset(w * 0.28f, h * 0.28f),
        size = Size(w * 0.44f, h * 0.60f),
        cornerRadius = CornerRadius(12f, 12f),
      )
      drawRoundRect(
        color = Color(0xFF64B5F6),
        topLeft = Offset(w * 0.28f, h * 0.46f),
        size = Size(w * 0.44f, h * 0.22f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = Color(0xFF1976D2),
        topLeft = Offset(w * 0.34f, h * 0.14f),
        size = Size(w * 0.32f, h * 0.14f),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRoundRect(
        color = Color(0xFF1E88E5),
        topLeft = Offset(w * 0.28f, h * 0.28f),
        size = Size(w * 0.44f, h * 0.60f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 3f),
      )
    }
    GroceryKind.CHEESE -> {
      // Yellow cheese wedge
      val wedge =
        Path().apply {
          moveTo(w * 0.14f, h * 0.72f)
          lineTo(w * 0.86f, h * 0.72f)
          lineTo(w * 0.74f, h * 0.26f)
          close()
        }
      drawPath(path = wedge, color = Color(0xFFFDD835))
      drawCircle(color = Color(0xFFF57F17), radius = w * 0.06f, center = Offset(w * 0.46f, h * 0.58f))
      drawCircle(color = Color(0xFFF57F17), radius = w * 0.05f, center = Offset(w * 0.66f, h * 0.50f))
      drawCircle(color = Color(0xFFF57F17), radius = w * 0.045f, center = Offset(w * 0.68f, h * 0.64f))
    }
    GroceryKind.BANANA -> {
      // Sunny curved banana
      val bananaPath =
        Path().apply {
          moveTo(w * 0.18f, h * 0.62f)
          quadraticTo(w * 0.52f, h * 0.86f, w * 0.84f, h * 0.26f)
          quadraticTo(w * 0.52f, h * 0.56f, w * 0.18f, h * 0.62f)
          close()
        }
      drawPath(path = bananaPath, color = Color(0xFFFFCA28))
      drawPath(path = bananaPath, color = Color(0xFFC79100), style = Stroke(width = 3f))
    }
    GroceryKind.CARROT -> {
      // Orange carrot with leafy top
      val carrot =
        Path().apply {
          moveTo(w * 0.36f, h * 0.30f)
          lineTo(w * 0.64f, h * 0.30f)
          lineTo(w * 0.50f, h * 0.88f)
          close()
        }
      drawPath(path = carrot, color = Color(0xFFFB8C00))
      drawLine(color = Color(0xFF43A047), start = Offset(cx, h * 0.30f), end = Offset(cx - w * 0.12f, h * 0.12f), strokeWidth = 6f, cap = StrokeCap.Round)
      drawLine(color = Color(0xFF43A047), start = Offset(cx, h * 0.30f), end = Offset(cx, h * 0.10f), strokeWidth = 6f, cap = StrokeCap.Round)
      drawLine(color = Color(0xFF43A047), start = Offset(cx, h * 0.30f), end = Offset(cx + w * 0.12f, h * 0.12f), strokeWidth = 6f, cap = StrokeCap.Round)
    }
  }
}

private fun DrawScope.drawWickerBasket() {
  val w = size.width
  val h = size.height
  // Handle arch
  drawArc(
    color = Color(0xFF9E622B),
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = false,
    topLeft = Offset(w * 0.22f, h * 0.04f),
    size = Size(w * 0.56f, h * 0.58f),
    style = Stroke(width = 6f, cap = StrokeCap.Round),
  )
  // Basket body
  val basketBody =
    Path().apply {
      moveTo(w * 0.08f, h * 0.40f)
      lineTo(w * 0.92f, h * 0.40f)
      lineTo(w * 0.80f, h * 0.94f)
      lineTo(w * 0.20f, h * 0.94f)
      close()
    }
  drawPath(path = basketBody, color = Color(0xFFD9944A))
  // Rim
  drawRoundRect(
    color = Color(0xFFB57230),
    topLeft = Offset(w * 0.04f, h * 0.34f),
    size = Size(w * 0.92f, h * 0.12f),
    cornerRadius = CornerRadius(8f, 8f),
  )
  // Wicker weave lines
  drawLine(color = Color(0xFF9E622B), start = Offset(w * 0.16f, h * 0.60f), end = Offset(w * 0.84f, h * 0.60f), strokeWidth = 3f)
  drawLine(color = Color(0xFF9E622B), start = Offset(w * 0.20f, h * 0.78f), end = Offset(w * 0.80f, h * 0.78f), strokeWidth = 3f)
}

@Composable
private fun MarketCompleteOverlay(
  isFinalVictory: Boolean,
  score: Int,
  collectedCount: Int,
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
          imageVector = Icons.Rounded.ShoppingBasket,
          contentDescription = null,
          tint = WarmAmber,
          modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text =
            if (isFinalVictory) stringResource(R.string.victory_title)
            else stringResource(R.string.market_complete_title),
          style = MaterialTheme.typography.headlineMedium,
          color = PrimaryBlue,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text =
            if (isFinalVictory) stringResource(R.string.victory_subtitle)
            else stringResource(R.string.market_complete_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = SlateText,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "${stringResource(R.string.label_score)}: $score · ${stringResource(R.string.label_basket)}: $collectedCount",
          style = MaterialTheme.typography.titleMedium,
          color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
          onClick = onPrimaryAction,
          modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = Color.White),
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
