package com.lefilou20studio.versmes18ans

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.LoadAdError

class MainActivity : ComponentActivity() {

    companion object {

        // ============================
        // AdMob
        // ============================

        // ID DE TEST OFFICIEL GOOGLE
        private const val BANNER_AD_UNIT_ID =
            "ca-app-pub-3940256099942544/9214589741"

        // ID DE TEST OFFICIEL GOOGLE
        private const val REWARDED_AD_UNIT_ID =
            "ca-app-pub-3940256099942544/5224354917"

        // ============================
        // PayPal
        // ============================

        // À remplacer plus tard par TON lien PayPal
        private const val PAYPAL_URL =
            "https://paypal.me/lefilou20yt?country.x=FR&locale.x=fr_FR"
    }

    private lateinit var webView: WebView
    private var rewardedAd: RewardedAd? = null
    private var isRewardedAdLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MobileAds.initialize(this)

        // ============================
        // Conteneur principal
        // ============================

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // ============================
        // Bannière AdMob
        // ============================

        val adView = AdView(this).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = BANNER_AD_UNIT_ID
        }

        root.addView(adView)

        // ============================
        // WebView
        // ============================

        webView = WebView(this).apply {

            webViewClient = WebViewClient()

            settings.apply {

                @Suppress("SetJavaScriptEnabled")
                javaScriptEnabled = true

                domStorageEnabled = true

                allowFileAccess = false
                allowContentAccess = false

                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false
            }

            // Pont entre JavaScript et Android
            addJavascriptInterface(
                AndroidBridge(),
                "Android"
            )

            loadUrl("file:///android_asset/index.html")
        }

        root.addView(
            webView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        // ============================
        // Chargement publicité
        // ============================

        adView.loadAd(
            AdRequest.Builder().build()
        )

        // Précharge une publicité récompensée
        loadRewardedAd()
    }

    // =====================================================
    // PUBLICITÉ RÉCOMPENSÉE
    // =====================================================

    private fun loadRewardedAd() {

        if (isRewardedAdLoading || rewardedAd != null) {
            return
        }

        isRewardedAdLoading = true

        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            this,
            REWARDED_AD_UNIT_ID,
            adRequest,
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {

                    rewardedAd = ad
                    isRewardedAdLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {

                    rewardedAd = null
                    isRewardedAdLoading = false
                }
            }
        )
    }

    private fun showRewardedAd() {

        val ad = rewardedAd

        if (ad == null) {

            // La publicité n'est pas encore prête
            webView.evaluateJavascript(
                "window.rewardedAdNotReady && window.rewardedAdNotReady();",
                null
            )

            loadRewardedAd()
            return
        }

        rewardedAd = null

        ad.show(
            this
        ) { rewardItem: RewardItem ->

            // L'utilisateur a réellement obtenu la récompense
            webView.evaluateJavascript(
                "window.rewardCompleted && window.rewardCompleted();",
                null
            )
        }

        loadRewardedAd()
    }

    // =====================================================
    // PAYPAL
    // =====================================================

    private fun openPayPal() {

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(PAYPAL_URL)
        )

        startActivity(intent)
    }

    // =====================================================
    // PONT JAVASCRIPT → ANDROID
    // =====================================================

    private inner class AndroidBridge {

        @JavascriptInterface
        fun showRewardedAd() {
            runOnUiThread {
                showRewardedAd()
            }
        }

        @JavascriptInterface
        fun openPayPal() {
            runOnUiThread {
                openPayPal()
            }
        }
    }

    override fun onDestroy() {

        webView.removeJavascriptInterface("Android")

        super.onDestroy()
    }
}
