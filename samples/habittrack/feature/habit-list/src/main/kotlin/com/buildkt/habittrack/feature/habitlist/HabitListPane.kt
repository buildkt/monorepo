package com.buildkt.habittrack.feature.habitlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = HabitListUiState::class,
    intent = HabitListIntent::class,
)
@Composable
fun HabitListPane(
    state: HabitListUiState,
    onIntent: (HabitListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(HabitListIntent.Load) }

    val snackbarHostState = remember { SnackbarHostState() }
    MessageEffect(message = state.message, hostState = snackbarHostState, onIntent = onIntent)

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.habittrack_habit_list_screen_title),
        isLoading = state.habits == null && state.loadError == null,
        snackbarHostState = snackbarHostState,
    ) {
        if (state.loadError != null) {
            ErrorState(
                title = stringResource(id = R.string.habittrack_habit_list_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(HabitListIntent.Load) },
                icon = Icons.Outlined.ErrorOutline,
            )
        } else if (state.habits != null) {
            if (state.habits.active.isEmpty() && state.habits.archived.isEmpty()) {
                EmptyState(
                    title = stringResource(id = R.string.habittrack_habit_list_empty_state_title),
                    description = stringResource(id = R.string.habittrack_habit_list_empty_state_description),
                    icon = Icons.Outlined.TaskAlt,
                )
            } else {
                HabitListContent(habits = state.habits, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun HabitListContent(habits: HabitLists, onIntent: (HabitListIntent) -> Unit) {
    val listState = rememberLazyListState()
    val reorderState = rememberReorderState(habits = habits.active, listState = listState)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
    ) {
        // First in the list, as the reordering needs
        itemsIndexed(items = reorderState.habits, key = { _, habit -> habit.id }) { index, habit ->
            val isDragged = habit.id == reorderState.draggedId

            ActiveHabitRow(
                habit = habit,
                index = index,
                lastIndex = reorderState.habits.lastIndex,
                reorderState = reorderState,
                onIntent = onIntent,
                modifier = if (isDragged) {
                    Modifier.zIndex(1f).graphicsLayer { translationY = reorderState.draggedOffset }
                } else {
                    Modifier.animateItem()
                },
            )
        }

        if (habits.archived.isNotEmpty()) {
            item(key = "archived") { ArchivedHeader(modifier = Modifier.animateItem()) }

            items(items = habits.archived, key = { it.id }) { habit ->
                ArchivedHabitRow(habit = habit, onIntent = onIntent, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun ActiveHabitRow(
    habit: Habit,
    index: Int,
    lastIndex: Int,
    reorderState: ReorderState,
    onIntent: (HabitListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val moveTo = { toIndex: Int -> onIntent(HabitListIntent.HabitMoved(habitId = habit.id, toIndex = toIndex)) }
    val moveUp = stringResource(id = R.string.habittrack_habit_list_move_up_action_label)
    val moveDown = stringResource(id = R.string.habittrack_habit_list_move_down_action_label)

    Card(
        // Dragging isn't possible with TalkBack
        modifier = modifier.fillMaxWidth().semantics {
            customActions = buildList {
                if (index > 0) add(CustomAccessibilityAction(moveUp) { moveTo(index - 1).let { true } })
                if (index < lastIndex) add(CustomAccessibilityAction(moveDown) { moveTo(index + 1).let { true } })
            }
        },
        onClick = { onIntent(HabitListIntent.HabitSelected(habitId = habit.id)) },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(size = 56.dp)
                    .testTag(tag = "drag-${habit.name}")
                    .dragHandle(state = reorderState, habitId = habit.id, onDropped = moveTo),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = Icons.Outlined.DragHandle, contentDescription = null) // The row's actions replace it
            }
            HabitName(habit = habit, modifier = Modifier.weight(weight = 1f))
            IconButton(onClick = { onIntent(HabitListIntent.Archive(habitId = habit.id)) }) {
                Icon(
                    imageVector = Icons.Outlined.Archive,
                    contentDescription = stringResource(
                        id = R.string.habittrack_habit_list_archive_button_content_description,
                        habit.name,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ArchivedHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = MaterialTheme.spacers.medium)) {
        Text(
            text = stringResource(id = R.string.habittrack_habit_list_archived_section_title),
            modifier = Modifier.accessibilityHeading(),
            style = TextStyle.Title,
        )
        Text(
            text = stringResource(id = R.string.habittrack_habit_list_archived_section_description),
            style = TextStyle.BodySubtle,
        )
    }
}

@Composable
private fun ArchivedHabitRow(habit: Habit, onIntent: (HabitListIntent) -> Unit, modifier: Modifier = Modifier) {
    val restore = stringResource(id = R.string.habittrack_habit_list_restore_button_content_description, habit.name)

    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = { onIntent(HabitListIntent.HabitSelected(habitId = habit.id)) },
    ) {
        Row(
            modifier = Modifier.padding(start = MaterialTheme.spacers.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HabitName(habit = habit, modifier = Modifier.weight(weight = 1f))
            Button(
                onClick = { onIntent(HabitListIntent.Restore(habitId = habit.id)) },
                text = stringResource(id = R.string.habittrack_habit_list_restore_button_label),
                modifier = Modifier.semantics { contentDescription = restore },
                style = ButtonStyle.Text,
            )
        }
    }
}

@Composable
private fun HabitName(habit: Habit, modifier: Modifier = Modifier) {
    Text(text = habit.name, modifier = modifier.padding(vertical = MaterialTheme.spacers.small), maxLines = 2)
}

/** Shows [message]. A newer one replaces it at once. */
@Composable
private fun MessageEffect(
    message: HabitListMessage?,
    hostState: SnackbarHostState,
    onIntent: (HabitListIntent) -> Unit,
) {
    // Resolve the text here: stringResource can't be called inside LaunchedEffect
    val text = when (message) {
        is HabitListMessage.Archived ->
            stringResource(id = R.string.habittrack_habit_list_archived_message, message.habit.name)
        is HabitListMessage.TimerActive ->
            stringResource(id = R.string.habittrack_habit_list_timer_active_message, message.habit.name)
        is HabitListMessage.Failed -> message.error.asString()
        null -> null
    }

    LaunchedEffect(message) {
        if (message == null || text == null) return@LaunchedEffect

        hostState.showSnackbar(message = text)
        onIntent(HabitListIntent.MessageDismissed(message))
    }
}

@Composable
private fun AppError.asString(): String = stringResource(
    id = if (this is AppError.Local && type == AppError.LocalType.DISK_FULL) {
        R.string.habittrack_habit_list_disk_full_error_message
    } else {
        R.string.habittrack_habit_list_unknown_error_message
    }
)

private fun previewHabit(name: String) = Habit(
    id = name,
    name = name,
    icon = HabitIcon.OTHER,
    type = HabitType.NUMBER,
    unitLabel = null,
    dailyGoal = 100,
    quickAddAmounts = emptyList(),
)

private val PreviewHabits = HabitLists(
    active = listOf("Water", "Meditation", "Fruit").map(::previewHabit),
    archived = listOf("Reading").map(::previewHabit),
)

@PreviewLightDark
@Composable
private fun HabitListPanePreview_Habits() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitListPane(state = HabitListUiState(habits = PreviewHabits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun HabitListPanePreview_Empty() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitListPane(
            state = HabitListUiState(habits = HabitLists(active = emptyList(), archived = emptyList())),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HabitListPanePreview_Error() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitListPane(
            state = HabitListUiState(loadError = AppError.Local(type = AppError.LocalType.IO_ERROR)),
            onIntent = {},
        )
    }
}
