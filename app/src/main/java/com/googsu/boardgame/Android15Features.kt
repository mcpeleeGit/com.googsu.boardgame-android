package com.googsu.boardgame

import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Android 15의 새로운 기능들을 활용하는 유틸리티 클래스
 */
object Android15Features {
    
    /**
     * Android 15의 새로운 알림 권한 확인
     */
    fun checkNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            // Android 13 미만에서는 알림 권한이 기본적으로 허용됨
            true
        }
    }
    
    /**
     * Android 15의 새로운 배터리 최적화 설정 확인
     */
    fun isBatteryOptimizationEnabled(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        val packageName = context.packageName
        return powerManager.isIgnoringBatteryOptimizations(packageName)
    }
    
    /**
     * Android 15의 새로운 백그라운드 제한 확인
     */
    @Suppress("DEPRECATION")
    fun getBackgroundRestrictionStatus(context: Context): String {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val uid = android.os.Process.myUid()
        val packageName = context.packageName
        
        val mode = appOps.checkOpNoThrow(
            "android:run_in_background",
            uid,
            packageName
        )
        
        return when (mode) {
            android.app.AppOpsManager.MODE_ALLOWED -> "허용됨"
            android.app.AppOpsManager.MODE_IGNORED -> "무시됨"
            android.app.AppOpsManager.MODE_ERRORED -> "오류"
            else -> "알 수 없음"
        }
    }
    
    /**
     * Android 15의 새로운 데이터 사용량 확인
     */
    @Suppress("DEPRECATION")
    fun getDataUsageInfo(context: Context): String {
        try {
            val networkStatsManager = context.getSystemService(Context.NETWORK_STATS_SERVICE) as android.app.usage.NetworkStatsManager
            val uid = android.os.Process.myUid()
            val endTime = System.currentTimeMillis()
            val startTime = endTime - (24 * 60 * 60 * 1000) // 24시간 전
            val bucket = networkStatsManager.queryDetailsForUid(
                android.net.ConnectivityManager.TYPE_WIFI,
                null,
                startTime,
                endTime,
                uid
            )
            var totalBytes = 0L
            val bucketStats = android.app.usage.NetworkStats.Bucket()
            while (bucket.hasNextBucket()) {
                bucket.getNextBucket(bucketStats)
                totalBytes += bucketStats.rxBytes + bucketStats.txBytes
            }
            bucket.close()
            val mb = totalBytes / (1024 * 1024)
            return "${mb}MB"
        } catch (e: Exception) {
            return "확인 불가"
        }
    }
} 