package com.example.habittracker

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.setBackgroundColor(Color.parseColor("#050505"))
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.addJavascriptInterface(WidgetBridge(this), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onResume() {
        super.onResume()
        val latest = TrackerWidget.getStateJson(this)
        if (!latest.isNullOrBlank()) {
            val escaped = org.json.JSONObject.quote(latest)
            webView.evaluateJavascript(
                "if (window.__syncFromAndroid) window.__syncFromAndroid($escaped);",
                null
            )
        }
        TrackerWidget.updateAll(this)
    }

    class WidgetBridge(private val ctx: Context) {
        @JavascriptInterface
        fun saveStateJson(json: String) {
            TrackerWidget.saveStateJson(ctx, json)
        }

        @JavascriptInterface
        fun getStateJson(): String {
            return TrackerWidget.getStateJson(ctx) ?: ""
        }
    }
}
