package com.agrofish.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.agrofish.app.data.entity.AquacultureActivity;
import com.agrofish.app.data.entity.FishStock;
import com.agrofish.app.data.entity.Pond;

import java.util.List;

@Dao
public interface AquacultureDao {
    // ---- Kolam ----
    @Insert long insertPond(Pond pond);
    @Update void updatePond(Pond pond);
    @Delete void deletePond(Pond pond);
    @Query("SELECT * FROM ponds ORDER BY name") List<Pond> getPonds();
    @Query("SELECT * FROM ponds WHERE id = :id") Pond getPond(long id);
    @Query("SELECT COUNT(*) FROM ponds") int countPonds();
    @Query("SELECT COUNT(*) FROM ponds WHERE isDemo = 1") int countDemoPonds();
    @Query("DELETE FROM ponds WHERE isDemo = 1") void deleteDemoPonds();

    // ---- Populasi ikan ----
    @Insert long insertStock(FishStock stock);
    @Update void updateStock(FishStock stock);
    @Delete void deleteStock(FishStock stock);
    @Query("SELECT * FROM fish_stocks WHERE pondId = :pondId ORDER BY stockDate DESC, id DESC")
    List<FishStock> getStocks(long pondId);
    @Query("SELECT * FROM fish_stocks WHERE id = :id") FishStock getStock(long id);
    @Query("SELECT COUNT(*) FROM fish_stocks WHERE pondId = :pondId AND status = 'Aktif'")
    int countActiveStocks(long pondId);
    @Query("SELECT COALESCE(SUM(currentCount), 0) FROM fish_stocks WHERE status = 'Aktif'")
    long totalFish();
    @Query("SELECT COALESCE(SUM(currentCount), 0) FROM fish_stocks WHERE pondId = :pondId AND status = 'Aktif'")
    long totalFishInPond(long pondId);

    // ---- Aktivitas ----
    @Insert long insertActivity(AquacultureActivity activity);
    @Delete void deleteActivity(AquacultureActivity activity);
    @Query("SELECT * FROM aquaculture_activities WHERE pondId = :pondId ORDER BY date DESC, id DESC")
    List<AquacultureActivity> getActivities(long pondId);
    @Query("SELECT * FROM aquaculture_activities WHERE date BETWEEN :from AND :to ORDER BY date DESC, id DESC")
    List<AquacultureActivity> getActivitiesBetween(String from, String to);
}
