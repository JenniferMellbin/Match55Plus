package com.example.match55plus

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

private const val WORK_NAME = "nytt-i-appen"
private const val CHANNEL = "nytt"
private const val SECONDS = "seconds"
private const val NANOS = "nanos"

// Sidan som ska öppnas när man trycker på notisen
internal const val EXTRA_PAGE = "sida"

// Valet i Inställningar och det senaste som telefonen har sagt till om
internal class NoticeSettings(private val context: Context) {
    private val values = context.getSharedPreferences("notices", Context.MODE_PRIVATE)

    val enabled: Boolean get() = values.getBoolean("enabled", false)

    // Bara det som händer efter den här tiden ger en notis
    var lastSeen: Timestamp
        get() = Timestamp(values.getLong(SECONDS, 0), values.getInt(NANOS, 0))
        set(time) = values.edit().putLong(SECONDS, time.seconds).putInt(NANOS, time.nanoseconds).apply()

    // Får appen visa notiser? Äldre telefoner frågar inte.
    fun isAllowed(): Boolean = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    // Slår på eller av kontrollen var femtonde minut. Oftare tillåter inte Android.
    fun change(enabled: Boolean) {
        values.edit().putBoolean("enabled", enabled).apply()
        val work = WorkManager.getInstance(context)
        if (enabled) {
            lastSeen = Timestamp.now()
            val request = PeriodicWorkRequestBuilder<NewsCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            work.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            work.cancelUniqueWork(WORK_NAME)
        }
    }
}

// Tittar efter nya matchningar och meddelanden när appen är stängd
class NewsCheckWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val settings = NoticeSettings(applicationContext)
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null || !settings.enabled || !settings.isAllowed()) return Result.success()
        try {
            withTimeout(60_000) { check(userId, settings) }
        } catch (cancelled: CancellationException) {
            // Vid stopp avbryts arbetet på riktigt. Tog det för lång tid görs ett nytt försök nästa gång.
            if (isStopped) throw cancelled
        } catch (_: Exception) {
            // Ett nytt försök görs om en kvart
        }
        return Result.success()
    }

    // Hämtar det som har hänt sedan sist och visar högst en notis av varje sort
    private suspend fun check(userId: String, settings: NoticeSettings) {
        val since = settings.lastSeen
        val matches = changedSince(since, "matches", "members", userId)
        val meetups = changedSince(since, "meetups", "participants", userId)
        val latest = (matches + meetups).mapNotNull { it.getTimestamp("lastAt") }.maxOrNull() ?: return
        settings.lastSeen = latest

        // Har appen varit framme är allt redan sett
        if (MainActivity.isVisible) return

        val news = matches.filter { it.getString("closedBy") == null && it.isNewFor(userId) }
        val written = news.count { it.getString("lastFrom") != null }
        val matched = news.size - written
        if (matched > 0) show(1, if (matched == 1) "Du har en ny matchning" else "Du har $matched nya matchningar", AppScreen.Matches)
        if (written > 0) show(2, "Du har nya meddelanden", AppScreen.Matches)
        if (meetups.any { it.getString("lastFrom") != null && it.isNewFor(userId) }) {
            show(3, "Någon har skrivit om en träff du ska på", AppScreen.Meetups)
        }
    }

    private suspend fun changedSince(since: Timestamp, collection: String, members: String, userId: String) =
        FirebaseFirestore.getInstance().collection(collection)
            .whereArrayContains(members, userId)
            .whereGreaterThan("lastAt", since)
            .orderBy("lastAt")
            .get(Source.SERVER).await().documents

    // Något som någon annan har gjort och som du inte har läst
    private fun DocumentSnapshot.isNewFor(userId: String): Boolean {
        val lastAt = getTimestamp("lastAt") ?: return false
        val readAt = (get("readAt") as? Map<*, *>)?.get(userId) as? Timestamp
        return getString("lastFrom") != userId && (readAt == null || readAt < lastAt)
    }

    // Visar en notis utan namn, eftersom andra kan se skärmen. Tillståndet är redan kontrollerat i doWork.
    @SuppressLint("MissingPermission", "NotificationPermission")
    private fun show(id: Int, text: String, page: AppScreen) {
        val context = applicationContext
        val manager = context.getSystemService(NotificationManager::class.java)
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Matchningar och meddelanden", NotificationManager.IMPORTANCE_DEFAULT)
            )
            Notification.Builder(context, CHANNEL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        val open = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_PAGE, page.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val notification = builder
            .setSmallIcon(R.drawable.ic_notice)
            .setContentTitle("Match55plus")
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
        manager.notify(id, notification)
    }
}
