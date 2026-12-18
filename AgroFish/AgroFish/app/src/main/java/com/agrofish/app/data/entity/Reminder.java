package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel Reminders: pengingat penyiraman, pemupukan, pakan, pemeriksaan kolam, jadwal panen. */
@Entity(tableName = "reminders",
        foreignKeys = {
                @ForeignKey(entity = Farm.class, parentColumns = "id",
                        childColumns = "farmId", onDelete = ForeignKey.SET_NULL),
                @ForeignKey(entity = Pond.class, parentColumns = "id",
                        childColumns = "pondId", onDelete = ForeignKey.SET_NULL)},
        indices = {@Index("farmId"), @Index("pondId")})
public class Reminder {
    public static final String[] CATEGORIES = {"Penyiraman", "Pemupukan", "Pemberian Pakan Ikan",
            "Pemeriksaan Kolam", "Jadwal Panen"};

    @PrimaryKey(autoGenerate = true)
    public long id;
    public String category;
    public String title;
    public String notes;
    /** Waktu pengingat (epoch millis). Untuk pengingat harian, diperbarui setiap kali berbunyi. */
    public long triggerAt;
    public boolean repeatDaily;
    public boolean active;
    public Long farmId;
    public Long pondId;
    public boolean isDemo;
}
