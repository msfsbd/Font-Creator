# ProGuard & R8 Optimization and Keep Rules for Font Creator

# ViewBinding
-keep class com.green.fontcreator.databinding.** { *; }

# WebView & JS Interfaces
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public *;
}
-keepclassmembers class * extends android.webkit.WebViewClient {
    public *;
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
