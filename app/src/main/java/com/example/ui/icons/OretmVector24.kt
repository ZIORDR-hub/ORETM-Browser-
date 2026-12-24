package com.example.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Strict 24x24 geometric icon drawing canvas (Compose equivalent of SVG viewBox="0 0 24 24").
 * Uses aspectRatio(1f) + requiredSize() so icons never squish, stretch, or clip (equivalent to shrink-0).
 * All strokes scale proportionally from the unified strokeWidth = 1.8f coordinate unit.
 */
internal class Vector24Scope(private val ds: DrawScope) {
    val unit: Float = minOf(ds.size.width, ds.size.height) / 24f
    val ox: Float = (ds.size.width - unit * 24f) / 2f
    val oy: Float = (ds.size.height - unit * 24f) / 2f

    fun x(v: Float): Float = ox + v * unit
    fun y(v: Float): Float = oy + v * unit
    fun s(v: Float): Float = v * unit
    fun pt(vx: Float, vy: Float): Offset = Offset(x(vx), y(vy))
    fun sz(vw: Float, vh: Float): Size = Size(s(vw), s(vh))
    fun cr(vr: Float): CornerRadius = CornerRadius(s(vr), s(vr))

    fun stroke(widthUnits: Float = 1.8f): Stroke = Stroke(
        width = (widthUnits * unit).coerceAtLeast(1.1f),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    fun softFill(tint: Color, topAlpha: Float = 0.24f, bottomAlpha: Float = 0.06f): Brush =
        Brush.verticalGradient(
            colors = listOf(tint.copy(alpha = topAlpha), tint.copy(alpha = bottomAlpha)),
            startY = y(2f),
            endY = y(22f)
        )

    fun highlightBrush(alpha: Float = 0.55f): Brush =
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = alpha), Color.White.copy(alpha = 0f)),
            startY = y(2f),
            endY = y(12f)
        )

    fun path(block: Path.() -> Unit): Path = Path().apply(block)

    fun Path.m(vx: Float, vy: Float) = moveTo(x(vx), y(vy))
    fun Path.l(vx: Float, vy: Float) = lineTo(x(vx), y(vy))
    fun Path.q(cx: Float, cy: Float, ex: Float, ey: Float) = quadraticTo(x(cx), y(cy), x(ex), y(ey))
    fun Path.c(c1x: Float, c1y: Float, c2x: Float, c2y: Float, ex: Float, ey: Float) =
        cubicTo(x(c1x), y(c1y), x(c2x), y(c2y), x(ex), y(ey))

    fun drawLayeredPath(p: Path, tint: Color, fillAlpha: Float = 0.18f, strokeWidth: Float = 1.8f) {
        if (fillAlpha > 0f) {
            ds.drawPath(p, brush = softFill(tint, topAlpha = fillAlpha, bottomAlpha = fillAlpha * 0.25f))
        }
        ds.drawPath(p, color = tint, style = stroke(strokeWidth))
    }

    fun drawLine(vx1: Float, vy1: Float, vx2: Float, vy2: Float, color: Color, width: Float = 1.8f) {
        ds.drawLine(
            color = color,
            start = pt(vx1, vy1),
            end = pt(vx2, vy2),
            strokeWidth = (width * unit).coerceAtLeast(1.1f),
            cap = StrokeCap.Round
        )
    }

    fun drawCircle(cx: Float, cy: Float, r: Float, color: Color, fillAlpha: Float = 0f, strokeWidth: Float = 1.8f) {
        if (fillAlpha > 0f) {
            ds.drawCircle(
                brush = softFill(color, topAlpha = fillAlpha, bottomAlpha = fillAlpha * 0.22f),
                radius = s(r),
                center = pt(cx, cy)
            )
        }
        if (strokeWidth > 0f) {
            ds.drawCircle(
                color = color,
                radius = s(r),
                center = pt(cx, cy),
                style = stroke(strokeWidth)
            )
        }
    }

    fun drawSolidCircle(cx: Float, cy: Float, r: Float, color: Color) {
        ds.drawCircle(color = color, radius = s(r), center = pt(cx, cy))
    }

    fun drawRoundRect(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        radius: Float,
        color: Color,
        fillAlpha: Float = 0f,
        strokeWidth: Float = 1.8f
    ) {
        if (fillAlpha > 0f) {
            ds.drawRoundRect(
                brush = softFill(color, topAlpha = fillAlpha, bottomAlpha = fillAlpha * 0.25f),
                topLeft = pt(left, top),
                size = sz(width, height),
                cornerRadius = cr(radius)
            )
        }
        if (strokeWidth > 0f) {
            ds.drawRoundRect(
                color = color,
                topLeft = pt(left, top),
                size = sz(width, height),
                cornerRadius = cr(radius),
                style = stroke(strokeWidth)
            )
        }
    }

    fun drawSolidRoundRect(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        radius: Float,
        brush: Brush
    ) {
        ds.drawRoundRect(
            brush = brush,
            topLeft = pt(left, top),
            size = sz(width, height),
            cornerRadius = cr(radius)
        )
    }

    fun drawSolidRoundRect(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        radius: Float,
        color: Color
    ) {
        ds.drawRoundRect(
            color = color,
            topLeft = pt(left, top),
            size = sz(width, height),
            cornerRadius = cr(radius)
        )
    }

    fun drawArc(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        startAngle: Float,
        sweepAngle: Float,
        color: Color,
        strokeWidth: Float = 1.8f
    ) {
        ds.drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = pt(left, top),
            size = sz(width, height),
            style = stroke(strokeWidth)
        )
    }

    fun drawRawPath(p: Path, color: Color, strokeWidth: Float = 1.8f) {
        ds.drawPath(p, color = color, style = stroke(strokeWidth))
    }

    fun drawFilledPath(p: Path, color: Color) {
        ds.drawPath(p, color = color)
    }

    fun drawFilledPath(p: Path, brush: Brush) {
        ds.drawPath(p, brush = brush)
    }

    fun drawGlossDot(cx: Float, cy: Float, r: Float = 0.7f, alpha: Float = 0.55f) {
        ds.drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = s(r),
            center = pt(cx, cy)
        )
    }
}

@Composable
internal fun Vector24Canvas(
    size: Dp,
    modifier: Modifier = Modifier,
    content: Vector24Scope.() -> Unit
) {
    Canvas(
        modifier = modifier
            .requiredSize(size)
            .aspectRatio(1f)
    ) {
        Vector24Scope(this).content()
    }
}
