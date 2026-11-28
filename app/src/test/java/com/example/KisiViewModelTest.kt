package com.example

import com.example.data.KisiDao
import com.example.data.KisiRepository
import com.example.data.KisiSeedData
import com.example.data.QuizItem
import com.example.ui.KisiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KisiViewModelTest {

  private val testDispatcher = StandardTestDispatcher()
  private lateinit var fakeDao: FakeKisiDao
  private lateinit var repository: KisiRepository

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    fakeDao = FakeKisiDao()
    repository = KisiRepository(fakeDao, null)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `seeds default items and searches mamalia accurately`() = runTest(testDispatcher) {
    val viewModel = KisiViewModel(repository)
    val collectJob = launch { viewModel.uiState.collect {} }
    advanceUntilIdle()

    val initialState = viewModel.uiState.value
    assertEquals(KisiSeedData.defaultItems.size, initialState.totalCount)
    assertEquals(KisiSeedData.defaultItems.size, initialState.items.size)

    viewModel.onSearchQueryChange("mamalia")
    advanceUntilIdle()

    val filtered = viewModel.uiState.value.items
    assertEquals(2, filtered.size)
    assertTrue(filtered.any { it.question == "Mamalia bisa terbang" && it.answer == "Kelelawar" })
    assertTrue(filtered.any { it.question == "Mamalia terbesar" && it.answer == "Paus biru" })

    collectJob.cancel()
  }

  @Test
  fun `category filter and add edit delete work cleanly`() = runTest(testDispatcher) {
    val viewModel = KisiViewModel(repository)
    val collectJob = launch { viewModel.uiState.collect {} }
    advanceUntilIdle()

    viewModel.onCategorySelected("Promo Shopee")
    advanceUntilIdle()
    assertTrue(viewModel.uiState.value.items.all { it.category == "Promo Shopee" })
    assertTrue(viewModel.uiState.value.items.any { it.question == "11.11" && it.answer == "Big Sale" })

    viewModel.resetFilters()
    viewModel.saveItem("Hewan", "Mamalia bertelur", "Platipus")
    advanceUntilIdle()

    viewModel.onSearchQueryChange("mamalia")
    advanceUntilIdle()

    val afterAdd = viewModel.uiState.value.items
    assertEquals(3, afterAdd.size)
    val added = afterAdd.first { it.question == "Mamalia bertelur" }
    assertEquals("Platipus", added.answer)
    assertTrue(added.isCustom)

    viewModel.openEditEditor(added)
    viewModel.saveItem("Hewan", "Mamalia bertelur", "Platipus & Ekidna")
    advanceUntilIdle()

    val updatedList = repository.allItems.first()
    assertTrue(updatedList.any { it.id == added.id && it.answer == "Platipus & Ekidna" })

    viewModel.deleteItem(added)
    advanceUntilIdle()

    val afterDelete = repository.allItems.first()
    assertTrue(afterDelete.none { it.id == added.id })

    collectJob.cancel()
  }

  @Test
  fun `newly added categories and entries are searchable`() = runTest(testDispatcher) {
    val viewModel = KisiViewModel(repository)
    val collectJob = launch { viewModel.uiState.collect {} }
    advanceUntilIdle()

    viewModel.onSearchQueryChange("altimeter")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Ketinggian", viewModel.uiState.value.items.first().answer)

    viewModel.onSearchQueryChange("spaylater")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Cicilan pembayaran", viewModel.uiState.value.items.first().answer)

    viewModel.onSearchQueryChange("turki")
    advanceUntilIdle()
    assertEquals(2, viewModel.uiState.value.items.size)
    assertTrue(viewModel.uiState.value.items.any { it.question == "Turki" && it.answer == "Ankara" })
    assertTrue(viewModel.uiState.value.items.any { it.question == "Selat Bosporus" })

    viewModel.onSearchQueryChange("")
    viewModel.onCategorySelected("Hitung Cepat")
    advanceUntilIdle()
    assertEquals(7, viewModel.uiState.value.items.size)

    viewModel.onCategorySelected(null)
    viewModel.onSearchQueryChange("gibraltar")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertTrue(viewModel.uiState.value.items.first().answer.contains("Spanyol"))

    viewModel.onSearchQueryChange("monokrom")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Tulus", viewModel.uiState.value.items.first().answer)

    viewModel.onSearchQueryChange("vatikan")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Terkecil di dunia", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("manuk dadali")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Jawa Barat (Sunda)", viewModel.uiState.value.items.first().answer)

    viewModel.onSearchQueryChange("sumpah palapa")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Gajah Mada", viewModel.uiState.value.items.first().answer)

    viewModel.onSearchQueryChange("tongkonan")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Rumah adat Toraja", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("biskuit")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Bis yang bisa dimakan", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("kolplay")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Sayur yang bisa nyanyi", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("kangkung-fu")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Sayur jago bela diri", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("papan tulis")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Hitam saat bersih, putih saat kotor", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("keheningan")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Disebut namanya langsung hilang", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("jarum jam")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Jarum yang tak bisa menjahit", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("kungkang")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Hewan paling malas", viewModel.uiState.value.items.first().question)

    viewModel.onSearchQueryChange("sekolah tinggi")
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.items.size)
    assertEquals("Bawa tangga ke sekolah", viewModel.uiState.value.items.first().question)

    collectJob.cancel()
  }

  @Test
  fun `seed dataset contains zero duplicate questions or entries`() {
    val normalizedQuestions =
      KisiSeedData.defaultItems.map { it.question.trim().lowercase() }
    val duplicates =
      normalizedQuestions.groupingBy { it }.eachCount().filter { it.value > 1 }
    assertTrue("Found duplicate questions: $duplicates", duplicates.isEmpty())
  }

  private class FakeKisiDao : KisiDao {
    private val itemsFlow = MutableStateFlow<List<QuizItem>>(emptyList())
    private var nextId = 1L

    override fun getAllItems(): Flow<List<QuizItem>> = itemsFlow

    override suspend fun getAllItemsOnce(): List<QuizItem> = itemsFlow.value

    override suspend fun getCount(): Int = itemsFlow.value.size

    override suspend fun insertItem(item: QuizItem): Long {
      val assignedId = if (item.id == 0L) nextId++ else item.id
      val saved = item.copy(id = assignedId)
      itemsFlow.value =
        (itemsFlow.value.filterNot { it.id == assignedId } + saved)
          .sortedWith(compareByDescending<QuizItem> { it.isCustom }.thenBy { it.id })
      return assignedId
    }

    override suspend fun insertAll(items: List<QuizItem>) {
      items.forEach { insertItem(it) }
    }

    override suspend fun updateItem(item: QuizItem) {
      insertItem(item)
    }

    override suspend fun deleteItemById(id: Long) {
      itemsFlow.value = itemsFlow.value.filterNot { it.id == id }
    }

    override suspend fun deleteAllDefaultItems() {
      itemsFlow.value = itemsFlow.value.filter { it.isCustom }
    }
  }
}
