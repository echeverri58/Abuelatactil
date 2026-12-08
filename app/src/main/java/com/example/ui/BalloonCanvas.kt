package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Balloon
import com.example.game.FloatingFeedback
import com.example.game.GameUiState
import com.example.game.Particle
import com.example.game.PopRing
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun BalloonPlayCanvas(
  uiState: GameUiState,
  centerResolver: (Balloon) -> Pair<Float, Float>,
  radiusResolver: (Balloon) -> Float,
  onCanvasSizeChanged: (Float, Float) -> Unit,
  onPointerDown: (Float, Float) -> Unit,
  onPointerMove: (Float, Float) -> Unit,
  onPointerUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val holdLabel = stringResource(R.string.hold_badge)
  val headlineStyle = MaterialTheme.typography.headlineMedium

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .testTag("balloon_play_canvas")
        .onSizeChanged { size ->
          onCanvasSizeChanged(size.width.toFloat(), size.height.toFloat())
        }
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            onPointerDown(down.position.x, down.position.y)

            while (true) {
              val event = awaitPointerEvent(PointerEventPass.Main)
              val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
              if (change == null) {
                onPointerUp()
                break
              }
              if (change.pressed) {
                change.consume()
                onPointerMove(change.position.x, change.position.y)
              } else {
                change.consume()
                onPointerUp()
                break
              }
            }
          }
        }
  ) {
    // 1. Soft pastel morning sky background
    drawRect(
      brush = Brush.verticalGradient(colors = listOf(SkyTop, SkyBottom)),
      size = size,
    )

    // 2. Soft decorative clouds
    drawDecorativeClouds()

    // 3. Expanding pop/tap rings
    uiState.popRings.forEach { ring ->
      drawPopRing(ring)
    }

    // 4. 3D Glossy Balloons
    uiState.balloons.forEach { balloon ->
      val (cx, cy) = centerResolver(balloon)
      val baseRadius = radiusResolver(balloon)
      val bounceScale = 1f + balloon.bounceProgress * 0.16f
      val holdScale = if (balloon.requiresHold) 1f + balloon.holdProgress * 0.14f else 1f
      val r = baseRadius * bounceScale * holdScale
      drawGlossyBalloon(
        balloon = balloon,
        cx = cx,
        cy = cy,
        radius = r,
        textMeasurer = textMeasurer,
        holdLabel = holdLabel,
        numberBaseStyle = headlineStyle,
      )
    }

    // 5. Confetti & Sparkle Particles
    uiState.particles.forEach { particle ->
      drawParticle(particle)
    }

    // 6. Floating Score / Encouragement Feedback
    uiState.floatingFeedbacks.forEach { fb ->
      drawFloatingFeedback(fb, textMeasurer)
    }
  }
}

private fun DrawScope.drawDecorativeClouds() {
  val w = size.width
  val h = size.height
  val cloudColor = CloudWhite.copy(alpha = 0.65f)

  // Upper-left cloud
  drawCloudCluster(cx = w * 0.20f, cy = h * 0.18f, scale = min(w, h) * 0.12f, color = cloudColor)
  // Mid-right cloud
  drawCloudCluster(cx = w * 0.78f, cy = h * 0.34f, scale = min(w, h) * 0.14f, color = cloudColor)
  // Lower-left soft cloud
  drawCloudCluster(cx = w * 0.26f, cy = h * 0.70f, scale = min(w, h) * 0.11f, color = cloudColor)
}

private fun DrawScope.drawCloudCluster(cx: Float, cy: Float, scale: Float, color: Color) {
  drawCircle(color = color, radius = scale * 0.52f, center = Offset(cx - scale * 0.45f, cy + scale * 0.1f))
  drawCircle(color = color, radius = scale * 0.68f, center = Offset(cx, cy - scale * 0.12f))
  drawCircle(color = color, radius = scale * 0.54f, center = Offset(cx + scale * 0.50f, cy + scale * 0.08f))
}

