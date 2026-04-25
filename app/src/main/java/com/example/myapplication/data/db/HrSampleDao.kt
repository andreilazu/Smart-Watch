package com.example.myapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entity.HrSample
import kotlinx.coroutines.flow.Flow

@Dao
interface HrSampleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(samples: List<HrSample>)

    @Query("SELECT * FROM hr_samples WHERE timestamp >= :sinceMs ORDER BY timestamp ASC")
    fun observeSince(sinceMs: Long): Flow<List<HrSample>>

    @Query("SELECT * FROM hr_samples ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<HrSample?>

    @Query("SELECT AVG(bpm) FROM hr_samples WHERE timestamp BETWEEN :fromMs AND :toMs")
    suspend fun averageBetween(fromMs: Long, toMs: Long): Double?

    @Query("DELETE FROM hr_samples WHERE timestamp < :olderThanMs")
    suspend fun pruneOlderThan(olderThanMs: Long)
}
