package com.wavegotchi.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WifiScanRecord::class],
    version = 1,
    exportSchema = false,
)
abstract class WavegotchiDatabase : RoomDatabase() {

    abstract fun wifiScanDao(): WifiScanDao

    companion object {
        @Volatile
        private var instance: WavegotchiDatabase? = null

        fun getInstance(context: Context): WavegotchiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WavegotchiDatabase::class.java,
                    "wavegotchi.db",
                ).build().also { instance = it }
            }
        }
    }
}
