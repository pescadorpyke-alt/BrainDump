package com.example.braindump.data.worker

import android.content.Context
import androidx.work.*
import com.example.braindump.core.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun schedule() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresStorageNotLow(true)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<BackupWorker>(
            repeatInterval    = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.MINUTES)
        .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            AppConstants.Work.DAILY_BACKUP,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(AppConstants.Work.DAILY_BACKUP)
    }

    fun scheduleOnce() {
        val request = OneTimeWorkRequestBuilder<BackupWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
