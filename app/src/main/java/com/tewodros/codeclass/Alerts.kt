package com.tewodros.codeclass

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

// Schedules the alarms: 20 minutes before each class, and 08:00 the day before each deadline.
object Alerts {
    const val CHANNEL = "class_alerts"
    private const val REMIND_MINUTES = 20
    private const val CLASS_BASE = 100
    private const val DEADLINE_BASE = 500

    fun createChannel(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Class alerts", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    fun canScheduleExact(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        return ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    // Returns how many alarms were set
    fun scheduleAll(ctx: Context): Int {
        cancelAll(ctx)
        val store = Store(ctx)
        val now = ZonedDateTime.now()
        var count = 0

        store.loadClasses().forEachIndexed { i, c ->
            if (c.free) return@forEachIndexed
            val at = nextClassTrigger(c, now) ?: return@forEachIndexed
            val body = c.subject + " (" + c.time + (if (c.night) " night" else "") + ")" +
                (c.room?.let { " - $it" } ?: "")
            val speak = c.subject.replace(Regex("\\(.*?\\)"), "").trim()
            setAlarm(ctx, CLASS_BASE + i, at, "Class in $REMIND_MINUTES minutes", body, speak)
            count++
        }

        store.loadDeadlines().forEachIndexed { i, d ->
            val at = LocalDate.parse(d.iso).minusDays(1).atTime(8, 0).atZone(now.zone)
            if (at.isAfter(now)) {
                setAlarm(
                    ctx, DEADLINE_BASE + i, at,
                    "Deadline tomorrow",
                    d.title + " (" + Eth.text(d.iso) + ")",
                    "Deadline tomorrow. " + d.title
                )
                count++
            }
        }
        return count
    }

    // Next time (after now) that this class's reminder should ring
    private fun nextClassTrigger(c: ClassItem, now: ZonedDateTime): ZonedDateTime? {
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(c.time.trim()) ?: return null
        val ethHour = m.groupValues[1].toInt()
        val minute = m.groupValues[2].toInt()

        // Ethiopian clock: 0:00 is 6:00 AM (day) or 6:00 PM (night)
        var hour = if (c.night) (ethHour + 18) % 24 else ethHour + 6
        var dayIdx = c.day
        if (hour >= 24) { hour -= 24; dayIdx += 1 }
        if (c.night && hour < 6) dayIdx += 1

        var total = hour * 60 + minute - REMIND_MINUTES
        if (total < 0) { total += 1440; dayIdx -= 1 }
        dayIdx = ((dayIdx % 7) + 7) % 7

        var at = now
            .with(TemporalAdjusters.nextOrSame(DayOfWeek.of(dayIdx + 1)))
            .withHour(total / 60).withMinute(total % 60).withSecond(0).withNano(0)
        if (!at.isAfter(now)) at = at.plusWeeks(1)
        return at
    }

    private fun alarmIntent(ctx: Context): Intent = Intent(ctx, AlarmReceiver::class.java)

    private fun setAlarm(ctx: Context, id: Int, at: ZonedDateTime, title: String, body: String, speak: String) {
        val intent = alarmIntent(ctx)
            .putExtra("id", id)
            .putExtra("title", title)
            .putExtra("body", body)
            .putExtra("speak", speak)
        val pi = PendingIntent.getBroadcast(
            ctx, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = ctx.getSystemService(AlarmManager::class.java)
        val millis = at.toInstant().toEpochMilli()
        if (canScheduleExact(ctx)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    private fun cancelAll(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val ids = (CLASS_BASE until CLASS_BASE + 300) + (DEADLINE_BASE until DEADLINE_BASE + 300)
        for (id in ids) {
            val pi = PendingIntent.getBroadcast(
                ctx, id, alarmIntent(ctx), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        }
    }
}

// Runs when an alarm rings: shows the notification and speaks it 3 times.
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getIntExtra("id", 0)
        val title = intent.getStringExtra("title") ?: "CodeClass"
        val body = intent.getStringExtra("body") ?: ""
        val speak = intent.getStringExtra("speak") ?: ""

        Alerts.createChannel(ctx)
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(ctx, Alerts.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(id, notification)

        // Set next week's alarm (and the others) again
        Alerts.scheduleAll(ctx)

        if (speak.isNotEmpty()) {
            val pending = goAsync()
            Speaker.speak(ctx, speak, 3) { pending.finish() }
        }
    }
}

// Re-sets the alarms after the phone restarts or the app is updated.
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Alerts.scheduleAll(ctx)
    }
}

object Speaker {
    fun speak(ctx: Context, text: String, times: Int, whenFinished: () -> Unit) {
        val finished = AtomicBoolean(false)
        var tts: TextToSpeech? = null

        fun finish() {
            if (finished.compareAndSet(false, true)) {
                tts?.shutdown()
                whenFinished()
            }
        }

        tts = TextToSpeech(ctx.applicationContext) { status ->
            val engine = tts
            if (status != TextToSpeech.SUCCESS || engine == null) {
                finish()
                return@TextToSpeech
            }
            engine.language = Locale.US
            engine.setSpeechRate(0.9f)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onError(utteranceId: String?) { finish() }
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == "last") finish()
                }
            })
            for (i in 0 until times) {
                val uid = if (i == times - 1) "last" else "u$i"
                engine.speak(text, TextToSpeech.QUEUE_ADD, null, uid)
            }
        }

        // Safety: never keep the receiver alive more than 40 seconds
        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 40_000)
    }
}
