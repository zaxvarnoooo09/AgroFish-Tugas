package com.agrofish.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.agrofish.app.data.entity.Reminder;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert long insert(Reminder reminder);
    @Update void update(Reminder reminder);
    @Delete void delete(Reminder reminder);
    @Query("SELECT * FROM reminders ORDER BY triggerAt") List<Reminder> getAll();
    @Query("SELECT * FROM reminders WHERE active = 1") List<Reminder> getActive();
    @Query("SELECT * FROM reminders WHERE id = :id") Reminder get(long id);
    @Query("SELECT * FROM reminders WHERE isDemo = 1") List<Reminder> getDemo();
    @Query("DELETE FROM reminders WHERE isDemo = 1") void deleteDemo();
}
