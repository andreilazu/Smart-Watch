package com.example.myapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entity.HealthSnapshot
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(snapshot: HealthSnapshot)

    @Query("SELECT * FROM health_snapshots WHERE dayKey = :dayKey")
    suspend fun getForDay(dayKey: Int): HealthSnapshot?

    @Query("SELECT * FROM health_snapshots ORDER BY dayKey DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<HealthSnapshot>>
}
