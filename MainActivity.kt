
package id.routermonitor.nokia

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RouterInspectorScreen() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun RouterInspectorScreen() {
    var address by remember {
        mutableStateOf("http://192.168.1.254")
    }
    var currentUrl by remember {
        mutableStateOf("Belum terhubung")
    }
    var webView by remember {
        mutableStateOf<WebView?>(null)
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                Surface(tonalElevation = 2.dp) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            "NOKIA ROUTER MONITOR",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text("G-0425G-H • Starlite • Inspector v0.2")
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat WebGUI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val normalized =
                                if (address.startsWith("http://") ||
                                    address.startsWith("https://")
                                ) address else "http://$address"

                            webView?.loadUrl(normalized)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Buka router")
                    }

                    OutlinedButton(
                        onClick = { webView?.reload() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Muat ulang")
                    }
                }

                Text(
                    "Halaman aktif: $currentUrl",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )

                AndroidView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.setSupportZoom(true)
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.textZoom = 100

                            isVerticalScrollBarEnabled = true
                            isHorizontalScrollBarEnabled = true

                            overScrollMode =
                                android.view.View.OVER_SCROLL_IF_CONTENT_SCROLLS

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(
                                    view: WebView,
                                    url: String
                                ) {
                                    currentUrl = url
                                }
                            }

                            webChromeClient = WebChromeClient()
                            webView = this
                            loadUrl("http://192.168.1.254")
                        }
                    },
                    update = { webView = it }
                )
            }
        }
    }
}
