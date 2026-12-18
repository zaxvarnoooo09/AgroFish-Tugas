package com.agrofish.app.data;

import android.content.Context;

import com.agrofish.app.data.entity.AgricultureActivity;
import com.agrofish.app.data.entity.AquacultureActivity;
import com.agrofish.app.data.entity.Crop;
import com.agrofish.app.data.entity.Farm;
import com.agrofish.app.data.entity.FishStock;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.data.entity.Pond;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.reminder.ReminderScheduler;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.Prefs;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Data contoh untuk demonstrasi. Semua baris diberi flag isDemo = true dan ditampilkan dengan label DEMO.
 * Angka-angka di sini BUKAN hasil produksi nyata.
 */
public final class DemoData {
    private DemoData() {}

    public static void seedIfFirstRun(Context c) {
        if (Prefs.get(c).getBoolean(Prefs.KEY_SEEDED, false)) return;
        seed(c);
        Prefs.get(c).edit().putBoolean(Prefs.KEY_SEEDED, true).apply();
    }

    /** Menghapus data demo lama (bila ada) lalu mengisi ulang. */
    public static void reseed(Context c) {
        deleteDemo(c);
        seed(c);
    }

    public static void deleteDemo(Context c) {
        AppDatabase db = AppDatabase.get(c);
        for (Reminder r : db.reminderDao().getDemo()) ReminderScheduler.cancel(c, r.id);
        db.reminderDao().deleteDemo();
        db.agricultureDao().deleteDemoFarms(); // tanaman, aktivitas, panen ikut terhapus (CASCADE)
        db.aquacultureDao().deleteDemoPonds();
    }

    public static void seed(Context c) {
        final AppDatabase db = AppDatabase.get(c);
        final long uid = db.userId();
        final List<Reminder> toSchedule = new ArrayList<>();

        db.runInTransaction(() -> {
            // ===== Pertanian =====
            long cabai = farm(db, uid, "Lahan Cabai", 500, "Blok A", "Lahan contoh (data demonstrasi)");
            long tomat = farm(db, uid, "Lahan Tomat", 300, "Blok B", "Lahan contoh (data demonstrasi)");
            long cCabai = crop(db, cabai, "Cabai Rawit", -30);
            long cTomat = crop(db, tomat, "Tomat", -21);

            agri(db, cabai, cCabai, "Penyiraman", -2, "Pagi, 2x selang", "");
            agri(db, cabai, cCabai, "Penyiraman", -1, "Pagi, 2x selang", "");
            agri(db, cabai, cCabai, "Pemupukan", -10, "NPK 16-16-16", "Dosis sesuai anjuran kemasan");
            agri(db, cabai, cCabai, "Kondisi Tanaman", -3, "Sehat, mulai berbunga", "");
            agri(db, tomat, cTomat, "Penyiraman", -1, "Sore hari", "");
            agri(db, tomat, cTomat, "Kondisi Tanaman", -4, "Beberapa daun menguning", "Perlu dipantau");
            harvest(db, HarvestRecord.SECTOR_AGRI, cabai, cCabai, null, null, "Cabai Rawit", -5, 12.5, 0,
                    "Panen contoh (demo)");
            harvest(db, HarvestRecord.SECTOR_AGRI, tomat, cTomat, null, null, "Tomat", -3, 8.0, 0,
                    "Panen contoh (demo)");

            // ===== Akuakultur =====
            long lele = pond(db, uid, "Kolam Lele", 24, "Belakang rumah", "Kolam contoh (data demonstrasi)");
            long nila = pond(db, uid, "Kolam Nila", 40, "Sisi timur", "Kolam contoh (data demonstrasi)");
            long sLele = stock(db, lele, "Lele", 2000, 1950, -40);
            long sNila = stock(db, nila, "Nila", 1500, 1450, -35);

            aqua(db, lele, sLele, AquacultureActivity.FEED, -1, 3.0, null, null, "Pagi");
            aqua(db, lele, sLele, AquacultureActivity.FEED, -2, 3.0, null, null, "Pagi");
            aqua(db, lele, sLele, AquacultureActivity.CONDITION, -2, 0, 28.5, 7.2, "Air jernih");
            aqua(db, lele, sLele, AquacultureActivity.DEATH, -12, 50, null, null, "Kematian awal pasca tebar");
            aqua(db, nila, sNila, AquacultureActivity.FEED, -1, 2.5, null, null, "Sore");
            aqua(db, nila, sNila, AquacultureActivity.CONDITION, -3, 0, 27.8, 7.0, "Air agak keruh");
            aqua(db, nila, sNila, AquacultureActivity.DEATH, -9, 20, null, null, "");
            harvest(db, HarvestRecord.SECTOR_AQUA, null, null, nila, sNila, "Nila", -6, 15.0, 30,
                    "Panen parsial contoh (demo)");

            // ===== Pengingat =====
            toSchedule.add(reminder(db, "Penyiraman", "Siram Lahan Cabai", "Pagi hari", 7, 0, 0, true, cabai, null));
            toSchedule.add(reminder(db, "Pemberian Pakan Ikan", "Beri pakan Kolam Lele", "3 kg pelet", 8, 0, 0, true, null, lele));
            toSchedule.add(reminder(db, "Pemeriksaan Kolam", "Periksa suhu & pH Kolam Nila", "Catat manual", 16, 30, 0, true, null, nila));
            toSchedule.add(reminder(db, "Pemupukan", "Pupuk Lahan Tomat", "NPK", 8, 0, 3, false, tomat, null));
        });

        for (Reminder r : toSchedule) ReminderScheduler.schedule(c, r);
    }

