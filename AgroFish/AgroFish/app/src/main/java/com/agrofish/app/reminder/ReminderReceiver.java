package com.agrofish.app.reminder;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.ui.MainActivity;
import com.agrofish.app.util.Prefs;

/** Dipanggil AlarmManager saat waktu pengingat tiba: menampilkan notifikasi lalu menjadwalkan ulang bila harian. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        final long id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1);
        if (id < 0) return;
        final Context app = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.get(app);
                Reminder r = db.reminderDao().get(id);
                if (r != null && r.active) {
                    if (Prefs.get(app).getBoolean(Prefs.KEY_NOTIF, true)) {
                        show(app, r);
                    }
                    if (r.repeatDaily) {
                        r.triggerAt = ReminderScheduler.nextTime(r, System.currentTimeMillis());
                        db.reminderDao().update(r);
                        ReminderScheduler.schedule(app, r);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                pending.finish();
            }
        }).start();
    }

    private void show(Context app, Reminder r) {
        NotificationManager nm = app.getSystemService(NotificationManager.class);
        if (nm == null || !nm.areNotificationsEnabled()) return;
        Intent open = new Intent(app, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(app, (int) r.id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String text = (r.notes == null || r.notes.isEmpty()) ? r.category : r.category + " - " + r.notes;
        NotificationCompat.Builder b = new NotificationCompat.Builder(app, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_leaf)
                .setContentTitle(r.title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi);
        nm.notify((int) r.id, b.build());
    }
}
