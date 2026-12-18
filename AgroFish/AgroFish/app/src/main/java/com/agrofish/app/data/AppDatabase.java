package com.agrofish.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.agrofish.app.data.dao.AgricultureDao;
import com.agrofish.app.data.dao.AquacultureDao;
import com.agrofish.app.data.dao.HarvestDao;
import com.agrofish.app.data.dao.ReminderDao;
import com.agrofish.app.data.dao.UserDao;
import com.agrofish.app.data.entity.AgricultureActivity;
import com.agrofish.app.data.entity.AquacultureActivity;
import com.agrofish.app.data.entity.Crop;
import com.agrofish.app.data.entity.Farm;
import com.agrofish.app.data.entity.FishStock;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.data.entity.Pond;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.data.entity.User;

/** Database SQLite (Room) AgroFish. Semua akses harus dilakukan dari thread latar (lihat util/Async). */
@Database(entities = {User.class, Farm.class, Crop.class, AgricultureActivity.class,
        Pond.class, FishStock.class, AquacultureActivity.class, Reminder.class,
        HarvestRecord.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract AgricultureDao agricultureDao();
    public abstract AquacultureDao aquacultureDao();
    public abstract ReminderDao reminderDao();
    public abstract HarvestDao harvestDao();

    private static volatile AppDatabase instance;

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "agrofish.db").build();
                }
            }
        }
        return instance;
    }

    /** Mengembalikan id pengguna lokal; membuatnya bila belum ada. Panggil dari thread latar. */
    public long userId() {
        User u = userDao().first();
        if (u == null) {
            u = new User();
            u.name = "Pengguna";
            u.role = "Petani & Pembudidaya Ikan";
            u.id = userDao().insert(u);
        }
        return u.id;
    }
}