    // ---------- helper ----------
    private static long farm(AppDatabase db, long uid, String name, double area, String loc, String notes) {
        Farm f = new Farm();
        f.userId = uid; f.name = name; f.areaM2 = area; f.location = loc; f.notes = notes; f.isDemo = true;
        return db.agricultureDao().insertFarm(f);
    }

    private static long crop(AppDatabase db, long farmId, String name, int plantDayOffset) {
        Crop c = new Crop();
        c.farmId = farmId; c.name = name; c.plantDate = DateUtil.daysFromToday(plantDayOffset);
        c.status = Crop.STATUS_GROWING; c.notes = ""; c.isDemo = true;
        return db.agricultureDao().insertCrop(c);
    }

    private static void agri(AppDatabase db, long farmId, long cropId, String type, int dayOffset,
                             String detail, String notes) {
        AgricultureActivity a = new AgricultureActivity();
        a.farmId = farmId; a.cropId = cropId; a.type = type; a.date = DateUtil.daysFromToday(dayOffset);
        a.detail = detail; a.notes = notes; a.isDemo = true;
        db.agricultureDao().insertActivity(a);
    }

    private static long pond(AppDatabase db, long uid, String name, double area, String loc, String notes) {
        Pond p = new Pond();
        p.userId = uid; p.name = name; p.areaM2 = area; p.location = loc; p.notes = notes; p.isDemo = true;
        return db.aquacultureDao().insertPond(p);
    }

    private static long stock(AppDatabase db, long pondId, String species, int initial, int current, int dayOffset) {
        FishStock s = new FishStock();
        s.pondId = pondId; s.species = species; s.initialCount = initial; s.currentCount = current;
        s.stockDate = DateUtil.daysFromToday(dayOffset); s.status = FishStock.STATUS_ACTIVE;
        s.notes = ""; s.isDemo = true;
        return db.aquacultureDao().insertStock(s);
    }

    private static void aqua(AppDatabase db, long pondId, long stockId, String type, int dayOffset,
                             double amount, Double temp, Double ph, String notes) {
        AquacultureActivity a = new AquacultureActivity();
        a.pondId = pondId; a.stockId = stockId; a.type = type; a.date = DateUtil.daysFromToday(dayOffset);
        a.amount = amount; a.temperature = temp; a.ph = ph; a.notes = notes; a.isDemo = true;
        db.aquacultureDao().insertActivity(a);
    }

    private static void harvest(AppDatabase db, String sector, Long farmId, Long cropId, Long pondId,
                                Long stockId, String item, int dayOffset, double kg, int count, String notes) {
        HarvestRecord h = new HarvestRecord();
        h.sector = sector; h.farmId = farmId; h.cropId = cropId; h.pondId = pondId; h.stockId = stockId;
        h.itemName = item; h.date = DateUtil.daysFromToday(dayOffset); h.quantityKg = kg;
        h.fishCount = count; h.notes = notes; h.isDemo = true;
        db.harvestDao().insert(h);
    }

    private static Reminder reminder(AppDatabase db, String category, String title, String notes,
                                     int hour, int minute, int dayOffset, boolean daily,
                                     Long farmId, Long pondId) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, dayOffset);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Reminder r = new Reminder();
        r.category = category; r.title = title; r.notes = notes; r.triggerAt = cal.getTimeInMillis();
        r.repeatDaily = daily; r.active = true; r.farmId = farmId; r.pondId = pondId; r.isDemo = true;
        r.id = db.reminderDao().insert(r);
        return r;
    }
}
