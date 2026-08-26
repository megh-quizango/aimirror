package com.screenmirror.remotetv.smartremotecontrol.presentation.browser


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.media.MediaControlActivity

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import kotlinx.coroutines.launch

//private const val TAG = "YTExtractor"

class YoutubeBrowserActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }

        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                YoutubeBrowserScreen(onBackClick = { performBackPress() })
            }
        }
    }
}

// ─── Data classes ─────────────────────────────────────────────────────────────

data class VideoStream(
    val qualityLabel: String,
    val url: String,
    val height: Int,
    val isMuxed: Boolean
)

// ─── YouTube Desktop Page Extractor ───────────────────────────────────────────

/**
 * Extracts video ID from a YouTube URL.
 */
private fun extractVideoId(url: String): String? {
    val patterns = listOf(
        Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
        Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Regex("/shorts/([a-zA-Z0-9_-]{11})")
    )
    for (p in patterns) {
        val m = p.find(url)
        if (m != null) return m.groupValues[1]
    }
    return null
}

/**
 * Fetches the desktop YouTube page HTML and extracts ytInitialPlayerResponse.
 * Then parses stream URLs from it — handling both direct URLs and signatureCipher.
 */
//suspend fun extractStreamsFromDesktopPage(videoId: String): List<VideoStream> =
//    withContext(Dispatchers.IO) {
//        val results = mutableListOf<VideoStream>()
//
//        try {
//            // ── Step 1: Download the desktop YouTube page ──────────────────────
//            val pageUrl = "https://www.youtube.com/watch?v=$videoId"
//            Log.d(TAG, "Fetching desktop page: $pageUrl")
//
//            val conn = URL(pageUrl).openConnection() as HttpURLConnection
//            conn.setRequestProperty(
//                "User-Agent",
//                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
//                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
//                        "Chrome/126.0.0.0 Safari/537.36"
//            )
//            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
//            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml")
//            // Bypass EU consent screen
//            conn.setRequestProperty("Cookie", "CONSENT=PENDING+987; SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVuIAEaBgiA_LyaBg")
//            conn.instanceFollowRedirects = true
//            conn.connectTimeout = 15000
//            conn.readTimeout = 15000
//
//            val responseCode = conn.responseCode
//            Log.d(TAG, "Page response code: $responseCode")
//
//            if (responseCode != 200) {
//                Log.e(TAG, "Failed to fetch page: HTTP $responseCode")
//                return@withContext emptyList()
//            }
//
//            val html = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
//            Log.d(TAG, "Page HTML length: ${html.length}")
//
//            // ── Step 2: Extract ytInitialPlayerResponse ────────────────────────
//            val prJson = extractBracedJson(html, "ytInitialPlayerResponse")
//            if (prJson == null) {
//                Log.e(TAG, "Could not find ytInitialPlayerResponse in page")
//                // Try alternate var name
//                val prJson2 = extractBracedJson(html, "var ytInitialPlayerResponse")
//                if (prJson2 == null) {
//                    Log.e(TAG, "Could not find any player response")
//                    return@withContext emptyList()
//                }
//            }
//
//            val playerResponse = JSONObject(prJson ?: return@withContext emptyList())
//
//            // Check playability
//            val status = playerResponse.optJSONObject("playabilityStatus")
//            val playStatus = status?.optString("status", "") ?: ""
//            Log.d(TAG, "Playability status: $playStatus")
//
//            if (playStatus != "OK") {
//                val reason = status?.optString("reason", "unknown")
//                Log.w(TAG, "Video not playable: $playStatus - $reason")
//                // Continue anyway — streamingData might still exist
//            }
//
//            val streamingData = playerResponse.optJSONObject("streamingData")
//            if (streamingData == null) {
//                Log.e(TAG, "No streamingData in player response")
//                return@withContext emptyList()
//            }
//
//            Log.d(TAG, "streamingData keys: ${streamingData.keys().asSequence().toList()}")
//
//            // ── Step 3: Find player.js URL for signature decryption ────────────
//            var decryptFn: ((String) -> String)? = null
//            val playerJsUrl = findPlayerJsUrl(html)
//            Log.d(TAG, "Player JS URL: $playerJsUrl")
//
//            // ── Step 4: Parse muxed formats (video + audio) ────────────────────
//            val formats = streamingData.optJSONArray("formats")
//            Log.d(TAG, "Muxed formats count: ${formats?.length() ?: 0}")
//
//            if (formats != null) {
//                for (i in 0 until formats.length()) {
//                    val f = formats.getJSONObject(i)
//                    val stream = parseFormat(f, true, playerJsUrl) { sig ->
//                        if (decryptFn == null && playerJsUrl != null) {
//                            decryptFn = buildDecryptFunction(playerJsUrl)
//                        }
//                        decryptFn?.invoke(sig)
//                    }
//                    if (stream != null) results.add(stream)
//                }
//            }
//
//            // ── Step 5: Parse adaptive formats (video only — fallback) ─────────
//            val adaptiveFormats = streamingData.optJSONArray("adaptiveFormats")
//            Log.d(TAG, "Adaptive formats count: ${adaptiveFormats?.length() ?: 0}")
//
//            if (adaptiveFormats != null) {
//                for (i in 0 until adaptiveFormats.length()) {
//                    val f = adaptiveFormats.getJSONObject(i)
//                    val mime = f.optString("mimeType", "")
//                    // Only include video/mp4 adaptive formats, skip audio-only
//                    if (!mime.startsWith("video/mp4")) continue
//
//                    val stream = parseFormat(f, false, playerJsUrl) { sig ->
//                        if (decryptFn == null && playerJsUrl != null) {
//                            decryptFn = buildDecryptFunction(playerJsUrl)
//                        }
//                        decryptFn?.invoke(sig)
//                    }
//                    if (stream != null) results.add(stream)
//                }
//            }
//
//        } catch (e: Exception) {
//            Log.e(TAG, "Extraction failed", e)
//        }
//
//        Log.d(TAG, "Total extracted streams: ${results.size}")
//        // Deduplicate by height, preferring muxed
//        results
//            .sortedWith(compareByDescending<VideoStream> { it.isMuxed }.thenByDescending { it.height })
//            .distinctBy { "${it.height}_${it.isMuxed}" }
//    }

