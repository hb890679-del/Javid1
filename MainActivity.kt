package com.searchvault.app

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var db: VaultDb

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = VaultDb(this)

        val webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(Bridge(), "SearchVaultBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class Bridge {
        @JavascriptInterface
        fun search(query: String, deleted: Boolean): String =
            db.queryJson(query, deleted)

        @JavascriptInterface
        fun addNote(title: String, body: String) {
            db.insertRecord("manual", title, body)
        }

        @JavascriptInterface
        fun setDeleted(id: Long, deleted: Boolean) {
            db.setDeleted(id, deleted)
        }

        @JavascriptInterface
        fun deleteForever(id: Long) {
            db.deleteForever(id)
        }

        @JavascriptInterface
        fun openNotificationSettings() {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }
}
