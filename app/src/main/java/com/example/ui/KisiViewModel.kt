package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.KisiRepository
import com.example.data.KisiSeedData
import com.example.data.QuizItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KisiUiState(
  val items: List<QuizItem> = emptyList(),
  val totalCount: Int = 0,
  val categories: List<String> = KisiSeedData.categoryOrder,
  val searchQuery: String = "",
  val selectedCategory: String? = null,
  val isLoading: Boolean = true,
  val isEditorOpen: Boolean = false,
  val editingItem: QuizItem? = null,
  val prefillQuestion: String = "",
)

class KisiViewModel(private val repository: KisiRepository) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow<String?>(null)
  private val editorState = MutableStateFlow(EditorState())
  private val isSeeding = MutableStateFlow(true)

  private val _voiceState = MutableStateFlow<VoiceSearchState>(VoiceSearchState.Idle)
  val voiceState: StateFlow<VoiceSearchState> = _voiceState

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      isSeeding.value = false
    }
  }

  val uiState: StateFlow<KisiUiState> =
    combine(
        repository.allItems,
        searchQuery,
        selectedCategory,
        editorState,
        isSeeding,
      ) { allItems, query, category, editor, loading ->
        val orderedCategories = buildOrderedCategories(allItems)
        val filtered = filterItems(allItems, query, category)
        KisiUiState(
          items = filtered,
          totalCount = allItems.size,
          categories = orderedCategories,
          searchQuery = query,
          selectedCategory = category,
          isLoading = loading && allItems.isEmpty(),
          isEditorOpen = editor.isOpen,
          editingItem = editor.editingItem,
          prefillQuestion = editor.prefillQuestion,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KisiUiState(),
      )

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun clearSearch() {
    searchQuery.value = ""
  }

  fun onCategorySelected(category: String?) {
    selectedCategory.value =
      if (selectedCategory.value == category) null else category
  }

  fun resetFilters() {
    searchQuery.value = ""
    selectedCategory.value = null
  }

  fun updateVoiceState(state: VoiceSearchState) {
    _voiceState.value = state
  }

  fun clearVoiceError() {
    if (_voiceState.value is VoiceSearchState.Error) {
      _voiceState.value = VoiceSearchState.Idle
    }
  }

  fun openAddEditor(prefillQuestion: String = "") {
    editorState.value =
      EditorState(
        isOpen = true,
        editingItem = null,
        prefillQuestion = prefillQuestion,
      )
  }

  fun openEditEditor(item: QuizItem) {
    editorState.value =
      EditorState(
        isOpen = true,
        editingItem = item,
        prefillQuestion = "",
      )
  }

  fun dismissEditor() {
    editorState.value = EditorState()
  }

  fun saveItem(category: String, question: String, answer: String) {
    val currentEditing = editorState.value.editingItem
    viewModelScope.launch {
      if (currentEditing == null) {
        repository.addItem(category = category, question = question, answer = answer)
      } else {
        repository.updateItem(
          item = currentEditing,
          category = category,
          question = question,
          answer = answer,
        )
      }
      dismissEditor()
    }
  }

  fun deleteItem(item: QuizItem) {
    viewModelScope.launch {
      repository.deleteItem(item.id)
      dismissEditor()
    }
  }

  private fun buildOrderedCategories(items: List<QuizItem>): List<String> {
    val existing = items.map { it.category }.distinct()
    val knownOrdered = KisiSeedData.categoryOrder.filter { it in existing }
    val customExtra = existing.filter { it !in KisiSeedData.categoryOrder }.sorted()
    return knownOrdered + customExtra
  }

  private fun filterItems(
    items: List<QuizItem>,
    rawQuery: String,
    category: String?,
  ): List<QuizItem> {
    val byCategory =
      if (category.isNullOrBlank()) {
        items
      } else {
        items.filter { it.category.equals(category, ignoreCase = true) }
      }

    val normalizedQuery = rawQuery.trim().lowercase()
    if (normalizedQuery.isEmpty()) return byCategory

    val tokens = normalizedQuery.split(Regex("\\s+")).filter { it.isNotEmpty() }

    return byCategory.filter { item ->
      val searchableText =
        "${item.question} ${item.answer} ${item.category}".lowercase()
      searchableText.contains(normalizedQuery) ||
        tokens.all { token -> searchableText.contains(token) }
    }
  }

  private data class EditorState(
    val isOpen: Boolean = false,
    val editingItem: QuizItem? = null,
    val prefillQuestion: String = "",
  )
}

class KisiViewModelFactory(private val repository: KisiRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(KisiViewModel::class.java)) {
      return KisiViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
