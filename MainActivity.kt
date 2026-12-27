package id.routermonitor.nokia

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    var address by remember { mutableStateOf("http://192.168.1.254") }
    var currentUrl by remember { mutableStateOf("Belum terhubung") }
    var pageText by remember { mutableStateOf("Buka halaman router, login secara manual, lalu tekan 'Baca teks halaman'.") }
    var webView by remember { mutableStateOf<WebView?>(null) }

    MaterialTheme {
        Scaffold(
            topBar = {
                Surface(tonalElevation = 2.dp) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("NOKIA ROUTER MONITOR", style = MaterialTheme.typography.titleLarge)
                        Text("G-0425G-H • Starlite • Inspector v0.2")
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat WebGUI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val normalized = if (address.startsWith("http://") || address.startsWith("https://"))
                            address else "http://$address"
                        webView?.loadUrl(normalized)
                    }, modifier = Modifier.weight(1f)) { Text("Buka router") }
                    OutlinedButton(onClick = {
                        webView?.reload()
                    }, modifier = Modifier.weight(1f)) { Text("Muat ulang") }
                }
                Text("Halaman aktif: $currentUrl", style = MaterialTheme.typography.bodySmall)
                AndroidView(
                    modifier = Modifier.weight(1.15f).fillMaxWidth(),
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            // Fit desktop-style router pages to the phone and allow scrolling/zoom.
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.setSupportZoom(true)
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.textZoom = 100
                            isVerticalScrollBarEnabled = true
                            isHorizontalScrollBarEnabled = true
                            overScrollMode = android.view.View.OVER_SCROLL_IF_CONTENT_SCROLLS
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView, url: String) {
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
                Button(
                    onClick = {
                        webView?.evaluateJavascript(
                            "(function(){return document.body ? document.body.innerText : document.documentElement.innerText;})()"
                        ) { value ->
                            pageText = value
                                .removePrefix("\"").removeSuffix("\"")
                                .replace("\\n", "\n").replace("\\t", " ")
                                .take(12000)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Baca teks halaman saat ini") }
                Text("Hasil pembacaan (periksa dan sensor data pribadi sebelum dibagikan)",
                    style = MaterialTheme.typography.titleSmall)
                Surface(
                    tonalElevation = 1.dp,
                    modifier = Modifier.weight(0.85f).fillMaxWidth()
                ) {
                    Text(
                        pageText,
                        Modifier.padding(10.dp).verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
