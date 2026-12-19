package com.zirakusa.neobanco

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat

/**
 * Neobanco en el teléfono: la misma app web (frontend/, con su servidor simulado en localStorage) empaquetada en
 * assets/web y servida sin internet desde https://appassets.androidplatform.net, como Ahorro Familiar y Trophy Truck.
 * Los datos quedan en el almacenamiento de este WebView, solo en este teléfono. Nada más se carga: cualquier otra
 * dirección se bloquea.
 */
class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    /** El motor del WebView se cerró (falta de memoria): la app se vuelve a abrir en vez de cerrarse. */
    private var gone = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val assets = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    assets.shouldInterceptRequest(request.url) ?: WebResourceResponse("text/plain", "utf-8", null)
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = request.url.host != HOST
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    gone = true
                    (view.parent as? ViewGroup)?.removeView(view)
                    view.destroy()
                    recreate()
                    return true
                }
            }
        }
        setContentView(web)
        if (savedInstanceState == null) web.loadUrl(START) else web.restoreState(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else finish()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (!gone) web.saveState(outState)
    }

    internal companion object {
        const val HOST = "appassets.androidplatform.net"
        const val START = "https://$HOST/assets/web/index.html"
    }
}
