package com.quest.cinema

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private lateinit var topBar: LinearLayout
    private lateinit var fullscreenContainer: FrameLayout
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val mainColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#11131A"))
            setPadding(16, 10, 16, 10)
            gravity = Gravity.CENTER_VERTICAL
        }

        val backBtn = createNavButton("◀") { if (webView.canGoBack()) webView.goBack() }
        val reloadBtn = createNavButton("↻") { webView.reload() }

        urlInput = EditText(this).apply {
            hint = "Введите адрес сайта с фильмами..."
            setText("https://yandex.ru")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.parseColor("#1E222D"))
            setPadding(24, 14, 24, 14)
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(12, 0, 12, 0) }
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) { loadUrlFromInput(); true } else false
            }
        }

        val goBtn = createNavButton("Открыть") { loadUrlFromInput() }
        val hideBarBtn = createNavButton("Кинорежим") {
            topBar.visibility = View.GONE
            Toast.makeText(this, "Нажмите 'Назад' на контроллере, чтобы вернуть панель", Toast.LENGTH_LONG).show()
        }

        topBar.addView(backBtn)
        topBar.addView(reloadBtn)
        topBar.addView(urlInput)
        topBar.addView(goBtn)
        topBar.addView(hideBarBtn)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            setBackgroundColor(Color.BLACK)
        }

        setupWebView()
        mainColumn.addView(topBar)
        mainColumn.addView(webView)

        fullscreenContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        rootLayout.addView(mainColumn)
        rootLayout.addView(fullscreenContainer)
        setContentView(rootLayout)

        webView.loadUrl(urlInput.text.toString())
    }

    private fun createNavButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2563EB"))
            setPadding(24, 10, 24, 10)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(6, 0, 6, 0) }
            setOnClickListener { onClick() }
        }
    }

    private fun loadUrlFromInput() {
        var url = urlInput.text.toString().trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://$url"
        webView.loadUrl(url)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) { url?.let { urlInput.setText(it) } }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) { callback?.onCustomViewHidden(); return }
                customView = view
                customViewCallback = callback
                fullscreenContainer.addView(view)
                fullscreenContainer.visibility = View.VISIBLE
            }
            override fun onHideCustomView() {
                fullscreenContainer.removeView(customView)
                customView = null
                fullscreenContainer.visibility = View.GONE
                customViewCallback?.onCustomViewHidden()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (topBar.visibility == View.GONE) topBar.visibility = View.VISIBLE
        else if (customView != null) webView.webChromeClient?.onHideCustomView()
        else if (webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }
}
