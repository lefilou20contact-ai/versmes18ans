# Pont WebView : les méthodes appelées depuis le JavaScript de la page
# (scheduleMilestones, openPayPal, showRewardedAd) doivent garder leur nom.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
