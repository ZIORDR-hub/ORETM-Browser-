package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.LanguageEntry
import com.example.data.model.RegionOption
import com.example.data.model.SearchEngine
import com.example.ui.icons.OretmIcons
import kotlin.math.PI
import kotlin.math.sin

/**
 * Gemini / Google-inspired glassmorphic Voice Search card with:
 * - Animated 3D pulsing blue/cyan/violet wave rings & live equalizer around the mic orb
 * - Large real-time transcript readout
 * - 4 quick language chips (Russian, English, Deutsch, Region language) + expandable 70+ language
 *   searchable picker with vector flag badges
 * - Automatic BCP-47 SpeechRecognizer language switching for every language in the catalog
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchModal(
    searchEngine: SearchEngine,
    region: RegionOption = RegionOption.GERMANY,
    appLanguageCode: String = "ru",
    onDismiss: () -> Unit,
    onSearchQuery: (String) -> Unit
) {
    val context = LocalContext.current

    val initialLang = remember(appLanguageCode) {
        VoiceLanguageCatalog.findLanguage(appLanguageCode)
    }
    val quickLanguages = remember(region, appLanguageCode) {
        VoiceLanguageCatalog.topQuickLanguages(region, appLanguageCode)
    }

    var selectedLang by remember { mutableStateOf<LanguageEntry>(initialLang) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var languageSearchQuery by remember { mutableStateOf("") }

    var isListening by remember { mutableStateOf(false) }
    var liveTranscript by remember { mutableStateOf("") }
    var rmsLevel by remember { mutableFloatStateOf(0.28f) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var showEmulatorTest by remember { mutableStateOf(false) }

    val selectedLocaleTag = remember(selectedLang) {
        VoiceLanguageCatalog.speechLocaleTagFor(selectedLang.code)
    }
    val filteredLanguages = remember(languageSearchQuery) {
        val q = languageSearchQuery.trim().lowercase()
        if (q.isEmpty()) VoiceLanguageCatalog.allLanguages
        else VoiceLanguageCatalog.allLanguages.filter { entry ->
            entry.nameRu.lowercase().contains(q) ||
                entry.nativeName.lowercase().contains(q) ||
                entry.code.lowercase().contains(q) ||
                VoiceLanguageCatalog.speechLocaleTagFor(entry.code).lowercase().contains(q)
        }
    }

    val speechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val recognizer = remember(speechAvailable) {
        if (speechAvailable) runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        else null
    }

    val startRecognition: (LanguageEntry) -> Unit = remember(recognizer, speechAvailable) {
        { lang ->
            val localeTag = VoiceLanguageCatalog.speechLocaleTagFor(lang.code)
            if (!speechAvailable || recognizer == null) {
                isListening = false
                showEmulatorTest = true
                statusNotice = "Сервис речи недоступен в этой системе. Используйте быстрые голосовые фразы ($localeTag)."
            } else {
                statusNotice = null
                showEmulatorTest = false
                liveTranscript = ""
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }
                runCatching {
                    recognizer.cancel()
                    isListening = true
                    recognizer.startListening(intent)
                }.onFailure {
                    isListening = false
                    showEmulatorTest = true
                    statusNotice = "Микрофон недоступен в эмуляторе. Проверьте ввод быстрыми фразами ($localeTag)."
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startRecognition(selectedLang)
        } else {
            isListening = false
            showEmulatorTest = true
            statusNotice = "Нет доступа к микрофону. Выберите фразу ниже для проверки поиска."
        }
    }

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0.18f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                showEmulatorTest = true
                statusNotice = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Речь не распознана. Нажмите на микрофон ещё раз."
                    SpeechRecognizer.ERROR_AUDIO, SpeechRecognizer.ERROR_CLIENT ->
                        "Микрофон недоступен. Попробуйте быстрые подсказки ниже."
                    else -> "Ошибка распознавания (код $error). Доступны подсказки ниже."
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    liveTranscript = text
                    onSearchQuery(text)
                } else {
                    showEmulatorTest = true
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    liveTranscript = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    LaunchedEffect(Unit) {
        if (hasAudioPermission) {
            startRecognition(selectedLang)
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val selectLanguage: (LanguageEntry) -> Unit = { lang ->
        selectedLang = lang
        showLanguagePicker = false
        languageSearchQuery = ""
        if (hasAudioPermission) {
            startRecognition(lang)
        }
    }

    val prompts = remember(selectedLang.code) {
        VoiceLanguageCatalog.quickPromptsFor(selectedLang.code)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("voice_search_dialog"),
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFF0A1122).copy(alpha = 0.94f),
                tonalElevation = 12.dp,
                shadowElevation = 24.dp,
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.72f),
                            Color(0xFF6366F1).copy(alpha = 0.56f),
                            Color(0xFFA855F7).copy(alpha = 0.42f),
                            Color(0xFF38BDF8).copy(alpha = 0.25f)
                        )
                    )
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF2563EB).copy(alpha = 0.24f),
                                    Color(0xFF7C3AED).copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                center = Offset(500f, 380f),
                                radius = 780f
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF2563EB).copy(alpha = 0.26f),
                                    border = BorderStroke(0.8.dp, Color(0xFF60A5FA).copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = selectedLocaleTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF93C5FD),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            .testTag("voice_active_locale_badge")
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Голосовой поиск",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${searchEngine.displayName} • ${selectedLang.nativeName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF94A3B8),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("voice_close_button")
                            ) {
                                OretmIcons.Close(size = 20.dp, tint = Color(0xFFCBD5E1))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 4 Quick Language Chips + "Ещё 70+ языков" Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            quickLanguages.forEach { lang ->
                                val isSelected = selectedLang.code.equals(lang.code, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) Color(0xFF2563EB).copy(alpha = 0.36f)
                                    else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.2.dp else 0.7.dp,
                                        color = if (isSelected) Color(0xFF60A5FA)
                                        else Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectLanguage(lang) }
                                        .testTag("voice_quick_lang_${lang.code}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        LanguageFlagBadge(entry = lang, width = 20.dp, height = 14.dp)
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // "Ещё 70+ языков ▾" Expandable Picker Toggle
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (showLanguagePicker) Color(0xFF7C3AED).copy(alpha = 0.38f)
                                else Color(0xFF4F46E5).copy(alpha = 0.22f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (showLanguagePicker) Color(0xFFC084FC)
                                    else Color(0xFF818CF8).copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showLanguagePicker = !showLanguagePicker }
                                    .testTag("voice_more_languages_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Ещё 70+ языков",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFFE0E7FF),
                                        maxLines = 1
                                    )
                                    OretmIcons.ChevronDown(size = 13.dp, tint = Color(0xFFE0E7FF))
                                }
                            }
                        }

                        // Expandable Searchable 70+ Language Drawer
                        AnimatedVisibility(
                            visible = showLanguagePicker,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFF060B17).copy(alpha = 0.90f),
                                border = BorderStroke(0.9.dp, Color(0xFF818CF8).copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OretmIcons.Search(size = 16.dp, tint = Color(0xFF94A3B8))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (languageSearchQuery.isEmpty()) {
                                                Text(
                                                    text = "Поиск из ${VoiceLanguageCatalog.allLanguages.size} языков...",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF94A3B8)
                                                )
                                            }
                                            BasicTextField(
                                                value = languageSearchQuery,
                                                onValueChange = { languageSearchQuery = it },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                                cursorBrush = SolidColor(Color(0xFF38BDF8)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("voice_language_search_input")
                                            )
                                        }
                                        if (languageSearchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { languageSearchQuery = "" },
                                                modifier = Modifier.testTag("voice_language_search_clear")
                                            ) {
                                                OretmIcons.Close(size = 15.dp, tint = Color(0xFF94A3B8))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 220.dp)
                                            .testTag("voice_languages_list"),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(filteredLanguages, key = { it.code }) { entry ->
                                            val isSelected = selectedLang.code.equals(entry.code, ignoreCase = true)
                                            val tag = VoiceLanguageCatalog.speechLocaleTagFor(entry.code)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected) Color(0xFF2563EB).copy(alpha = 0.28f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { selectLanguage(entry) }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    .testTag("voice_lang_option_${entry.code}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                LanguageFlagBadge(entry = entry, width = 26.dp, height = 18.dp)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = entry.nameRu,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = entry.nativeName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF94A3B8),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = if (isSelected) Color(0xFF7DD3FC) else Color(0xFF64748B)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Pulsing 3D Halo Rings + Live Equalizer + Glossy Mic Orb
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GeminiVoiceOrbBackdrop(
                                isActive = isListening,
                                amplitude = if (isListening) rmsLevel else 0.34f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF38BDF8),
                                                Color(0xFF2563EB),
                                                Color(0xFF7C3AED)
                                            )
                                        )
                                    )
                                    .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                    .clickable {
                                        if (hasAudioPermission) startRecognition(selectedLang)
                                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                    .testTag("voice_mic_orb"),
                                contentAlignment = Alignment.Center
                            ) {
                                // Glossy top specular dome reflection
                                Canvas(modifier = Modifier.size(76.dp)) {
                                    drawOval(
                                        brush = Brush.verticalGradient(
                                            listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                                        ),
                                        topLeft = Offset(size.width * 0.18f, size.height * 0.08f),
                                        size = Size(size.width * 0.64f, size.height * 0.34f)
                                    )
                                }
                                OretmIcons.Mic(size = 32.dp, tint = Color.White)
                            }
                        }

                        // Large Live Transcript
                        Text(
                            text = when {
                                liveTranscript.isNotBlank() -> liveTranscript
                                isListening -> "Слушаю... говорите"
                                else -> "Нажмите на микрофон или выберите фразу"
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (liveTranscript.isNotBlank()) 22.sp else 19.sp
                            ),
                            color = if (liveTranscript.isNotBlank()) Color(0xFF93C5FD) else Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .testTag("voice_live_transcript")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isListening) "Распознавание: ${selectedLang.nameRu} ($selectedLocaleTag)"
                            else "Язык распознавания: ${selectedLang.nameRu} ($selectedLocaleTag)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )

                        if (statusNotice != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(0.7.dp, Color(0xFF60A5FA).copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = statusNotice!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick Voice Hint Chips (always handy, and instant test in emulator)
                        Text(
                            text = "БЫСТРЫЕ ГОЛОСОВЫЕ ПОДСКАЗКИ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = Color(0xFF60A5FA).copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            prompts.forEachIndexed { idx, phrase ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.07f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            liveTranscript = phrase
                                            onSearchQuery(phrase)
                                        }
                                        .testTag("voice_hint_chip_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OretmIcons.Mic(size = 14.dp, tint = Color(0xFF7DD3FC))
                                        Text(
                                            text = phrase,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFE2E8F0),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (showEmulatorTest || !speechAvailable || !hasAudioPermission) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val firstPrompt = prompts.firstOrNull() ?: "ORETM Browser"
                                    liveTranscript = firstPrompt
                                    onSearchQuery(firstPrompt)
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("voice_test_button")
                            ) {
                                OretmIcons.Search(size = 17.dp, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Искать: «${prompts.firstOrNull() ?: "ORETM"}»",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws pulsing 3D concentric blue/cyan/violet wave rings and symmetric live equalizer bars
 * around the central microphone orb.
 */
