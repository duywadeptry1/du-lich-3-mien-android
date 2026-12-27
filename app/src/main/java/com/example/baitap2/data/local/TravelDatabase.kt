package com.example.baitap2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.baitap2.data.local.dao.BookingDao
import com.example.baitap2.data.local.dao.FavoritePlaceDao
import com.example.baitap2.data.local.dao.ReviewDao
import com.example.baitap2.data.local.entity.BookingEntity
import com.example.baitap2.data.local.entity.FavoritePlaceEntity
import com.example.baitap2.data.local.entity.ReviewEntity

@Database(
    entities = [
        BookingEntity::class,
        ReviewEntity::class,
        FavoritePlaceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TravelDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun reviewDao(): ReviewDao
    abstract fun favoritePlaceDao(): FavoritePlaceDao

    companion object {
        private const val DATABASE_NAME = "vietnam_travel.db"

        @Volatile
        private var INSTANCE: TravelDatabase? = null

        fun getInstance(context: Context): TravelDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TravelDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
