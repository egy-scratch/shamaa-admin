package com.egywarsha.shamaa.admin.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.egywarsha.shamaa.admin.MainActivity
import com.egywarsha.shamaa.admin.R
import com.egywarsha.shamaa.admin.data.Repo
import kotlinx.coroutines.delay

/**
 * إشعارات محلية: التطبيق بيسأل السيرفر كل ٣٠ ثانية وهو مفتوح، ولو وصل طلب جديد
 * بيطلع إشعار في الجهاز. الإشعار والتطبيق مقفول محتاج FCM من السيرفر (مش مفعّل).
 */
object Notifier {
    private const val CHANNEL_ID = "shamaa_admin_orders"
    private const val PREFS = "shamaa_admin_notify"
    private const val KEY_LAST = "last_seen_order_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java)
            val ch = NotificationChannel(CHANNEL_ID, "طلبات جديدة", NotificationManager.IMPORTANCE_DEFAULT)
            ch.description = "طلبات ومزوّدين جداد على شمعة"
            mgr.createNotificationChannel(ch)
        }
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun show(context: Context, title: String, body: String) {
        if (!canPost(context)) return
        val intent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 100000).toInt(), n) }
    }

    /** يراقب الطلبات الجديدة ويطلّع إشعار أول مرة يشوفها */
    suspend fun watch(repo: Repo, context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        while (true) {
            val feed = runCatching { repo.feed() }.getOrNull()
            val newest = feed?.firstOrNull { it.kind == "order" }
            if (newest != null) {
                val last = prefs.getString(KEY_LAST, null)
                if (last == null) {
                    prefs.edit().putString(KEY_LAST, newest.id).apply()
                } else if (last != newest.id) {
                    val fresh = feed.filter { it.kind == "order" }.takeWhile { it.id != last }
                    prefs.edit().putString(KEY_LAST, newest.id).apply()
                    fresh.forEach { item -> show(context, item.title, item.body) }
                }
            }
            delay(30_000L)
        }
    }
}
