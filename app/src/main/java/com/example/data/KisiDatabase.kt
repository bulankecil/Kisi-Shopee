package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [QuizItem::class], version = 1, exportSchema = false)
abstract class KisiDatabase : RoomDatabase() {
  abstract fun kisiDao(): KisiDao

  companion object {
    @Volatile private var INSTANCE: KisiDatabase? = null

    fun getInstance(context: Context): KisiDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                KisiDatabase::class.java,
                "kisi_shopee_db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
