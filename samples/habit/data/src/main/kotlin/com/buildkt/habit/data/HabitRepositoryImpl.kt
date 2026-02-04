package com.buildkt.habit.data

import com.buildkt.habit.domain.Category
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.habit.domain.HabitType
import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.habit.domain.SetupProgress
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class HabitRepositoryImpl : HabitRepository {

    private val mutex = Mutex()
    private val categories = mutableListOf<Category>(
        Category("art", "Art", "sparkle"),
        Category("finance", "Finance", "camera"),
        Category("fitness", "Fitness", "dumbbell"),
        Category("health", "Health", "heart"),
        Category("nutrition", "Nutrition", "leaf"),
        Category("social", "Social", "people"),
        Category("study", "Study", "book"),
        Category("mindfulness", "Mindfulness", "brain"),
    )
    private val habits = mutableListOf<Habit>()
    private var categoryIdCounter = 100L

    private val completions = mutableMapOf<String, MutableSet<Long>>()
    private val setupDismissed = AtomicBoolean(false)

    private val predefinedHabits = listOf(
        PredefinedHabit(
            "meditate",
            "MEDITATE",
            "Meditate to clear your mind",
            "lotus",
            HabitType.POSITIVE
        ),
        PredefinedHabit(
            "water",
            "DRINK WATER",
            "Drink enough water to stay hydrated",
            "water",
            HabitType.POSITIVE
        ),
        PredefinedHabit(
            "read",
            "READ BOOKS",
            "Read books to expand your knowledge",
            "book",
            HabitType.POSITIVE
        ),
        PredefinedHabit("running", "RUNNING", "Run to stay fit", "running", HabitType.POSITIVE),
        PredefinedHabit(
            "stretch",
            "QUICK STRETCH",
            "Quick stretch to loosen up your body",
            "stretch",
            HabitType.POSITIVE
        ),
        PredefinedHabit(
            "gym",
            "HIT THE GYM",
            "Strength session at the gym",
            "dumbbell",
            HabitType.POSITIVE
        ),
        PredefinedHabit("swimming", "SWIMMING", "Swim a few laps", "swimming", HabitType.POSITIVE),
        PredefinedHabit(
            "core",
            "CORE TRAINING",
            "Strengthen core muscles",
            "dumbbell",
            HabitType.POSITIVE
        ),
        PredefinedHabit(
            "yoga",
            "PRACTICE YOGA",
            "Daily yoga for flexibility",
            "lotus",
            HabitType.POSITIVE
        ),
        PredefinedHabit(
            "hiit",
            "HIIT CARDIO",
            "Quick high-intensity workout",
            "running",
            HabitType.POSITIVE
        ),
    )

    private val streakGoalDaily = StreakGoal(HabitType.POSITIVE, StreakFrequency.DAILY, 1)

    init {
        val pixelHabit = Habit(
            id = "app-pixel-streak",
            name = "PIXEL PERFECT STREAK",
            description = "Tap the pixel daily to keep your streak...",
            streakGoal = streakGoalDaily,
            colorHex = "#5EC8E6",
            categoryIds = listOf("health"),
            reminders = emptyList(),
            startedAtMillis = null,
            reminderMessage = null,
            incrementStep = 1,
        )
        val stretchHabit = Habit(
            id = "app-stretching",
            name = "STRETCHING",
            description = "Daily stretch to loosen up.",
            streakGoal = streakGoalDaily,
            colorHex = "#5EC8E6",
            categoryIds = listOf("health"),
            reminders = emptyList(),
            startedAtMillis = null,
            reminderMessage = null,
            incrementStep = 1,
        )
        habits.add(pixelHabit)
        habits.add(stretchHabit)
        val todayEpochDay = System.currentTimeMillis() / 86_400_000
        completions["app-pixel-streak"] = mutableSetOf(
            todayEpochDay,
            todayEpochDay - 1,
            todayEpochDay - 2,
            todayEpochDay - 30,
            todayEpochDay - 31,
            todayEpochDay - 32,
            todayEpochDay - 33,
            todayEpochDay - 45,
            todayEpochDay - 46,
        )
        completions["app-stretching"] = mutableSetOf(todayEpochDay)
    }

    override fun getPredefinedHabits(type: HabitType?): List<PredefinedHabit> =
        if (type == null) predefinedHabits else predefinedHabits.filter { it.type == type }

    override fun searchPredefinedHabits(query: String, type: HabitType?): List<PredefinedHabit> {
        val filtered = if (type == null) predefinedHabits else predefinedHabits.filter { it.type == type }
        if (query.isBlank()) return filtered
        val lower = query.lowercase()
        return filtered.filter {
            it.name.lowercase().contains(lower) || it.description.lowercase().contains(lower)
        }
    }

    override fun getCategories(): List<Category> = categories.toList()

    override suspend fun createCategory(name: String, iconName: String): Category {
        delay(800)
        mutex.withLock {
            val id = "cat_${categoryIdCounter++}"
            val category = Category(id = id, name = name, iconName = iconName)
            categories.add(category)
            return category
        }
    }

    override suspend fun createHabit(habit: Habit): Habit {
        delay(1200)
        mutex.withLock {
            val withId = habit.copy(id = UUID.randomUUID().toString())
            habits.add(withId)
            completions[withId.id] = mutableSetOf()
            return withId
        }
    }

    override fun getUserHabits(categoryId: String?): List<Habit> =
        if (categoryId == null) habits.toList()
        else habits.filter { it.categoryIds.contains(categoryId) }

    override fun getCompletions(habitId: String): Set<Long> =
        completions[habitId]?.toSet() ?: emptySet()

    override suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean) {
        delay(100)
        mutex.withLock {
            val set = completions.getOrPut(habitId) { mutableSetOf() }
            if (completed) set.add(epochDay) else set.remove(epochDay)
        }
    }

    override suspend fun toggleCompletion(habitId: String, epochDay: Long) {
        delay(100)
        mutex.withLock {
            val set = completions.getOrPut(habitId) { mutableSetOf() }
            if (set.contains(epochDay)) set.remove(epochDay) else set.add(epochDay)
        }
    }

    override fun getSetupProgress(): SetupProgress =
        if (setupDismissed.get()) SetupProgress(
            completedSteps = 2,
            totalSteps = 4,
            dismissed = true
        )
        else SetupProgress(completedSteps = 2, totalSteps = 4, dismissed = false)

    override suspend fun dismissSetup() {
        delay(50)
        setupDismissed.set(true)
    }

    override suspend fun getAnalytics(habitId: String?): HabitAnalytics {
        delay(500)
        val effectiveHabitId = habitId ?: habits.firstOrNull()?.id
        val habit = habits.find { it.id == effectiveHabitId } ?: habits.first()
        val completedDays = effectiveHabitId?.let { completions[it]?.toSet() ?: emptySet() } ?: emptySet()
        val todayEpoch = System.currentTimeMillis() / 86_400_000
        val habitAgeDays = 53
        val totalCheckIns = completedDays.size
        val bestStreak = 2
        val activeStreak = 0
        val yearlyCompletedEpochDays = completedDays.filter { d -> d in (todayEpoch - 365)..todayEpoch }.toSet()
        val monthlyFrequency = listOf(2, 1, 4, 1, 3, 2, 1, 2, 3, 5, 4, 3)
        val weeklyFrequency = listOf(3, 5, 8, 6, 7, 8, 2)
        val hourlyFrequency = listOf(0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 4, 3, 2, 3, 4, 3, 2, 1, 2, 3, 2, 1, 0, 0)
        return HabitAnalytics(
            habitId = effectiveHabitId,
            habitName = habit.name,
            habitAgeDays = habitAgeDays,
            activeStreak = activeStreak,
            totalCheckIns = totalCheckIns,
            bestStreak = bestStreak,
            healthScorePercent = 52,
            bounceBackScorePercent = 78,
            variabilityScorePercent = 41,
            completionRatePercent = 8,
            yearlyCompletedEpochDays = yearlyCompletedEpochDays,
            monthlyFrequency = monthlyFrequency,
            weeklyFrequency = weeklyFrequency,
            hourlyFrequency = hourlyFrequency,
        )
    }
}