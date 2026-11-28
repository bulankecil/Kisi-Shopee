package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_items")
data class QuizItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val category: String,
  val question: String,
  val answer: String,
  val isCustom: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)
