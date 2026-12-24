package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserTab
import com.example.data.model.CookiePolicy
import com.example.data.model.PendingDangerousDownload
import com.example.data.network.AdBlockerEngine
import com.example.ui.components.OfflineErrorScreen
import com.example.ui.components.rememberIsOnline
import com.example.ui.icons.OretmIcons
import com.example.ui.theme.LocalOretmColors
import com.example.ui.viewmodel.WebViewCommand
import kotlinx.coroutines.flow.SharedFlow
import java.io.ByteArrayInputStream
import java.io.File

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewContainer(
    activeTab: BrowserTab,
    settings: BrowserSettings,
    exceptionDomains: Set<String>,
    commands: SharedFlow<WebViewCommand>,
    onPageStarted: (tabId: String, url: String) -> Unit,
    onProgressChanged: (tabId: String, progress: Int, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onPageFinished: (tabId: String, title: String, url: String, canGoBack: Boolean, canGoForward: Boolean, snippet: String?) -> Unit,
    onError: (tabId: String, description: String) -> Unit,
    onBlockedRequest: (tabId: String, domain: String, category: String, reason: String) -> Unit,
    onDangerousDownloadRequest: (PendingDangerousDownload) -> Unit = {},
    onFindResult: (activeMatchOrdinal: Int, numberOfMatches: Int) -> Unit,
    onDownloadStarted: (fileName: String, url: String, mimeType: String, sizeBytes: Long, status: String, path: String) -> Unit,
    onOpenReaderMode: () -> Unit,
    onOpenExternal: (String) -> Unit,
    onRetry: () -> Unit = {},
    onPlayOfflineGame: () -> Unit = {},
    onLongPressImage: (imageUrl: String, linkUrl: String?) -> Unit = { _, _ -> },
    onLongPressLink: (linkUrl: String, label: String) -> Unit = { _, _ -> },
    onLongPressPage: () -> Unit = {},
    onActiveWebViewChanged: (WebView?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val webViews = remember { mutableMapOf<String, WebView>() }
    val isOnline = rememberIsOnline()

    val latestSettings by rememberUpdatedState(settings)
    val latestExceptions by rememberUpdatedState(exceptionDomains)
    val latestTab by rememberUpdatedState(activeTab)
    val latestOnStarted by rememberUpdatedState(onPageStarted)
    val latestOnProgress by rememberUpdatedState(onProgressChanged)
    val latestOnFinished by rememberUpdatedState(onPageFinished)
    val latestOnError by rememberUpdatedState(onError)
    val latestOnBlocked by rememberUpdatedState(onBlockedRequest)
    val latestOnDangerousDownload by rememberUpdatedState(onDangerousDownloadRequest)
    val latestOnFindResult by rememberUpdatedState(onFindResult)
    val latestOnDownload by rememberUpdatedState(onDownloadStarted)
    val latestOnLongPressImage by rememberUpdatedState(onLongPressImage)
    val latestOnLongPressLink by rememberUpdatedState(onLongPressLink)
    val latestOnLongPressPage by rememberUpdatedState(onLongPressPage)
    val latestOnRetry by rememberUpdatedState(onRetry)

    LaunchedEffect(isOnline, activeTab.hasLoadError) {
        if (isOnline && activeTab.hasLoadError && activeTab.url.isNotBlank()) {
            latestOnRetry()
        }
    }

    LaunchedEffect(activeTab.id) {
        onActiveWebViewChanged(webViews[activeTab.id])
    }

    LaunchedEffect(commands) {
        commands.collect { cmd ->
            when (cmd) {
                is WebViewCommand.GoBack -> webViews[cmd.tabId]?.let { if (it.canGoBack()) it.goBack() }
                is WebViewCommand.GoForward -> webViews[cmd.tabId]?.let { if (it.canGoForward()) it.goForward() }
                is WebViewCommand.Reload -> {
                    val wv = webViews[cmd.tabId]
                    if (wv != null) {
                        applyRuntimeSettings(wv, latestSettings, latestTab)
                        if (cmd.bypassCache) {
                            wv.clearCache(false)
                        }
                        wv.reload()
                    }
                }
                is WebViewCommand.LoadUrl -> {
                    val wv = webViews[cmd.tabId]
                    if (wv != null) {
                        val headers = buildMap<String, String> {
                            if (latestSettings.doNotTrack) put("DNT", "1")
                            if (latestSettings.turboModeEnabled || latestSettings.dataSaverEnabled) put("Save-Data", "on")
                        }
                        wv.loadUrl(cmd.url, headers)
                    }
                }
                is WebViewCommand.FindAll -> webViews[cmd.tabId]?.findAllAsync(cmd.query)
                is WebViewCommand.FindNext -> webViews[cmd.tabId]?.findNext(cmd.forward)
                is WebViewCommand.ClearFind -> webViews[cmd.tabId]?.clearMatches()
                is WebViewCommand.SavePageHtml -> {
                    val wv = webViews[cmd.tabId]
                    if (wv != null) {
                        val safeTitle = cmd.title.replace(Regex("[^a-zA-Zа-яА-Я0-9_-]"), "_").take(32)
                            .ifBlank { "page" }
                        val fileName = "${safeTitle}_${System.currentTimeMillis() % 10000}.mht"
                        val outDir = File(wv.context.filesDir, "saved_pages").apply { mkdirs() }
                        val outFile = File(outDir, fileName)
                        wv.saveWebArchive(outFile.absolutePath, false) { path ->
                            val size = path?.let { File(it).length() } ?: 0L
                            latestOnDownload(
                                fileName,
                                cmd.url,
                                "multipart/related",
                                size,
                                "COMPLETED",
                                path ?: "${latestSettings.downloadFolderName}/$fileName"
                            )
                        }
                    }
                }
                is WebViewCommand.DisposeTab -> {
                    webViews.remove(cmd.tabId)?.apply {
                        stopLoading()
                        destroy()
                    }
                }
                is WebViewCommand.ClearSiteData -> {
                    if (cmd.clearCookies) {
                        CookieManager.getInstance().removeAllCookies(null)
                        CookieManager.getInstance().flush()
                        WebStorage.getInstance().deleteAllData()
                    }
                    if (cmd.clearCache) {
                        webViews.values.forEach { it.clearCache(true) }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViews.values.forEach {
                it.stopLoading()
                it.destroy()
            }
            webViews.clear()
        }
    }

    PullToRefreshBox(
        isRefreshing = settings.gesturePullToRefreshEnabled && activeTab.isLoading && !activeTab.hasLoadError,
        onRefresh = { if (settings.gesturePullToRefreshEnabled) onRetry() },
        modifier = modifier
            .fillMaxSize()
            .testTag("webview_pull_to_refresh")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                createConfiguredWebView(
                    context = ctx,
                    tab = activeTab,
                    settings = latestSettings,
                    onStarted = { url -> latestOnStarted(activeTab.id, url) },
                    onProgress = { p, back, fwd -> latestOnProgress(activeTab.id, p, back, fwd) },
                    onFinished = { title, url, back, fwd, snippet ->
                        latestOnFinished(activeTab.id, title, url, back, fwd, snippet)
                    },
                    onError = { desc -> latestOnError(activeTab.id, desc) },
                    onBlocked = { domain, category, reason -> latestOnBlocked(activeTab.id, domain, category, reason) },
                    onDangerousDownload = { pending -> latestOnDangerousDownload(pending) },
                    onFindResult = { active, total -> latestOnFindResult(active, total) },
                    onDownload = { name, url, mime, size, status, path ->
                        latestOnDownload(name, url, mime, size, status, path)
                    },
                    onLongPressImage = { imgUrl, linkUrl -> latestOnLongPressImage(imgUrl, linkUrl) },
                    onLongPressLink = { linkUrl, label -> latestOnLongPressLink(linkUrl, label) },
                    onLongPressPage = { latestOnLongPressPage() },
                    getSettings = { latestSettings },
                    getExceptions = { latestExceptions },
                    getTabUrl = { latestTab.url }
                ).also { wv ->
                    webViews[activeTab.id] = wv
                    onActiveWebViewChanged(wv)
                    if (activeTab.url.isNotBlank()) {
                        val headers = if (latestSettings.doNotTrack) mapOf("DNT" to "1", "Sec-GPC" to "1") else emptyMap()
                        wv.tag = activeTab.url
                        wv.loadUrl(activeTab.url, headers)
                    }
                }
            },
            update = { view ->
                val targetView = webViews[activeTab.id] ?: createConfiguredWebView(
                    context = view.context,
                    tab = activeTab,
                    settings = latestSettings,
                    onStarted = { url -> latestOnStarted(activeTab.id, url) },
                    onProgress = { p, back, fwd -> latestOnProgress(activeTab.id, p, back, fwd) },
                    onFinished = { title, url, back, fwd, snippet ->
                        latestOnFinished(activeTab.id, title, url, back, fwd, snippet)
                    },
                    onError = { desc -> latestOnError(activeTab.id, desc) },
                    onBlocked = { domain, category, reason -> latestOnBlocked(activeTab.id, domain, category, reason) },
                    onDangerousDownload = { pending -> latestOnDangerousDownload(pending) },
                    onFindResult = { active, total -> latestOnFindResult(active, total) },
                    onDownload = { name, url, mime, size, status, path ->
                        latestOnDownload(name, url, mime, size, status, path)
                    },
                    onLongPressImage = { imgUrl, linkUrl -> latestOnLongPressImage(imgUrl, linkUrl) },
                    onLongPressLink = { linkUrl, label -> latestOnLongPressLink(linkUrl, label) },
                    onLongPressPage = { latestOnLongPressPage() },
                    getSettings = { latestSettings },
                    getExceptions = { latestExceptions },
                    getTabUrl = { latestTab.url }
                ).also { created ->
                    webViews[activeTab.id] = created
                    onActiveWebViewChanged(created)
                    if (activeTab.url.isNotBlank()) {
                        val headers = if (latestSettings.doNotTrack) mapOf("DNT" to "1", "Sec-GPC" to "1") else emptyMap()
                        created.tag = activeTab.url
                        created.loadUrl(activeTab.url, headers)
                    }
                }

                onActiveWebViewChanged(targetView)
                applyRuntimeSettings(targetView, latestSettings, activeTab)
                val lastRequestedUrl = targetView.tag as? String
                if (activeTab.url.isNotBlank() && lastRequestedUrl != activeTab.url && targetView.url.isNullOrBlank()) {
                    val headers = if (latestSettings.doNotTrack) mapOf("DNT" to "1", "Sec-GPC" to "1") else emptyMap()
                    targetView.tag = activeTab.url
                    targetView.loadUrl(activeTab.url, headers)
                }
            }
        )

        if (activeTab.hasLoadError || !isOnline) {
            OfflineErrorScreen(onRetry = onRetry, onPlayOfflineGame = onPlayOfflineGame)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createConfiguredWebView(
    context: Context,
    tab: BrowserTab,
    settings: BrowserSettings,
    onStarted: (String) -> Unit,
    onProgress: (Int, Boolean, Boolean) -> Unit,
    onFinished: (String, String, Boolean, Boolean, String?) -> Unit,
    onError: (String) -> Unit,
    onBlocked: (domain: String, category: String, reason: String) -> Unit,
    onDangerousDownload: (PendingDangerousDownload) -> Unit,
    onFindResult: (Int, Int) -> Unit,
    onDownload: (String, String, String, Long, String, String) -> Unit,
    onLongPressImage: (String, String?) -> Unit,
    onLongPressLink: (String, String) -> Unit,
    onLongPressPage: () -> Unit,
    getSettings: () -> BrowserSettings,
    getExceptions: () -> Set<String>,
    getTabUrl: () -> String
): WebView {
    return WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
        }
        isVerticalScrollBarEnabled = true
        overScrollMode = android.view.View.OVER_SCROLL_IF_CONTENT_SCROLLS
        applyRuntimeSettings(this, settings, tab)

        if (tab.isIncognito) {
            this.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            this.settings.saveFormData = false
        }

        setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            onFindResult(activeMatchOrdinal, numberOfMatches)
        }

        isLongClickable = true
        setOnLongClickListener {
            val result = hitTestResult
            val extra = result.extra.orEmpty()
            when (result.type) {
                WebView.HitTestResult.IMAGE_TYPE -> {
                    if (extra.isNotBlank()) {
                        com.example.ui.components.triggerHapticPulse15ms(context, this)
                        onLongPressImage(extra, null)
                        true
                    } else false
                }
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                    if (extra.isNotBlank()) {
                        com.example.ui.components.triggerHapticPulse15ms(context, this)
                        val handler = android.os.Handler(android.os.Looper.getMainLooper()) { msg ->
                            val href = msg.data?.getString("url")?.takeIf { it.isNotBlank() }
                            val src = msg.data?.getString("src")?.takeIf { it.isNotBlank() } ?: extra
                            onLongPressImage(src, href)
                            true
                        }
                        requestFocusNodeHref(android.os.Message.obtain(handler))
                        true
                    } else false
                }
                WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                    if (extra.isNotBlank()) {
                        com.example.ui.components.triggerHapticPulse15ms(context, this)
                        val handler = android.os.Handler(android.os.Looper.getMainLooper()) { msg ->
                            val href = msg.data?.getString("url")?.takeIf { it.isNotBlank() } ?: extra
                            val title = msg.data?.getString("title").orEmpty()
                            onLongPressLink(href, title)
                            true
                        }
                        requestFocusNodeHref(android.os.Message.obtain(handler))
                        true
                    } else false
                }
                WebView.HitTestResult.EDIT_TEXT_TYPE -> false
                else -> {
                    com.example.ui.components.triggerHapticPulse15ms(context, this)
                    onLongPressPage()
                    true
                }
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                onProgress(newProgress, view.canGoBack(), view.canGoForward())
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String,
                callback: GeolocationPermissions.Callback
            ) {
                callback(origin, getSettings().siteLocationAllowed, false)
            }

            override fun onPermissionRequest(request: PermissionRequest) {
                val cur = getSettings()
                val allowed = request.resources.all { res ->
                    when (res) {
                        PermissionRequest.RESOURCE_VIDEO_CAPTURE -> cur.siteCameraAllowed
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE -> cur.siteMicAllowed
                        else -> false
                    }
                }
                if (allowed) request.grant(request.resources) else request.deny()
            }
        }

        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                onStarted(url)
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val cur = getSettings()
                val reqUrl = request.url.toString()
                val pageHost = runCatching { Uri.parse(getTabUrl()).host?.lowercase() }.getOrNull()
                val decision = AdBlockerEngine.evaluateRequest(
                    requestUrl = reqUrl,
                    pageHost = pageHost,
                    settings = cur,
                    exceptionDomains = getExceptions()
                )
                if (decision.blocked) {
                    onBlocked(decision.domain, decision.category, decision.reason)
                    return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val rawUrl = request.url.toString()
                val cur = getSettings()
                val threat = AdBlockerEngine.checkNavigationThreat(rawUrl, cur)
                if (threat.blocked) {
                    onBlocked(threat.domain, threat.category, threat.reason)
                    onError("${threat.category}: ${threat.reason}")
                    return true
                }
                if (cur.httpsOnlyMode && rawUrl.startsWith("http://", ignoreCase = true)) {
                    val upgraded = "https://" + rawUrl.removePrefix("http://").removePrefix("HTTP://")
                    view.loadUrl(upgraded)
                    return true
                }
                if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)))
                    }
                    return true
                }
                return false
            }

            override fun onPageFinished(view: WebView, url: String) {
                val cur = getSettings()
                if (!cur.blockJavaScript) {
                    if (cur.forceDarkWebsites) {
                        view.evaluateJavascript(
                            """
                            (function() {
                                if (!document.getElementById('oretm-dark-style')) {
                                    var style = document.createElement('style');
                                    style.id = 'oretm-dark-style';
                                    style.innerHTML = 'html { filter: invert(0.92) hue-rotate(180deg); background: #0b0e14 !important; } img, video, picture, canvas { filter: invert(1) hue-rotate(180deg); }';
                                    document.head.appendChild(style);
                                }
                            })();
                            """.trimIndent(),
                            null
                        )
                    } else {
                        view.evaluateJavascript(
                            "(function(){var el=document.getElementById('oretm-dark-style');if(el)el.remove();})();",
                            null
                        )
                    }
                    if (cur.forceEnableZoom) {
                        view.evaluateJavascript(
                            """
                            (function() {
                                var m = document.querySelector('meta[name=viewport]');
                                if (m) {
                                    var c = m.getAttribute('content') || '';
                                    c = c.replace(/user-scalable\s*=\s*no/gi, 'user-scalable=yes')
                                         .replace(/maximum-scale\s*=\s*[0-9.]+/gi, 'maximum-scale=5.0');
                                    m.setAttribute('content', c);
                                }
                            })();
                            """.trimIndent(),
                            null
                        )
                    }
                    if (cur.blockWebRtcLeaks) {
                        view.evaluateJavascript(
                            """
                            (function() {
                                try {
                                    window.RTCPeerConnection = undefined;
                                    window.webkitRTCPeerConnection = undefined;
                                    window.mozRTCPeerConnection = undefined;
                                } catch(e) {}
                            })();
                            """.trimIndent(),
                            null
                        )
                    }
                    if (cur.antiFingerprinting) {
                        view.evaluateJavascript(
                            """
                            (function() {
                                try {
                                    Object.defineProperty(navigator, 'hardwareConcurrency', { get: function() { return 4; } });
                                    Object.defineProperty(navigator, 'deviceMemory', { get: function() { return 4; } });
                                    var origToDataURL = HTMLCanvasElement.prototype.toDataURL;
                                    HTMLCanvasElement.prototype.toDataURL = function() {
                                        try { return origToDataURL.apply(this, arguments); } catch(e) { return ''; }
                                    };
                                } catch(e) {}
                            })();
                            """.trimIndent(),
                            null
                        )
                    }
                    view.evaluateJavascript(
                        "(document.body && document.body.innerText) ? document.body.innerText.slice(0, 1200) : ''",
                        { raw ->
                            val cleaned = raw
                                ?.removeSurrounding("\"")
                                ?.replace("\\n", " ")
                                ?.replace("\\\"", "\"")
                                ?.trim()
                            onFinished(view.title.orEmpty(), url, view.canGoBack(), view.canGoForward(), cleaned)
                        }
                    )
                } else {
                    onFinished(view.title.orEmpty(), url, view.canGoBack(), view.canGoForward(), null)
                }
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) {
                    onError(error.description?.toString() ?: "Ошибка загрузки страницы")
                }
            }

            override fun onRenderProcessGone(
                view: WebView,
                detail: android.webkit.RenderProcessGoneDetail
            ): Boolean {
                onError("Процесс вкладки перезапущен для стабильности браузера. Нажмите «Повторить».")
                return true
            }
        }

        setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
            val fileName = android.webkit.URLUtil.guessFileName(url, contentDisposition, mimetype)
            val cur = getSettings()
            if (cur.blockDangerousDownloads && AdBlockerEngine.isDangerousFileDownload(fileName, url)) {
                val host = AdBlockerEngine.extractHost(url).ifBlank { "download" }
                onBlocked(host, "Опасный файл", "Автозагрузка заблокирована: $fileName")
                onDangerousDownload(
                    PendingDangerousDownload(
                        url = url,
                        fileName = fileName,
                        mimeType = mimetype ?: "application/octet-stream",
                        contentLength = contentLength.coerceAtLeast(0L),
                        userAgent = userAgent,
                        contentDisposition = contentDisposition
                    )
                )
                return@setDownloadListener
            }
            val folder = cur.downloadFolderName
            runCatching {
                val dmRequest = DownloadManager.Request(Uri.parse(url)).apply {
                    setTitle(fileName)
                    setDescription("ORETM Browser")
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "ORETM/$fileName")
                    addRequestHeader("User-Agent", userAgent)
                }
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(dmRequest)
            }
            onDownload(
                fileName,
                url,
                mimetype ?: "application/octet-stream",
                contentLength.coerceAtLeast(0L),
                "COMPLETED",
                "$folder/$fileName"
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun applyRuntimeSettings(webView: WebView, settings: BrowserSettings, tab: BrowserTab) {
    val cookieMgr = CookieManager.getInstance()
    when (settings.cookiePolicy) {
        CookiePolicy.ALLOW_ALL -> {
            cookieMgr.setAcceptCookie(true)
            cookieMgr.setAcceptThirdPartyCookies(webView, true)
        }
        CookiePolicy.BLOCK_THIRD_PARTY -> {
            cookieMgr.setAcceptCookie(true)
            cookieMgr.setAcceptThirdPartyCookies(webView, false)
        }
        CookiePolicy.BLOCK_ALL -> {
            cookieMgr.setAcceptCookie(false)
            cookieMgr.setAcceptThirdPartyCookies(webView, false)
        }
    }

    webView.settings.apply {
        javaScriptEnabled = !settings.blockJavaScript
        domStorageEnabled = !settings.blockJavaScript
        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
        textZoom = settings.textZoomPercent
        userAgentString = if (tab.isDesktopMode) DESKTOP_USER_AGENT else null
        javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
        setSupportMultipleWindows(!settings.blockPopups)
        loadsImagesAutomatically = !settings.dataSaverEnabled
        mediaPlaybackRequiresUserGesture = false
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        databaseEnabled = !settings.blockJavaScript
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            safeBrowsingEnabled = settings.blockDangerousSites
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isAlgorithmicDarkeningAllowed = settings.forceDarkWebsites
        }
        cacheMode = when {
            tab.isIncognito -> WebSettings.LOAD_NO_CACHE
            settings.turboModeEnabled -> WebSettings.LOAD_CACHE_ELSE_NETWORK
            else -> WebSettings.LOAD_DEFAULT
        }
    }
    if (!settings.blockJavaScript) {
        if (settings.forceDarkWebsites) {
            webView.evaluateJavascript(
                "(function(){if(!document.getElementById('oretm-dark-style')&&document.head){var s=document.createElement('style');s.id='oretm-dark-style';s.innerHTML='html{filter:invert(0.92) hue-rotate(180deg);background:#0b0e14 !important;}img,video,picture,canvas{filter:invert(1) hue-rotate(180deg);}';document.head.appendChild(s);}})();",
                null
            )
        } else {
            webView.evaluateJavascript(
                "(function(){var el=document.getElementById('oretm-dark-style');if(el)el.remove();})();",
                null
            )
        }
    }
}
