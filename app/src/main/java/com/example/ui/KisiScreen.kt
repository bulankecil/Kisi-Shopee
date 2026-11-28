package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.QuizItem
import com.example.ui.components.AddEditItemSheet
import com.example.ui.theme.HighlightAmberDark
import com.example.ui.theme.HighlightPeach
import com.example.ui.theme.ShopeeNavy
import com.example.ui.theme.ShopeeNavySurface
import com.example.ui.theme.ShopeeOrange
import com.example.ui.theme.ShopeeOrangeDeep
import kotlinx.coroutines.launch

@Composable
fun KisiScreen(viewModel: KisiViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusManager = LocalFocusManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val voiceController =
    remember(context) {
      VoiceSearchController(
        context = context,
        onStateChange = { state -> viewModel.updateVoiceState(state) },
        onRecognizedQuery = { spoken ->
          viewModel.onSearchQueryChange(spoken)
          keyboardController?.hide()
          focusManager.clearFocus()
        },
      )
    }

  DisposableEffect(voiceController) {
    onDispose { voiceController.destroy() }
  }

  val fallbackSpeechLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val matches =
          result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()?.trim().orEmpty()
        if (spoken.isNotEmpty()) {
          viewModel.onSearchQueryChange(spoken)
          keyboardController?.hide()
          focusManager.clearFocus()
        }
      }
    }

  val startVoiceSearch = remember(voiceController, context) {
    {
      keyboardController?.hide()
      focusManager.clearFocus()
      if (voiceController.isInlineRecognitionAvailable()) {
        voiceController.startListening()
      } else {
        try {
          fallbackSpeechLauncher.launch(
            VoiceSearchController.createFallbackSpeechIntent()
          )
        } catch (_: Exception) {
          scope.launch {
            snackbarHostState.showSnackbar(
              "Pengenalan suara tidak tersedia pada perangkat ini."
            )
          }
        }
      }
    }
  }

  val audioPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
      if (granted) {
        startVoiceSearch()
      } else {
        scope.launch {
          snackbarHostState.showSnackbar(
            "Izin mikrofon ditolak. Aktifkan izin mikrofon untuk pencarian suara."
          )
        }
      }
    }

  val onVoiceButtonClick: () -> Unit = {
    if (voiceState is VoiceSearchState.Listening) {
      voiceController.stopListening()
    } else {
      val hasPermission =
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
      if (hasPermission) {
        startVoiceSearch()
      } else {
        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
      }
    }
  }

  LaunchedEffect(voiceState) {
    val currentVoice = voiceState
    if (currentVoice is VoiceSearchState.Error) {
      snackbarHostState.showSnackbar(currentVoice.message)
      viewModel.clearVoiceError()
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { viewModel.openAddEditor() },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        icon = {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.add_item_desc),
          )
        },
        text = { Text("Tambah", fontWeight = FontWeight.Bold) },
        modifier = Modifier.testTag("add_item_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 860.dp)
      ) {
        KisiHeaderBanner(
          totalCount = uiState.totalCount,
          matchedCount = uiState.items.size,
          hasActiveFilter =
            uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null,
        )

        SearchAndVoiceBar(
          query = uiState.searchQuery,
          voiceState = voiceState,
          onQueryChange = viewModel::onSearchQueryChange,
          onClearQuery = viewModel::clearSearch,
          onExplicitSearch = {
            keyboardController?.hide()
            focusManager.clearFocus()
          },
          onVoiceClick = onVoiceButtonClick,
          onStopVoiceClick = { voiceController.stopListening() },
        )

        CategoryFilterStrip(
          categories = uiState.categories,
          selectedCategory = uiState.selectedCategory,
          onSelectCategory = viewModel::onCategorySelected,
        )

        if (uiState.isLoading) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        } else if (uiState.items.isEmpty()) {
          EmptyTableState(
            searchQuery = uiState.searchQuery,
            hasCategoryFilter = uiState.selectedCategory != null,
            onReset = viewModel::resetFilters,
            onAddFromQuery = {
              viewModel.openAddEditor(prefillQuestion = uiState.searchQuery.trim())
            },
          )
        } else {
          QuizTableSection(
            items = uiState.items,
            searchQuery = uiState.searchQuery,
            onCopyAnswer = { item ->
              copyTextToClipboard(context, item.answer)
              scope.launch {
                snackbarHostState.showSnackbar("Jawaban disalin: ${item.answer}")
              }
            },
            onEditItem = viewModel::openEditEditor,
          )
        }
      }
    }

    if (uiState.isEditorOpen) {
      AddEditItemSheet(
        editingItem = uiState.editingItem,
        prefillQuestion = uiState.prefillQuestion,
        availableCategories = uiState.categories,
        onDismiss = viewModel::dismissEditor,
        onSave = viewModel::saveItem,
        onDelete = viewModel::deleteItem,
      )
    }
  }
}

