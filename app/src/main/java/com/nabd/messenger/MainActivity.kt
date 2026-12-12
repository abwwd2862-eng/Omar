package com.nabd.messenger
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
  private lateinit var webView: WebView
  private var uploadCb: ValueCallback<Array<Uri>>? = null
  private val picker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
    val uri = if (res.resultCode == RESULT_OK) res.data?.data else null
    uploadCb?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
    uploadCb = null
  }
  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    webView = WebView(this); setContentView(webView)
    webView.settings.apply { javaScriptEnabled = true; domStorageEnabled = true; allowFileAccess = true; mediaPlaybackRequiresUserGesture = false }
    webView.webViewClient = WebViewClient()
    webView.webChromeClient = object : WebChromeClient() {
      override fun onPermissionRequest(r: PermissionRequest) { runOnUiThread { r.grant(r.resources) } }
      override fun onShowFileChooser(v: WebView?, cb: ValueCallback<Array<Uri>>?, p: FileChooserParams?): Boolean {
        uploadCb = cb
        picker.launch(Intent(Intent.ACTION_GET_CONTENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" })
        return true
      }
    }
    webView.loadUrl("file:///android_asset/index.html")
  }
  @Deprecated("Deprecated in Java") override fun onBackPressed() { if (webView.canGoBack()) webView.goBack() else super.onBackPressed() }
}