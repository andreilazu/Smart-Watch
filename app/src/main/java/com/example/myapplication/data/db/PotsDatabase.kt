package com.example.myapplication.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.db.entity.Episode
import com.example.myapplication.data.db.entity.HealthSnapshot
import com.example.myapplication.data.db.entity.HrSample
import com.example.myapplication.data.db.entity.PostureSample

@Database(
    entities = [
        HrSample::class,
        PostureSample::class,
        Episode::class,
        HealthSnapshot::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PotsDatabase : RoomDatabase() {
    abstract fun hrSampleDao(): HrSampleDao
    abstract fun postureSampleDao(): PostureSampleDao
    abstract fun episodeDao(): EpisodeDao
    abstract fun healthSnapshotDao(): HealthSnapshotDao

    companion object {
        @Volatile private var instance: PotsDatabase? = null

        fun get(context: Context): PotsDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PotsDatabase::class.java,
                    "pots.db"
                ).build().also { instance = it }
            }
    }
}
