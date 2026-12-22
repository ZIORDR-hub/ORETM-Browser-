package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguageOption
import com.example.data.model.SearchEngine
import com.example.data.network.LensAnalysisState
import com.example.data.network.LensSearchService
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.google.mlkit.common.MlKit
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

@Composable
fun LensScannerScreen(
    searchEngine: SearchEngine,
    translateTargetLang: AppLanguageOption,
    initialImageUri: Uri? = null,
    onConsumeInitialImage: () -> Unit = {},
    onSearchQuery: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var activeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var activeDisplayName by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var isSearchingMatches by remember { mutableStateOf(false) }
    var statusLabel by remember { mutableStateOf("Выберите фото, сделайте снимок или сдвиньте рамку") }
    var analysis by remember { mutableStateOf(LensAnalysisState()) }
    var queryInput by remember { mutableStateOf("") }

    // Normalized crop box [0f..1f]
    var cropLeft by remember { mutableFloatStateOf(0.08f) }
    var cropTop by remember { mutableFloatStateOf(0.10f) }
    var cropRight by remember { mutableFloatStateOf(0.92f) }
    var cropBottom by remember { mutableFloatStateOf(0.90f) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun fetchVisualMatches(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        queryInput = clean
        scope.launch {
            isSearchingMatches = true
            val found = LensSearchService.searchMatches(
                query = clean,
                langCode = translateTargetLang.code
            )
            analysis = analysis.copy(
                activeQuery = clean,
                summaryTitle = found.summaryTitle,
                summaryDescription = found.summaryDescription,
                summaryUrl = found.summaryUrl,
                summarySourceLabel = found.summarySourceLabel,
                matches = found.items
            )
            isSearchingMatches = false
        }
    }

    fun runFullLensAnalysis(bitmap: Bitmap, fileName: String?) {
        scope.launch {
            isScanning = true
            statusLabel = "Анализ изображения, текста (OCR) и цветовой палитры..."
            val (ocrText, dominantColors, fileKeywords) = withContext(Dispatchers.Default) {
                val cropped = cropBitmapNormalized(bitmap, cropLeft, cropTop, cropRight, cropBottom)
                val ocr = recognizeTextWithMlKit(context, cropped)
                val colors = LensSearchService.analyzeDominantColors(cropped)
                val kw = LensSearchService.extractKeywordsFromFilename(fileName)
                Triple(ocr, colors, kw)
            }
            val inferred = LensSearchService.buildSmartLensQuery(
                ocrText = ocrText,
                fileKeywords = fileKeywords,
                dominantColors = dominantColors
            )
            analysis = analysis.copy(
                ocrText = ocrText,
                fileKeywords = fileKeywords,
                dominantColors = dominantColors,
                activeQuery = inferred
            )
            queryInput = inferred
            isScanning = false
            statusLabel = when {
                ocrText.isNotBlank() -> "Текст распознан (${ocrText.lines().size} стр.) • Ищем совпадения..."
                fileKeywords.isNotEmpty() -> "Определены метки файла • Ищем похожие материалы..."
                else -> "Анализ палитры завершён • Ищем совпадения в Wikimedia..."
            }
            fetchVisualMatches(inferred)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val (bmp, name) = withContext(Dispatchers.IO) {
                    decodeSampledBitmapFromUri(context, uri) to LensSearchService.resolveDisplayName(context, uri)
                }
                if (bmp != null) {
                    activeBitmap = bmp
                    activeDisplayName = name
                    cropLeft = 0.08f; cropTop = 0.10f; cropRight = 0.92f; cropBottom = 0.90f
                    runFullLensAnalysis(bmp, name)
                } else {
                    onShowMessage("Не удалось открыть выбранное фото")
                }
            }
        }
    }

    val cameraPreviewFallback = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { previewBmp ->
        if (previewBmp != null) {
            activeBitmap = previewBmp
            activeDisplayName = "camera_capture"
            cropLeft = 0.08f; cropTop = 0.10f; cropRight = 0.92f; cropBottom = 0.90f
            runFullLensAnalysis(previewBmp, null)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { decodeSampledBitmapFromUri(context, uri) }
                if (bmp != null) {
                    activeBitmap = bmp
                    activeDisplayName = "camera_capture"
                    cropLeft = 0.08f; cropTop = 0.10f; cropRight = 0.92f; cropBottom = 0.90f
                    runFullLensAnalysis(bmp, null)
                }
            }
        }
    }

    val launchCameraCapture: () -> Unit = {
        runCatching {
            val dir = File(context.cacheDir, "lens_captures").apply { mkdirs() }
            val photoFile = File(dir, "lens_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }.onFailure {
            runCatching { cameraPreviewFallback.launch(null) }
                .onFailure { onShowMessage("Камера недоступна на этом устройстве") }
        }
    }

    LaunchedEffect(initialImageUri) {
        if (initialImageUri != null) {
            val (bmp, name) = withContext(Dispatchers.IO) {
                decodeSampledBitmapFromUri(context, initialImageUri) to
                    LensSearchService.resolveDisplayName(context, initialImageUri)
            }
            onConsumeInitialImage()
            if (bmp != null) {
                activeBitmap = bmp
                activeDisplayName = name
                cropLeft = 0.08f; cropTop = 0.10f; cropRight = 0.92f; cropBottom = 0.90f
                runFullLensAnalysis(bmp, name)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (activeBitmap == null && initialImageUri == null) {
            val demo = withContext(Dispatchers.Default) { createSampleLensBitmap() }
            activeBitmap = demo
            activeDisplayName = "Freiberg_Saxony_Landmark.jpg"
            runFullLensAnalysis(demo, activeDisplayName)
        }
    }

    val transition = rememberInfiniteTransition(label = "lens_scan_fx")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lens_pulse"
    )
    val scanLineProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lens_scan_line"
    )

    val matchRows = remember(analysis.matches) { analysis.matches.chunked(2) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF070C18), Color(0xFF0B1326), Color(0xFF080D1B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lens_back_button")
                    ) {
                        OretmIcons.ArrowBack(size = 22.dp, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    OretmMenuIcons.LensCamera(size = 24.dp, tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ORETM Объектив",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Галерея, Камера, OCR и поиск совпадений",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                if (isScanning || isSearchingMatches) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = Color(0xFF38BDF8)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Capture / Gallery Buttons
                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = launchCameraCapture,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2563EB),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("lens_camera_button")
                        ) {
                            OretmMenuIcons.CameraIcon(size = 19.dp, tint = Color.White)
                            Spacer(modifier = Modifier.width(7.dp))
                            Text("Сделать фото")
                        }
                        FilledTonalButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("lens_gallery_button")
                        ) {
                            OretmMenuIcons.GalleryIcon(size = 19.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(7.dp))
                            Text("Из Галереи")
                        }
                    }
                }

                // Interactive Crop Viewfinder with Google Lens Scanning Light Grid
                item {
                    val bmp = activeBitmap
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF060B16),
                        border = BorderStroke(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF38BDF8).copy(alpha = 0.55f),
                                    Color(0xFF6366F1).copy(alpha = 0.45f)
                                )
                            )
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onSizeChanged { previewSize = it }
                                .pointerInput(bmp) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            if (previewSize.width > 0 && previewSize.height > 0) {
                                                val dx = dragAmount.x / previewSize.width.toFloat()
                                                val dy = dragAmount.y / previewSize.height.toFloat()
                                                val w = cropRight - cropLeft
                                                val h = cropBottom - cropTop
                                                val nextL = (cropLeft + dx).coerceIn(0.02f, 0.98f - w)
                                                val nextT = (cropTop + dy).coerceIn(0.02f, 0.98f - h)
                                                cropLeft = nextL
                                                cropRight = nextL + w
                                                cropTop = nextT
                                                cropBottom = nextT + h
                                            }
                                        },
                                        onDragEnd = {
                                            bmp?.let { runFullLensAnalysis(it, activeDisplayName) }
                                        }
                                    )
                                }
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Изображение для ORETM Объектива",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Dim Mask + Sweeping Optical Grid + Shimmering Beacon Dots + Corner Brackets
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val l = cropLeft * w
                                val t = cropTop * h
                                val r = cropRight * w
                                val b = cropBottom * h
                                val cropW = r - l
                                val cropH = b - t

                                val dim = Color.Black.copy(alpha = 0.46f)
                                drawRect(dim, Offset.Zero, Size(w, t))
                                drawRect(dim, Offset(0f, b), Size(w, h - b))
                                drawRect(dim, Offset(0f, t), Size(l, cropH))
                                drawRect(dim, Offset(r, t), Size(w - r, cropH))

                                // Subtle optical scan grid inside crop box
                                val gridAlpha = if (isScanning || isSearchingMatches) 0.28f else 0.10f
                                val gridCols = 6
                                val gridRows = 5
                                for (i in 1 until gridCols) {
                                    val gx = l + cropW * (i.toFloat() / gridCols)
                                    drawLine(Color(0xFF38BDF8).copy(alpha = gridAlpha), Offset(gx, t), Offset(gx, b), 0.9.dp.toPx())
                                }
                                for (j in 1 until gridRows) {
                                    val gy = t + cropH * (j.toFloat() / gridRows)
                                    drawLine(Color(0xFF38BDF8).copy(alpha = gridAlpha), Offset(l, gy), Offset(r, gy), 0.9.dp.toPx())
                                }

                                // Sweeping glowing scan beam (Google Lens style)
                                val beamY = t + cropH * scanLineProgress
                                val beamH = (cropH * 0.22f).coerceAtLeast(24.dp.toPx())
                                val beamTop = (beamY - beamH / 2f).coerceIn(t, b)
                                val beamBottom = (beamY + beamH / 2f).coerceIn(t, b)
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF38BDF8).copy(alpha = if (isScanning || isSearchingMatches) 0.34f else 0.14f),
                                            Color(0xFF818CF8).copy(alpha = if (isScanning || isSearchingMatches) 0.30f else 0.12f),
                                            Color.Transparent
                                        ),
                                        startY = beamTop,
                                        endY = beamBottom
                                    ),
                                    topLeft = Offset(l, beamTop),
                                    size = Size(cropW, (beamBottom - beamTop).coerceAtLeast(1f))
                                )
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color(0xFF7DD3FC), Color(0xFFC084FC), Color.Transparent)
                                    ),
                                    start = Offset(l + 8.dp.toPx(), beamY),
                                    end = Offset(r - 8.dp.toPx(), beamY),
                                    strokeWidth = if (isScanning || isSearchingMatches) 2.2.dp.toPx() else 1.1.dp.toPx()
                                )

                                // Glowing focus beacon dots
                                val dotOffsets = listOf(
                                    0.18f to 0.26f, 0.48f to 0.30f, 0.78f to 0.24f,
                                    0.28f to 0.56f, 0.62f to 0.58f, 0.82f to 0.76f,
                                    0.22f to 0.78f, 0.52f to 0.82f
                                )
                                val dotColors = listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC))
                                dotOffsets.forEachIndexed { idx, (nx, ny) ->
                                    val px = l + cropW * nx
                                    val py = t + cropH * ny
                                    val localAlpha = if (idx % 2 == 0) pulse else (1.45f - pulse).coerceIn(0.35f, 1f)
                                    val dc = dotColors[idx % dotColors.size]
                                    drawCircle(dc.copy(alpha = 0.30f * localAlpha), 11.dp.toPx(), Offset(px, py))
                                    drawCircle(Color.White.copy(alpha = 0.94f * localAlpha), 3.4.dp.toPx(), Offset(px, py))
                                }

                                // Crisp rounded corner brackets
                                val cornerLen = 26.dp.toPx()
                                val rad = 12.dp.toPx()
                                val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                                val corners = Path().apply {
                                    moveTo(l, t + cornerLen); lineTo(l, t + rad)
                                    quadraticTo(l, t, l + rad, t); lineTo(l + cornerLen, t)

                                    moveTo(r - cornerLen, t); lineTo(r - rad, t)
                                    quadraticTo(r, t, r, t + rad); lineTo(r, t + cornerLen)

                                    moveTo(r, b - cornerLen); lineTo(r, b - rad)
                                    quadraticTo(r, b, r - rad, b); lineTo(r - cornerLen, b)

                                    moveTo(l + cornerLen, b); lineTo(l + rad, b)
                                    quadraticTo(l, b, l, b - rad); lineTo(l, b - cornerLen)
                                }
                                drawPath(corners, Color.White, style = stroke)
                            }
                        }
                    }
                }

                // Crop hint & rescan button
                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Сдвиньте рамку для анализа области",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                cropLeft = 0.06f; cropTop = 0.08f; cropRight = 0.94f; cropBottom = 0.92f
                                activeBitmap?.let { runFullLensAnalysis(it, activeDisplayName) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            OretmIcons.Refresh(size = 16.dp, tint = Color(0xFF7DD3FC))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Сканировать", color = Color(0xFFE0F2FE))
                        }
                    }
                }

                // Extracted Text (OCR) Card with Copy / Translate / Search
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0E1628).copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OretmRichIcons.ToolIconBadge(
                                    kind = com.example.ui.icons.RichToolKind.TRANSLATE,
                                    size = 34.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Текст с фото (OCR)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            if (analysis.ocrText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.06f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = analysis.ocrText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFE2E8F0),
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(analysis.ocrText))
                                            onShowMessage("Текст с фото скопирован")
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0EA5E9),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("lens_copy_text_button")
                                    ) {
                                        Text("Скопировать текст")
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            val compactQuery = analysis.ocrText.lines()
                                                .joinToString(" ")
                                                .trim()
                                                .take(180)
                                            onSearchQuery(compactQuery)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("lens_search_text_button")
                                    ) {
                                        Text("В ${searchEngine.shortCode}")
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val encoded = Uri.encode(analysis.ocrText.take(400))
                                        val trUrl = "https://translate.google.com/?sl=auto&tl=${translateTargetLang.code}&text=$encoded&op=translate"
                                        onSearchQuery(trUrl)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("lens_translate_text_button")
                                ) {
                                    OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color(0xFF7DD3FC))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Перевести на ${translateTargetLang.displayName}", color = Color(0xFFE0F2FE))
                                }
                            } else {
                                Text(
                                    text = "Текст в рамке не обнаружен — анализируем цвета, имя файла и визуальные совпадения ниже.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }

                // Editable Query + Color Palette + Filename Keywords Card
                item {
                    LensQueryAndColorsCard(
                        queryText = queryInput,
                        onQueryChange = { queryInput = it },
                        onRunSearch = { q -> fetchVisualMatches(q) },
                        dominantColors = analysis.dominantColors,
                        fileKeywords = analysis.fileKeywords,
                        isSearchingMatches = isSearchingMatches
                    )
                }

                // Wikipedia Object Summary Card
                if (analysis.summaryDescription.isNotBlank() && analysis.summaryUrl.isNotBlank()) {
                    item {
                        LensSummaryCard(
                            title = analysis.summaryTitle,
                            description = analysis.summaryDescription,
                            sourceLabel = analysis.summarySourceLabel,
                            sourceUrl = analysis.summaryUrl,
                            onOpenUrl = onSearchQuery
                        )
                    }
                }

                // Matching Images Header
                if (matchRows.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Похожие изображения и источники (${analysis.matches.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    items(matchRows) { pair ->
                        Row(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                LensMatchGridCard(
                                    item = item,
                                    onOpenUrl = onSearchQuery,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else if (!isSearchingMatches && !isScanning && analysis.activeQuery.isNotBlank()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF0E1628).copy(alpha = 0.72f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "По запросу «${analysis.activeQuery}» совпадений не найдено.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                                Button(
                                    onClick = { onSearchQuery(analysis.activeQuery) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Искать «${analysis.activeQuery}» в ${searchEngine.shortCode}")
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

private fun cropBitmapNormalized(
    src: Bitmap,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float
): Bitmap {
    val x = (left * src.width).toInt().coerceIn(0, (src.width - 2).coerceAtLeast(0))
    val y = (top * src.height).toInt().coerceIn(0, (src.height - 2).coerceAtLeast(0))
    val w = ((right - left) * src.width).toInt().coerceIn(1, src.width - x)
    val h = ((bottom - top) * src.height).toInt().coerceIn(1, src.height - y)
    return Bitmap.createBitmap(src, x, y, w, h)
}

private suspend fun recognizeTextWithMlKit(context: Context, bitmap: Bitmap): String =
    suspendCancellableCoroutine { cont ->
        try {
            runCatching { MlKit.initialize(context.applicationContext) }
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    runCatching { recognizer.close() }
                    if (cont.isActive) cont.resume(visionText.text.trim())
                }
                .addOnFailureListener {
                    runCatching { recognizer.close() }
                    if (cont.isActive) cont.resume("")
                }
        } catch (_: Throwable) {
            if (cont.isActive) cont.resume("")
        }
    }

private fun decodeSampledBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
        var sample = 1
        while (opts.outWidth / sample > 1440 || opts.outHeight / sample > 1440) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }.getOrNull()
}

private fun createSampleLensBitmap(): Bitmap {
    val bmp = Bitmap.createBitmap(960, 720, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    val bgPaint = Paint().apply { color = android.graphics.Color.rgb(16, 30, 58) }
    canvas.drawRect(0f, 0f, 960f, 720f, bgPaint)

    val cardPaint = Paint().apply {
        color = android.graphics.Color.rgb(248, 250, 252)
        isAntiAlias = true
    }
    canvas.drawRoundRect(RectF(80f, 90f, 880f, 630f), 36f, 36f, cardPaint)

    val accentPaint = Paint().apply {
        color = android.graphics.Color.rgb(26, 115, 232)
        isAntiAlias = true
        textSize = 46f
        isFakeBoldText = true
    }
    canvas.drawText("Freiberg Saxony", 140f, 210f, accentPaint)

    val bodyPaint = Paint().apply {
        color = android.graphics.Color.rgb(30, 41, 59)
        isAntiAlias = true
        textSize = 36f
    }
    canvas.drawText("TU Bergakademie Freiberg", 140f, 305f, bodyPaint)
    canvas.drawText("Mineralogy & Architecture", 140f, 380f, bodyPaint)
    canvas.drawText("Germany 09599", 140f, 455f, bodyPaint)

    val subPaint = Paint().apply {
        color = android.graphics.Color.rgb(71, 85, 105)
        isAntiAlias = true
        textSize = 27f
    }
    canvas.drawText("Загрузите фото из Галереи или Камеры для поиска совпадений", 120f, 550f, subPaint)
    return bmp
}
