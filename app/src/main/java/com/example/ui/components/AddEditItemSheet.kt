package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KisiSeedData
import com.example.data.QuizItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditItemSheet(
  editingItem: QuizItem?,
  prefillQuestion: String,
  availableCategories: List<String>,
  onDismiss: () -> Unit,
  onSave: (category: String, question: String, answer: String) -> Unit,
  onDelete: (QuizItem) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val initialCategories = remember(availableCategories) {
    (KisiSeedData.categoryOrder + availableCategories + "Lainnya").distinct()
  }

  var selectedCategory by
    remember(editingItem) {
      mutableStateOf(
        editingItem?.category ?: KisiSeedData.categoryOrder.firstOrNull() ?: "Lainnya"
      )
    }
  var question by
    remember(editingItem, prefillQuestion) {
      mutableStateOf(editingItem?.question ?: prefillQuestion)
    }
  var answer by remember(editingItem) { mutableStateOf(editingItem?.answer.orEmpty()) }
  var showValidationError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding()
          .imePadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text =
          if (editingItem == null) "Tambah Kisi-Kisi Baru"
          else "Edit Kisi-Kisi",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = "Kategori",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        initialCategories.forEach { category ->
          val isSelected = selectedCategory == category
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = category },
            label = {
              Text(
                text = category,
                style = MaterialTheme.typography.labelMedium,
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
          )
        }
      }

      OutlinedTextField(
        value = question,
        onValueChange = {
          question = it
          if (showValidationError) showValidationError = false
        },
        label = { Text("Pertanyaan / Kata Kunci") },
        placeholder = { Text("Contoh: Mamalia bisa terbang") },
        isError = showValidationError && question.isBlank(),
        singleLine = false,
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_question_input"),
      )

      OutlinedTextField(
        value = answer,
        onValueChange = {
          answer = it
          if (showValidationError) showValidationError = false
        },
        label = { Text("Jawaban") },
        placeholder = { Text("Contoh: Kelelawar") },
        isError = showValidationError && answer.isBlank(),
        singleLine = false,
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_answer_input"),
      )

      if (showValidationError) {
        Text(
          text = "Pertanyaan dan jawaban tidak boleh kosong.",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (editingItem != null) {
          OutlinedButton(
            onClick = { onDelete(editingItem) },
            colors =
              ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
              ),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.weight(1f).height(50.dp).testTag("editor_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Hapus data",
            )
            Text(
              text = "Hapus",
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(start = 6.dp),
            )
          }
        } else {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp),
          ) {
            Text("Batal", fontWeight = FontWeight.SemiBold)
          }
        }

        Button(
          onClick = {
            if (question.isBlank() || answer.isBlank()) {
              showValidationError = true
            } else {
              onSave(selectedCategory, question, answer)
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.weight(1.3f).height(50.dp).testTag("editor_save_button"),
        ) {
          Text(
            text = if (editingItem == null) "Simpan Data" else "Perbarui",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
