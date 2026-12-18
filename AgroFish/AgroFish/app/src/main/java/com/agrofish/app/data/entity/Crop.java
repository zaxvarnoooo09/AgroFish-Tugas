package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel Crops: jenis tanaman pada suatu lahan beserta tanggal tanam. */
@Entity(tableName = "crops",
        foreignKeys = @ForeignKey(entity = Farm.class, parentColumns = "id",
                childColumns = "farmId", onDelete = ForeignKey.CASCADE),
        indices = @Index("farmId"))
public class Crop {
    public static final String STATUS_GROWING = "Tumbuh";
    public static final String STATUS_HARVESTED = "Dipanen";

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long farmId;
    public String name;
    /** Format ISO yyyy-MM-dd. */
    public String plantDate;
    public String status;
    public String notes;
    public boolean isDemo;
}
