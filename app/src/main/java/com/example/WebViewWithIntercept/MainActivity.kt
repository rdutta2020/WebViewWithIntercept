package com.example.WebViewWithIntercept

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    // Example flag we want to update
    private var isSpecialUrlLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        onBackPressedDispatcher.addCallback(this) {
            if (webView.canGoBack()) {
                webView.goBack()
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed() // finish activity
            }
        }


        webView.settings.javaScriptEnabled = true

        webView.webViewClient = object : WebViewClient() {

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progressBar.visibility = View.VISIBLE
                super.onPageStarted(view, url, favicon)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                super.onPageFinished(view, url)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                view.loadUrl(request.url.toString())
                return true
            }

            // ✔ Here we only inspect and update state — do not block anything
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest
            ): WebResourceResponse? {

                val reqUrl = request.url.toString()
                Log.d("WEBVIEW", "Intercept: $reqUrl")

                // Example: check for a specific URL pattern
                if (reqUrl.contains("token=")) {
                    val token = reqUrl.substringAfter("token=").substringBefore("&")
                    Log.d("WEBVIEW", "Token extracted → $token")
                    isSpecialUrlLoaded = true
                }
                /** shouldInterceptRequest() runs on a background thread ⚠️
                → If you need to update UI or ViewModel, switch to Main thread:

                Handler(Looper.getMainLooper()).post {
                    // update UI or LiveData here
                }
                */
                // ✔ Allow WebView to continue as usual
                return null
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                super.onProgressChanged(view, newProgress)
            }
        }

        webView.loadUrl("https://www.google.com")
    }
}
