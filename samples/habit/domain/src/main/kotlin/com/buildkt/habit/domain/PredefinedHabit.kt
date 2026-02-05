package com.buildkt.habit.domain

data class PredefinedHabit(
    val id: String,
    val name: String,
    val description: String,
)

val PredefinedHabits = listOf(
    PredefinedHabit(
        "meditate",
        "Meditate",
        "Meditate to clear your mind",
    ),
    PredefinedHabit(
        "water",
        "Drink water",
        "Drink enough water to stay hydrated",
    ),
    PredefinedHabit(
        "read",
        "Read books",
        "Read books to expand your knowledge",
    ),
    PredefinedHabit(
        "running",
        "Running",
        "Run to stay fit",
    ),
    PredefinedHabit(
        "stretch",
        "Quick stretch",
        "Quick stretch to loosen up your body",
    ),
    PredefinedHabit(
        "gym",
        "Hit the gym",
        "Strength session at the gym",
    ),
    PredefinedHabit(
        "swimming",
        "Swimming",
        "Swim a few laps",
    ),
    PredefinedHabit(
        "core",
        "Core training",
        "Strengthen core muscles",
    ),
    PredefinedHabit(
        "yoga",
        "Practice yoga",
        "Daily yoga for flexibility",
    ),
    PredefinedHabit(
        "hiit",
        "HIT cardio",
        "Quick high-intensity workout",
    ),
)
