package com.lefilou20studio.versmes18ans

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : ComponentActivity() {
    private var webView: WebView? = null
    private var banner: AdView? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedLoading = false

    private lateinit var consentInformation: ConsentInformation
    private var privacyButton: TextView? = null
    private val adsInitialized = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // Fond sombre de l'app : visible derrière la barre de navigation transparente.
            setBackgroundColor(0xFF0B1220.toInt())
            fitsSystemWindows = true // targetSdk 35+ : évite que la bannière passe sous la barre d'état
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

        // Lien permanent vers la politique de confidentialité (exigé par Google Play).
        val policyLink = TextView(this).apply {
            text = "Politique de confidentialité"
            textSize = 12f
            setTextColor(0xFFA8B4C8.toInt())
            gravity = Gravity.CENTER
            setPadding(16, 20, 16, 20)
            paintFlags = paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
            }
        }
        root.addView(
            policyLink,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // Bouton natif « Confidentialité » : affiché seulement si le RGPD l'exige (utilisateurs européens).
        privacyButton = TextView(this).apply {
            text = "Paramètres de confidentialité (publicités)"
            textSize = 12f
            setTextColor(0xFFA8B4C8.toInt())
            gravity = Gravity.CENTER
            setPadding(16, 20, 16, 20)
            visibility = android.view.View.GONE
            setOnClickListener {
                UserMessagingPlatform.showPrivacyOptionsForm(this@MainActivity) { formError ->
                    if (formError != null) {
                        Log.w("VersMes18Ans", "Formulaire confidentialité : ${formError.message}")
                    }
                    updatePrivacyButton()
                    initAdsIfAllowed()
                }
            }
        }
        root.addView(
            privacyButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(root)

        startConsentFlow()
    }

    /** Demande le consentement (UMP) avant toute publicité. */
    private fun startConsentFlow() {
        consentInformation = UserMessagingPlatform.getConsentInformation(this)
        val params = ConsentRequestParameters.Builder().build()

        consentInformation.requestConsentInfoUpdate(
            this,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { formError ->
                    if (formError != null) {
                        Log.w("VersMes18Ans", "Consentement : ${formError.message}")
                    }
                    updatePrivacyButton()
                    initAdsIfAllowed()
                }
            },
            { requestError ->
                Log.w("VersMes18Ans", "Consentement : ${requestError.message}")
                initAdsIfAllowed()
            }
        )

        // Consentement déjà obtenu lors d'un lancement précédent : on peut démarrer tout de suite.
        updatePrivacyButton()
        initAdsIfAllowed()
    }

    private fun updatePrivacyButton() {
        privacyButton?.visibility =
            if (consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            ) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun initAdsIfAllowed() {
        if (!consentInformation.canRequestAds()) return
        if (!adsInitialized.compareAndSet(false, true)) return

        // Public mixte (mineurs possibles) : on limite le contenu des annonces.
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                .build()
        )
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
        /**
         * Reçoit les jalons du compte à rebours calculés par la page web
         * (JSON : [{"at": epochMillis, "title": "...", "text": "..."}])
         * et programme les notifications correspondantes.
         */
        @JavascriptInterface
        fun scheduleMilestones(json: String) {
            runOnUiThread {
                try {
                    val array = org.json.JSONArray(json)
                    val milestones = List(array.length()) { i ->
                        val item = array.getJSONObject(i)
                        MilestoneNotifications.Milestone(
                            item.getLong("at"),
                            item.getString("title"),
                            item.getString("text")
                        )
                    }
                    MilestoneNotifications.schedule(this@MainActivity, milestones)
                    if (MilestoneNotifications.hasUpcoming(this@MainActivity) &&
                        MilestoneNotifications.shouldRequestPermission(this@MainActivity)
                    ) {
                        requestPermissions(
                            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                            REQUEST_NOTIFICATION_PERMISSION
                        )
                    }
                } catch (e: Exception) {
                    Log.w("VersMes18Ans", "Jalons invalides : ${e.message}")
                }
            }
        }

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
        if (!adsInitialized.get()) return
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

    private companion object {
        const val REQUEST_NOTIFICATION_PERMISSION = 1801
        const val PRIVACY_POLICY_URL =
            "https://lefilou20contact-ai.github.io/privacy.html"
    }
}
