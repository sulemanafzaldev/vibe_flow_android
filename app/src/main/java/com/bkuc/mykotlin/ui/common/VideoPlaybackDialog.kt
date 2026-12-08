package com.bkuc.mykotlin.ui.common

import android.content.Context
import android.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.google.android.material.bottomsheet.BottomSheetDialog

object VideoPlaybackDialog {
    fun show(context: Context, playbackUrl: String) {
        val player = WebView(context).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        val content = FrameLayout(context).apply {
            setBackgroundColor(Color.BLACK)
            addView(player, FrameLayout.LayoutParams(-1, context.dp(420)))
        }
        val dialog = BottomSheetDialog(context)
        dialog.setContentView(content)
        dialog.setOnDismissListener {
            player.stopLoading()
            player.onPause()
            player.loadUrl("about:blank")
            player.destroy()
        }
        dialog.show()
        player.loadUrl(playbackUrl, mapOf("Referer" to "https://${context.packageName}"))
    }
}
