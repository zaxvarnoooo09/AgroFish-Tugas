package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Tabel AquacultureActivities: pemberian pakan, kondisi kolam, kematian ikan, pemeriksaan.
 * Suhu dan pH diisi MANUAL oleh pengguna (aplikasi tidak memakai sensor IoT).
 */
@Entity(tableName = "aquaculture_activities",
        foreignKeys = {
                @ForeignKey(entity = Pond.class, parentColumns = "id",
                        childColumns = "pondId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = FishStock.class, parentColumns = "id",
                        childColumns = "stockId", onDelete = ForeignKey.SET_NULL)},
        indices = {@Index("pondId"), @Index("stockId")})
public class AquacultureActivity {
    public static final String FEED = "Pemberian Pakan";
    public static final String CONDITION = "Kondisi Kolam";
    public static final String DEATH = "Kematian Ikan";
    public static final String CHECK = "Pemeriksaan";
    public static final String[] TYPES = {FEED, CONDITION, DEATH, CHECK};

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long pondId;
    public Long stockId;
    public String type;
    public String date;
    /** Kg pakan (Pemberian Pakan) atau jumlah ekor mati (Kematian Ikan). */
    public double amount;
    public Double temperature;
    public Double ph;
    public String notes;
    public boolean isDemo;
}
