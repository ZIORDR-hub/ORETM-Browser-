package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.withTimeoutOrNull

const val IMAGE_LONG_PRESS_DELAY_MS = 450L

sealed interface BrowserContextTarget {
    data class Image(val imageUrl: String, val linkUrl: String? = null) : BrowserContextTarget
    data class Link(val linkUrl: String, val label: String = "") : BrowserContextTarget
    data class PageBackground(val pageUrl: String, val pageTitle: String) : BrowserContextTarget
}

/**
 * Fires a crisp 15ms haptic pulse for long-press image menus (equivalent to navigator.vibrate(15)).
 */
fun triggerHapticPulse15ms(context: Context, fallbackView: android.view.View? = null) {
    val vibrated = runCatching {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(15L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(15L)
            }
            true
        } else {
            false
        }
    }.getOrDefault(false)
    if (!vibrated) {
        fallbackView?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

/**
 * Global 450ms long-press modifier for images across news feed, search results, and cards.
 * Fires a 15ms vibration pulse and opens the ORETM glass image context menu without
 * interfering with normal clicks or vertical scrolling.
 */
fun Modifier.oretmImageLongPress(
    enabled: Boolean = true,
    delayMs: Long = IMAGE_LONG_PRESS_DELAY_MS,
    onLongPress: () -> Unit
): Modifier = composed {
    if (!enabled) return@composed this
    val context = LocalContext.current
    val view = LocalView.current
    this.pointerInput(onLongPress, delayMs) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            // Immediate right-click context menu on desktop mouse pointers
            if (down.type == PointerType.Mouse && currentEvent.buttons.isSecondaryPressed) {
                down.consume()
                onLongPress()
                while (true) {
                    val event = awaitPointerEvent()
                    event.changes.forEach { it.consume() }
                    if (event.changes.none { it.pressed }) break
                }
                return@awaitEachGesture
            }
            val releasedOrCancelled = withTimeoutOrNull(delayMs) {
                waitForUpOrCancellation()
            }
            // Only trigger if still pressed after delayMs (not released and not scrolled away)
            if (releasedOrCancelled == null) {
                down.consume()
                triggerHapticPulse15ms(context, view)
                onLongPress()
                // Drain remaining pointers until lift so the underlying card click doesn't fire
                while (true) {
                    val event = awaitPointerEvent()
                    event.changes.forEach { it.consume() }
                    if (event.changes.none { it.pressed }) break
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageContextMenuSheet(
    imageUrl: String,
    linkUrl: String?,
    onDismiss: () -> Unit,
    onOpenInNewTab: (String) -> Unit,
    onOpenInGroupTab: (String) -> Unit,
    onOpenInIncognito: (String) -> Unit,
    onPreviewImage: (String) -> Unit,
    onSearchWithLens: (String) -> Unit,
    onDownloadImage: (String) -> Unit,
    onCopyImage: (String) -> Unit,
    onCopyLinkAddress: (String) -> Unit,
    onShareLink: (String) -> Unit
) {
    val ext = LocalOretmColors.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val effectiveLink = linkUrl?.takeIf { it.isNotBlank() } ?: imageUrl

    val previewRequest = remember(imageUrl, context) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .setHeader("User-Agent", "ORETMBrowser/1.1 (Android; ZIORDR Studio)")
            .removeHeader("Referer")
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .crossfade(true)
            .build()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgCard.copy(alpha = 0.96f),
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("context_menu_image")
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.bgElevated.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ext.accent.copy(alpha = 0.14f), Color.Transparent)
                            )
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.bgPrimary)
                            .border(1.dp, ext.border.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Image,
                            contentDescription = null,
                            tint = ext.textSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        AsyncImage(
                            model = previewRequest,
                            contentDescription = "Предпросмотр изображения",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Изображение",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.textPrimary,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = imageUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            // Primary requested actions
            ContextMenuActionRow(Icons.Rounded.Download, "Скачать изображение", Color(0xFF3B82F6), "ctx_img_download") { onDownloadImage(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.CenterFocusStrong, "Найти через ORETM Объектив", Color(0xFF10B981), "ctx_img_lens") { onSearchWithLens(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Открыть в новой вкладке", ext.accent, "ctx_img_new_tab") { onOpenInNewTab(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.ZoomIn, "Предпросмотр на весь экран", Color(0xFF0EA5E9), "ctx_img_preview") { onPreviewImage(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Link, "Копировать ссылку на фото", Color(0xFF14B8A6), "ctx_img_copy_link") { onCopyLinkAddress(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Share, "Поделиться", Color(0xFFEC4899), "ctx_img_share") { onShareLink(effectiveLink); onDismiss() }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.border.copy(alpha = 0.4f))
            ContextMenuActionRow(Icons.Rounded.Layers, "Открыть в новой вкладке группы", Color(0xFF8B5CF6), "ctx_img_group_tab") { onOpenInGroupTab(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.VisibilityOff, "Открыть в режиме Инкогнито", Color(0xFF64748B), "ctx_img_incognito") { onOpenInIncognito(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.ContentCopy, "Скопировать изображение", Color(0xFFF59E0B), "ctx_img_copy") { onCopyImage(imageUrl); onDismiss() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkContextMenuSheet(
    linkUrl: String,
    label: String = "",
    onDismiss: () -> Unit,
    onOpenInNewTab: (String) -> Unit,
    onOpenInGroupTab: (String) -> Unit,
    onOpenInIncognito: (String) -> Unit,
    onCopyLinkAddress: (String) -> Unit,
    onShareLink: (String) -> Unit
) {
    val ext = LocalOretmColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgCard.copy(alpha = 0.96f),
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("context_menu_link")
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.bgElevated.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ext.accent.copy(alpha = 0.14f), Color.Transparent)
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Link,
                            contentDescription = null,
                            tint = ext.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label.ifBlank { "Ссылка" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = linkUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            ContextMenuActionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Открыть в новой вкладке", ext.accent, "ctx_link_new_tab") { onOpenInNewTab(linkUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Layers, "Открыть в группе вкладок", Color(0xFF8B5CF6), "ctx_link_group_tab") { onOpenInGroupTab(linkUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.VisibilityOff, "Открыть в режиме Инкогнито", Color(0xFF64748B), "ctx_link_incognito") { onOpenInIncognito(linkUrl); onDismiss() }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.border.copy(alpha = 0.4f))
            ContextMenuActionRow(Icons.Rounded.ContentCopy, "Копировать адрес ссылки", Color(0xFF14B8A6), "ctx_link_copy") { onCopyLinkAddress(linkUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Share, "Поделиться ссылкой", Color(0xFFEC4899), "ctx_link_share") { onShareLink(linkUrl); onDismiss() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageContextMenuSheet(
    pageUrl: String,
    pageTitle: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onDismiss: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onDownloadPage: () -> Unit,
    onPrintPage: () -> Unit,
    onSharePage: () -> Unit,
    onOpenReaderMode: () -> Unit,
    onCreateQrCode: () -> Unit,
    onTranslatePage: () -> Unit
) {
    val ext = LocalOretmColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgCard.copy(alpha = 0.96f),
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("context_menu_page")
        ) {
            if (pageTitle.isNotBlank() || pageUrl.isNotBlank()) {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    Text(pageTitle.ifBlank { "Страница" }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ext.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (pageUrl.isNotBlank()) {
                        Text(pageUrl, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.bgElevated,
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactNavAction(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", canGoBack, "ctx_page_back") { onBack(); onDismiss() }
                    CompactNavAction(Icons.AutoMirrored.Rounded.ArrowForward, "Вперёд", canGoForward, "ctx_page_forward") { onForward(); onDismiss() }
                    CompactNavAction(Icons.Rounded.Refresh, "Обновить", true, "ctx_page_reload") { onReload(); onDismiss() }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            ContextMenuActionRow(Icons.Rounded.Download, "Скачать страницу", Color(0xFF3B82F6), "ctx_page_download") { onDownloadPage(); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Print, "Печать страницы", Color(0xFF6366F1), "ctx_page_print") { onPrintPage(); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Share, "Поделиться", Color(0xFFEC4899), "ctx_page_share") { onSharePage(); onDismiss() }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.border.copy(alpha = 0.4f))
            ContextMenuActionRow(Icons.AutoMirrored.Rounded.MenuBook, "Открыть в режиме чтения", Color(0xFF10B981), "ctx_page_reader") { onOpenReaderMode(); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.QrCode2, "Создать QR-код для этой страницы", Color(0xFFF59E0B), "ctx_page_qr") { onCreateQrCode(); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Translate, "Перевести на русский", Color(0xFF0EA5E9), "ctx_page_translate") { onTranslatePage(); onDismiss() }
        }
    }
}

@Composable
fun ImagePreviewFullscreenDialog(
    imageUrl: String,
    onDismiss: () -> Unit,
    onDownload: (String) -> Unit,
    title: String = "Предпросмотр",
    subtitle: String = "",
    onSearchWithLens: ((String) -> Unit)? = null,
    onOpenSource: ((String) -> Unit)? = null,
    onShare: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val imageRequest = remember(imageUrl, context) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .setHeader("User-Agent", "ORETMBrowser/1.1 (Android; ZIORDR Studio)")
            .removeHeader("Referer")
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .crossfade(true)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF505070C))
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = {
                        if (scale > 1.2f) { scale = 1f; offset = Offset.Zero } else { scale = 2.5f }
                    })
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 5f)
                        scale = nextScale
                        offset = if (nextScale > 1f) Offset((offset.x + pan.x).coerceIn(-600f, 600f), (offset.y + pan.y).coerceIn(-900f, 900f)) else Offset.Zero
                    }
                }
                .testTag("image_preview_fullscreen")
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Полноэкранный предпросмотр изображения",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .padding(top = 72.dp, bottom = 156.dp, start = 8.dp, end = 8.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
            )
            // Top bar with safe-area padding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = Color(0x990F172A)) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("image_preview_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрыть просмотр", tint = Color.White)
                    }
                }
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (subtitle.isNotBlank()) "$subtitle • ${(scale * 100).toInt()}%" else "${(scale * 100).toInt()}%",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Surface(shape = CircleShape, color = Color(0x990F172A)) {
                    IconButton(onClick = { onDownload(imageUrl) }, modifier = Modifier.testTag("image_preview_download")) {
                        Icon(Icons.Rounded.Download, contentDescription = "Скачать изображение", tint = Color.White)
                    }
                }
            }

            // Bottom safe-area-lifted 2x2 action grid
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = Color(0xDD0B1120),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FullscreenActionPill(
                            icon = Icons.Rounded.Download,
                            label = "Скачать фото",
                            containerColor = Color(0xFF10B981),
                            testTag = "image_preview_action_download",
                            modifier = Modifier.weight(1f),
                            onClick = { onDownload(imageUrl) }
                        )
                        FullscreenActionPill(
                            icon = Icons.Rounded.CenterFocusStrong,
                            label = "Найти в Объективе",
                            containerColor = Color(0xFF6366F1),
                            testTag = "image_preview_action_lens",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                (onSearchWithLens ?: onOpenSource)?.invoke(imageUrl)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FullscreenActionPill(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            label = "Открыть источник",
                            containerColor = Color(0xFF2563EB),
                            testTag = "image_preview_action_source",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                onOpenSource?.invoke(imageUrl)
                            }
                        )
                        FullscreenActionPill(
                            icon = Icons.Rounded.Share,
                            label = "Поделиться",
                            containerColor = Color(0xFF334155),
                            testTag = "image_preview_action_share",
                            modifier = Modifier.weight(1f),
                            onClick = { onShare?.invoke(imageUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FullscreenActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ContextMenuActionRow(icon: ImageVector, label: String, tint: Color, testTag: String, onClick: () -> Unit) {
    val ext = LocalOretmColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = ext.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompactNavAction(icon: ImageVector, label: String, enabled: Boolean, testTag: String, onClick: () -> Unit) {
    val ext = LocalOretmColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) ext.textPrimary else ext.textSecondary.copy(alpha = 0.4f), modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) ext.textSecondary else ext.textSecondary.copy(alpha = 0.4f))
    }
}
