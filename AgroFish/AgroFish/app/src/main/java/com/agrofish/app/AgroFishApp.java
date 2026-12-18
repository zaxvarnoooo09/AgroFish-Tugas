package com.agrofish.app;

import android.app.Application;
import android.content.Context;

import com.agrofish.app.reminder.ReminderScheduler;

public class AgroFishApp extends Application {
    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext();
        ReminderScheduler.createChannel(this);
    }

    public static Context ctx() {
        return appContext;
    }
}
