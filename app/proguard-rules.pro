# --- GENERAL ---
-keepattributes Signature, InnerClasses, EnclosingMethod
-dontwarn javax.annotation.**

# --- RETROFIT & OKHTTP ---
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**

# --- GSON ---
-keep class com.google.gson.** { *; }
-keepattributes *Annotation*
-keep class com.DevIndraMaya.myapplication.model.** { *; }

# --- FIREBASE ---
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# --- PDFBOX (CRITICAL FOR RESUME ANALYSIS) ---
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**

# --- ANDROID MATERIAL & SUPPORT ---
-keep class com.google.android.material.** { *; }
-keep class androidx.appcompat.** { *; }
-keep class androidx.constraintlayout.** { *; }

# --- PROJECT SPECIFIC ---
-keep class com.DevIndraMaya.myapplication.activities.** { *; }
-keep class com.DevIndraMaya.myapplication.utils.** { *; }
