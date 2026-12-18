package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel FishStocks: jenis ikan, populasi, dan tanggal penebaran benih pada kolam. */
@Entity(tableName = "fish_stocks",
        foreignKeys = @ForeignKey(entity = Pond.class, parentColumns = "id",
                childColumns = "pondId", onDelete = ForeignKey.CASCADE),
        indices = @Index("pondId"))
public class FishStock {
    public static final String STATUS_ACTIVE = "Aktif";
    public static final String STATUS_HARVESTED = "Dipanen";

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long pondId;
    public String species;
    public int initialCount;
    public int currentCount;
    /** Tanggal penebaran benih, format ISO yyyy-MM-dd. */
    public String stockDate;
    public String status;
    public String notes;
    public boolean isDemo;
}
