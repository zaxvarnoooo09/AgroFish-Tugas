package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel HarvestRecords: hasil panen pertanian maupun akuakultur (dalam kg). */
@Entity(tableName = "harvest_records",
        foreignKeys = {
                @ForeignKey(entity = Farm.class, parentColumns = "id",
                        childColumns = "farmId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Crop.class, parentColumns = "id",
                        childColumns = "cropId", onDelete = ForeignKey.SET_NULL),
                @ForeignKey(entity = Pond.class, parentColumns = "id",
                        childColumns = "pondId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = FishStock.class, parentColumns = "id",
                        childColumns = "stockId", onDelete = ForeignKey.SET_NULL)},
        indices = {@Index("farmId"), @Index("cropId"), @Index("pondId"), @Index("stockId")})
public class HarvestRecord {
    public static final String SECTOR_AGRI = "Pertanian";
    public static final String SECTOR_AQUA = "Akuakultur";

    @PrimaryKey(autoGenerate = true)
    public long id;
    public String sector;
    public Long farmId;
    public Long cropId;
    public Long pondId;
    public Long stockId;
    /** Nama tanaman / jenis ikan saat dipanen (tetap tersimpan walau data induk dihapus). */
    public String itemName;
    public String date;
    public double quantityKg;
    /** Jumlah ekor yang dipanen (hanya akuakultur, opsional). */
    public int fishCount;
    public String notes;
    public boolean isDemo;
}
