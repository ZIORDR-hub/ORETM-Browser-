package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedAddressEntity
import com.example.data.local.SavedCredentialEntity
import com.example.data.local.SavedPaymentEntity
import com.example.data.local.SiteExceptionEntity
import com.example.data.model.AppLanguageOption
import com.example.data.model.BrowserSettings
import com.example.data.model.ShieldLevel
import com.example.data.model.TabAutoCloseOption
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AccountSyncSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onOpenSignInModal: () -> Unit = {},
    onSignOutToGuest: () -> Unit = {},
    onSyncBookmarksChange: (Boolean) -> Unit,
    onSyncHistoryChange: (Boolean) -> Unit,
    onSyncPasswordsChange: (Boolean) -> Unit,
    onOpenCustomization: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var name by remember(settings.accountName) { mutableStateOf(settings.accountName) }
    var email by remember(settings.accountEmail) { mutableStateOf(settings.accountEmail) }

    SubPageScaffold(title = "ORETM Аккаунт и Синхронизация", onBack = onBack) {
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 10.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(settings.accountProvider.accentHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name.take(1).uppercase().ifBlank { "O" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(settings.accountName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${settings.accountProvider.displayName} • ${settings.accountEmail}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Аксессуар: ${settings.profileAccessory.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenSignInModal,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_open_signin_button")
                    ) {
                        Text("Войти через Google, GitHub или ZIORDR ID")
                    }

                    if (settings.isSignedIn) {
                        TextButton(
                            onClick = onSignOutToGuest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Перейти в гостевой режим")
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Имя профиля") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Почта синхронизации") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveProfile(name, email) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Сохранить профиль")
                    }
                }
            }
        }

        item { ChromeGroupHeader("Синхронизируемые данные") }
        item {
            ChromeSegmentedSwitchItem(
                title = "Закладки и быстрый доступ",
                subtitle = "Синхронизировать закладки между сессиями",
                checked = settings.syncBookmarksEnabled,
                onCheckedChange = onSyncBookmarksChange,
                index = 0,
                totalCount = 4
            ) { OretmMenuIcons.Star(size = 20.dp, filled = true, tint = Color(0xFFF59E0B)) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "История посещений",
                subtitle = "Сохранять историю открытых вкладок",
                checked = settings.syncHistoryEnabled,
                onCheckedChange = onSyncHistoryChange,
                index = 1,
                totalCount = 4
            ) { OretmIcons.History(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Пароли и автозаполнение",
                subtitle = "Локальное шифрованное хранилище профилей",
                checked = settings.syncPasswordsEnabled,
                onCheckedChange = onSyncPasswordsChange,
                index = 2,
                totalCount = 4
            ) { OretmMenuIcons.KeyPassword(size = 20.dp, tint = ext.shieldGreen) }
        }
        item {
            ChromeSegmentedItem(
                title = "Кастомизация внешнего вида",
                subtitle = "Темы, обои стартовой страницы и форма иконок",
                index = 3,
                totalCount = 4,
                onClick = onOpenCustomization,
                trailing = { OretmIcons.ArrowForward(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            ) { OretmIcons.BrushCustomize(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
fun SafetyCheckSubScreen(
    settings: BrowserSettings,
    savedPasswordsCount: Int,
    onBack: () -> Unit,
    onRunCheck: () -> Unit,
    onOpenPrivacyFocus: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var isScanning by remember { mutableStateOf(false) }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            delay(900)
            isScanning = false
            onRunCheck()
        }
    }

    val timeLabel = remember(settings.lastSafetyCheckAt) {
        if (settings.lastSafetyCheckAt == 0L) "Проверка ещё не запускалась"
        else "Проверено: " + SimpleDateFormat("dd MMM, HH:mm", Locale("ru")).format(Date(settings.lastSafetyCheckAt))
    }

    SubPageScaffold(title = "Проверка безопасности", onBack = onBack) {
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 10.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OretmMenuIcons.SafetyCheck(size = 28.dp, tint = ext.shieldGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Диагностика браузера", style = MaterialTheme.typography.titleMedium)
                            Text(timeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { isScanning = true },
                        enabled = !isScanning,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("safety_check_run_button")
                    ) {
                        Text(if (isScanning) "Выполняется проверка..." else "Проверить сейчас")
                    }
                }
            }
        }

        item { ChromeGroupHeader("Результаты проверки") }
        item {
            val shieldOk = settings.shieldLevel != ShieldLevel.OFF
            ChromeSegmentedItem(
                title = "Защита от рекламы и трекеров",
                subtitle = if (shieldOk) "ORETM Shield активен (${settings.shieldLevel.displayName})" else "Отключена — рекомендуется включить",
                index = 0,
                totalCount = 4,
                onClick = onOpenPrivacyFocus
            ) {
                if (shieldOk) OretmMenuIcons.CheckCircle(size = 20.dp, tint = ext.shieldGreen)
                else OretmMenuIcons.WarningTriangle(size = 20.dp, tint = Color(0xFFF59E0B))
            }
        }
        item {
            val safeOk = settings.blockDangerousSites && settings.httpsOnlyMode
            ChromeSegmentedItem(
                title = "Безопасный просмотр и HTTPS",
                subtitle = if (safeOk) "Включены защита от фишинга и «Только HTTPS»" else "Часть сетевых фильтров отключена",
                index = 1,
                totalCount = 4,
                onClick = onOpenPrivacyFocus
            ) {
                if (safeOk) OretmMenuIcons.CheckCircle(size = 20.dp, tint = ext.shieldGreen)
                else OretmMenuIcons.WarningTriangle(size = 20.dp, tint = Color(0xFFF59E0B))
            }
        }
        item {
            ChromeSegmentedItem(
                title = "Обновления ORETM Engine",
                subtitle = "Установлена актуальная версия 3.3.0",
                index = 2,
                totalCount = 4,
                onClick = null
            ) { OretmMenuIcons.CheckCircle(size = 20.dp, tint = ext.shieldGreen) }
        }
        item {
            ChromeSegmentedItem(
                title = "Сохранённые пароли",
                subtitle = "Локальных записей в менеджере: $savedPasswordsCount",
                index = 3,
                totalCount = 4,
                onClick = null
            ) { OretmMenuIcons.KeyPassword(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
fun AutofillSubScreen(
    credentials: List<SavedCredentialEntity>,
    addresses: List<SavedAddressEntity>,
    payments: List<SavedPaymentEntity>,
    onBack: () -> Unit,
    onAddCredential: (String, String, String) -> Unit,
    onDeleteCredential: (Long) -> Unit,
    onAddAddress: (String, String, String, String, String) -> Unit,
    onDeleteAddress: (Long) -> Unit,
    onAddPayment: (String, String, String, String) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onCopied: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    SubPageScaffold(
        title = "Автозаполнение и пароли",
        onBack = onBack,
        trailingAction = {
            IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("autofill_add_button")) {
                OretmIcons.Plus(size = 22.dp, tint = MaterialTheme.colorScheme.primary)
            }
        }
    ) {
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 10.dp)
            ) {
                listOf("Пароли", "Адреса", "Оплата").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                    ) { Text(label) }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (credentials.isEmpty()) {
                    item { EmptySubState("Сохранённых паролей нет", "Нажмите +, чтобы добавить логин и пароль для сайта.") }
                } else {
                    items(credentials.size) { i ->
                        val item = credentials[i]
                        var revealed by remember(item.id) { mutableStateOf(false) }
                        val strengthLabel = remember(item.secretValue) {
                            val p = item.secretValue
                            val score = (if (p.length >= 10) 1 else 0) +
                                (if (p.any(Char::isUpperCase)) 1 else 0) +
                                (if (p.any(Char::isDigit)) 1 else 0) +
                                (if (p.any { !it.isLetterOrDigit() }) 1 else 0)
                            when {
                                p.length < 6 -> "Слабый"
                                score >= 3 -> "Надёжный"
                                else -> "Средний"
                            }
                        }
                        val shownSecret = if (revealed) item.secretValue else "•".repeat(item.secretValue.length.coerceIn(6, 12))
                        ChromeSegmentedItem(
                            title = item.siteDomain,
                            subtitle = "${item.username} • $shownSecret • $strengthLabel",
                            index = i,
                            totalCount = credentials.size,
                            onClick = {
                                clipboard.setText(AnnotatedString(item.secretValue))
                                onCopied("Пароль скопирован")
                            },
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { revealed = !revealed },
                                        modifier = Modifier.testTag("password_reveal_${item.id}")
                                    ) {
                                        OretmMenuIcons.EyeOff(
                                            size = 18.dp,
                                            tint = if (revealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCredential(item.id) }) {
                                        OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        ) { OretmMenuIcons.KeyPassword(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
            1 -> {
                if (addresses.isEmpty()) {
                    item { EmptySubState("Адресов пока нет", "Нажмите +, чтобы сохранить адрес доставки.") }
                } else {
                    items(addresses.size) { i ->
                        val item = addresses[i]
                        ChromeSegmentedItem(
                            title = item.fullName,
                            subtitle = "${item.streetLine}, ${item.city} ${item.postalCode}",
                            index = i,
                            totalCount = addresses.size,
                            onClick = {
                                clipboard.setText(AnnotatedString("${item.streetLine}, ${item.city}"))
                                onCopied("Адрес скопирован")
                            },
                            trailing = {
                                IconButton(onClick = { onDeleteAddress(item.id) }) {
                                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        ) { OretmMenuIcons.LocationPin(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
            else -> {
                if (payments.isEmpty()) {
                    item { EmptySubState("Способов оплаты нет", "Храните только последние 4 цифры карты локально.") }
                } else {
                    items(payments.size) { i ->
                        val item = payments[i]
                        ChromeSegmentedItem(
                            title = "${item.label} •••• ${item.lastFourDigits}",
                            subtitle = "${item.cardHolder} • ${item.expiryMonthYear}",
                            index = i,
                            totalCount = payments.size,
                            onClick = null,
                            trailing = {
                                IconButton(onClick = { onDeletePayment(item.id) }) {
                                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        ) { OretmMenuIcons.UserProfile(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AutofillAddDialog(
            mode = selectedTab,
            onDismiss = { showAddDialog = false },
            onSaveCredential = { d, u, p -> onAddCredential(d, u, p); showAddDialog = false },
            onSaveAddress = { n, s, c, p, ph -> onAddAddress(n, s, c, p, ph); showAddDialog = false },
            onSavePayment = { l, h, n, e -> onAddPayment(l, h, n, e); showAddDialog = false }
        )
    }
}

@Composable
private fun AutofillAddDialog(
    mode: Int,
    onDismiss: () -> Unit,
    onSaveCredential: (String, String, String) -> Unit,
    onSaveAddress: (String, String, String, String, String) -> Unit,
    onSavePayment: (String, String, String, String) -> Unit
) {
    var f1 by remember { mutableStateOf("") }
    var f2 by remember { mutableStateOf("") }
    var f3 by remember { mutableStateOf("") }
    var f4 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (mode) {
                    0 -> "Новый пароль"
                    1 -> "Новый адрес"
                    else -> "Новый способ оплаты"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = f1,
                    onValueChange = { f1 = it },
                    label = { Text(when (mode) { 0 -> "Сайт"; 1 -> "Имя"; else -> "Название карты" }) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = f2,
                    onValueChange = { f2 = it },
                    label = { Text(when (mode) { 0 -> "Логин / Email"; 1 -> "Улица и дом"; else -> "Владелец" }) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = f3,
                    onValueChange = { f3 = it },
                    label = { Text(when (mode) { 0 -> "Пароль"; 1 -> "Город"; else -> "Номер карты" }) },
                    singleLine = true
                )
                if (mode != 0) {
                    OutlinedTextField(
                        value = f4,
                        onValueChange = { f4 = it },
                        label = { Text(if (mode == 1) "Индекс" else "Срок (ММ/ГГ)") },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (mode) {
                        0 -> if (f1.isNotBlank() && f2.isNotBlank()) onSaveCredential(f1, f2, f3)
                        1 -> if (f1.isNotBlank() && f2.isNotBlank()) onSaveAddress(f1, f2, f3, f4, "")
                        else -> if (f3.isNotBlank()) onSavePayment(f1, f2, f3, f4)
                    }
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
fun TabsSettingsSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onAutoCloseChange: (TabAutoCloseOption) -> Unit,
    onGroupByColorChange: (Boolean) -> Unit,
    onConfirmCloseChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    SubPageScaffold(title = "Вкладки и группы вкладок", onBack = onBack) {
        item { ChromeGroupHeader("Автоматическое закрытие неактивных вкладок") }
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    TabAutoCloseOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAutoCloseChange(option) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.tabAutoClose == option,
                                onClick = { onAutoCloseChange(option) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(option.displayName, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
        item { ChromeGroupHeader("Группировка и безопасность") }
        item {
            ChromeSegmentedSwitchItem(
                title = "Цветные группы вкладок",
                subtitle = "Показывать цветные метки и группировку в сетке вкладок",
                checked = settings.groupTabsByColorEnabled,
                onCheckedChange = onGroupByColorChange,
                index = 0,
                totalCount = 2
            ) { OretmMenuIcons.TabGroup(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Подтверждать закрытие всех вкладок",
                subtitle = "Запрашивать подтверждение перед массовой очисткой",
                checked = settings.confirmCloseAllTabs,
                onCheckedChange = onConfirmCloseChange,
                index = 1,
                totalCount = 2
            ) { OretmIcons.Close(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface) }
        }
    }
}

@Composable
fun HomePageSettingsSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onHomeEnabledChange: (Boolean) -> Unit,
    onCustomUrlChange: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var draftUrl by remember(settings.customHomeUrl) { mutableStateOf(settings.customHomeUrl) }

    SubPageScaffold(title = "Главная страница", onBack = onBack) {
        item {
            ChromeSegmentedSwitchItem(
                title = "Стартовая страница ORETM",
                subtitle = if (settings.homePageEnabled) "ВКЛ — быстрые закладки, 3D-глобус и погода" else "ВЫКЛ — открывать свой URL при нажатии «Домой»",
                checked = settings.homePageEnabled,
                onCheckedChange = onHomeEnabledChange,
                index = 0,
                totalCount = 1
            ) { OretmIcons.Home(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item { ChromeGroupHeader("Адрес домашней страницы") }
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = { draftUrl = it },
                        label = { Text("Свой URL (например https://ya.ru)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onCustomUrlChange(draftUrl) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Применить") }
                }
            }
        }
    }
}

@Composable
fun NotificationsSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onSiteNotificationsChange: (Boolean) -> Unit,
    onDownloadAlertsChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    SubPageScaffold(title = "Уведомления", onBack = onBack) {
        item {
            ChromeSegmentedSwitchItem(
                title = "Уведомления от сайтов",
                subtitle = "Разрешить веб-сайтам запрашивать отправку уведомлений",
                checked = settings.siteNotificationsEnabled,
                onCheckedChange = onSiteNotificationsChange,
                index = 0,
                totalCount = 2
            ) { OretmMenuIcons.Bell(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Уведомления о загрузках",
                subtitle = "Показывать статус сохранения файлов и веб-страниц",
                checked = settings.downloadAlertsEnabled,
                onCheckedChange = onDownloadAlertsChange,
                index = 1,
                totalCount = 2
            ) { OretmIcons.Download(size = 20.dp, tint = MaterialTheme.colorScheme.onSurface) }
        }
    }
}

@Composable
fun AccessibilitySubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onTextZoomChange: (Int) -> Unit,
    onForceEnableZoomChange: (Boolean) -> Unit,
    onForceDarkChange: (Boolean) -> Unit,
    onShowReaderPromptChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    SubPageScaffold(title = "Спец. возможности", onBack = onBack) {
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 8.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OretmIcons.TextScale(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Масштаб текста", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("${settings.textZoomPercent}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.textZoomPercent.toFloat(),
                        onValueChange = { onTextZoomChange(((it / 10f).roundToInt() * 10).coerceIn(50, 200)) },
                        valueRange = 50f..200f,
                        steps = 14
                    )
                    Text(
                        text = "Перетащите ползунок от 50% до 200% для комфортного чтения на любых сайтах.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Принудительное масштабирование",
                subtitle = "Разрешить зум щипком даже если сайт его запрещает",
                checked = settings.forceEnableZoom,
                onCheckedChange = onForceEnableZoomChange,
                index = 0,
                totalCount = 3
            ) { OretmMenuIcons.AccessibilityIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Тёмный режим для всех сайтов",
                subtitle = "Автоматически затемнять светлые веб-страницы",
                checked = settings.forceDarkWebsites,
                onCheckedChange = onForceDarkChange,
                index = 1,
                totalCount = 3
            ) { OretmIcons.DarkMoon(size = 20.dp, tint = Color(0xFFA5B4FC)) }
        }
        item {
            ChromeSegmentedSwitchItem(
                title = "Упрощённый просмотр (Режим чтения)",
                subtitle = "Предлагать чистый режим чтения для длинных статей",
                checked = settings.showReaderPrompt,
                onCheckedChange = onShowReaderPromptChange,
                index = 2,
                totalCount = 3
            ) { OretmIcons.ReaderMode(size = 20.dp, tint = Color(0xFF14B8A6)) }
        }
    }
}

@Composable
fun SiteSettingsSubScreen(
    settings: BrowserSettings,
    permissionsStore: com.example.data.local.SitePermissionsStore? = null,
    onBack: () -> Unit,
    onLocationChange: (Boolean) -> Unit,
    onCameraChange: (Boolean) -> Unit,
    onMicChange: (Boolean) -> Unit,
    onPopupsChange: (Boolean) -> Unit,
    onBlockJsChange: (Boolean) -> Unit,
    onDataSaverChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = permissionsStore ?: remember(context) {
        com.example.data.local.SitePermissionsStore(context)
    }
    val snapshot by store.snapshot.collectAsState()
    val ext = LocalOretmColors.current

    SubPageScaffold(title = "Настройки сайтов", onBack = onBack) {
        item { ChromeGroupHeader("Разрешения для всех сайтов (9)") }

        com.example.data.local.SitePermissionType.entries.forEachIndexed { idx, type ->
            item(key = "global_perm_${type.key}") {
                val state = snapshot.globalStates[type] ?: type.defaultGlobalState
                val accent = com.example.ui.components.sitePermissionAccent(type)

                com.example.ui.components.CascadeAppear(index = idx, delayStepMs = 22, maxDelayMs = 160) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("site_global_perm_${type.name}"),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, ext.glassBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = com.example.ui.components.sitePermissionIcon(type),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = type.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = type.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            com.example.ui.components.SitePermissionThreeStateSelector(
                                selectedState = state,
                                onSelect = { next ->
                                    store.setGlobalState(type, next)
                                    when (type) {
                                        com.example.data.local.SitePermissionType.LOCATION ->
                                            onLocationChange(next != com.example.data.local.SitePermissionState.BLOCK)
                                        com.example.data.local.SitePermissionType.CAMERA ->
                                            onCameraChange(next != com.example.data.local.SitePermissionState.BLOCK)
                                        com.example.data.local.SitePermissionType.MICROPHONE ->
                                            onMicChange(next != com.example.data.local.SitePermissionState.BLOCK)
                                        com.example.data.local.SitePermissionType.POPUPS ->
                                            onPopupsChange(next == com.example.data.local.SitePermissionState.BLOCK)
                                        com.example.data.local.SitePermissionType.JAVASCRIPT ->
                                            onBlockJsChange(next == com.example.data.local.SitePermissionState.BLOCK)
                                        else -> Unit
                                    }
                                },
                                testTagPrefix = "site_global_choice_${type.name}"
                            )
                        }
                    }
                }
            }
        }

        item { ChromeGroupHeader("Трафик и оптимизация") }
        item {
            ChromeSegmentedSwitchItem(
                title = "Экономия трафика",
                subtitle = "Отключать тяжёлые видео и картинки на сайтах",
                checked = settings.dataSaverEnabled,
                onCheckedChange = onDataSaverChange,
                index = 0,
                totalCount = 1
            ) { OretmIcons.DataSaver(size = 20.dp, tint = Color(0xFF10B981)) }
        }

        if (snapshot.domainOverrides.isNotEmpty()) {
            item { ChromeGroupHeader("Индивидуальные правила сайтов") }
            snapshot.domainOverrides.entries.forEach { (host, perms) ->
                item(key = "domain_override_$host") {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("site_domain_override_$host"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, ext.glassBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = host,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { store.clearDomainOverrides(host) }) {
                                    Text("Сбросить")
                                }
                            }
                            perms.forEach { (type, state) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${type.title}: ${state.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { store.removeDomainOverride(host, type) }
                                    ) {
                                        OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { store.resetAllToDefaults() },
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .testTag("site_permissions_reset_all_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Сбросить все разрешения к стандарту")
            }
        }
    }
}

@Composable
fun SiteExceptionsSubScreen(
    exceptions: List<SiteExceptionEntity>,
    onBack: () -> Unit,
    onAddException: (String) -> Unit,
    onDeleteException: (Long) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var domainDraft by remember { mutableStateOf("") }

    SubPageScaffold(title = "Исключения ORETM Shield", onBack = onBack) {
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 10.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = domainDraft,
                        onValueChange = { domainDraft = it },
                        label = { Text("Домен (например example.com)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (domainDraft.isNotBlank()) {
                                onAddException(domainDraft)
                                domainDraft = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("ОК") }
                }
            }
        }
        if (exceptions.isEmpty()) {
            item { EmptySubState("Список исключений пуст", "Сюда можно добавить доверенные сайты, где защита отключается.") }
        } else {
            items(exceptions.size) { i ->
                val ex = exceptions[i]
                ChromeSegmentedItem(
                    title = ex.domain,
                    subtitle = "Защита Shield приостановлена",
                    index = i,
                    totalCount = exceptions.size,
                    onClick = null,
                    trailing = {
                        IconButton(onClick = { onDeleteException(ex.id) }) {
                            OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                ) { OretmMenuIcons.CheckCircle(size = 20.dp, tint = ext.shieldGreen) }
            }
        }
    }
}

@Composable
fun LanguagesSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onAppLanguageChange: (AppLanguageOption) -> Unit,
    onTranslateTargetChange: (AppLanguageOption) -> Unit,
    onAutoOfferTranslateChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    SubPageScaffold(title = "Языки и перевод", onBack = onBack) {
        item { ChromeGroupHeader("Язык интерфейса") }
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    AppLanguageOption.entries.take(3).forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAppLanguageChange(lang) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.appLanguage == lang, onClick = { onAppLanguageChange(lang) })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lang.displayName, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
        item { ChromeGroupHeader("Встроенный переводчик страниц") }
        item {
            ChromeSegmentedSwitchItem(
                title = "Предлагать перевод страниц",
                subtitle = "Быстрый перевод иностранных сайтов через меню ⋮",
                checked = settings.autoOfferTranslate,
                onCheckedChange = onAutoOfferTranslateChange,
                index = 0,
                totalCount = 1
            ) { OretmMenuIcons.TranslateIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item { ChromeGroupHeader("Язык перевода по умолчанию") }
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    AppLanguageOption.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onTranslateTargetChange(lang) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.translateTargetLang == lang, onClick = { onTranslateTargetChange(lang) })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lang.displayName, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutBrowserSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit = {},
    onReopenOnboarding: () -> Unit = {},
    onTripleTapLogo: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }
    val handleLogoTap = {
        val now = System.currentTimeMillis()
        tapCount = if (now - lastTapMs <= 700L) tapCount + 1 else 1
        lastTapMs = now
        if (tapCount >= 3) {
            tapCount = 0
            onTripleTapLogo()
        }
    }
    SubPageScaffold(title = "О приложении ORETM Browser", onBack = onBack) {
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = handleLogoTap)
                    .testTag("about_logo_easter_egg"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OretmIcons.BrandGlobeLogo(size = 96.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("ORETM Browser", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Версия 3.3.0 • Сборка ZIORDR-2026.12",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Разработчик: ZIORDR Studio",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item { ChromeGroupHeader("Разработчик и возможности") }
        item {
            ChromeSegmentedItem(
                title = "ZIORDR Studio",
                subtitle = "Официальный сайт разработчика • https://ziordr.studio",
                index = 0,
                totalCount = 6,
                testTag = "about_ziordr_link",
                onClick = { onOpenUrl("https://ziordr.studio") },
                trailing = { OretmIcons.ArrowForward(size = 16.dp, tint = MaterialTheme.colorScheme.primary) }
            ) { OretmMenuIcons.RegionGlobe(size = 20.dp, tint = Color(0xFF8B5CF6)) }
        }
        item {
            ChromeSegmentedItem(
                title = "Движок приватности ORETM Shield",
                subtitle = "Блокировка трекеров • Всего заблокировано: ${settings.totalBlockedEver}",
                index = 1,
                totalCount = 6,
                onClick = null
            ) { OretmIcons.Shield(size = 20.dp, tint = ext.shieldGreen, useGradient = false) }
        }
        item {
            ChromeSegmentedItem(
                title = "76 языков и 126 регионов",
                subtitle = "Мгновенная смена локализации, валют и погоды региона",
                index = 2,
                totalCount = 6,
                onClick = null
            ) { OretmMenuIcons.TranslateIcon(size = 20.dp, tint = Color(0xFF3B82F6)) }
        }
        item {
            ChromeSegmentedItem(
                title = "Конструктор виджетов ORETM",
                subtitle = "Погода, курсы валют, часы, заметки, ORETM AI и свои карточки",
                index = 3,
                totalCount = 6,
                onClick = null
            ) { OretmMenuIcons.SparkleAi(size = 20.dp, tint = Color(0xFFF59E0B)) }
        }
        item {
            ChromeSegmentedItem(
                title = "Новогодняя тема и 60 FPS",
                subtitle = "Android WebView • Jetpack Compose Material 3 Expressive",
                index = 4,
                totalCount = 6,
                onClick = null
            ) { OretmMenuIcons.Snowflake(size = 20.dp, tint = Color(0xFF38BDF8)) }
        }
        item {
            ChromeSegmentedItem(
                title = "Экран приветствия",
                subtitle = "Повторить быструю настройку поисковика и темы",
                index = 5,
                totalCount = 6,
                onClick = onReopenOnboarding,
                testTag = "reopen_onboarding_row"
            ) { OretmIcons.Palette(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
fun HelpFeedbackSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onCopied: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    SubPageScaffold(title = "Справка и отзыв", onBack = onBack) {
        item { ChromeGroupHeader("Быстрые советы и жесты") }
        item {
            ChromeSegmentedItem(
                title = "Свайп по адресной строке",
                subtitle = "Проведите влево или вправо по адресной строке для переключения вкладок",
                index = 0,
                totalCount = 3,
                onClick = null
            ) { OretmIcons.Search(size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
        }
        item {
            ChromeSegmentedItem(
                title = "Режим чтения",
                subtitle = "Открывает статью без баннеров со сменой шрифта и цвета фона",
                index = 1,
                totalCount = 3,
                onClick = null
            ) { OretmIcons.ReaderMode(size = 20.dp, tint = Color(0xFF14B8A6)) }
        }
        item {
            ChromeSegmentedItem(
                title = "Невидимка и биометрия",
                subtitle = "Включайте скрытие превью в разделе «Конфиденциальность и защита»",
                index = 2,
                totalCount = 3,
                onClick = null
            ) { OretmMenuIcons.EyeOff(size = 20.dp, tint = Color(0xFF818CF8)) }
        }
        item { ChromeGroupHeader("Диагностика") }
        item {
            OutlinedButton(
                onClick = {
                    val info = "ORETM Browser 3.3.0 | Search=${settings.searchEngine.displayName} | Shield=${settings.shieldLevel.displayName} | Blocked=${settings.totalBlockedEver}"
                    clipboard.setText(AnnotatedString(info))
                    onCopied("Диагностика скопирована")
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(top = 6.dp)
            ) {
                Text("Скопировать диагностику для отзыва")
            }
        }
    }
}

@Composable
private fun SubPageScaffold(
    title: String,
    onBack: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = title, onBack = onBack, trailingAction = trailingAction)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("settings_sub_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

@Composable
private fun EmptySubState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
