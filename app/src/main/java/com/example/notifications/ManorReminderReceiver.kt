package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ManorReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        ManorNotificationHelper.showManorEventNotification(context, eventIndex = daySeed)
    }
}
