package com.xpwot.arena

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class UpiNotificationListener : NotificationListenerService() {

    private val watchedPackages = setOf(
        "com.bharatpe.merchant",
        "com.phonepe.app",
        "com.phonepe.app.business",
        "com.google.android.apps.nbu.paisa.user",
        "net.one97.paytm"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        if (!watchedPackages.contains(pkg)) return
        val extras = sbn.notification?.extras ?: return
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val combined = "$title $text".trim()
        if (!combined.contains("received", ignoreCase = true) && !combined.contains("₹") && !combined.contains("Rs", ignoreCase = true)) {
            return
        }
        val prefs = getSharedPreferences("xpwot_arena", MODE_PRIVATE)
        val serverUrl = (prefs.getString("server_url", "https://xpwot-arena.pwot--ensi--ebsite--tarter.workers.dev/")
            ?: "https://xpwot-arena.pwot--ensi--ebsite--tarter.workers.dev/").trimEnd('/')
        val adminPass = prefs.getString("admin_pass", "") ?: ""

        thread {
            try {
                val conn = URL("$serverUrl/api/admin/auto-verify-upi").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("X-Admin-Pass", adminPass)
                conn.doOutput = true
                val body = JSONObject().put("sms", combined).toString()
                conn.outputStream.use { it.write(body.toByteArray()) }
                conn.responseCode
                conn.disconnect()
            } catch (_: Exception) {
            }
        }
    }
}
