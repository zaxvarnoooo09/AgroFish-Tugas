package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel AgricultureActivities: penyiraman, pemupukan, kondisi tanaman, dan aktivitas lain. */
@Entity(tableName = "agriculture_activities",
        foreignKeys = {
                @ForeignKey(entity = Farm.class, parentColumns = "id",
                        childColumns = "farmId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Crop.class, parentColumns = "id",
                        childColumns = "cropId", onDelete = ForeignKey.SET_NULL)},
        indices = {@Index("farmId"), @Index("cropId")})
public class AgricultureActivity {
    public static final String[] TYPES = {"Penyiraman", "Pemupukan", "Kondisi Tanaman", "Lainnya"};

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long farmId;
    public Long cropId;
    public String type;
    public String date;
    /** Keterangan singkat: jenis pupuk, kondisi tanaman, dll. */
    public String detail;
    public String notes;
    public boolean isDemo;
}
