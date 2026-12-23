package com.lefilou20studio.versmes18ans

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.app.Notification
import org.json.JSONArray

/**
 * Notifications aux étapes importantes du compte à rebours (suggestion du testeur joseeeg18).
 *
 * La page web calcule les jalons (1 an, 6 mois, 100 jours, 30 jours, 7 jours, 1 jour
 * restants et le jour des 18 ans) et les envoie ici via le pont JavaScript.
 * Les alarmes sont inexactes : aucune permission d'alarme exacte n'est requise,
 * un léger décalage est sans importance à l'échelle d'une journée.
 * Reprogrammer les mêmes jalons remplace les alarmes existantes (même code de requête),
 * donc rouvrir l'application ne crée aucun doublon.
 */
object MilestoneNotifications {
    private const val PREFS = "milestones"
    private const val KEY_JSON = "scheduled"
    private const val KEY_PERMISSION_ASKED = "permission_asked"
    const val CHANNEL_ID = "jalons_compte_a_rebours"
    private const val REQUEST_CODE_BASE = 1800
    private const val MAX_MILESTONES = 16

    data class Milestone(val triggerAtMillis: Long, val title: String, val text: String)

    /** Enregistre les jalons et programme une alarme pour chacun de ceux encore à venir. */
    fun schedule(context: Context, milestones: List<Milestone>) {
        val now = System.currentTimeMillis()
        val upcoming = milestones
            .filter { it.triggerAtMillis > now }
            .sortedBy { it.triggerAtMillis }
            .take(MAX_MILESTONES)

        // Annule d'abord toutes les alarmes précédentes (changement de date de naissance).
        cancelAll(context)

        val json = JSONArray()
        upcoming.forEach { milestone ->
            json.put(
                org.json.JSONObject()
                    .put("at", milestone.triggerAtMillis)
                    .put("title", milestone.title)
                    .put("text", milestone.text)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_JSON, json.toString())
            .apply()

        createChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        upcoming.forEachIndexed { index, milestone ->
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                milestone.triggerAtMillis,
                pendingIntent(context, index, milestone)
            )
        }
        Log.i("VersMes18Ans", "Jalons programmés : ${upcoming.size}")
    }

    /** Reprogramme les jalons enregistrés (après un redémarrage de l'appareil). */
    fun rescheduleSaved(context: Context) {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_JSON, null) ?: return
        val milestones = try {
            val json = JSONArray(raw)
            List(json.length()) { i ->
                val item = json.getJSONObject(i)
                Milestone(item.getLong("at"), item.getString("title"), item.getString("text"))
            }
        } catch (e: Exception) {
            Log.w("VersMes18Ans", "Jalons illisibles : ${e.message}")
            return
        }
        schedule(context, milestones)
    }

    fun hasUpcoming(context: Context): Boolean {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_JSON, null) ?: return false
        return try {
            val json = JSONArray(raw)
            val now = System.currentTimeMillis()
            (0 until json.length()).any { json.getJSONObject(it).getLong("at") > now }
        } catch (e: Exception) {
            false
        }
    }

    /** Vrai si la permission de notification doit être demandée (une seule fois). */
    fun shouldRequestPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_PERMISSION_ASKED, false)) return false
        prefs.edit().putBoolean(KEY_PERMISSION_ASKED, true).apply()
        return true
    }

    fun show(context: Context, id: Int, title: String, text: String) {
        createChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Log.i("VersMes18Ans", "Notification de jalon sans permission, ignorée.")
            return
        }
        val openApp = PendingIntent.getActivity(
            context,
            REQUEST_CODE_BASE + 100,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        val notification = builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(REQUEST_CODE_BASE + id, notification)
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Étapes du compte à rebours",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notification aux grandes étapes avant tes 18 ans " +
                    "(1 an, 6 mois, 100 jours, 30 jours, 7 jours, 1 jour et le jour J)."
            }
        )
    }

    private fun pendingIntent(context: Context, index: Int, milestone: Milestone): PendingIntent {
        val intent = Intent(context, MilestoneReceiver::class.java).apply {
            putExtra(MilestoneReceiver.EXTRA_ID, index)
            putExtra(MilestoneReceiver.EXTRA_TITLE, milestone.title)
            putExtra(MilestoneReceiver.EXTRA_TEXT, milestone.text)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + index,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (index in 0 until MAX_MILESTONES) {
            val intent = Intent(context, MilestoneReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_BASE + index,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }
}

/** Reçoit l'alarme d'un jalon et affiche la notification. */
class MilestoneReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        MilestoneNotifications.show(
            context,
            intent.getIntExtra(EXTRA_ID, 0),
            intent.getStringExtra(EXTRA_TITLE) ?: "Vers mes 18 ans",
            intent.getStringExtra(EXTRA_TEXT) ?: ""
        )
    }

    companion object {
        const val EXTRA_ID = "milestone_id"
        const val EXTRA_TITLE = "milestone_title"
        const val EXTRA_TEXT = "milestone_text"
    }
}

/** Les alarmes ne survivent pas à un redémarrage : on reprogramme les jalons enregistrés. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MilestoneNotifications.rescheduleSaved(context)
        }
    }
}
