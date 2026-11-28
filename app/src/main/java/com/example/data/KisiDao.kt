package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KisiDao {
  @Query("SELECT * FROM quiz_items ORDER BY isCustom DESC, id ASC")
  fun getAllItems(): Flow<List<QuizItem>>

  @Query("SELECT * FROM quiz_items")
  suspend fun getAllItemsOnce(): List<QuizItem>

  @Query("SELECT COUNT(*) FROM quiz_items")
  suspend fun getCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertItem(item: QuizItem): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<QuizItem>)

  @Update
  suspend fun updateItem(item: QuizItem)

  @Query("DELETE FROM quiz_items WHERE id = :id")
  suspend fun deleteItemById(id: Long)

  @Query("DELETE FROM quiz_items WHERE isCustom = 0")
  suspend fun deleteAllDefaultItems()
}
