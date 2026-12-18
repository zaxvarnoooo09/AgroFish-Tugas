package com.agrofish.app.util;

import android.content.Context;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.util.Locale;

public final class UiUtil {
    private UiUtil() {}

    public interface IntCallback {
        void call(int index);
    }

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static void toast(Context c, String msg) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }

    public static void confirm(Context c, String title, String message, Runnable onYes) {
        new MaterialAlertDialogBuilder(c)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Ya, hapus", (d, w) -> onYes.run())
                .setNegativeButton("Batal", null)
                .show();
    }

    public static void confirmAction(Context c, String title, String message, String yesLabel, Runnable onYes) {
        new MaterialAlertDialogBuilder(c)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(yesLabel, (d, w) -> onYes.run())
                .setNegativeButton("Batal", null)
                .show();
    }

    public static void popup(View anchor, String[] items, IntCallback cb) {
        PopupMenu menu = new PopupMenu(anchor.getContext(), anchor);
        for (int i = 0; i < items.length; i++) menu.getMenu().add(0, i, i, items[i]);
        menu.setOnMenuItemClickListener(item -> {
            cb.call(item.getItemId());
            return true;
        });
        menu.show();
    }

    /** Format angka untuk tampilan, mis. 1250.5 -> "1.250,5". */
    public static String fmt(double v) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(2);
        return nf.format(v);
    }

    /** Angka untuk diisi ulang ke kolom input (tanpa pemisah ribuan). */
    public static String plain(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
        return String.valueOf(v);
    }

    public static String nz(String s) {
        return s == null ? "" : s;
    }

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
