package com.buildkt.feature.habit.data

import com.buildkt.feature.habit.domain.Category
import com.buildkt.feature.habit.domain.Habit
import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.PredefinedHabit
import com.buildkt.feature.habit.domain.StreakFrequency
import com.buildkt.feature.habit.domain.StreakGoal
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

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

    private val predefinedHabits = listOf(
        PredefinedHabit("meditate", "MEDITATE", "Meditate to clear your mind", "lotus", HabitType.POSITIVE),
        PredefinedHabit("water", "DRINK WATER", "Drink enough water to stay hydrated", "water", HabitType.POSITIVE),
        PredefinedHabit("read", "READ BOOKS", "Read books to expand your knowledge", "book", HabitType.POSITIVE),
        PredefinedHabit("running", "RUNNING", "Run to stay fit", "running", HabitType.POSITIVE),
        PredefinedHabit("stretch", "QUICK STRETCH", "Quick stretch to loosen up your body", "stretch", HabitType.POSITIVE),
        PredefinedHabit("gym", "HIT THE GYM", "Strength session at the gym", "dumbbell", HabitType.POSITIVE),
        PredefinedHabit("swimming", "SWIMMING", "Swim a few laps", "swimming", HabitType.POSITIVE),
        PredefinedHabit("core", "CORE TRAINING", "Strengthen core muscles", "dumbbell", HabitType.POSITIVE),
        PredefinedHabit("yoga", "PRACTICE YOGA", "Daily yoga for flexibility", "lotus", HabitType.POSITIVE),
        PredefinedHabit("hiit", "HIIT CARDIO", "Quick high-intensity workout", "running", HabitType.POSITIVE),
    )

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
            return withId
        }
    }
}
