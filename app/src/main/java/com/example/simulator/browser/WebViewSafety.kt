package com.example.simulator.browser

import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient

object WebViewRecoveryPolicy {
    const val MAX_AUTO_RECOVERIES = 1

    fun shouldAutoRecover(recoveryAttemptsSoFar: Int): Boolean {
        return recoveryAttemptsSoFar < MAX_AUTO_RECOVERIES
    }

    fun isEmulatorEnvironment(
        fingerprint: String = Build.FINGERPRINT.orEmpty(),
        model: String = Build.MODEL.orEmpty(),
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        hardware: String = Build.HARDWARE.orEmpty(),
        product: String = Build.PRODUCT.orEmpty()
    ): Boolean {
        val fp = fingerprint.lowercase()
        val mdl = model.lowercase()
        val mfg = manufacturer.lowercase()
        val hw = hardware.lowercase()
        val prod = product.lowercase()
        return fp.startsWith("generic") ||
            fp.contains("unknown") ||
            fp.contains("emulator") ||
            fp.contains("vsoc") ||
            fp.contains("cuttlefish") ||
            mdl.contains("google_sdk") ||
            mdl.contains("emulator") ||
            mdl.contains("cuttlefish") ||
            mdl.contains("android sdk built for") ||
            mfg.contains("genymotion") ||
            hw.contains("goldfish") ||
            hw.contains("ranchu") ||
            hw.contains("cutf86") ||
            hw.contains("cuttlefish") ||
            hw.contains("vsoc") ||
            prod.contains("sdk_gphone") ||
            prod.contains("cf_x86") ||
            prod.contains("cf_arm") ||
            prod.contains("cuttlefish") ||
            prod.contains("emulator") ||
            prod.contains("simulator") ||
            prod.contains("vbox86p")
    }
}

fun WebView.configureSafeRendererPriority(
    waivedWhenNotVisible: Boolean = false,
    forceSoftwareLayer: Boolean = WebViewRecoveryPolicy.isEmulatorEnvironment()
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        runCatching {
            setRendererPriorityPolicy(
                WebView.RENDERER_PRIORITY_IMPORTANT,
                waivedWhenNotVisible
            )
        }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        runCatching {
            settings.offscreenPreRaster = false
        }
    }
    runCatching {
        settings.setSupportMultipleWindows(false)
        settings.javaScriptCanOpenWindowsAutomatically = false
    }
    if (forceSoftwareLayer) {
        runCatching {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        }
    }
}

fun safelyDestroyWebView(webView: WebView?) {
    if (webView == null) return
    runCatching {
        webView.clearAnimation()
        webView.stopLoading()
        webView.onPause()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    }
}

fun renderProcessCrashMessage(detail: RenderProcessGoneDetail?): String {
    val didCrash = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        detail?.didCrash() == true
    } else {
        true
    }
    return if (didCrash) {
        "The web renderer stopped unexpectedly. Tap Retry to reload."
    } else {
        "The web renderer was reclaimed to free memory. Tap Retry to reload."
    }
}
