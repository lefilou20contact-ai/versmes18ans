package com.lefilou20studio.versmes18ans

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class MainActivity : ComponentActivity() {
    private var webView: WebView? = null
    private var banner: AdView? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true // targetSdk 35 : évite que la bannière passe sous la barre d'état
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        banner = AdView(this).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = BuildConfig.ADMOB_BANNER_ID
            adListener = object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("VersMes18Ans", "Bannière AdMob : ${error.message}")
                }
            }
        }
        root.addView(
            banner,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        webView = makeWebView()
        root.addView(
            webView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        setContentView(root)

        MobileAds.initialize(this) {
            runOnUiThread {
                banner?.loadAd(AdRequest.Builder().build())
                loadRewardedAd()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun makeWebView(): WebView = WebView(this).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false // file:///android_asset reste accessible
        settings.allowContentAccess = false
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val uri = request.url
                if (uri.scheme == "https" && uri.host == "paypal.me") {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }
                return false
            }
        }
        addJavascriptInterface(AndroidBridge(), "Android")
        loadUrl("file:///android_asset/index.html")
    }

    private inner class AndroidBridge {
        @JavascriptInterface
        fun openPayPal() {
            runOnUiThread {
                val uri = Uri.parse(
                    "https://paypal.me/lefilou20yt?country.x=FR&locale.x=fr_FR"
                )
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }

        @JavascriptInterface
        fun showRewardedAd() {
            runOnUiThread {
                val ad = rewardedAd
                if (ad == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "La publicité n'est pas prête. Réessaie dans quelques secondes.",
                        Toast.LENGTH_LONG
                    ).show()
                    loadRewardedAd()
                    return@runOnUiThread
                }

                rewardedAd = null
                ad.show(this@MainActivity) { _: RewardItem ->
                    webView?.evaluateJavascript(
                        "window.onRewardedAdCompleted && window.onRewardedAdCompleted();",
                        null
                    )
                }
                loadRewardedAd()
            }
        }
    }

    private fun loadRewardedAd() {
        if (rewardedLoading || rewardedAd != null || isFinishing) return
        rewardedLoading = true
        RewardedAd.load(
            this,
            BuildConfig.ADMOB_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedLoading = false
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedLoading = false
                    rewardedAd = null
                    Log.w("VersMes18Ans", "Rewarded AdMob : ${error.message}")
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()
        banner?.resume()
    }

    override fun onPause() {
        banner?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        banner?.destroy()
        webView?.removeJavascriptInterface("Android")
        webView?.destroy()
        webView = null
        banner = null
        super.onDestroy()
    }
}
