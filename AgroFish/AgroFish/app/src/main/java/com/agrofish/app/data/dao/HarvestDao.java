package com.agrofish.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.agrofish.app.data.entity.HarvestRecord;

import java.util.List;

@Dao
public interface HarvestDao {
    @Insert long insert(HarvestRecord record);
    @Delete void delete(HarvestRecord record);

    @Query("SELECT * FROM harvest_records WHERE farmId = :farmId ORDER BY date DESC, id DESC")
    List<HarvestRecord> getByFarm(long farmId);

    @Query("SELECT * FROM harvest_records WHERE pondId = :pondId ORDER BY date DESC, id DESC")
    List<HarvestRecord> getByPond(long pondId);

    @Query("SELECT * FROM harvest_records WHERE date BETWEEN :from AND :to ORDER BY date DESC, id DESC")
    List<HarvestRecord> getBetween(String from, String to);

    @Query("SELECT COALESCE(SUM(quantityKg), 0) FROM harvest_records WHERE sector = :sector")
    double totalBySector(String sector);
}