private fun DrawScope.drawGlossyBalloon(
  balloon: Balloon,
  cx: Float,
  cy: Float,
  radius: Float,
  textMeasurer: TextMeasurer,
  holdLabel: String,
  numberBaseStyle: TextStyle,
) {
  val rx = radius
  val ry = radius * 1.18f

  // Soft shadow below balloon for 3D depth
  drawOval(
    color = Color.Black.copy(alpha = 0.10f),
    topLeft = Offset(cx - rx * 0.85f + 8f, cy - ry * 0.85f + 14f),
    size = Size(rx * 1.7f, ry * 1.78f),
  )

  // Wavy string hanging from the knot
  val knotY = cy + ry
  val stringPath =
    Path().apply {
      moveTo(cx, knotY + radius * 0.12f)
      cubicTo(
        cx - radius * 0.18f,
        knotY + radius * 0.45f,
        cx + radius * 0.20f,
        knotY + radius * 0.75f,
        cx - radius * 0.05f,
        knotY + radius * 1.12f,
      )
    }
  drawPath(
    path = stringPath,
    color = DeepNavy.copy(alpha = 0.38f),
    style = Stroke(width = 4.5f, cap = StrokeCap.Round),
  )

  // Balloon knot triangle
  val knotPath =
    Path().apply {
      moveTo(cx, knotY - 2f)
      lineTo(cx - radius * 0.14f, knotY + radius * 0.16f)
      lineTo(cx + radius * 0.14f, knotY + radius * 0.16f)
      close()
    }
  drawPath(path = knotPath, color = balloon.color.shadow)

  // 3D Spherical/Oval Gradient Body
  val bodyBrush =
    Brush.radialGradient(
      colors = listOf(balloon.color.highlight, balloon.color.main, balloon.color.shadow),
      center = Offset(cx - rx * 0.34f, cy - ry * 0.36f),
      radius = ry * 1.48f,
    )
  drawOval(
    brush = bodyBrush,
    topLeft = Offset(cx - rx, cy - ry),
    size = Size(rx * 2f, ry * 2f),
  )

  // Crisp subtle border for clear visual edge contrast
  drawOval(
    color = balloon.color.shadow.copy(alpha = 0.55f),
    topLeft = Offset(cx - rx, cy - ry),
    size = Size(rx * 2f, ry * 2f),
    style = Stroke(width = 3.5f),
  )

  // Glossy white highlight reflections on top-left
  drawOval(
    color = Color.White.copy(alpha = 0.62f),
    topLeft = Offset(cx - rx * 0.60f, cy - ry * 0.64f),
    size = Size(rx * 0.36f, ry * 0.46f),
  )
  drawCircle(
    color = Color.White.copy(alpha = 0.72f),
    radius = radius * 0.09f,
    center = Offset(cx - rx * 0.32f, cy - ry * 0.18f),
  )

  // Level 2: Multi-tap badge & progress ticks
  if (balloon.requiredTaps > 1) {
    val badgeRadius = radius * 0.40f
    drawCircle(
      color = Color.White.copy(alpha = 0.92f),
      radius = badgeRadius,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = balloon.color.shadow,
      radius = badgeRadius,
      center = Offset(cx, cy),
      style = Stroke(width = 4f),
    )

    // Draw progress ring showing completed taps
    if (balloon.currentTaps > 0) {
      val sweep = 360f * (balloon.currentTaps.toFloat() / balloon.requiredTaps.toFloat())
      drawArc(
        color = Color(0xFFFFD54F),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(cx - rx - 10f, cy - ry - 10f),
        size = Size((rx + 10f) * 2f, (ry + 10f) * 2f),
        style = Stroke(width = 9f, cap = StrokeCap.Round),
      )
    }

    val tapText = balloon.remainingTaps.toString()
    val measured =
      textMeasurer.measure(
        text = tapText,
        style =
          numberBaseStyle.copy(
            fontFamily = FredokaFontFamily,
            fontSize = (radius * 0.46f).coerceIn(22f, 44f).sp,
            fontWeight = FontWeight.Bold,
            color = DeepNavy,
          ),
      )
    drawText(
      textLayoutResult = measured,
      topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f),
    )
  }

  // Level 3: Hold-to-pop ring & progress arc
  if (balloon.requiresHold) {
    val ringMargin = 12f
    val arcTopLeft = Offset(cx - rx - ringMargin, cy - ry - ringMargin)
    val arcSize = Size((rx + ringMargin) * 2f, (ry + ringMargin) * 2f)

    // Guide track around balloon
    drawOval(
      color = Color.White.copy(alpha = if (balloon.isBeingHeld) 0.90f else 0.65f),
      topLeft = arcTopLeft,
      size = arcSize,
      style = Stroke(width = if (balloon.isBeingHeld) 10f else 7f),
    )

    // Active golden fill arc as user holds finger on the balloon
    if (balloon.holdProgress > 0f) {
      drawArc(
        color = Color(0xFFFFCA28),
        startAngle = -90f,
        sweepAngle = 360f * balloon.holdProgress.coerceIn(0f, 1f),
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = 14f, cap = StrokeCap.Round),
      )
    }

    val badgeLabel = if (balloon.isBeingHeld) "..." else holdLabel
    val measured =
      textMeasurer.measure(
        text = badgeLabel,
        style =
          TextStyle(
            fontFamily = NunitoFontFamily,
            fontSize = (radius * 0.25f).coerceIn(13f, 20f).sp,
            fontWeight = FontWeight.Bold,
            color = balloon.color.labelOnBalloon,
          ),
      )
    drawText(
      textLayoutResult = measured,
      topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f + radius * 0.12f),
    )
  }
}

