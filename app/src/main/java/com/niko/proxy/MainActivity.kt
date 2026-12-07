package com.niko.proxy

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private val VPN_REQUEST_CODE = 1
    private var pendingProxyUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        // Jembatan Rahasia APK ke Web
        webView.addJavascriptInterface(object {
            @JavascriptInterface
            fun startVpn(proxyUrl: String) {
                runOnUiThread {
                    pendingProxyUrl = proxyUrl
                    val intent = VpnService.prepare(this@MainActivity)
                    if (intent != null) {
                        startActivityForResult(intent, VPN_REQUEST_CODE)
                    } else {
                        mulaiVpn(proxyUrl)
                    }
                }
            }
            
            @JavascriptInterface
            fun stopVpn() {
                runOnUiThread {
                    stopService(Intent(this@MainActivity, ProxyVpnService::class.java))
                    Toast.makeText(this@MainActivity, "VPN Dimatikan", Toast.LENGTH_SHORT).show()
                }
            }
        }, "AndroidBridge")

        // GANTI URL INI PAKE DOMAIN LU
        webView.loadUrl("https://nikozxyofficial.my.id/dashboard.php")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VPN_REQUEST_CODE && resultCode == RESULT_OK) {
            mulaiVpn(pendingProxyUrl)
        } else {
            Toast.makeText(this, "Izin VPN ditolak!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mulaiVpn(proxy: String) {
        val intent = Intent(this, ProxyVpnService::class.java)
        intent.putExtra("PROXY_URL", proxy)
        startService(intent)
        Toast.makeText(this, "VPN Nyala di Background!", Toast.LENGTH_SHORT).show()
    }
}