@Composable
private fun KisiHeaderBanner(
  totalCount: Int,
  matchedCount: Int,
  hasActiveFilter: Boolean,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            colors = listOf(ShopeeNavy, ShopeeNavySurface)
          )
        )
        .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
        Text(
          text = stringResource(R.string.subtitle_header),
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFFD5DFEF),
        )
      }

      Surface(
        color = ShopeeOrange,
        shape = RoundedCornerShape(999.dp),
      ) {
        Text(
          text =
            if (hasActiveFilter) "$matchedCount / $totalCount Data"
            else "$totalCount Data",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          modifier =
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("result_count_badge"),
        )
      }
    }
  }
}

@Composable
private fun SearchAndVoiceBar(
  query: String,
  voiceState: VoiceSearchState,
  onQueryChange: (String) -> Unit,
  onClearQuery: () -> Unit,
  onExplicitSearch: () -> Unit,
  onVoiceClick: () -> Unit,
  onStopVoiceClick: () -> Unit,
) {
  val isListening = voiceState is VoiceSearchState.Listening
  val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = if (isListening) 1.12f else 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 550),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseScale",
    )

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_placeholder),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = onClearQuery,
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.clear_search_desc),
              )
            }
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onExplicitSearch() }),
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
        modifier = Modifier.weight(1f).testTag("search_input"),
      )

      Button(
        onClick = onExplicitSearch,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ShopeeNavy,
            contentColor = Color.White,
          ),
        modifier = Modifier.height(52.dp).testTag("search_button"),
      ) {
        Text(text = "Cari", fontWeight = FontWeight.Bold)
      }

      FilledIconButton(
        onClick = onVoiceClick,
        shape = RoundedCornerShape(14.dp),
        colors =
          IconButtonDefaults.filledIconButtonColors(
            containerColor =
              if (isListening) ShopeeOrangeDeep
              else MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
          ),
        modifier =
          Modifier.size(52.dp)
            .scale(pulseScale)
            .testTag("voice_search_button"),
      ) {
        Icon(
          imageVector =
            if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
          contentDescription =
            if (isListening) stringResource(R.string.voice_stop_desc)
            else stringResource(R.string.voice_search_desc),
        )
      }
    }

    AnimatedVisibility(
      visible = voiceState is VoiceSearchState.Listening,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      val listeningState = voiceState as? VoiceSearchState.Listening
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().testTag("voice_listening_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(12.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary)
            )
            Column {
              Text(
                text = stringResource(R.string.voice_listening_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              val partialText = listeningState?.partialText
              Text(
                text =
                  if (!partialText.isNullOrBlank()) {
                    "\"$partialText\""
                  } else {
                    stringResource(R.string.voice_listening_hint)
                  },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          TextButton(onClick = onStopVoiceClick) {
            Icon(
              imageVector = Icons.Rounded.Stop,
              contentDescription = stringResource(R.string.voice_stop_desc),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Selesai", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryFilterStrip(
  categories: List<String>,
  selectedCategory: String?,
  onSelectCategory: (String?) -> Unit,
) {
  LazyRow(
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      FilterChip(
        selected = selectedCategory == null,
        onClick = { onSelectCategory(null) },
        label = {
          Text(
            text = stringResource(R.string.category_all),
            style = MaterialTheme.typography.labelLarge,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White,
          ),
        modifier = Modifier.testTag("category_chip_semua"),
      )
    }

    items(categories, key = { it }) { category ->
      val isSelected = selectedCategory == category
      FilterChip(
        selected = isSelected,
        onClick = { onSelectCategory(category) },
        label = {
          Text(
            text = category,
            style = MaterialTheme.typography.labelLarge,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White,
          ),
        modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
      )
    }
  }
}

@Composable
private fun QuizTableSection(
  items: List<QuizItem>,
  searchQuery: String,
  onCopyAnswer: (QuizItem) -> Unit,
  onEditItem: (QuizItem) -> Unit,
) {
  val tableShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .padding(horizontal = 16.dp)
        .padding(bottom = 8.dp)
        .clip(tableShape)
        .border(1.dp, MaterialTheme.colorScheme.outline, tableShape)
        .background(MaterialTheme.colorScheme.surface)
  ) {
    // Table Header Bar
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(ShopeeOrange)
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.col_question),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.weight(0.50f),
      )
      Text(
        text = stringResource(R.string.col_answer),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.weight(0.50f).padding(start = 8.dp),
      )
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize().testTag("quiz_table_list"),
      contentPadding = PaddingValues(bottom = 88.dp),
    ) {
      itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
        val rowBg =
          if (index % 2 == 0) MaterialTheme.colorScheme.surface
          else MaterialTheme.colorScheme.surfaceVariant

        QuizTableRow(
          item = item,
          searchQuery = searchQuery,
          backgroundColor = rowBg,
          onCopyAnswer = { onCopyAnswer(item) },
          onEditItem = { onEditItem(item) },
        )

        if (index < items.lastIndex) {
          HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun QuizTableRow(
  item: QuizItem,
  searchQuery: String,
  backgroundColor: Color,
  onCopyAnswer: () -> Unit,
  onEditItem: () -> Unit,
) {
  val isDark = isSystemInDarkTheme()
  val highlightBg = if (isDark) HighlightAmberDark else HighlightPeach

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(backgroundColor)
        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
        .testTag("quiz_row_${item.id}")
  ) {
    // Top micro row: Category tag + Copy & Edit actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = item.category,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }

        if (item.isCustom) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = "Tambahan",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onCopyAnswer,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("copy_button_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.copy_answer_desc),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
          )
        }

        IconButton(
          onClick = onEditItem,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("edit_button_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = stringResource(R.string.edit_item_desc),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }

    // 2-Column Question | Answer content
    Row(
      modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Text(
        text = buildHighlightedText(item.question, searchQuery, highlightBg),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(0.50f).padding(end = 8.dp),
      )

      Text(
        text = buildHighlightedText(item.answer, searchQuery, highlightBg),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(0.50f).padding(start = 8.dp),
      )
    }
  }
}

@Composable
private fun EmptyTableState(
  searchQuery: String,
  hasCategoryFilter: Boolean,
  onReset: () -> Unit,
  onAddFromQuery: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      shape = CircleShape,
      modifier = Modifier.size(72.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.SearchOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(36.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = stringResource(R.string.empty_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text =
        if (searchQuery.isNotBlank()) {
          "Tidak ditemukan catatan untuk \"$searchQuery\"."
        } else {
          stringResource(R.string.empty_subtitle)
        },
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      if (searchQuery.isNotBlank() || hasCategoryFilter) {
        OutlinedButton(
          onClick = onReset,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp).testTag("reset_filter_button"),
        ) {
          Text(stringResource(R.string.action_reset_filter))
        }
      }

      Button(
        onClick = onAddFromQuery,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(48.dp).testTag("add_from_empty_button"),
      ) {
        Text(stringResource(R.string.action_add_from_empty))
      }
    }
  }
}

private fun buildHighlightedText(
  text: String,
  rawQuery: String,
  highlightColor: Color,
): AnnotatedString {
  val normalizedQuery = rawQuery.trim()
  if (normalizedQuery.isEmpty()) return AnnotatedString(text)

  val tokens =
    normalizedQuery
      .split(Regex("\\s+"))
      .filter { it.isNotEmpty() }
      .distinct()
  if (tokens.isEmpty()) return AnnotatedString(text)

  val lowerText = text.lowercase()
  return buildAnnotatedString {
    append(text)
    tokens.forEach { token ->
      val lowerToken = token.lowercase()
      var startIndex = lowerText.indexOf(lowerToken)
      while (startIndex >= 0) {
        val endIndex = startIndex + lowerToken.length
        addStyle(
          style =
            SpanStyle(
              background = highlightColor,
              fontWeight = FontWeight.ExtraBold,
            ),
          start = startIndex,
          end = endIndex,
        )
        startIndex = lowerText.indexOf(lowerToken, startIndex + lowerToken.length)
      }
    }
  }
}

private fun copyTextToClipboard(context: Context, text: String) {
  val clipboard =
    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  val clip = ClipData.newPlainText("Jawaban Kisi Shopee", text)
  clipboard.setPrimaryClip(clip)
}
