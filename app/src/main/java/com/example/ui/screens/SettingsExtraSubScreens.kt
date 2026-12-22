package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserThemeMode
import com.example.data.model.StartWallpaperPreset
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OretmBackupPayload(
    val themeMode: BrowserThemeMode,
    val wallpaperPreset: StartWallpaperPreset,
    val customAccentHex: Long,
    val wallpaperBlurDp: Int,
    val wallpaperDimAlpha: Float,
    val wallpaperSaturation: Float,
    val cardOpacity: Float,
    val gestureSwipeTabsEnabled: Boolean,
    val gesturePullToRefreshEnabled: Boolean,
    val gestureDoubleTapTopEnabled: Boolean,
    val gestureSwipeDownSearchEnabled: Boolean,
    val gestureHapticsEnabled: Boolean,
    val labSmartProxyViewerEnabled: Boolean,
    val labSmoothPhysicsEnabled: Boolean,
    val labPredictivePreloadEnabled: Boolean,
    val labReaderAutoEnhanceEnabled: Boolean,
    val bookmarks: List<Pair<String, String>>
)

object OretmBackupCodec {
    fun encode(settings: BrowserSettings, bookmarks: List<BookmarkEntity>): String {
        val root = JSONObject().apply {
            put("app", "ORETM Browser")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("themeMode", settings.themeMode.name)
            put("wallpaperPreset", settings.wallpaperPreset.name)
            put("customAccentHex", settings.customAccentHex)
            put("wallpaperBlurDp", settings.wallpaperBlurDp)
            put("wallpaperDimAlpha", settings.wallpaperDimAlpha.toDouble())
            put("wallpaperSaturation", settings.wallpaperSaturation.toDouble())
            put("cardOpacity", settings.cardOpacity.toDouble())
            put("gestureSwipeTabsEnabled", settings.gestureSwipeTabsEnabled)
            put("gesturePullToRefreshEnabled", settings.gesturePullToRefreshEnabled)
            put("gestureDoubleTapTopEnabled", settings.gestureDoubleTapTopEnabled)
            put("gestureSwipeDownSearchEnabled", settings.gestureSwipeDownSearchEnabled)
            put("gestureHapticsEnabled", settings.gestureHapticsEnabled)
            put("labSmartProxyViewerEnabled", settings.labSmartProxyViewerEnabled)
            put("labSmoothPhysicsEnabled", settings.labSmoothPhysicsEnabled)
            put("labPredictivePreloadEnabled", settings.labPredictivePreloadEnabled)
            put("labReaderAutoEnhanceEnabled", settings.labReaderAutoEnhanceEnabled)
            val arr = JSONArray()
            bookmarks.forEach { bm ->
                arr.put(
                    JSONObject().apply {
                        put("title", bm.title)
                        put("url", bm.url)
                    }
                )
            }
            put("bookmarks", arr)
        }
        return root.toString(2)
    }

    fun decode(rawJson: String): OretmBackupPayload? = runCatching {
        val root = JSONObject(rawJson.trim())
        if (!root.has("themeMode") && !root.has("wallpaperPreset") && !root.has("bookmarks")) {
            return null
        }
        val theme = root.optString("themeMode").let { name ->
            BrowserThemeMode.entries.firstOrNull { it.name == name } ?: BrowserThemeMode.OCEAN_BLUE
        }
        val wallpaper = root.optString("wallpaperPreset").let { name ->
            StartWallpaperPreset.entries.firstOrNull { it.name == name } ?: StartWallpaperPreset.OCEAN_GLOBE
        }
        val bms = mutableListOf<Pair<String, String>>()
        val arr = root.optJSONArray("bookmarks")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val url = obj.optString("url").trim()
                if (url.isNotBlank()) {
                    bms.add(title.ifBlank { url } to url)
                }
            }
        }
        OretmBackupPayload(
            themeMode = theme,
            wallpaperPreset = wallpaper,
            customAccentHex = root.optLong("customAccentHex", 0L),
            wallpaperBlurDp = root.optInt("wallpaperBlurDp", 4).coerceIn(0, 24),
            wallpaperDimAlpha = root.optDouble("wallpaperDimAlpha", 0.25).toFloat().coerceIn(0f, 0.75f),
            wallpaperSaturation = root.optDouble("wallpaperSaturation", 1.0).toFloat().coerceIn(0.3f, 1.6f),
            cardOpacity = root.optDouble("cardOpacity", 0.82).toFloat().coerceIn(0.30f, 1.0f),
            gestureSwipeTabsEnabled = root.optBoolean("gestureSwipeTabsEnabled", true),
            gesturePullToRefreshEnabled = root.optBoolean("gesturePullToRefreshEnabled", true),
            gestureDoubleTapTopEnabled = root.optBoolean("gestureDoubleTapTopEnabled", true),
            gestureSwipeDownSearchEnabled = root.optBoolean("gestureSwipeDownSearchEnabled", false),
            gestureHapticsEnabled = root.optBoolean("gestureHapticsEnabled", true),
            labSmartProxyViewerEnabled = root.optBoolean("labSmartProxyViewerEnabled", false),
            labSmoothPhysicsEnabled = root.optBoolean("labSmoothPhysicsEnabled", true),
            labPredictivePreloadEnabled = root.optBoolean("labPredictivePreloadEnabled", false),
            labReaderAutoEnhanceEnabled = root.optBoolean("labReaderAutoEnhanceEnabled", true),
            bookmarks = bms
        )
    }.getOrNull()
}

