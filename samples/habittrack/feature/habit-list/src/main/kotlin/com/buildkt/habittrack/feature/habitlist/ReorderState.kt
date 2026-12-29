package com.buildkt.habittrack.feature.habitlist

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.buildkt.habittrack.domain.Habit

/** The order of the active habits while one is being dragged. It starts again from [habits] whenever they change. */
@Composable
internal fun rememberReorderState(habits: List<Habit>, listState: LazyListState): ReorderState =
    remember(habits, listState) { ReorderState(initial = habits, listState = listState) }

/**
 * Lets the user drag the habits of a lazy list, whose first items must be these habits, with their IDs as keys. The
 * order only changes on screen: the caller saves it when the drag ends.
 */
@Stable
internal class ReorderState(private val initial: List<Habit>, private val listState: LazyListState) {

    var habits by mutableStateOf(initial)
        private set

    var draggedId by mutableStateOf<String?>(null)
        private set

    /** How far the dragged habit is from its place in the list, in pixels. */
    var draggedOffset by mutableFloatStateOf(0f)
        private set

    fun start(id: String) {
        draggedId = id
        draggedOffset = 0f
    }

    fun dragBy(delta: Float) {
        val index = habits.indexOfFirst { it.id == draggedId }
        if (index < 0) return
        draggedOffset += delta

        val items = listState.layoutInfo.visibleItemsInfo
        val item = items.firstOrNull { it.key == draggedId } ?: return
        // The previous move isn't laid out yet
        if (item.index != index) return

        val target = items.passedBy(item) ?: return
        val newPlace = if (target.index > index) target.offset + target.size - item.size else target.offset
        draggedOffset += item.offset - newPlace

        // Otherwise the list keeps its first item in place, and scrolls along when that one moves
        if (listState.firstVisibleItemIndex in listOf(index, target.index)) {
            listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        }
        habits = habits.move(fromIndex = index, toIndex = target.index)
    }

    /** The farthest habit whose middle the dragged one's middle has passed. */
    private fun List<LazyListItemInfo>.passedBy(dragged: LazyListItemInfo): LazyListItemInfo? {
        val center = dragged.center + draggedOffset
        val others = filter { it.index in habits.indices }

        return others.lastOrNull { it.index > dragged.index && center > it.center }
            ?: others.firstOrNull { it.index < dragged.index && center < it.center }
    }

    /** Ends the drag. Returns the habit's new index, or `null` when it's where it was. */
    fun drop(): Int? {
        val id = draggedId
        draggedId = null
        draggedOffset = 0f

        return habits.indexOfFirst { it.id == id }.takeIf { it >= 0 && it != initial.indexOfFirst { it.id == id } }
    }

    fun cancel() {
        draggedId = null
        draggedOffset = 0f
        habits = initial
    }
}

private val LazyListItemInfo.center: Float get() = offset + size / 2f

/** Drags the habit up and down in [state]'s list, from the element it's on. */
@Composable
internal fun Modifier.dragHandle(state: ReorderState, habitId: String, onDropped: (toIndex: Int) -> Unit): Modifier {
    // The gesture outlives the state, which is a new one after each move
    val currentState by rememberUpdatedState(state)
    val currentOnDropped by rememberUpdatedState(onDropped)

    return pointerInput(habitId) {
        detectVerticalDragGestures(
            onDragStart = { currentState.start(habitId) },
            onDragEnd = { currentState.drop()?.let(currentOnDropped) },
            onDragCancel = { currentState.cancel() },
        ) { change, delta ->
            change.consume()
            currentState.dragBy(delta)
        }
    }
}
