package com.example.gymsync.domain.model

/**
 * Domain model representing a workout routine scheduled by day.
 *
 * @property id Unique identifier of the routine.
 * @property dayOfWeek Day schedule label (e.g. "Day 1 - Monday", "Day 2 - Tuesday").
 * @property name Title of the routine (e.g., "Leg Day & Core").
 * @property description Overview of the routine objectives.
 * @property exercises List of exercises included in this routine.
 * @property difficultyLevel Difficulty rating (e.g., "Beginner", "Intermediate", "Advanced").
 */
data class Routine(
    val id: String,
    val dayOfWeek: String = "Day 1",
    val name: String,
    val description: String,
    val exercises: List<Exercise> = emptyList(),
    val difficultyLevel: String = "Intermediate"
)
