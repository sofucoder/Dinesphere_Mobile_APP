# Firebase Rules
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Google Play Services & Auth (NEW: Crucial for identity sync)
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Glide Rules
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep public class * extends com.bumptech.glide.module.LibraryGlideModule
-keep class com.bumptech.glide.** { *; }

# OkHttp Rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**

# Your Data Models (CRITICAL: Do not shrink these)
-keep class com.example.dinesphere.Food { *; }
-keep class com.example.dinesphere.CartItem { *; }
-keep class com.example.dinesphere.Order { *; }
-keep class com.example.dinesphere.Review { *; }
-keep class com.example.dinesphere.Event { *; }
-keep class com.example.dinesphere.Chef { *; }
-keep class com.example.dinesphere.GalleryImage { *; }
-keep class com.example.dinesphere.User { *; }
-keep class com.example.dinesphere.TableItem { *; }
-keep class com.example.dinesphere.Reservation { *; }
-keep class com.example.dinesphere.Feedback { *; }
-keep class com.example.dinesphere.FoodItem { *; }
