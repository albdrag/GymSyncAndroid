package com.example.gymsync.domain.model

import com.example.gymsync.R

/**
 * Domain model representing a gym exercise.
 *
 * @property id Unique identifier of the exercise.
 * @property name Title of the exercise.
 * @property description Detailed summary of the exercise.
 * @property instructions Step-by-step instructions on how to perform the movement correctly.
 * @property muscleGroup Targeted muscle category.
 * @property sets Number of sets recommended or logged.
 * @property reps Number of repetitions per set.
 * @property weightKg Weight in kilograms used for the exercise.
 * @property imageUrl Optional URL or drawable reference for exercise demonstration.
 */
data class Exercise(
    val id: String,
    val name: String,
    val description: String,
    val instructions: String = "",
    val muscleGroup: MuscleGroup,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val imageUrl: String = ""
) {
    /**
     * Returns the vector drawable resource ID representing the targeted muscle group.
     */
    fun getMuscleDrawableRes(): Int {
        return when (muscleGroup) {
            MuscleGroup.CHEST -> R.drawable.ic_muscle_chest
            MuscleGroup.LEGS -> R.drawable.ic_muscle_legs
            MuscleGroup.BACK -> R.drawable.ic_muscle_back
            MuscleGroup.ABS -> R.drawable.ic_muscle_abs
            MuscleGroup.ARMS -> R.drawable.ic_muscle_arms
            MuscleGroup.SHOULDERS -> R.drawable.ic_muscle_shoulders
            MuscleGroup.CARDIO -> R.drawable.ic_muscle_cardio
            MuscleGroup.ALL -> R.drawable.ic_muscle_chest
        }
    }
}