/**
 * Parses a single format entry from streamingData.
 */
//private fun parseFormat(
//    f: JSONObject,
//    isMuxed: Boolean,
//    decryptSig: (String) -> String?
//): VideoStream? {
//    val mime = f.optString("mimeType", "")
//    if (!mime.contains("video/mp4")) return null
//
//    val quality = f.optString("qualityLabel", f.optString("quality", ""))
//    val height = f.optInt("height", 0)
//    var url = f.optString("url", "")
//
//    // Handle signatureCipher
//    if (url.isEmpty() && (f.has("signatureCipher") || f.has("cipher"))) {
//        val cipher = f.optString("signatureCipher", f.optString("cipher", ""))
//        url = decryptSignatureCipher(cipher, decryptSig) ?: ""
//    }
//
//    if (url.isEmpty() || height == 0) return null
//
//    // Strip range parameters so DLNA players get the continuous stream
//    url = stripRangeParam(url)
//
//    Log.d(TAG, "  Parsed: ${quality} ${height}p muxed=$isMuxed url=${url.take(80)}...")
//    return VideoStream(
//        qualityLabel = quality + if (!isMuxed) " (video only)" else "",
//        url = url,
//        height = height,
//        isMuxed = isMuxed
//    )
//}

// ─── Signature Cipher Decryption ──────────────────────────────────────────────

/**
 * Decrypts a signatureCipher string to produce the final stream URL.
 */
