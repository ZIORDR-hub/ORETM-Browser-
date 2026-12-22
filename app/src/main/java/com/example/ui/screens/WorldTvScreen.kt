package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.SolidColor
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.TvChannel
import com.example.data.model.defaultTvChannels
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WorldTvScreen(
    onOpenInBrowserTab: (String) -> Unit,
    onMinimizeToPip: (title: String, subtitle: String, accentHex: Long) -> Unit = { _, _, _ -> },
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val allChannels = remember { defaultTvChannels() }
    var searchQuery by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var statusBanner by remember { mutableStateOf("12 мировых эфиров готовы к просмотру") }

    LaunchedEffect(refreshTick) {
        if (refreshTick > 0) {
            isRefreshing = true
            delay(450)
            isRefreshing = false
            statusBanner = "Список каналов обновлён • ${allChannels.size} эфиров онлайн"
        }
    }

    val filteredChannels = remember(allChannels, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allChannels
        else allChannels.filter { ch ->
            ch.name.lowercase().contains(q) ||
                ch.country.lowercase().contains(q) ||
                ch.region.lowercase().contains(q) ||
                ch.category.lowercase().contains(q) ||
                ch.description.lowercase().contains(q)
        }
    }

    var selectedChannel by remember { mutableStateOf(allChannels.first()) }
    var showEmbeddedPlayer by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("world_tv_screen"),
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("world_tv_back")
                ) {
                    OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(4.dp))
                OretmMenuIcons.TvIcon(size = 22.dp, tint = Color(0xFF0EA5E9))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Всемирный ТВ",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onMinimizeToPip(
                            selectedChannel.name,
                            "${selectedChannel.country} · ${selectedChannel.category}",
                            selectedChannel.accentHex
                        )
                    },
                    modifier = Modifier.testTag("world_tv_minimize_pip_button")
                ) {
                    val pipTint = MaterialTheme.colorScheme.primary
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
                        val s = 1.8.dp.toPx()
                        drawRoundRect(
                            color = pipTint,
                            topLeft = androidx.compose.ui.geometry.Offset(1.dp.toPx(), 3.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(size.width - 2.dp.toPx(), size.height - 6.dp.toPx()),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = s)
                        )
                        drawRoundRect(
                            color = pipTint,
                            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.48f, size.height * 0.50f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.36f, size.height * 0.25f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                        )
                    }
                }
                IconButton(
                    onClick = { refreshTick += 1 },
                    enabled = !isRefreshing,
                    modifier = Modifier.testTag("world_tv_refresh_button")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        OretmIcons.Refresh(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .testTag("world_tv_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Active Channel Player + Schedule
                item {
                    val accent = Color(selectedChannel.accentHex)
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (showEmbeddedPlayer) {
                                EmbeddedTvWebView(
                                    url = selectedChannel.streamUrl,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    accent.copy(alpha = 0.85f),
                                                    Color(0xFF0B1120)
                                                )
                                            )
                                        )
                                        .clickable { showEmbeddedPlayer = true }
                                        .padding(18.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFEF4444),
                                        modifier = Modifier.align(Alignment.TopStart)
                                    ) {
                                        Text(
                                            text = "LIVE • ${selectedChannel.region}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(
                                            text = selectedChannel.name,
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = selectedChannel.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.84f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .align(Alignment.Center)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.24f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OretmMenuIcons.PlayIcon(size = 24.dp, tint = Color.White)
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { showEmbeddedPlayer = !showEmbeddedPlayer },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("world_tv_toggle_embed"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(if (showEmbeddedPlayer) "Скрыть плеер" else "Смотреть здесь")
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenInBrowserTab(selectedChannel.streamUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("world_tv_open_tab"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Во вкладке")
                                    }
                                }

                                Text(
                                    text = "Программа передач",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                selectedChannel.schedule.forEach { prog ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (prog.isLiveNow) Color(0xFFEF4444).copy(alpha = 0.18f)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = prog.time,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (prog.isLiveNow) Color(0xFFF87171)
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = prog.title,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (prog.isLiveNow) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, ext.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Поиск канала, страны или категории",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("world_tv_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("world_tv_search_clear")
                                ) {
                                    OretmIcons.Close(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Каналы мира (${filteredChannels.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = statusBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isRefreshing) { refreshTick += 1 }
                                .testTag("world_tv_refresh_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                OretmIcons.Refresh(size = 15.dp, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (isRefreshing) "Обновление..." else "Обновить список",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                items(filteredChannels, key = { it.id }) { channel ->
                    TvChannelCard(
                        channel = channel,
                        selected = channel.id == selectedChannel.id,
                        extBorder = ext.glassBorder,
                        onSelect = {
                            selectedChannel = channel
                            showEmbeddedPlayer = false
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun TvChannelCard(
    channel: TvChannel,
    selected: Boolean,
    extBorder: Color,
    onSelect: () -> Unit
) {
    val accent = Color(channel.accentHex)
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("world_tv_channel_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 0.8.dp,
            color = if (selected) accent.copy(alpha = 0.72f) else extBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 66.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                OretmMenuIcons.TvIcon(size = 21.dp, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${channel.category} • ${channel.country} (${channel.region})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accent.copy(alpha = 0.20f)
            ) {
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedTvWebView(
    url: String,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
        }
    }
    AndroidView(
        modifier = modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                loadUrl(url)
                webViewRef = this
            }
        },
        update = { wv ->
            if (wv.url != url) {
                wv.loadUrl(url)
            }
        }
    )
}
