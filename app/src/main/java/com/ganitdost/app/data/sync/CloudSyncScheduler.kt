package com.ganitdost.app.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ganitdost.app.GanitDostApp
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class CloudSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? GanitDostApp ?: return Result.success()
        val prefs = app.preferences.state.first()
        if (GoogleSheetsSyncManager.validateSheetsUrl(prefs.sheetsWebAppUrl) != null) return Result.success()
        if (GoogleSheetsSyncManager.validateBackupPhone(prefs.userPhone) != null) return Result.success()

        return when (app.syncManager.syncToSheets(prefs)) {
            is SyncResult.Success -> {
                app.preferences.setLastSyncTime(System.currentTimeMillis())
                Result.success()
            }
            is SyncResult.Error -> Result.retry()
        }
    }
}

object CloudSyncScheduler {
    private const val UNIQUE_WORK_NAME = "ganitdost_auto_cloud_sync"

    fun enqueueWhenOnline(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<CloudSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}