//private fun decryptSignatureCipher(
//    cipher: String,
//    decryptSig: (String) -> String?
//): String? {
//    try {
//        // Parse the signatureCipher query string
//        val params = cipher.split("&").associate { part ->
//            val eq = part.indexOf("=")
//            if (eq > 0) URLDecoder.decode(part.substring(0, eq), "UTF-8") to
//                    URLDecoder.decode(part.substring(eq + 1), "UTF-8")
//            else part to ""
//        }
//
//        val baseUrl = params["url"] ?: return null
//        val encryptedSig = params["s"] ?: return null
//        val sigParam = params["sp"] ?: "signature"
//
//        Log.d(TAG, "  Decrypting sig (${encryptedSig.length} chars), sp=$sigParam")
//
//        val decryptedSig = decryptSig(encryptedSig)
//        if (decryptedSig == null) {
//            Log.w(TAG, "  Signature decryption returned null")
//            return null
//        }
//
//        // Append the decrypted signature to the URL
//        val separator = if (baseUrl.contains("?")) "&" else "?"
//        return "$baseUrl${separator}${sigParam}=${java.net.URLEncoder.encode(decryptedSig, "UTF-8")}"
//    } catch (e: Exception) {
//        Log.e(TAG, "Failed to decrypt signatureCipher", e)
//        return null
//    }
//}

/**
 * Finds the player JavaScript URL from the YouTube page HTML.
 */
