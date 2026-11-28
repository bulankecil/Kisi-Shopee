package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class KisiRepository(
  private val kisiDao: KisiDao,
  private val appContext: Context? = null,
) {
  val allItems: Flow<List<QuizItem>> = kisiDao.getAllItems()

  suspend fun ensureSeeded() {
    val prefs = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val savedVersion = prefs?.getInt(KEY_SEED_VERSION, 0) ?: 0

    if (prefs == null) {
      if (kisiDao.getCount() == 0) {
        kisiDao.insertAll(KisiSeedData.defaultItems)
      }
      return
    }

    if (savedVersion < CURRENT_SEED_VERSION) {
      kisiDao.deleteAllDefaultItems()
      val customQuestions =
        kisiDao
          .getAllItemsOnce()
          .map { it.question.trim().lowercase() }
          .toHashSet()

      val itemsToInsert =
        KisiSeedData.defaultItems.filter { item ->
          item.question.trim().lowercase() !in customQuestions
        }

      if (itemsToInsert.isNotEmpty()) {
        kisiDao.insertAll(itemsToInsert)
      }
      prefs.edit().putInt(KEY_SEED_VERSION, CURRENT_SEED_VERSION).apply()
    }
  }

  suspend fun addItem(category: String, question: String, answer: String) {
    val trimmedCategory = category.trim().ifEmpty { "Lainnya" }
    val trimmedQuestion = question.trim()
    val trimmedAnswer = answer.trim()
    if (trimmedQuestion.isEmpty() || trimmedAnswer.isEmpty()) return
    kisiDao.insertItem(
      QuizItem(
        category = trimmedCategory,
        question = trimmedQuestion,
        answer = trimmedAnswer,
        isCustom = true,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun updateItem(item: QuizItem, category: String, question: String, answer: String) {
    val trimmedCategory = category.trim().ifEmpty { "Lainnya" }
    val trimmedQuestion = question.trim()
    val trimmedAnswer = answer.trim()
    if (trimmedQuestion.isEmpty() || trimmedAnswer.isEmpty()) return
    kisiDao.updateItem(
      item.copy(
        category = trimmedCategory,
        question = trimmedQuestion,
        answer = trimmedAnswer,
        isCustom = true,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteItem(id: Long) {
    kisiDao.deleteItemById(id)
  }

  suspend fun restoreDefaults() {
    kisiDao.deleteAllDefaultItems()
    kisiDao.insertAll(KisiSeedData.defaultItems)
  }

  private companion object {
    const val PREFS_NAME = "kisi_shopee_prefs"
    const val KEY_SEED_VERSION = "seed_version"
    const val CURRENT_SEED_VERSION = 6
  }
}
