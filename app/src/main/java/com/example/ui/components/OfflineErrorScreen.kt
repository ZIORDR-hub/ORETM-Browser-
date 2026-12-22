package com.example.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalOretmColors

@Composable
fun rememberIsOnline(): Boolean {
    val context = LocalContext.current
    var isOnline by remember { mutableStateOf(checkIsOnline(context)) }

    DisposableEffect(context) {
        val cm = try {
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        } catch (_: Throwable) {
            null
        }
        if (cm == null) {
            onDispose { }
        } else {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) { isOnline = true }
                override fun onLost(network: Network) { isOnline = checkIsOnline(context) }
                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    isOnline = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
            }
            val registered = try {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(request, callback)
                true
            } catch (_: Throwable) {
                false
            }
            onDispose {
                if (registered) {
                    try { cm.unregisterNetworkCallback(callback) } catch (_: Throwable) {}
                }
            }
        }
    }
    return isOnline
}

fun checkIsOnline(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Throwable) {
        true
    }
}

@Composable
fun OfflineErrorScreen(
    onRetry: () -> Unit,
    onPlayOfflineGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOretmColors.current
    val pulseTransition = rememberInfiniteTransition(label = "offline_float")
    val floatOffset by pulseTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF23262D), Color(0xFF1A1C22), Color(0xFF15171C))))
            .testTag("offline_error_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(168.dp).padding(bottom = 12.dp)) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f + floatOffset

                drawOval(Color.Black.copy(alpha = 0.34f), Offset(cx - w * 0.28f, h * 0.84f), Size(w * 0.56f, h * 0.08f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF64748B).copy(alpha = 0.24f), Color.Transparent), Offset(cx, cy), w * 0.48f),
                    radius = w * 0.48f,
                    center = Offset(cx, cy)
                )

                val wifiOrigin = Offset(cx, cy - h * 0.16f)
                listOf(0.32f, 0.23f, 0.14f).forEachIndexed { i, frac ->
                    val r = w * frac
                    drawArc(
                        color = Color(0xFF94A3B8).copy(alpha = 0.40f + i * 0.16f),
                        startAngle = 222f,
                        sweepAngle = 96f,
                        useCenter = false,
                        topLeft = Offset(wifiOrigin.x - r, wifiOrigin.y - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                val faceRadius = w * 0.27f
                val faceCenter = Offset(cx, cy + h * 0.08f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF6B7280), Color(0xFF475569), Color(0xFF282E3A)),
                        Offset(faceCenter.x - faceRadius * 0.32f, faceCenter.y - faceRadius * 0.32f),
                        faceRadius * 1.45f
                    ),
                    radius = faceRadius,
                    center = faceCenter
                )
                drawCircle(
                    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)),
                    radius = faceRadius - 1.dp.toPx(),
                    center = faceCenter,
                    style = Stroke(width = 2.dp.toPx())
                )

                val eyeOffsetX = faceRadius * 0.36f
                val eyeY = faceCenter.y - faceRadius * 0.14f
                drawCircle(Color(0xFF111827), faceRadius * 0.11f, Offset(faceCenter.x - eyeOffsetX, eyeY))
                drawCircle(Color(0xFF111827), faceRadius * 0.11f, Offset(faceCenter.x + eyeOffsetX, eyeY))
                drawCircle(Color.White.copy(alpha = 0.7f), faceRadius * 0.036f, Offset(faceCenter.x - eyeOffsetX - 2.dp.toPx(), eyeY - 2.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.7f), faceRadius * 0.036f, Offset(faceCenter.x + eyeOffsetX - 2.dp.toPx(), eyeY - 2.dp.toPx()))

                val mouth = Path().apply {
                    moveTo(faceCenter.x - faceRadius * 0.34f, faceCenter.y + faceRadius * 0.36f)
                    quadraticTo(faceCenter.x, faceCenter.y + faceRadius * 0.12f, faceCenter.x + faceRadius * 0.34f, faceCenter.y + faceRadius * 0.36f)
                }
                drawPath(mouth, Color(0xFF111827), style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round))

                val slashStart = Offset(cx - w * 0.24f, cy - h * 0.41f)
                val slashEnd = Offset(cx + w * 0.24f, cy - h * 0.10f)
                drawLine(Color(0xFF1A1C22), slashStart, slashEnd, 10.dp.toPx(), StrokeCap.Round)
                drawLine(Color(0xFFEF4444), slashStart, slashEnd, 5.5.dp.toPx(), StrokeCap.Round)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ошибка подключения к Интернету",
                color = Color(0xFFF1F5F9),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 27.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(Color(0xFF2C313A).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Проверьте, пожалуйста, подключение. А то без инета мы ни хрена работать не будем",
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tokens.accent),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("offline_retry_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Повторить попытку", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onPlayOfflineGame,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE2E8F0)),
                border = BorderStroke(1.dp, Color(0xFF64748B).copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("offline_play_game_button")
            ) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сыграть в оффлайн-игру", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
