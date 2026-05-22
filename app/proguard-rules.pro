# Add project specific ProGuard rules here.
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class com.noteapp.data.local.entity.** { *; }
-keep class io.noties.markwon.** { *; }
-keep class com.bumptech.glide.** { *; }