private fun DrawScope.drawPopRing(ring: PopRing) {
  val progress = (ring.lifeSec / ring.maxLifeSec).coerceIn(0f, 1f)
  val radius = ring.startRadiusPx + (ring.maxRadiusPx - ring.startRadiusPx) * progress
  val alpha = (1f - progress) * 0.85f
  drawCircle(
    color = ring.color.copy(alpha = alpha),
    radius = radius,
    center = Offset(ring.xPx, ring.yPx),
    style = Stroke(width = 8f * (1f - progress * 0.6f)),
  )
}

private fun DrawScope.drawParticle(particle: Particle) {
  val color = particle.color.copy(alpha = particle.alpha)
  if (particle.isStar) {
    val path = Path()
    val points = 5
    val outerR = particle.radiusPx * 1.25f
    val innerR = particle.radiusPx * 0.52f
    for (i in 0 until points * 2) {
      val angle = (i * PI / points) - PI / 2.0
      val r = if (i % 2 == 0) outerR else innerR
      val px = particle.xPx + (cos(angle) * r).toFloat()
      val py = particle.yPx + (sin(angle) * r).toFloat()
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path = path, color = color)
  } else {
    drawCircle(
      color = color,
      radius = particle.radiusPx,
      center = Offset(particle.xPx, particle.yPx),
    )
  }
}

private fun DrawScope.drawFloatingFeedback(
  fb: FloatingFeedback,
  textMeasurer: TextMeasurer,
) {
  val progress = (fb.lifeSec / fb.maxLifeSec).coerceIn(0f, 1f)
  val alpha = (1f - progress * progress).coerceIn(0f, 1f)
  val measured =
    textMeasurer.measure(
      text = fb.text,
      style =
        TextStyle(
          fontFamily = FredokaFontFamily,
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = fb.color.copy(alpha = alpha),
        ),
    )
  val left = (fb.xPx - measured.size.width / 2f).coerceIn(16f, (size.width - measured.size.width - 16f).coerceAtLeast(16f))
  val top = (fb.yPx - measured.size.height / 2f).coerceAtLeast(16f)
  drawText(textLayoutResult = measured, topLeft = Offset(left, top))
}
