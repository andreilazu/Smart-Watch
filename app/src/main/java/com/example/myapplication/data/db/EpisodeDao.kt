package com.example.myapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entity.Episode
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(episode: Episode): Long

    @Query("SELECT * FROM episodes ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<Episode>>

    @Query("SELECT * FROM episodes WHERE startedAt >= :sinceMs ORDER BY startedAt DESC")
    fun observeSince(sinceMs: Long): Flow<List<Episode>>

    @Query("SELECT COUNT(*) FROM episodes WHERE startedAt >= :sinceMs")
    suspend fun countSince(sinceMs: Long): Int
}
