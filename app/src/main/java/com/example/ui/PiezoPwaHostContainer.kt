package com.example.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.TelemetryTone
import com.example.ui.components.StatusDot
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder

/**
 * Full-screen edge-to-edge host for the bundled standalone Progressive Web App
 * located at `app/src/main/assets/pwa/`, with a compact floating pill to toggle
 * between the live PWA WebView and the Native Jetpack Compose view.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PiezoPwaHostContainer() {
    var showPwaMode by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = showPwaMode && (webViewRef?.canGoBack() == true)) {
        webViewRef?.goBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        if (showPwaMode) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        setBackgroundColor(Color.BLACK)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = true
                            allowContentAccess = false
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            cacheMode = WebSettings.LOAD_DEFAULT
                            mediaPlaybackRequiresUserGesture = false
                            builtInZoomControls = false
                            displayZoomControls = false
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString() ?: return false
                                return !url.startsWith("file:///android_asset/pwa/")
                            }
                        }
                        loadUrl("file:///android_asset/pwa/index.html")
                        webViewRef = this
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("pwa_webview_host")
            )
        } else {
            PiezoGridApp()
        }

        // Subtle floating mode toggle pill at bottom-left respecting navigation bar insets
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 16.dp, bottom = 14.dp)
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(ElevatedCard.copy(alpha = 0.92f))
                .border(1.dp, if (showPwaMode) AccentBlue else RingBorder, RoundedCornerShape(100.dp))
                .testTag("toggle_pwa_native_mode")
                .clickable { showPwaMode = !showPwaMode }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusDot(
                tone = if (showPwaMode) TelemetryTone.GREEN else TelemetryTone.BLUE,
                pulsing = true
            )
            Text(
                text = if (showPwaMode) "PWA MODE · SWITCH TO NATIVE" else "NATIVE MODE · OPEN PWA",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                letterSpacing = 0.5.sp,
                color = PureWhite
            )
        }
    }
}
