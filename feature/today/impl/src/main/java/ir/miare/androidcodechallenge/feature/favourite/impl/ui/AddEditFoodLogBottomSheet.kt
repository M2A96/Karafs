package ir.miare.androidcodechallenge.feature.favourite.impl.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.miare.androidcodechallenge.core.design.theme.KarafsTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFoodLogBottomSheet(
    isVisible: Boolean,
    editingLog: FoodLogUiModel? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            modifier = modifier
        ) {
            AddEditFoodLogContent(
                editingLog = editingLog,
                onSave = { foodTitle, unit, amount ->
                    onSave(foodTitle, unit, amount)
                    onDismiss()
                },
                onCancel = onDismiss
            )
        }
    }
}

@Composable
private fun AddEditFoodLogContent(
    editingLog: FoodLogUiModel?,
    onSave: (String, String, Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var foodTitle by remember(editingLog) {
        mutableStateOf(editingLog?.foodTitle ?: "")
    }
    var unit by remember(editingLog) {
        mutableStateOf(editingLog?.unit ?: "g")
    }
    var amount by remember(editingLog) {
        mutableStateOf(editingLog?.amount?.toString() ?: "")
    }

    var foodTitleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .imePadding()
    ) {
        // Title
        Text(
            text = if (editingLog != null) "Edit Food Log" else "Add Food Log",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Food Title Field
        OutlinedTextField(
            value = foodTitle,
            onValueChange = {
                foodTitle = it
                foodTitleError = null
            },
            label = { Text("Food Name") },
            placeholder = { Text("e.g., Grilled Chicken") },
            isError = foodTitleError != null,
            supportingText = foodTitleError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Unit Field
        OutlinedTextField(
            value = unit,
            onValueChange = { unit = it },
            label = { Text("Unit") },
            placeholder = { Text("e.g., g, ml, cup") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Amount Field
        OutlinedTextField(
            value = amount,
            onValueChange = {
                amount = it.filter { char -> char.isDigit() }
                amountError = null
            },
            label = { Text("Amount") },
            placeholder = { Text("e.g., 200") },
            isError = amountError != null,
            supportingText = amountError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Calories Preview
        val caloriesPreview = amount.toIntOrNull()?.let { it * 10 } ?: 0
        Text(
            text = "Estimated Calories: $caloriesPreview kcal",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Save Button
        Button(
            onClick = {
                // Validation
                var hasError = false

                if (foodTitle.isBlank()) {
                    foodTitleError = "Food name is required"
                    hasError = true
                }

                val amountValue = amount.toIntOrNull()
                if (amountValue == null || amountValue <= 0) {
                    amountError = "Amount must be a positive number"
                    hasError = true
                }

                if (!hasError && amountValue != null) {
                    onSave(foodTitle, unit, amountValue)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editingLog != null) "Update" else "Save")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cancel Button (optional)
        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
        ) {
            Text("Cancel")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ============================================================================
// Preview
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AddFoodLogBottomSheetPreview() {
    KarafsTheme {
        AddEditFoodLogBottomSheet(
            isVisible = true,
            editingLog = null,
            onDismiss = {},
            onSave = { _, _, _ -> }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun EditFoodLogBottomSheetPreview() {
    KarafsTheme {
        AddEditFoodLogBottomSheet(
            isVisible = true,
            editingLog = FoodLogUiModel(
                id = "1",
                foodTitle = "Grilled Chicken",
                unit = "g",
                amount = 200,
                calories = 2000,
                createdAt = System.currentTimeMillis()
            ),
            onDismiss = {},
            onSave = { _, _, _ -> }
        )
    }
}