//private fun findPlayerJsUrl(html: String): String? {
//    // Pattern: /s/player/HASH/player_ias.vflset/LANG/base.js
//    val patterns = listOf(
//        Regex("""(/s/player/[a-zA-Z0-9]+/player_ias\.vflset/[a-zA-Z_]+/base\.js)"""),
//        Regex("""(/s/player/[a-zA-Z0-9]+/[a-zA-Z_]+/base\.js)"""),
//        Regex(""""jsUrl"\s*:\s*"([^"]*base\.js)""""),
//        Regex(""""PLAYER_JS_URL"\s*:\s*"([^"]*base\.js)"""")
//    )
//    for (p in patterns) {
//        val match = p.find(html)
//        if (match != null) {
//            var jsUrl = match.groupValues[1]
//            if (!jsUrl.startsWith("http")) {
//                jsUrl = "https://www.youtube.com$jsUrl"
//            }
//            return jsUrl
//        }
//    }
//    return null
//}
//
///**
// * Downloads the player JS and builds a signature decryption function.
// */
//private fun buildDecryptFunction(playerJsUrl: String): ((String) -> String)? {
//    try {
//        Log.d(TAG, "Downloading player JS: $playerJsUrl")
//        val conn = URL(playerJsUrl).openConnection() as HttpURLConnection
//        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
//        conn.connectTimeout = 10000
//        conn.readTimeout = 10000
//
//        val js = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
//        Log.d(TAG, "Player JS size: ${js.length}")
//
//        // Find the top-level decryption function.
//        // It looks like: var Xy=function(a){a=a.split("");Xy.abc(a,N);...;return a.join("")};
//        // Or: function Xy(a){a=a.split("");...;return a.join("")};
//
//        // Pattern to find the initial signature function
//        // YouTube typically has: {signaturedecoder}=function(a){a=a.split("");...return a.join("")}
//        val sigFuncPattern = Regex(
//            """(\w+)=function\(a\)\{a=a\.split\(""\);([\s\S]*?)return a\.join\(""\)\}"""
//        )
//        val sigMatch = sigFuncPattern.find(js)
//        if (sigMatch == null) {
//            Log.e(TAG, "Could not find signature decryption function")
//            return null
//        }
//
//        val funcBody = sigMatch.groupValues[2]
//        Log.d(TAG, "Found decrypt function body: ${funcBody.take(200)}")
//
//        // Parse the operations. Each line is like: Xy.ab(a,N) or Xy.cd(a)
//        // Find the helper object name
//        val helperObjPattern = Regex("""(\w+)\.(\w+)\(a,?(\d*)\)""")
//        val ops = mutableListOf<Triple<String, String, Int>>() // (objectName, methodName, arg)
//
//        var helperObjName: String? = null
//        for (line in funcBody.split(";")) {
//            val opMatch = helperObjPattern.find(line.trim()) ?: continue
//            helperObjName = opMatch.groupValues[1]
//            val method = opMatch.groupValues[2]
//            val arg = opMatch.groupValues[3].toIntOrNull() ?: 0
//            ops.add(Triple(helperObjName, method, arg))
//        }
//
//        if (helperObjName == null || ops.isEmpty()) {
//            Log.e(TAG, "Could not parse operations from decrypt function")
//            return null
//        }
//
//        Log.d(TAG, "Helper object: $helperObjName, operations: ${ops.size}")
//
//        // Find the helper object definition to map method names to operations
//        // It looks like: var Xy={ab:function(a,b){...},cd:function(a){a.reverse()},ef:function(a,b){a.splice(0,b)}}
//        val escapedName = Regex.escape(helperObjName)
//        val helperPattern = Regex(
//            """(?:var |,)$escapedName=\{([\s\S]*?)\}"""
//        )
//        // Also try: var Xy={...};
//        val helperPattern2 = Regex(
//            """var ${escapedName}=\{([\s\S]*?)\};"""
//        )
//
//        val helperMatch = helperPattern.find(js) ?: helperPattern2.find(js)
//        if (helperMatch == null) {
//            Log.e(TAG, "Could not find helper object: $helperObjName")
//            return null
//        }
//
//        val helperBody = helperMatch.groupValues[1]
//        Log.d(TAG, "Helper object body: ${helperBody.take(300)}")
//
//        // Map method names to operation types
//        val methodTypes = mutableMapOf<String, String>() // methodName -> "reverse"|"splice"|"swap"
//        val methodPattern = Regex("""(\w+):function\(a(?:,b)?\)\{([^}]*)\}""")
//        for (m in methodPattern.findAll(helperBody)) {
//            val methodName = m.groupValues[1]
//            val methodBody = m.groupValues[2]
//            val type = when {
//                methodBody.contains("reverse") -> "reverse"
//                methodBody.contains("splice") -> "splice"
//                methodBody.contains("var c=") || methodBody.contains("a[0]") -> "swap"
//                else -> "unknown"
//            }
//            methodTypes[methodName] = type
//            Log.d(TAG, "  Method $methodName -> $type")
//        }
//
//        // Build the final decryption function
//        return { sig: String ->
//            val a = sig.toCharArray().toMutableList()
//            for ((_, method, arg) in ops) {
//                when (methodTypes[method]) {
//                    "reverse" -> a.reverse()
//                    "splice" -> {
//                        for (j in 0 until arg) {
//                            if (a.isNotEmpty()) a.removeAt(0)
//                        }
//                    }
//                    "swap" -> {
//                        val idx = arg % a.size
//                        val tmp = a[0]
//                        a[0] = a[idx]
//                        a[idx] = tmp
//                    }
//                }
//            }
//            String(a.toCharArray())
//        }
//    } catch (e: Exception) {
//        Log.e(TAG, "Failed to build decrypt function", e)
//        return null
//    }
//}
//
//// ─── JSON extraction helper ───────────────────────────────────────────────────
//
///**
// * Extracts a JSON object from HTML by finding `varName = {…}` and counting braces.
// * Much more robust than regex for large JSON objects.
// */
//private fun extractBracedJson(html: String, varName: String): String? {
//    // Try multiple patterns for finding the start
//    val patterns = listOf(
//        "$varName = ",
//        "$varName=",
//        "var $varName = ",
//        "var $varName="
//    )
//
//    for (pattern in patterns) {
//        val startIdx = html.indexOf(pattern)
//        if (startIdx == -1) continue
//
//        val jsonStart = startIdx + pattern.length
//        if (jsonStart >= html.length || html[jsonStart] != '{') continue
//
//        var depth = 0
//        var i = jsonStart
//        var inString = false
//        var escape = false
//
//        while (i < html.length) {
//            val c = html[i]
//            if (escape) {
//                escape = false
//                i++
//                continue
//            }
//            if (c == '\\' && inString) {
//                escape = true
//                i++
//                continue
//            }
//            if (c == '"') {
//                inString = !inString
//                i++
//                continue
//            }
//            if (!inString) {
//                when (c) {
//                    '{' -> depth++
//                    '}' -> {
//                        depth--
//                        if (depth == 0) {
//                            return html.substring(jsonStart, i + 1)
//                        }
//                    }
//                }
//            }
//            i++
//        }
//    }
//    return null
//}
//
///**
// * Strips the 'range' query parameters from a URL so the DLNA renderer
// * can request the full video file stream continuously.
// */
//private fun stripRangeParam(url: String): String {
//    return try {
//        val uri = Uri.parse(url)
//        val builder = uri.buildUpon().clearQuery()
//        uri.queryParameterNames.forEach { param ->
//            if (param != "range" && param != "rn" && param != "rbuf") {
//                builder.appendQueryParameter(param, uri.getQueryParameter(param))
//            }
//        }
//        builder.build().toString()
//    } catch (_: Exception) {
//        url
//    }
//}

