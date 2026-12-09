package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.example.ui.AiPlanState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalEditorDialog(
    editingGoal: Goal?,
    isSaving: Boolean,
    aiPlanState: AiPlanState,
    onGenerateAiPlan: (title: String, description: String, category: GoalCategory) -> Unit,
    onConsumeAiPlan: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        category: GoalCategory,
        priority: GoalPriority,
        progress: Int,
        targetDateLabel: String,
        milestones: List<String>
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember(editingGoal?.id) { mutableStateOf(editingGoal?.title.orEmpty()) }
    var description by remember(editingGoal?.id) { mutableStateOf(editingGoal?.description.orEmpty()) }
    var targetDate by remember(editingGoal?.id) { mutableStateOf(editingGoal?.targetDateLabel.orEmpty()) }
    var category by remember(editingGoal?.id) { mutableStateOf(editingGoal?.categoryEnum() ?: GoalCategory.PERSONAL) }
    var priority by remember(editingGoal?.id) { mutableStateOf(editingGoal?.priorityEnum() ?: GoalPriority.MEDIUM) }
    var progressSlider by remember(editingGoal?.id) {
        mutableFloatStateOf((editingGoal?.progress ?: 0L).toFloat())
    }
    val milestones = remember(editingGoal?.id) {
        mutableStateListOf<String>().apply {
            addAll(editingGoal?.milestones.orEmpty())
        }
    }
    var newMilestoneInput by remember { mutableStateOf("") }
    var showTitleError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(aiPlanState) {
        if (aiPlanState is AiPlanState.Success) {
            val plan = aiPlanState.plan
            if (description.isBlank() && plan.refinedDescription.isNotBlank()) {
                description = plan.refinedDescription
            }
            if (targetDate.isBlank() && plan.suggestedTargetTimeframe.isNotBlank()) {
                targetDate = plan.suggestedTargetTimeframe
            }
            plan.milestones.forEach { step ->
                if (milestones.size < 12 && step !in milestones) {
                    milestones.add(step)
                }
            }
            onConsumeAiPlan()
        }
    }

    val isAiLoading = aiPlanState is AiPlanState.Loading

    Dialog(
        onDismissRequest = { if (!isSaving && !isAiLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (editingGoal == null) R.string.editor_new_goal else R.string.editor_edit_goal
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (editingGoal != null && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            enabled = !isSaving,
                            modifier = Modifier.testTag("editor_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.editor_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 100) {
                            title = it
                            if (it.isNotBlank()) showTitleError = false
                        }
                    },
                    label = { Text(stringResource(R.string.editor_title_label)) },
                    placeholder = { Text(stringResource(R.string.editor_title_placeholder)) },
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text(stringResource(R.string.error_title_required)) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input")
                )

                FilledTonalButton(
                    onClick = {
                        if (title.isBlank()) {
                            showTitleError = true
                        } else {
                            onGenerateAiPlan(title, description, category)
                        }
                    },
                    enabled = !isAiLoading && !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_suggest_plan_button")
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.ai_suggest_plan_loading))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.ai_suggest_plan_button))
                    }
                }

                if (aiPlanState is AiPlanState.Error) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiPlanState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) description = it },
                    label = { Text(stringResource(R.string.editor_desc_label)) },
                    placeholder = { Text(stringResource(R.string.editor_desc_placeholder)) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_desc_input")
                )

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { if (it.length <= 40) targetDate = it },
                    label = { Text(stringResource(R.string.editor_target_date_label)) },
                    placeholder = { Text(stringResource(R.string.editor_target_date_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_target_date_input")
                )

                Text(
                    text = stringResource(R.string.editor_category_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GoalCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            leadingIcon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(item.persianLabel) },
                            modifier = Modifier.testTag("editor_cat_${item.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.editor_priority_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalPriority.entries.forEach { item ->
                        FilterChip(
                            selected = priority == item,
                            onClick = { priority = item },
                            label = { Text(item.persianLabel) },
                            modifier = Modifier.testTag("editor_priority_${item.name.lowercase()}")
                        )
                    }
                }

                if (milestones.isEmpty()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.editor_progress_label),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${progressSlider.roundToInt()}٪",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = progressSlider,
                            onValueChange = { progressSlider = it },
                            valueRange = 0f..100f,
                            steps = 19,
                            modifier = Modifier.testTag("editor_progress_slider")
                        )
                    }
                }

                Text(
                    text = "${stringResource(R.string.editor_milestones_label)} (${milestones.size}/12)",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newMilestoneInput,
                        onValueChange = { if (it.length <= 80) newMilestoneInput = it },
                        placeholder = { Text(stringResource(R.string.editor_milestone_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_milestone_input")
                    )
                    Button(
                        onClick = {
                            val trimmed = newMilestoneInput.trim()
                            if (trimmed.isNotEmpty() && milestones.size < 12 && trimmed !in milestones) {
                                milestones.add(trimmed)
                                newMilestoneInput = ""
                            }
                        },
                        enabled = newMilestoneInput.isNotBlank() && milestones.size < 12,
                        modifier = Modifier.testTag("editor_add_milestone_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    }
                }

                if (milestones.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        milestones.forEachIndexed { index, step ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${index + 1}. $step",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { milestones.removeAt(index) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "حذف زیرمرحله",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving && !isAiLoading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_cancel_button")
                    ) {
                        Text(stringResource(R.string.editor_cancel))
                    }
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showTitleError = true
                            } else {
                                onSave(
                                    title,
                                    description,
                                    category,
                                    priority,
                                    progressSlider.roundToInt(),
                                    targetDate,
                                    milestones.toList()
                                )
                            }
                        },
                        enabled = !isSaving && !isAiLoading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(stringResource(R.string.editor_save))
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("حذف هدف") },
            text = { Text("آیا مطمئن هستید که می‌خواهید هدف «${editingGoal?.title.orEmpty()}» را حذف کنید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.editor_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.editor_cancel))
                }
            }
        )
    }
}
