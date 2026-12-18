package com.agrofish.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.Reminder;

import java.util.List;

/** Menjadwalkan ulang semua pengingat aktif setelah perangkat dihidupkan ulang. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        final Context app = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                List<Reminder> list = AppDatabase.get(app).reminderDao().getActive();
                for (Reminder r : list) ReminderScheduler.schedule(app, r);
            } catch (Exception ignored) {
            } finally {
                pending.finish();
            }
        }).start();
    }
}