// ─── UI ───────────────────────────────────────────────────────────────────────

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YoutubeBrowserScreen(onBackClick: () -> Unit) {
    var isVideoPage by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf("https://m.youtube.com") }
    var isExtracting by remember { mutableStateOf(false) }

    val extractedStreams = remember { mutableStateListOf<VideoStream>() }

    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .background(Color(0xFFCC0000))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onBackClick() },
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "YouTube Cast",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isVideoPage && !isExtracting,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
            ) {
                FloatingActionButton(
                    onClick = {
                        val videoId = extractVideoId(currentUrl)
                        if (videoId != null) {
                            isExtracting = true
                            val js = """
                                (function() {
                                    try {
                                        // Strategy 1: Check native video tag (if MSE was successfully disabled)
                                        var v = document.querySelector('video');
                                        if (v && v.src && !v.src.startsWith('blob:') && v.src.includes('googlevideo.com')) {
                                            window.YTBridge.onStreamFound(v.src);
                                            return;
                                        }
                                        
                                        // Strategy 2: Check ytInitialPlayerResponse (works if video is not encrypted)
                                        var data = window.ytInitialPlayerResponse;
                                        if (data && data.streamingData) {
                                            var formats = data.streamingData.formats || [];
                                            for (var i = 0; i < formats.length; i++) {
                                                if (formats[i].url) {
                                                    window.YTBridge.onStreamFound(formats[i].url);
                                                    return;
                                                }
                                            }
                                            if (data.streamingData.hlsManifestUrl) {
                                                window.YTBridge.onStreamFound(data.streamingData.hlsManifestUrl);
                                                return;
                                            }
                                        }
                                        
                                        window.YTBridge.onError("Stream is encrypted or unavailable. Try playing the video in the browser first to generate the URL.");
                                    } catch (e) {
                                        window.YTBridge.onError("Error: " + e.message);
                                    }
                                })();
                            """.trimIndent()
                            webViewRef?.evaluateJavascript(js, null)
                        }
                    },
                    containerColor = Color(0xFFCC0000),
                    contentColor = Color.White
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cast),
                        contentDescription = "Cast Video",
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            // iPad UA forces YouTube to serve direct MP4 instead of blob: MSE
                            userAgentString = "Mozilla/5.0 (iPad; CPU OS 12_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/12.1 Mobile/15E148 Safari/604.1"
                        }
                        addJavascriptInterface(object {
//                            @android.webkit.JavascriptInterface
//                            fun onStreamFound(url: String) {
//                                coroutineScope.launch(Dispatchers.Main) {
//                                    isExtracting = false
//                                    extractedStreams.clear()
//
//                                    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
//                                    val ipAddress = wifiManager.connectionInfo.ipAddress
//                                    val ipString = if (ipAddress != 0) {
//                                        String.format("%d.%d.%d.%d", ipAddress and 0xff, ipAddress shr 8 and 0xff, ipAddress shr 16 and 0xff, ipAddress shr 24 and 0xff)
//                                    } else "192.168.1.1"
//
//                                    val encodedUrl = java.net.URLEncoder.encode(url, "UTF-8")
//                                    val proxyUrl = "http://$ipString:8081/proxy?targetUrl=$encodedUrl"
//
//                                    extractedStreams.add(VideoStream("Auto (Direct)", proxyUrl, 0, true))
//                                    showBottomSheet = true
//                                }
//                            }

//                            @android.webkit.JavascriptInterface
//                            fun onError(msg: String) {
//                                coroutineScope.launch(Dispatchers.Main) {
//                                    isExtracting = false
//                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
//                                }
//                            }
                        }, "YTBridge")
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                // Disable MediaSource API to force YouTube to fallback to native MP4 <video src="..."> instead of blob:
                                view?.evaluateJavascript("window.MediaSource = undefined; window.WebKitMediaSource = undefined;", null)
                            }
                            
                            override fun doUpdateVisitedHistory(
                                view: WebView?, url: String?, isReload: Boolean
                            ) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                if (url != null) {
                                    currentUrl = url
                                    isVideoPage = url.contains("watch?v=") ||
                                            url.contains("youtu.be/") ||
                                            url.contains("/shorts/")
                                }
                            }
                        }
                        webChromeClient = WebChromeClient()
                        loadUrl("https://m.youtube.com")
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Loading overlay
            if (isExtracting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFFCC0000))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Extracting video streams…", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        // ── Bottom Sheet ──────────────────────────────────────────────────────
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color(0xFF1E1E1E)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp, top = 8.dp)
                ) {
                    Text(
                        text = "Select Video Quality",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val sorted = extractedStreams.sortedWith(
                        compareByDescending<VideoStream> { it.isMuxed }
                            .thenByDescending { it.height }
                    )

                    if (sorted.any { it.isMuxed }) {
                        Text(
                            text = "RECOMMENDED (video + audio)",
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                        )
                    }

                    sorted.forEach { stream ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    coroutineScope
                                        .launch { sheetState.hide() }
                                        .invokeOnCompletion {
                                            if (!sheetState.isVisible) showBottomSheet = false
                                        }

                                    val device = DeviceManager.currentDevice
                                    if (device != null && device.isConnected) {
                                        // Get local IP for proxying
                                        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                                        val ipAddress = wifiManager.connectionInfo.ipAddress
                                        val ipString = if (ipAddress != 0) {
                                            String.format(
                                                locale = null,
                                                "%d.%d.%d.%d",
                                                ipAddress and 0xff,
                                                ipAddress shr 8 and 0xff,
                                                ipAddress shr 16 and 0xff,
                                                ipAddress shr 24 and 0xff
                                            )
                                        } else {
                                            "192.168.1.1"
                                        }
                                        
                                        // Use the LocalMediaServer proxy
                                        val encodedUrl = java.net.URLEncoder.encode(stream.url, "UTF-8")
                                        val proxyUrl = "http://$ipString:8081/proxy?targetUrl=$encodedUrl"
                                        
                                        val intent = android.content.Intent(context, MediaControlActivity::class.java).apply {
                                            putExtra("media_url", proxyUrl)
                                            val videoId = extractVideoId(currentUrl)
                                            if (videoId != null) {
                                                putExtra("media_thumb", "https://img.youtube.com/vi/$videoId/hqdefault.jpg")
                                            }
                                            putExtra("mime_type", "video/mp4")
                                            putExtra("media_title", "YouTube Video")
                                            putExtra("media_type", "youtube")
                                        }
                                        context.startActivity(intent)
                                        Toast
                                            .makeText(
                                                context,
                                                "Casting ${stream.qualityLabel}...",
                                                Toast.LENGTH_SHORT
                                            )
                                            .show()
                                    } else {
                                        Toast
                                            .makeText(context, "No device connected", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cast),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = if (stream.isMuxed) Color(0xFF4CAF50) else Color(0xFFCC0000)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(stream.qualityLabel, color = Color.White, fontSize = 16.sp)
                                if (!stream.isMuxed) {
                                    Text(
                                        "No audio — may be silent on TV",
                                        color = Color(0xFF999999),
                                        fontSize = 11.sp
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



