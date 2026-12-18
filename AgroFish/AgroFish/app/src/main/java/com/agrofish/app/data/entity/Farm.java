package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel Farms: data lahan pertanian milik pengguna. */
@Entity(tableName = "farms",
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "id",
                childColumns = "userId", onDelete = ForeignKey.CASCADE),
        indices = @Index("userId"))
public class Farm {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public String name;
    public double areaM2;
    public String location;
    public String notes;
    public boolean isDemo;
}
