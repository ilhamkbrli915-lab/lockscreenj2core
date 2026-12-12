package com.ilham.s26lock

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView

    companion object {
        var instance: MainActivity? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                push()
            }
        }
        web.loadUrl("file:///android_asset/index.html")
    }

    override fun onResume() {
        super.onResume()
        if (::web.isInitialized) push()
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun push() {
        val js = "window.onRealNotifications&&window.onRealNotifications(" +
            JSONObject.quote(NotifService.snapshot) + ")"
        runOnUiThread { if (::web.isInitialized) web.evaluateJavascript(js, null) }
    }

    inner class Bridge {
        @JavascriptInterface
        fun hasAccess(): Boolean {
            val s = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
                ?: return false
            return s.contains(packageName)
        }

        @JavascriptInterface
        fun openAccess() {
            runOnUiThread {
                startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
            }
        }

        @JavascriptInterface
        fun notifications(): String = NotifService.snapshot
    }
}