@Composable
private fun GeminiVoiceOrbBackdrop(
    isActive: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "gemini_voice_waves")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_breathe"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val effectiveAmp = if (isActive) amplitude.coerceIn(0.25f, 1f) else 0.30f

        // Outer ambient volumetric glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.34f * effectiveAmp),
                    Color(0xFF6366F1).copy(alpha = 0.22f * effectiveAmp),
                    Color(0xFFA855F7).copy(alpha = 0.10f * effectiveAmp),
                    Color.Transparent
                ),
                center = center,
                radius = 78.dp.toPx() * breathe
            ),
            radius = 78.dp.toPx() * breathe,
            center = center
        )

        // 3 shimmering pulsing 3D rings (cyan, blue, violet)
        val ringColors = listOf(
            Color(0xFF38BDF8),
            Color(0xFF3B82F6),
            Color(0xFFA855F7)
        )
        ringColors.forEachIndexed { idx, color ->
            val t = ((phase / (2f * PI.toFloat())) + idx / 3f) % 1f
            val baseR = 40.dp.toPx() + t * (40.dp.toPx() * (0.75f + 0.45f * effectiveAmp))
            val ringAlpha = (1f - t) * (if (isActive) 0.72f else 0.40f)
            drawCircle(
                color = color.copy(alpha = ringAlpha),
                radius = baseR,
                center = center,
                style = Stroke(width = (2.6f - t * 1.4f).dp.toPx())
            )
        }

        // Symmetric live equalizer bars flanking the mic orb
        val barCountPerSide = 9
        val barWidth = 4.dp.toPx()
        val gap = 7.dp.toPx()
        val orbGap = 52.dp.toPx()
        val barBrush = Brush.verticalGradient(
            listOf(
                Color(0xFF38BDF8),
                Color(0xFF6366F1),
                Color(0xFFA855F7)
            )
        )
        for (i in 0 until barCountPerSide) {
            val wave = sin(phase * 2.2f - i * 0.55f).toFloat() * 0.5f + 0.5f
            val taper = 1f - (i.toFloat() / barCountPerSide) * 0.62f
            val barH = (8f + wave * (46f * effectiveAmp) * taper).dp.toPx()
            val topY = cy - barH / 2f
            val leftX = cx - orbGap - i * gap - barWidth
            val rightX = cx + orbGap + i * gap
            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(leftX, topY),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f),
                alpha = if (isActive) 0.92f * taper + 0.15f else 0.42f * taper + 0.1f
            )
            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(rightX, topY),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f),
                alpha = if (isActive) 0.92f * taper + 0.15f else 0.42f * taper + 0.1f
            )
        }
    }
}
