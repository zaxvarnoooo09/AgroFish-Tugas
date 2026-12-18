package com.agrofish.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/** Penyimpanan pengaturan sederhana (SharedPreferences). */
public final class Prefs {
    public static final String KEY_SEEDED = "demo_seeded";
    public static final String KEY_NOTIF = "notif_enabled";

    private Prefs() {}

    public static SharedPreferences get(Context c) {
        return c.getApplicationContext().getSharedPreferences("agrofish_prefs", Context.MODE_PRIVATE);
    }
}
