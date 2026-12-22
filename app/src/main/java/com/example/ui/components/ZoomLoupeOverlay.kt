package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.view.View
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private val LOUPE_ZOOM_LEVELS = listOf(1.5f, 2.0f, 3.0f)
private val LOUPE_SIZE_OPTIONS_DP = listOf(136f to "S", 184f to "M", 232f to "L")

@Composable
fun ZoomLoupeOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOretmColors.current
    val rootView = LocalView.current.rootView
    val density = LocalDensity.current

    var zoomFactor by remember { mutableFloatStateOf(2.0f) }
    var sizeIndex by remember { mutableIntStateOf(1) }
    var snapshotBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var hideForCapture by remember { mutableStateOf(false) }
    var captureTrigger by remember { mutableIntStateOf(0) }

    var lensCenterX by remember { mutableFloatStateOf(-1f) }
    var lensCenterY by remember { mutableFloatStateOf(-1f) }

    DisposableEffect(Unit) {
        onDispose {
            snapshotBitmap?.let { if (!it.isRecycled) it.recycle() }
            snapshotBitmap = null
        }
    }

    LaunchedEffect(captureTrigger) {
        hideForCapture = true
        delay(32)
        val captured = captureViewBitmap(rootView)
        if (captured != null) {
            val previous = snapshotBitmap
            snapshotBitmap = captured
            if (previous != null && previous !== captured && !previous.isRecycled) {
                previous.recycle()
            }
        }
        hideForCapture = false
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .alpha(if (hideForCapture) 0f else 1f)
            .testTag("zoom_loupe_overlay")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val lensDiameterDp = LOUPE_SIZE_OPTIONS_DP[sizeIndex].first
        val lensDiameterPx = with(density) { lensDiameterDp.dp.toPx() }
        val lensRadiusPx = lensDiameterPx / 2f

        if (lensCenterX < 0f || lensCenterY < 0f) {
            lensCenterX = widthPx * 0.5f
            lensCenterY = heightPx * 0.42f
        }

        val clampedX = lensCenterX.coerceIn(lensRadiusPx * 0.45f, (widthPx - lensRadiusPx * 0.45f).coerceAtLeast(lensRadiusPx * 0.45f))
        val clampedY = lensCenterY.coerceIn(lensRadiusPx * 0.45f, (heightPx - lensRadiusPx * 0.45f).coerceAtLeast(lensRadiusPx * 0.45f))

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (clampedX - lensRadiusPx).roundToInt(),
                        y = (clampedY - lensRadiusPx).roundToInt()
                    )
                }
                .size(lensDiameterDp.dp)
                .shadow(18.dp, CircleShape, ambientColor = Color.Black, spotColor = tokens.accent.copy(alpha = 0.55f))
                .clip(CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        lensCenterX = (lensCenterX + dragAmount.x).coerceIn(
                            lensRadiusPx * 0.35f,
                            (widthPx - lensRadiusPx * 0.35f).coerceAtLeast(lensRadiusPx * 0.35f)
                        )
                        lensCenterY = (lensCenterY + dragAmount.y).coerceIn(
                            lensRadiusPx * 0.35f,
                            (heightPx - lensRadiusPx * 0.35f).coerceAtLeast(lensRadiusPx * 0.35f)
                        )
                    }
                }
        ) {
            val imgBitmap = remember(snapshotBitmap) { snapshotBitmap?.asImageBitmap() }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val circlePath = Path().apply {
                    addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
                }

                clipPath(circlePath) {
                    drawRect(color = Color(0xFF0B1120))
                    if (imgBitmap != null && widthPx > 0f && heightPx > 0f) {
                        val scaleX = imgBitmap.width.toFloat() / widthPx
                        val scaleY = imgBitmap.height.toFloat() / heightPx
                        val srcW = (lensDiameterPx / zoomFactor) * scaleX
                        val srcH = (lensDiameterPx / zoomFactor) * scaleY
                        val srcCenterX = clampedX * scaleX
                        val srcCenterY = clampedY * scaleY
                        val srcLeft = (srcCenterX - srcW / 2f).roundToInt().coerceIn(0, (imgBitmap.width - 1).coerceAtLeast(0))
                        val srcTop = (srcCenterY - srcH / 2f).roundToInt().coerceIn(0, (imgBitmap.height - 1).coerceAtLeast(0))
                        val safeSrcW = srcW.roundToInt().coerceIn(1, (imgBitmap.width - srcLeft).coerceAtLeast(1))
                        val safeSrcH = srcH.roundToInt().coerceIn(1, (imgBitmap.height - srcTop).coerceAtLeast(1))

                        drawImage(
                            image = imgBitmap,
                            srcOffset = IntOffset(srcLeft, srcTop),
                            srcSize = IntSize(safeSrcW, safeSrcH),
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                        )
                    } else {
                        val step = size.width / 8f
                        var gx = step
                        while (gx < size.width) {
                            drawLine(Color.White.copy(alpha = 0.08f), Offset(gx, 0f), Offset(gx, size.height), 1f)
                            gx += step
                        }
                        var gy = step
                        while (gy < size.height) {
                            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += step
                        }
                    }

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.24f)),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                    drawArc(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.06f))
                        ),
                        startAngle = 205f,
                        sweepAngle = 108f,
                        useCenter = false,
                        topLeft = Offset(r * 0.14f, r * 0.14f),
                        size = Size(r * 1.72f, r * 1.72f),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                drawCircle(color = tokens.accent.copy(alpha = 0.72f), radius = 2.6.dp.toPx(), center = center)
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 1.1.dp.toPx(), center = center)

                drawCircle(
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.88f), tokens.accent.copy(alpha = 0.76f), Color.White.copy(alpha = 0.45f))
                    ),
                    radius = r - 2.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.2.dp.toPx())
                )
                drawCircle(color = Color.Black.copy(alpha = 0.45f), radius = r - 0.5.dp.toPx(), center = center, style = Stroke(width = 1.dp.toPx()))
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xCC0F172A),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = formatZoom(zoomFactor),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = tokens.bgElevated.copy(alpha = 0.94f),
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 18.dp)
                .border(1.dp, tokens.border.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LOUPE_ZOOM_LEVELS.forEach { level ->
                        val selected = abs(zoomFactor - level) < 0.05f
                        val tag = when (level) {
                            1.5f -> "zoom_loupe_1_5x"
                            2.0f -> "zoom_loupe_2x"
                            else -> "zoom_loupe_3x"
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) tokens.accent else Color.Transparent)
                                .clickable { zoomFactor = level }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag(tag)
                        ) {
                            Text(
                                text = formatZoom(level),
                                color = if (selected) Color.White else tokens.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.size(width = 1.dp, height = 22.dp).background(tokens.border))
                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(onClick = { captureTrigger++ }, modifier = Modifier.testTag("zoom_loupe_refresh")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Обновить снимок экрана", tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
                    }

                    IconButton(onClick = onClose, modifier = Modifier.testTag("zoom_loupe_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрыть лупу", tint = Color(0xFFF87171), modifier = Modifier.size(20.dp))
                    }
                }

                Box(modifier = Modifier.size(width = 220.dp, height = 1.dp).background(tokens.border.copy(alpha = 0.6f)))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Размер",
                        color = tokens.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    LOUPE_SIZE_OPTIONS_DP.forEachIndexed { idx, (_, label) ->
                        val selected = idx == sizeIndex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(if (selected) tokens.accent.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { sizeIndex = idx }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("zoom_loupe_size_$label")
                        ) {
                            Text(
                                text = label,
                                color = if (selected) tokens.accent else tokens.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatZoom(zoom: Float): String = when {
    abs(zoom - 1.5f) < 0.05f -> "1.5x"
    abs(zoom - 2.0f) < 0.05f -> "2x"
    else -> "3x"
}

private fun captureViewBitmap(view: View): Bitmap? {
    return try {
        val w = view.width
        val h = view.height
        if (w <= 0 || h <= 0) return null
        val maxEdge = maxOf(w, h)
        val scale = if (maxEdge > 960) 960f / maxEdge else 1f
        val bmpW = (w * scale).roundToInt().coerceAtLeast(1)
        val bmpH = (h * scale).roundToInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.RGB_565)
        val canvas = AndroidCanvas(bitmap)
        if (scale < 1f) {
            canvas.scale(scale, scale)
        }
        view.draw(canvas)
        bitmap
    } catch (_: Throwable) {
        null
    }
}
