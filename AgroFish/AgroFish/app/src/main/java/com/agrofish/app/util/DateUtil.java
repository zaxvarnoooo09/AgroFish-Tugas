package com.agrofish.app.util;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.function.Consumer;

/** Utilitas tanggal. Tanggal disimpan sebagai teks ISO (yyyy-MM-dd) agar mudah difilter. */
public final class DateUtil {
    private static final Locale ID = new Locale("id", "ID");

    private DateUtil() {}

    public static String iso(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static String today() {
        return iso(Calendar.getInstance());
    }

    public static String daysFromToday(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return iso(c);
    }

    public static Calendar parse(String iso) {
        Calendar c = Calendar.getInstance();
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            if (d != null) c.setTime(d);
        } catch (Exception ignored) {
        }
        return c;
    }

    /** "2026-12-18" -> "18 Des 2026". */
    public static String display(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        return new SimpleDateFormat("dd MMM yyyy", ID).format(parse(iso).getTime());
    }

    public static String displayLong(long millis) {
        return new SimpleDateFormat("EEEE, dd MMMM yyyy", ID).format(new Date(millis));
    }

    public static String dateTime(long millis) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", ID).format(new Date(millis));
    }

    public static String time(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(millis));
    }

    public static String isoOf(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(millis));
    }

    /** Menggabungkan tanggal ISO dan jam "HH:mm" menjadi epoch millis. */
    public static long millis(String isoDate, String hhmm) {
        Calendar c = parse(isoDate);
        String[] p = hhmm.split(":");
        c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(p[0]));
        c.set(Calendar.MINUTE, Integer.parseInt(p[1]));
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static int minuteOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    public static void pickDate(Context ctx, String initialIso, Consumer<String> onPicked) {
        Calendar c = (initialIso == null || initialIso.isEmpty()) ? Calendar.getInstance() : parse(initialIso);
        new DatePickerDialog(ctx, (view, y, m, d) -> {
            Calendar r = Calendar.getInstance();
            r.set(y, m, d, 0, 0, 0);
            onPicked.accept(iso(r));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    public static void pickTime(Context ctx, String initialHhmm, Consumer<String> onPicked) {
        int h = 7, m = 0;
        if (initialHhmm != null && initialHhmm.contains(":")) {
            String[] p = initialHhmm.split(":");
            h = Integer.parseInt(p[0]);
            m = Integer.parseInt(p[1]);
        }
        new TimePickerDialog(ctx, (view, hour, minute) ->
                onPicked.accept(String.format(Locale.US, "%02d:%02d", hour, minute)), h, m, true).show();
    }
}