@Composable
internal fun GesturesControlsSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onSwipeTabsChange: (Boolean) -> Unit,
    onPullToRefreshChange: (Boolean) -> Unit,
    onDoubleTapTopChange: (Boolean) -> Unit,
    onSwipeDownSearchChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = "Жесты и управление", onBack = onBack)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("gestures_subscreen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    DarkSettingsGroupCard {
                        ExtraSwitchRow(
                            title = "Свайп по адресной строке",
                            subtitle = "Быстрое переключение между открытыми вкладками",
                            checked = settings.gestureSwipeTabsEnabled,
                            badgeColor = Color(0xFF0EA5E9),
                            icon = { OretmMenuIcons.TabGroup(size = 18.dp, tint = Color.White) },
                            testTag = "gesture_swipe_tabs_switch",
                            onCheckedChange = onSwipeTabsChange
                        )
                        ExtraSwitchRow(
                            title = "Потянуть вниз для обновления",
                            subtitle = "Жест Pull-to-Refresh на веб-страницах и в лентах",
                            checked = settings.gesturePullToRefreshEnabled,
                            badgeColor = Color(0xFF10B981),
                            icon = { OretmIcons.Refresh(size = 18.dp, tint = Color.White) },
                            testTag = "gesture_pull_refresh_switch",
                            onCheckedChange = onPullToRefreshChange
                        )
                        ExtraSwitchRow(
                            title = "Двойной тап по шапке",
                            subtitle = "Мгновенная прокрутка вверх к началу страницы",
                            checked = settings.gestureDoubleTapTopEnabled,
                            badgeColor = Color(0xFF6366F1),
                            icon = { OretmIcons.ArrowForward(size = 18.dp, tint = Color.White) },
                            testTag = "gesture_double_tap_switch",
                            onCheckedChange = onDoubleTapTopChange
                        )
                        ExtraSwitchRow(
                            title = "Свайп вниз для поиска",
                            subtitle = "Открывает быстрый ввод запроса на стартовом экране",
                            checked = settings.gestureSwipeDownSearchEnabled,
                            badgeColor = Color(0xFF8B5CF6),
                            icon = { OretmIcons.Search(size = 18.dp, tint = Color.White) },
                            testTag = "gesture_swipe_search_switch",
                            onCheckedChange = onSwipeDownSearchChange
                        )
                        ExtraSwitchRow(
                            title = "Тактильный отклик",
                            subtitle = "Мягкая вибрация при переключении вкладок и жестах",
                            checked = settings.gestureHapticsEnabled,
                            badgeColor = Color(0xFFF59E0B),
                            icon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                            showDivider = false,
                            testTag = "gesture_haptics_switch",
                            onCheckedChange = onHapticsChange
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BackupExportSubScreen(
    settings: BrowserSettings,
    savedBackups: List<File>,
    onBack: () -> Unit,
    onExportJson: () -> String,
    onSaveBackupFile: () -> Unit,
    onRestoreBackupFile: (File) -> Unit,
    onRestoreBackupJson: (String) -> Boolean,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    var importText by remember { mutableStateOf("") }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = "Бэкап и экспорт", onBack = onBack)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("backup_export_subscreen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    DarkSettingsGroupCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SettingsCircleIconBadge(badgeColor = Color(0xFF10B981)) {
                                    OretmIcons.Download(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Экспорт настроек и закладок",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Сохраняет тему, обои, акцент, жесты, лабораторию и все закладки в JSON",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onSaveBackupFile,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backup_save_file_button")
                                ) {
                                    Text("Сохранить JSON")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val json = onExportJson()
                                        clipboard.setText(AnnotatedString(json))
                                        onShowMessage("Резервная копия скопирована в буфер")
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backup_copy_json_button")
                                ) {
                                    Text("Копировать")
                                }
                            }
                        }
                    }
                }

                if (savedBackups.isNotEmpty()) {
                    item {
                        DarkSettingsGroupCard {
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = "Локальные копии (${savedBackups.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF38BDF8),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                                savedBackups.forEachIndexed { idx, file ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = file.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${dateFormat.format(Date(file.lastModified()))} • ${(file.length() / 1024f).coerceAtLeast(0.1f).let { String.format(Locale.US, "%.1f КБ", it) }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { onRestoreBackupFile(file) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Восст.")
                                        }
                                    }
                                    if (idx < savedBackups.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = Color.White.copy(alpha = 0.08f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    DarkSettingsGroupCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Импорт из JSON",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            OutlinedTextField(
                                value = importText,
                                onValueChange = { importText = it },
                                label = { Text("Вставьте JSON резервной копии") },
                                minLines = 3,
                                maxLines = 6,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backup_import_input")
                            )
                            Button(
                                onClick = {
                                    if (importText.isBlank()) {
                                        onShowMessage("Сначала вставьте JSON резервной копии")
                                    } else if (onRestoreBackupJson(importText)) {
                                        importText = ""
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backup_restore_json_button")
                            ) {
                                Text("Восстановить из текста")
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0E1525).copy(alpha = 0.56f),
                        border = BorderStroke(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "Текущий профиль: тема ${settings.themeMode.displayName}, обои ${settings.wallpaperPreset.displayName}, размытие ${settings.wallpaperBlurDp} dp, насыщенность ${(settings.wallpaperSaturation * 100).toInt()}%.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun OretmLabsSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onSmartProxyViewerChange: (Boolean) -> Unit,
    onSmoothPhysicsChange: (Boolean) -> Unit,
    onPredictivePreloadChange: (Boolean) -> Unit,
    onReaderAutoEnhanceChange: (Boolean) -> Unit,
    onResetLabs: () -> Unit
) {
    BackHandler(onBack = onBack)
    Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = "Лаборатория ORETM", onBack = onBack)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("oretm_labs_subscreen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Surface(
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1F1638).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Экспериментальные функции",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFEDE9FE)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Новые модули ORETM Engine. Можно включать по одному и сбросить в любой момент.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFC4B5FD)
                            )
                        }
                    }
                }
                item {
                    DarkSettingsGroupCard {
                        ExtraSwitchRow(
                            title = "Умный прокси-просмотрщик",
                            subtitle = "Автоматически предлагает резервный просмотр при ошибке загрузки страницы",
                            checked = settings.labSmartProxyViewerEnabled,
                            badgeColor = Color(0xFF6366F1),
                            icon = { OretmIcons.ReaderMode(size = 18.dp, tint = Color.White) },
                            testTag = "lab_smart_proxy_switch",
                            onCheckedChange = onSmartProxyViewerChange
                        )
                        ExtraSwitchRow(
                            title = "Плавная физика 60 FPS",
                            subtitle = "Пружинные переходы экранов и деликатные стеклянные отражения",
                            checked = settings.labSmoothPhysicsEnabled,
                            badgeColor = Color(0xFF38BDF8),
                            icon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                            testTag = "lab_smooth_physics_switch",
                            onCheckedChange = onSmoothPhysicsChange
                        )
                        ExtraSwitchRow(
                            title = "Предиктивная предзагрузка",
                            subtitle = "Ускоряет открытие часто посещаемых доменов из истории",
                            checked = settings.labPredictivePreloadEnabled,
                            badgeColor = Color(0xFF10B981),
                            icon = { OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White) },
                            testTag = "lab_predictive_preload_switch",
                            onCheckedChange = onPredictivePreloadChange
                        )
                        ExtraSwitchRow(
                            title = "Авто-улучшение чтения",
                            subtitle = "Автоматически выравнивает контраст и отступы в Reader Mode",
                            checked = settings.labReaderAutoEnhanceEnabled,
                            badgeColor = Color(0xFFF59E0B),
                            icon = { OretmIcons.TextScale(size = 18.dp, tint = Color.White) },
                            showDivider = false,
                            testTag = "lab_reader_enhance_switch",
                            onCheckedChange = onReaderAutoEnhanceChange
                        )
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onResetLabs,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .testTag("lab_reset_all_button")
                    ) {
                        Text("Сбросить экспериментальные функции")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtraSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    badgeColor: Color,
    icon: @Composable () -> Unit,
    testTag: String,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsCircleIconBadge(badgeColor = badgeColor, icon = icon)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                thickness = 0.6.dp,
                color = Color(0xFF60A5FA).copy(alpha = 0.14f)
            )
        }
    }
}
