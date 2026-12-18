package com.agrofish.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Tabel Users: profil pengguna aplikasi (aplikasi bersifat offline, satu pengguna lokal). */
@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String role;
}
