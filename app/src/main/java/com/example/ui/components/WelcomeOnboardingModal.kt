package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountProvider
import com.example.data.model.BrowserThemeMode
import com.example.data.model.LanguageEntry
import com.example.data.model.LocalizationCatalog
import com.example.data.model.RegionContinent
import com.example.data.model.RegionOption
import com.example.data.model.SearchEngine
import com.example.data.model.StartWallpaperPreset
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

private enum class OnboardingPickerType {
    NONE,
    LANGUAGE,
    REGION,
    SEARCH_ENGINE
}

@Composable
fun WelcomeOnboardingModal(
    initialSearchEngine: SearchEngine,
    initialThemeMode: BrowserThemeMode,
    initialLanguageCode: String = "ru",
    initialRegion: RegionOption = RegionOption.GERMANY,
    initialWallpaperPreset: StartWallpaperPreset = StartWallpaperPreset.OCEAN_GLOBE,
    onPreviewTheme: (BrowserThemeMode) -> Unit,
    onComplete: (
        SearchEngine,
        BrowserThemeMode,
        AccountProvider?,
        String?,
        String?,
        String?,
        RegionOption?,
        StartWallpaperPreset?
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedLangCode by remember { mutableStateOf(initialLanguageCode) }
    var selectedRegion by remember { mutableStateOf(initialRegion) }
    var selectedEngine by remember { mutableStateOf(initialSearchEngine) }
    var selectedTheme by remember { mutableStateOf(initialThemeMode) }
    var selectedWallpaper by remember { mutableStateOf(initialWallpaperPreset) }
    var selectedProvider by remember { mutableStateOf(AccountProvider.GUEST) }
    var nameDraft by remember { mutableStateOf("Пользователь ORETM") }
    var emailDraft by remember { mutableStateOf("user@gmail.com") }
    var activePicker by remember { mutableStateOf(OnboardingPickerType.NONE) }
    val ext = LocalOretmColors.current

    val selectedLanguage: LanguageEntry = remember(selectedLangCode) {
        LocalizationCatalog.languages.firstOrNull { it.code.equals(selectedLangCode, ignoreCase = true) }
            ?: LocalizationCatalog.languages.first()
    }

    val finishOnboarding: () -> Unit = {
        if (selectedProvider == AccountProvider.GUEST) {
            onComplete(
                selectedEngine,
                selectedTheme,
                AccountProvider.GUEST,
                "Гость",
                "Локальный режим ORETM",
                selectedLangCode,
                selectedRegion,
                selectedWallpaper
            )
        } else {
            onComplete(
                selectedEngine,
                selectedTheme,
                selectedProvider,
                nameDraft,
                emailDraft,
                selectedLangCode,
                selectedRegion,
                selectedWallpaper
            )
        }
    }

    val skipAll: () -> Unit = {
        onComplete(
            selectedEngine,
            selectedTheme,
            AccountProvider.GUEST,
            "Гость",
            "Локальный режим ORETM",
            selectedLangCode,
            selectedRegion,
            selectedWallpaper
        )
    }

    BackHandler(enabled = true) {
        when {
            activePicker != OnboardingPickerType.NONE -> activePicker = OnboardingPickerType.NONE
            step > 0 -> step -= 1
            else -> skipAll()
        }
    }

    val quickThemes = remember {
        listOf(
            BrowserThemeMode.OCEAN_BLUE,
            BrowserThemeMode.CHROME_DARK,
            BrowserThemeMode.AMOLED_DARK,
            BrowserThemeMode.GOOGLE_LIGHT,
            BrowserThemeMode.LIQUID_GLASS,
            BrowserThemeMode.ROYAL_GOLD
        )
    }

    val wallpaperOptions = remember {
        StartWallpaperPreset.entries.filter { it.drawableResId != null }.take(6)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .testTag("welcome_onboarding_modal"),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar: Step badge & Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = "Шаг ${step + 1} из 3",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    TextButton(
                        onClick = skipAll,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text("Пропустить")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Uniform segmented progress indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(3) { idx ->
                        val active = idx == step
                        val passed = idx < step
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> MaterialTheme.colorScheme.primary
                                        passed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Step Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OretmIcons.BrandGlobeLogo(size = 48.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val headerTitle = when (step) {
                        0 -> "Язык, регион и поиск"
                        1 -> "Тема и обои старта"
                        else -> "Аккаунт ZIORDR ID"
                    }
                    val headerSubtitle = when (step) {
                        0 -> "Настройте ORETM Browser под ваш язык, страну и любимую поисковую систему."
                        1 -> "Выберите стиль интерфейса и фон — их можно изменить в любой момент."
                        else -> "Войдите, чтобы открыть ORETM VPN и профиль, или работайте как гость."
                    }

                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = headerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "onboarding_step_content"
                    ) { currentStep ->
                        when (currentStep) {
                            0 -> {
                                // 3 sleek searchable dropdown selector cards
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OnboardingSelectorCard(
                                        label = "Язык интерфейса",
                                        value = selectedLanguage.nameRu,
                                        subtitle = "${selectedLanguage.nativeName} • ${LocalizationCatalog.languages.size} языков",
                                        accent = Color(0xFF8B5CF6),
                                        testTag = "onboarding_lang_selector",
                                        onClick = { activePicker = OnboardingPickerType.LANGUAGE },
                                        leading = {
                                            Text(
                                                text = selectedLanguage.badgeCode,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color.White
                                            )
                                        }
                                    )

                                    val regionLabel = if (selectedRegion.omitCityInLabel) {
                                        selectedRegion.countryName
                                    } else {
                                        "${selectedRegion.countryName} (${selectedRegion.cityName})"
                                    }
                                    val regionSub = buildString {
                                        append(selectedRegion.continent.displayName)
                                        append(" • ")
                                        append(selectedRegion.currencyCode)
                                        if (selectedRegion.customSubtitle != null) {
                                            append(" • ")
                                            append(selectedRegion.customSubtitle)
                                        }
                                    }
                                    OnboardingSelectorCard(
                                        label = "Регион и погода",
                                        value = regionLabel,
                                        subtitle = regionSub,
                                        accent = Color(selectedRegion.continent.accentHex),
                                        testTag = "onboarding_region_selector",
                                        onClick = { activePicker = OnboardingPickerType.REGION },
                                        leading = {
                                            OretmMenuIcons.RegionGlobe(size = 20.dp, tint = Color.White)
                                        }
                                    )

                                    OnboardingSelectorCard(
                                        label = "Поисковая система",
                                        value = selectedEngine.displayName,
                                        subtitle = "Основной поиск в адресной строке • ${SearchEngine.entries.size} систем",
                                        accent = Color(0xFF0EA5E9),
                                        testTag = "onboarding_engine_selector",
                                        onClick = { activePicker = OnboardingPickerType.SEARCH_ENGINE },
                                        leading = {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    OretmIcons.SearchEngineGlyph(engine = selectedEngine, size = 18.dp)
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            1 -> {
                                // Uniform 2-col Theme Grid + Uniform 3-col Wallpaper Grid
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Тема оформления",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        quickThemes.chunked(2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowItems.forEach { mode ->
                                                    val isSel = selectedTheme == mode
                                                    val swatch = when (mode) {
                                                        BrowserThemeMode.OCEAN_BLUE -> Color(0xFF2563EB)
                                                        BrowserThemeMode.CHROME_DARK -> Color(0xFF334155)
                                                        BrowserThemeMode.AMOLED_DARK -> Color(0xFF09090B)
                                                        BrowserThemeMode.GOOGLE_LIGHT -> Color(0xFFE2E8F0)
                                                        BrowserThemeMode.LIQUID_GLASS -> Color(0xFF38BDF8)
                                                        BrowserThemeMode.ROYAL_GOLD -> Color(0xFFD97706)
                                                        else -> MaterialTheme.colorScheme.primary
                                                    }
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 50.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .clickable {
                                                                selectedTheme = mode
                                                                onPreviewTheme(mode)
                                                            }
                                                            .testTag("onboarding_theme_${mode.name}"),
                                                        shape = RoundedCornerShape(16.dp),
                                                        color = if (isSel) {
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
                                                        },
                                                        border = BorderStroke(
                                                            width = if (isSel) 2.dp else 1.dp,
                                                            color = if (isSel) MaterialTheme.colorScheme.primary else ext.glassBorder
                                                        )
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(18.dp)
                                                                    .clip(CircleShape)
                                                                    .background(swatch)
                                                                    .border(1.dp, ext.glassBorder, CircleShape)
                                                            )
                                                            Text(
                                                                text = mode.displayName,
                                                                style = MaterialTheme.typography.labelMedium.copy(
                                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                                ),
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (rowItems.size < 2) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Обои стартовой страницы",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        wallpaperOptions.chunked(3).forEach { rowPresets ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowPresets.forEach { preset ->
                                                    val isSel = selectedWallpaper == preset
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(108.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .border(
                                                                width = if (isSel) 2.5.dp else 1.dp,
                                                                color = if (isSel) MaterialTheme.colorScheme.primary else ext.glassBorder,
                                                                shape = RoundedCornerShape(16.dp)
                                                            )
                                                            .clickable { selectedWallpaper = preset }
                                                            .testTag("onboarding_wallpaper_${preset.name}")
                                                    ) {
                                                        Image(
                                                            painter = painterResource(id = preset.drawableResId!!),
                                                            contentDescription = preset.displayName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(
                                                                    Brush.verticalGradient(
                                                                        listOf(
                                                                            Color.Transparent,
                                                                            Color.Black.copy(alpha = 0.76f)
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                        if (isSel) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(6.dp)
                                                                    .size(20.dp)
                                                                    .clip(CircleShape)
                                                                    .background(MaterialTheme.colorScheme.primary),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                OretmMenuIcons.CheckCircle(size = 14.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                                            }
                                                        }
                                                        Text(
                                                            text = preset.displayName,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = Color.White,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier
                                                                .align(Alignment.BottomStart)
                                                                .padding(7.dp)
                                                        )
                                                    }
                                                }
                                                repeat(3 - rowPresets.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                // Uniform 2×2 grid of account providers
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AccountProvider.entries.chunked(2).forEach { rowProviders ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowProviders.forEach { provider ->
                                                val isSel = selectedProvider == provider
                                                val accent = Color(provider.accentHex)
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 66.dp)
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .clickable {
                                                            selectedProvider = provider
                                                            val suffix = when (provider) {
                                                                AccountProvider.GOOGLE -> "gmail.com"
                                                                AccountProvider.GITHUB -> "github.com"
                                                                AccountProvider.ZIORDR_ID -> "ziordr.studio"
                                                                AccountProvider.GUEST -> "oretm.browser"
                                                            }
                                                            if (provider != AccountProvider.GUEST) {
                                                                val prefix = emailDraft.substringBefore("@").ifBlank { "user" }
                                                                emailDraft = "$prefix@$suffix"
                                                            }
                                                        }
                                                        .testTag("onboarding_account_${provider.name}"),
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = if (isSel) {
                                                        accent.copy(alpha = 0.16f)
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
                                                    },
                                                    border = BorderStroke(
                                                        width = if (isSel) 2.dp else 1.dp,
                                                        color = if (isSel) accent else ext.glassBorder
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(34.dp)
                                                                .clip(CircleShape)
                                                                .background(accent),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = provider.badgeCode.take(1),
                                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                                color = Color.White
                                                            )
                                                        }
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = provider.displayName,
                                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = if (provider == AccountProvider.GUEST) "Локально" else "Профиль",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (rowProviders.size < 2) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }

                                    if (selectedProvider != AccountProvider.GUEST) {
                                        OutlinedTextField(
                                            value = nameDraft,
                                            onValueChange = { nameDraft = it },
                                            label = { Text("Ваше имя") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_name_input")
                                        )
                                        OutlinedTextField(
                                            value = emailDraft,
                                            onValueChange = { emailDraft = it },
                                            label = { Text("Email (${selectedProvider.displayName})") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_email_input")
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, ext.glassBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "В режиме гостя браузер работает полностью локально. Для включения ORETM VPN войдите в аккаунт позже в настройках.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Symmetrical Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step -= 1 },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .weight(0.42f)
                                .testTag("onboarding_back_button")
                        ) {
                            Text("Назад")
                        }
                    }

                    if (step < 2) {
                        Button(
                            onClick = { step += 1 },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .weight(1f)
                                .testTag("onboarding_next_button")
                        ) {
                            Text("Далее", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Button(
                            onClick = finishOnboarding,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .weight(1f)
                                .testTag("onboarding_start_button")
                        ) {
                            Text(
                                text = if (selectedProvider == AccountProvider.GUEST) "Начать как гость" else "Войти и начать",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }

    // Searchable Modal Pickers for Step 1
    when (activePicker) {
        OnboardingPickerType.LANGUAGE -> {
            SearchableLanguagePickerDialog(
                selectedCode = selectedLangCode,
                onSelect = {
                    selectedLangCode = it
                    activePicker = OnboardingPickerType.NONE
                },
                onDismiss = { activePicker = OnboardingPickerType.NONE }
            )
        }

        OnboardingPickerType.REGION -> {
            SearchableRegionPickerDialog(
                selectedRegion = selectedRegion,
                onSelect = {
                    selectedRegion = it
                    activePicker = OnboardingPickerType.NONE
                },
                onDismiss = { activePicker = OnboardingPickerType.NONE }
            )
        }

        OnboardingPickerType.SEARCH_ENGINE -> {
            SearchableEnginePickerDialog(
                selectedEngine = selectedEngine,
                onSelect = {
                    selectedEngine = it
                    activePicker = OnboardingPickerType.NONE
                },
                onDismiss = { activePicker = OnboardingPickerType.NONE }
            )
        }

        OnboardingPickerType.NONE -> Unit
    }
}

@Composable
private fun OnboardingSelectorCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.54f),
        border = BorderStroke(1.dp, ext.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                leading()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OretmIcons.ArrowForward(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SearchablePickerShell(
    title: String,
    searchPlaceholder: String,
    query: String,
    onQueryChange: (String) -> Unit,
    searchTag: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .heightIn(max = 560.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 10.dp,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            OretmIcons.Close(size = 20.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = { Text(searchPlaceholder) },
                        leadingIcon = {
                            OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(searchTag)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.weight(1f, fill = false)) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchableLanguagePickerDialog(
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) LocalizationCatalog.languages
        else LocalizationCatalog.languages.filter {
            it.nameRu.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.badgeCode.lowercase().contains(q)
        }
    }

    SearchablePickerShell(
        title = "Выбор языка (${LocalizationCatalog.languages.size})",
        searchPlaceholder = "Поиск языка...",
        query = query,
        onQueryChange = { query = it },
        searchTag = "onboarding_lang_search",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filtered, key = { it.code }) { lang ->
                val isSel = lang.code.equals(selectedCode, ignoreCase = true)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(lang.code) }
                        .testTag("onboarding_lang_${lang.code}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSel) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.badgeCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSel) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nameRu,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSel) {
                            OretmMenuIcons.CheckCircle(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchableRegionPickerDialog(
    selectedRegion: RegionOption,
    onSelect: (RegionOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val grouped = remember(query) {
        val q = query.trim().lowercase()
        val matches = if (q.isEmpty()) {
            RegionOption.entries
        } else {
            RegionOption.entries.filter {
                it.countryName.lowercase().contains(q) ||
                    it.cityName.lowercase().contains(q) ||
                    it.continent.displayName.lowercase().contains(q) ||
                    it.currencyCode.lowercase().contains(q) ||
                    (it.customSubtitle?.lowercase()?.contains(q) == true)
            }
        }
        RegionContinent.entries.mapNotNull { cont ->
            val items = matches.filter { it.continent == cont }
            if (items.isEmpty()) null else cont to items
        }
    }

    SearchablePickerShell(
        title = "Выбор региона (${RegionOption.entries.size})",
        searchPlaceholder = "Страна, город или валюта...",
        query = query,
        onQueryChange = { query = it },
        searchTag = "onboarding_region_search",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            grouped.forEach { (continent, regions) ->
                item(key = "header_${continent.name}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 10.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(continent.accentHex))
                        )
                        Text(
                            text = continent.displayName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(continent.accentHex)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }
                items(regions, key = { it.name }) { region ->
                    val isSel = region == selectedRegion
                    val title = if (region.omitCityInLabel) region.countryName else "${region.countryName} (${region.cityName})"
                    val sub = buildString {
                        append(if (region.useFahrenheit) "°F" else "°C")
                        append(" • Валюта: ")
                        append(region.currencyCode)
                        if (!region.customSubtitle.isNullOrBlank()) {
                            append(" • ")
                            append(region.customSubtitle)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(region) }
                            .testTag("onboarding_region_${region.name}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (region.isEasterEgg) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (region.isEasterEgg) Color(0xFFEF4444).copy(alpha = 0.85f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSel) {
                                OretmMenuIcons.CheckCircle(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchableEnginePickerDialog(
    selectedEngine: SearchEngine,
    onSelect: (SearchEngine) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) SearchEngine.entries
        else SearchEngine.entries.filter {
            it.displayName.lowercase().contains(q) || it.name.lowercase().contains(q)
        }
    }

    SearchablePickerShell(
        title = "Поисковая система (${SearchEngine.entries.size})",
        searchPlaceholder = "Поиск системы...",
        query = query,
        onQueryChange = { query = it },
        searchTag = "onboarding_engine_search",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filtered, key = { it.name }) { engine ->
                val isSel = engine == selectedEngine
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(engine) }
                        .testTag("onboarding_engine_${engine.name}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            OretmIcons.SearchEngineGlyph(engine = engine, size = 20.dp)
                        }
                        Text(
                            text = engine.displayName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSel) {
                            OretmMenuIcons.CheckCircle(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
