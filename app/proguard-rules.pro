# Keep Room, Hilt, WorkManager, and BroadcastReceiver classes under R8
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

-keep class com.kiran.upitracker.ingestion.SmsReceiver { *; }
-keep class com.kiran.upitracker.ingestion.IngestWorker { *; }
-keep class com.kiran.upitracker.ingestion.InboxBackfillWorker { *; }
-keep class com.kiran.upitracker.ingestion.NotificationEnricher { *; }

-keepattributes *Annotation*
-keepclassmembers class * {
    @javax.inject.* *;
    @jakarta.inject.* *;
}
