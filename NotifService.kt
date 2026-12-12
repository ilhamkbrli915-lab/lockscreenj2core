package com.ilham.s26lock

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class NotifService : NotificationListenerService() {

    companion object {
        @Volatile
        var snapshot: String = "[]"
    }

    override fun onListenerConnected() = refresh()
    override fun onNotificationPosted(sbn: StatusBarNotification) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification) = refresh()

    private fun refresh() {
        val arr = JSONArray()
        try {
            val active: Array<StatusBarNotification> = activeNotifications ?: emptyArray()
            for (sbn in active) {
                val n = sbn.notification
                if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) continue
                if (sbn.packageName == packageName) continue
                val ex = n.extras
                val title = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
                val text = (ex.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: ex.getCharSequence(Notification.EXTRA_TEXT))?.toString() ?: ""
                if (title.isEmpty() && text.isEmpty()) continue
                val app = try {
                    packageManager.getApplicationLabel(
                        packageManager.getApplicationInfo(sbn.packageName, 0)
                    ).toString()
                } catch (e: Exception) {
                    sbn.packageName
                }
                val o = JSONObject()
                o.put("app", app)
                o.put("title", title)
                o.put("text", text)
                o.put("time", sbn.postTime)
                arr.put(o)
            }
        } catch (e: Exception) {
        }
        snapshot = arr.toString()
        MainActivity.instance?.push()
    }
}
