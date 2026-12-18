package com.example.locloungemobile.worker

import android.content.Context
import androidx.work.Constraints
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

    override suspend fun doWork(): Result = try {
        val db = LocLoungeDatabase.getDatabase(applicationContext)
        val now = System.currentTimeMillis()
        db.bookingDao().markCompleted(now)

        val months = db.profileDao().getOnce()?.keepPastMonths ?: 6
        val cutoff = ZonedDateTime.now().minusMonths(months.toLong()).toInstant().toEpochMilli()
        db.bookingDao().deleteCompletedBefore(cutoff)
        Result.success()
    } catch (e: Exception) {
        // Try again later, but give up after 3 attempts
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }

    companion object {
        const val WORK_NAME = "daily_tidy_up"

        fun schedule(context: Context) {
            // Only run when the battery isn't low
            val constraints = Constraints.Builder().setRequiresBatteryNotLow(true).build()
            val request = PeriodicWorkRequestBuilder<TidyUpWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build()
            // UPDATE keeps the schedule but applies the new constraint to an existing job
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
