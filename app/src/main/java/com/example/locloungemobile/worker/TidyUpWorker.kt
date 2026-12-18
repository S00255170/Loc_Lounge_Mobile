package com.example.locloungemobile.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.locloungemobile.data.LocLoungeDatabase
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Daily background job: moves finished bookings to Past and deletes
 * past bookings older than the limit chosen in Settings.
 */
class TidyUpWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = LocLoungeDatabase.getDatabase(applicationContext)
        val now = System.currentTimeMillis()
        db.bookingDao().markCompleted(now)

        val months = db.profileDao().getOnce()?.keepPastMonths ?: 6
        val cutoff = ZonedDateTime.now().minusMonths(months.toLong()).toInstant().toEpochMilli()
        db.bookingDao().deleteCompletedBefore(cutoff)
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "daily_tidy_up"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<TidyUpWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
