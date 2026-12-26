# Keep Media3 and Billing classes safe during R8 minification
-keep class androidx.media3.** { *; }
-dontwarn com.android.billingclient.**
