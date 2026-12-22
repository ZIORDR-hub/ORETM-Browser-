package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserSettings
import com.example.data.model.VpnServer
import com.example.data.model.VpnState
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun OretmVpnScreen(
    settings: BrowserSettings,
    vpnState: VpnState,
    onToggleConnect: () -> Unit,
    onSelectServer: (VpnServer) -> Unit,
    onRefreshPing: () -> Unit,
    onOpenSignIn: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val isAuthorized = settings.isSignedIn

    var elapsedSeconds by remember(vpnState.isConnected, vpnState.connectedSinceMs) {
        mutableLongStateOf(
            if (vpnState.isConnected && vpnState.connectedSinceMs > 0L) {
                ((System.currentTimeMillis() - vpnState.connectedSinceMs) / 1000L).coerceAtLeast(0L)
            } else 0L
        )
    }

    LaunchedEffect(vpnState.isConnected, vpnState.connectedSinceMs) {
        while (vpnState.isConnected) {
            val since = if (vpnState.connectedSinceMs > 0L) vpnState.connectedSinceMs else System.currentTimeMillis()
            elapsedSeconds = ((System.currentTimeMillis() - since) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
        elapsedSeconds = 0L
    }

    val ringColor by animateColorAsState(
        targetValue = when {
            !isAuthorized -> Color(0xFF8B5CF6)
            vpnState.isConnected -> Color(0xFF10B981)
            vpnState.isConnecting -> Color(0xFFF59E0B)
            else -> MaterialTheme.colorScheme.primary
        },
        label = "vpn_ring_color"
    )

    val formattedTimer = remember(elapsedSeconds) {
        val h = elapsedSeconds / 3600L
        val m = (elapsedSeconds % 3600L) / 60L
        val s = elapsedSeconds % 60L
        String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("oretm_vpn_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("vpn_back_button")
                    ) {
                        OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ORETM VPN",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onRefreshPing,
                    enabled = isAuthorized && !vpnState.isPinging,
                    modifier = Modifier.testTag("vpn_refresh_ping_button")
                ) {
                    if (vpnState.isPinging) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        OretmIcons.Refresh(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("vpn_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Status & Lock Card
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, ringColor.copy(alpha = 0.45f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ringColor.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            if (!isAuthorized) {
                                // Guest Lock Gate Card
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("vpn_guest_lock_card"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF8B5CF6).copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OretmMenuIcons.LockClosed(size = 40.dp, tint = Color(0xFFA78BFA))
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "ORETM VPN доступен только зарегистрированным пользователям ZIORDR ID",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Войдите через Google, GitHub или создайте ZIORDR ID в 1 клик, чтобы открыть выбор серверов и шифрованный профиль.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onOpenSignIn,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .testTag("vpn_signin_cta_button")
                                    ) {
                                        OretmMenuIcons.UserProfile(size = 18.dp, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Войти / Создать ZIORDR ID")
                                    }
                                }
                            } else {
                                val transition = rememberInfiniteTransition(label = "vpn_pulse")
                                val pulseScale by transition.animateFloat(
                                    initialValue = 0.94f,
                                    targetValue = 1.06f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1600, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "vpn_scale"
                                )
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(136.dp)
                                            .clip(CircleShape)
                                            .clickable(onClick = onToggleConnect)
                                            .testTag("vpn_power_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val r = (size.minDimension / 2f) *
                                                if (vpnState.isConnected) pulseScale else 0.95f
                                            drawCircle(
                                                color = ringColor.copy(alpha = if (vpnState.isConnected) 0.24f else 0.12f),
                                                radius = r.coerceAtMost(size.minDimension / 2f)
                                            )
                                            drawCircle(
                                                color = ringColor,
                                                radius = (size.minDimension * 0.41f),
                                                style = Stroke(width = 3.5.dp.toPx())
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            OretmMenuIcons.VpnShieldKey(size = 38.dp, tint = ringColor)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = when {
                                                    vpnState.isConnecting -> "Подключение..."
                                                    vpnState.isConnected -> "АКТИВЕН"
                                                    else -> "ВКЛЮЧИТЬ"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = ringColor
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (vpnState.isConnected) vpnState.selectedServer.displayName else "Защита отключена",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (vpnState.isConnected) "Время сессии: $formattedTimer" else "Нажмите на щит для запуска",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        VpnMetaPill(
                                            label = "Пинг",
                                            value = "${vpnState.measuredPingMs} мс",
                                            accent = if (vpnState.measuredPingMs < 80) Color(0xFF10B981) else Color(0xFFF59E0B),
                                            modifier = Modifier.weight(1f)
                                        )
                                        VpnMetaPill(
                                            label = "Шифрование",
                                            value = "WireGuard • AES",
                                            accent = Color(0xFF38BDF8),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = "Демо-профиль туннеля: на устройстве активны DNS/DNT-заголовки ORETM Shield (${settings.accountName})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Server List
                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(top = 6.dp, start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Доступные серверы (${VpnServer.entries.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!isAuthorized) {
                            Text(
                                text = "Требуется вход",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8B5CF6)
                            )
                        }
                    }
                }

                items(VpnServer.entries, key = { it.name }) { server ->
                    val isSelected = vpnState.selectedServer == server
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = isAuthorized) { onSelectServer(server) }
                            .testTag("vpn_server_${server.name}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected && isAuthorized) {
                            Color(server.accentHex).copy(alpha = 0.14f)
                        } else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected && isAuthorized) 1.6.dp else 1.dp,
                            color = if (isSelected && isAuthorized) Color(server.accentHex) else ext.glassBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(server.accentHex).copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = server.code,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(server.accentHex)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = server.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isAuthorized) 1f else 0.55f)
                                )
                                Text(
                                    text = "Пинг ~${server.basePingMs} мс • WireGuard",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!isAuthorized) {
                                OretmMenuIcons.LockClosed(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(server.accentHex)
                                ) {
                                    Text(
                                        text = if (vpnState.isConnected) "Активен" else "Выбран",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VpnMetaPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}
