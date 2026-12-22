package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.theme.LocalOretmColors

sealed interface BrowserContextTarget {
    data class Image(val imageUrl: String, val linkUrl: String? = null) : BrowserContextTarget
    data class PageBackground(val pageUrl: String, val pageTitle: String) : BrowserContextTarget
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val effectiveLink = linkUrl?.takeIf { it.isNotBlank() } ?: imageUrl

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgCard,
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("context_menu_image")
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.bgElevated,
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.bgPrimary)
                            .border(0.8.dp, ext.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = ext.textSecondary, modifier = Modifier.size(24.dp))
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Предпросмотр изображения",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Изображение", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ext.textPrimary, maxLines = 1)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(imageUrl, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            ContextMenuActionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Открыть в новой вкладке", ext.accent, "ctx_img_new_tab") { onOpenInNewTab(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Layers, "Открыть в новой вкладке группы", Color(0xFF8B5CF6), "ctx_img_group_tab") { onOpenInGroupTab(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.VisibilityOff, "Открыть в режиме Инкогнито", Color(0xFF64748B), "ctx_img_incognito") { onOpenInIncognito(effectiveLink); onDismiss() }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.border.copy(alpha = 0.4f))
            ContextMenuActionRow(Icons.Rounded.ZoomIn, "Предпросмотр изображения", Color(0xFF0EA5E9), "ctx_img_preview") { onPreviewImage(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.CenterFocusStrong, "Найти через ORETM Объектив", Color(0xFF10B981), "ctx_img_lens") { onSearchWithLens(imageUrl); onDismiss() }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.border.copy(alpha = 0.4f))
            ContextMenuActionRow(Icons.Rounded.Download, "Скачать изображение", Color(0xFF3B82F6), "ctx_img_download") { onDownloadImage(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.ContentCopy, "Скопировать изображение", Color(0xFFF59E0B), "ctx_img_copy") { onCopyImage(imageUrl); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Link, "Копировать адрес ссылки", Color(0xFF14B8A6), "ctx_img_copy_link") { onCopyLinkAddress(effectiveLink); onDismiss() }
            ContextMenuActionRow(Icons.Rounded.Share, "Поделиться ссылкой", Color(0xFFEC4899), "ctx_img_share") { onShareLink(effectiveLink); onDismiss() }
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
        containerColor = ext.bgCard,
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
    onDownload: (String) -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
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
                model = imageUrl,
                contentDescription = "Полноэкранный предпросмотр изображения",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().align(Alignment.Center).graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
            )
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = Color(0x990F172A)) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("image_preview_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрыть просмотр", tint = Color.White)
                    }
                }
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0x990F172A)) {
                    Text("${(scale * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                Surface(shape = CircleShape, color = Color(0x990F172A)) {
                    IconButton(onClick = { onDownload(imageUrl) }, modifier = Modifier.testTag("image_preview_download")) {
                        Icon(Icons.Rounded.Download, contentDescription = "Скачать изображение", tint = Color.White)
                    }
                }
            }
            Surface(shape = RoundedCornerShape(16.dp), color = Color(0x990F172A), modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 20.dp)) {
                Text("Щипок — масштаб, двойное нажатие — сброс", color = Color(0xFFE2E8F0), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
            }
        }
    }
}

@Composable
private fun ContextMenuActionRow(icon: ImageVector, label: String, tint: Color, testTag: String, onClick: () -> Unit) {
    val ext = LocalOretmColors.current
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp).testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = ext.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun CompactNavAction(icon: ImageVector, label: String, enabled: Boolean, testTag: String, onClick: () -> Unit) {
    val ext = LocalOretmColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 18.dp, vertical = 8.dp).testTag(testTag)
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) ext.textPrimary else ext.textSecondary.copy(alpha = 0.4f), modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) ext.textSecondary else ext.textSecondary.copy(alpha = 0.4f))
    }
}
