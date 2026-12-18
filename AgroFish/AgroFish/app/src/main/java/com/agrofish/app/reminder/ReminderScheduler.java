package com.agrofish.app.reminder;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.agrofish.app.data.entity.Reminder;

/** Menjadwalkan notifikasi lokal memakai AlarmManager (tanpa izin alarm tepat waktu). */
public final class ReminderScheduler {
    public static final String CHANNEL_ID = "agrofish_reminder";
    public static final String EXTRA_ID = "reminder_id";
    private static final long DAY = 24L * 60 * 60 * 1000;

    private ReminderScheduler() {}

    public static void createChannel(Context c) {
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Pengingat AgroFish",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Pengingat penyiraman, pemupukan, pakan ikan, pemeriksaan kolam, dan panen");
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    private static PendingIntent pendingIntent(Context c, long id) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra(EXTRA_ID, id);
        return PendingIntent.getBroadcast(c, (int) id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Waktu bunyi berikutnya, atau -1 bila pengingat sekali jalan sudah lewat. */
    public static long nextTime(Reminder r, long now) {
        if (r.triggerAt > now) return r.triggerAt;
        if (!r.repeatDaily) return -1;
        long n = (now - r.triggerAt) / DAY + 1;
        return r.triggerAt + n * DAY;
    }

    public static void schedule(Context c, Reminder r) {
        cancel(c, r.id);
        if (!r.active) return;
        long at = nextTime(r, System.currentTimeMillis());
        if (at < 0) return;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent(c, r.id));
        }
    }

    public static void cancel(Context c, long reminderId) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pendingIntent(c, reminderId));
    }
}
