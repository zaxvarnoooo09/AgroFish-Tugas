package com.agrofish.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.agrofish.app.data.entity.AgricultureActivity;
import com.agrofish.app.data.entity.Crop;
import com.agrofish.app.data.entity.Farm;

import java.util.List;

@Dao
public interface AgricultureDao {
    // ---- Lahan ----
    @Insert long insertFarm(Farm farm);
    @Update void updateFarm(Farm farm);
    @Delete void deleteFarm(Farm farm);
    @Query("SELECT * FROM farms ORDER BY name") List<Farm> getFarms();
    @Query("SELECT * FROM farms WHERE id = :id") Farm getFarm(long id);
    @Query("SELECT COUNT(*) FROM farms") int countFarms();
    @Query("SELECT COUNT(*) FROM farms WHERE isDemo = 1") int countDemoFarms();
    @Query("DELETE FROM farms WHERE isDemo = 1") void deleteDemoFarms();

    // ---- Tanaman ----
    @Insert long insertCrop(Crop crop);
    @Update void updateCrop(Crop crop);
    @Delete void deleteCrop(Crop crop);
    @Query("SELECT * FROM crops WHERE farmId = :farmId ORDER BY plantDate DESC, id DESC")
    List<Crop> getCrops(long farmId);
    @Query("SELECT * FROM crops WHERE id = :id") Crop getCrop(long id);
    @Query("SELECT COUNT(*) FROM crops WHERE farmId = :farmId") int countCrops(long farmId);
    @Query("SELECT COUNT(*) FROM crops WHERE status = 'Tumbuh'") int countGrowingCrops();

    // ---- Aktivitas ----
    @Insert long insertActivity(AgricultureActivity activity);
    @Delete void deleteActivity(AgricultureActivity activity);
    @Query("SELECT * FROM agriculture_activities WHERE farmId = :farmId ORDER BY date DESC, id DESC")
    List<AgricultureActivity> getActivities(long farmId);
    @Query("SELECT * FROM agriculture_activities WHERE date BETWEEN :from AND :to ORDER BY date DESC, id DESC")
    List<AgricultureActivity> getActivitiesBetween(String from, String to);
}
