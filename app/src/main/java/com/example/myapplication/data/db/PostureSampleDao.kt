package com.example.myapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entity.PostureSample
import kotlinx.coroutines.flow.Flow

@Dao
interface PostureSampleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(samples: List<PostureSample>)

    @Query("SELECT * FROM posture_samples ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<PostureSample?>

    @Query("SELECT * FROM posture_samples WHERE timestamp BETWEEN :fromMs AND :toMs ORDER BY timestamp ASC")
    suspend fun between(fromMs: Long, toMs: Long): List<PostureSample>

    @Query("DELETE FROM posture_samples WHERE timestamp < :olderThanMs")
    suspend fun pruneOlderThan(olderThanMs: Long)
}
