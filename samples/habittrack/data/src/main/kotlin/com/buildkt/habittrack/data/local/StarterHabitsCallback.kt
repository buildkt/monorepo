package com.buildkt.habittrack.data.local

import android.content.Context
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.buildkt.habittrack.data.R
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import java.time.Clock
import java.time.LocalDate

/**
 * Adds the ready-made habits (water, meditation and fruit) when the database is created, in the same transaction. So
 * they're there before the first read, and never come back once the user deletes them. A database restored from a
 * backup isn't created, so it doesn't get them twice.
 *
 * The DAOs can't be used while the database is being created, hence the SQL.
 */
class StarterHabitsCallback(private val context: Context, private val clock: Clock) : RoomDatabase.Callback() {

    private val converters = Converters()

    override fun onCreate(db: SupportSQLiteDatabase) {
        starterHabits().forEach { habit -> db.insert(habit) }
    }

    private fun starterHabits(): List<Habit> = listOf(
        Habit(
            id = "starter-water",
            name = context.getString(R.string.habittrack_data_starter_water_name),
            icon = HabitIcon.WATER,
            type = HabitType.VOLUME,
            unitLabel = null,
            dailyGoal = 2_000,
            quickAddAmounts = listOf(250, 500),
            position = 0,
        ),
        Habit(
            id = "starter-meditation",
            name = context.getString(R.string.habittrack_data_starter_meditation_name),
            icon = HabitIcon.MEDITATION,
            type = HabitType.DURATION,
            unitLabel = null,
            dailyGoal = 10 * SECONDS_PER_MINUTE,
            quickAddAmounts = listOf(5 * SECONDS_PER_MINUTE, 10 * SECONDS_PER_MINUTE),
            position = 1,
        ),
        Habit(
            id = "starter-fruit",
            name = context.getString(R.string.habittrack_data_starter_fruit_name),
            icon = HabitIcon.FRUIT,
            type = HabitType.NUMBER,
            unitLabel = context.getString(R.string.habittrack_data_starter_fruit_unit),
            dailyGoal = 300,
            quickAddAmounts = listOf(100),
            position = 2,
        ),
    )

    private fun SupportSQLiteDatabase.insert(habit: Habit) {
        val now = clock.millis()

        execSQL(
            """
            INSERT INTO habits (id, name, icon, type, unitLabel, quickAddAmounts, position, isArchived,
                updatedAtMillis, pendingSyncState, isDeleted)
            VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?, 'PENDING_CREATE', 0)
            """,
            arrayOf<Any?>(
                habit.id,
                habit.name,
                habit.icon.name,
                habit.type.name,
                habit.unitLabel,
                converters.fromAmounts(habit.quickAddAmounts),
                habit.position,
                now,
            ),
        )
        execSQL(
            """
            INSERT INTO habit_goals (id, habitId, amount, effectiveFrom, updatedAtMillis, pendingSyncState, isDeleted)
            VALUES (?, ?, ?, ?, ?, 'PENDING_CREATE', 0)
            """,
            arrayOf<Any?>(
                "${habit.id}-goal",
                habit.id,
                habit.dailyGoal,
                converters.fromLocalDate(LocalDate.now(clock)),
                now,
            ),
        )
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60L
    }
}
