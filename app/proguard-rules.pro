# ProGuard rules for DaySprint

# Keep Room classes and generated implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.pkg.daysprint.data.** { *; }
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Entity class * { *; }

# Keep ViewModel classes and constructors
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}
-keep class com.pkg.daysprint.ui.TaskViewModel { *; }
-keep class com.pkg.daysprint.ui.** { *; }

# Keep BroadcastReceivers for AlarmManager
-keep class com.pkg.daysprint.receiver.ReminderReceiver { *; }
-keep class * extends android.content.BroadcastReceiver { *; }

# Keep Activity classes
-keep class com.pkg.daysprint.MainActivity { *; }

# Kotlin Reflection & Coroutines
-keepclassmembers class * {
    @kotlin.jvm.Volatile <fields>;
}
