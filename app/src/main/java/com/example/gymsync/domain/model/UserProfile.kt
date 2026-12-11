package com.example.gymsync.domain.model

/**
 * Domain model representing user profile and fitness dashboard status.
 *
 * @property id Unique user identifier.
 * @property name User's full name.
 * @property email User's primary email address.
 * @property phoneNumber User's contact phone number.
 * @property age User's age in years.
 * @property weightKg User's current weight in kilograms.
 * @property heightCm User's height in centimeters.
 * @property profilePhotoUri Image URI string for the profile avatar photo.
 * @property streakDays Current consecutive workout streak count.
 * @property activeRoutineName Name of the active routine for today's workout.
 * @property todayWorkoutCompleted Flag indicating if today's scheduled workout has been completed.
 */
data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phoneNumber: String = "",
    val age: Int? = null,
    val weightKg: Double? = null,
    val heightCm: Double? = null,
    val profilePhotoUri: String = "",
    val streakDays: Int = 0,
    val activeRoutineName: String = "Day 1 - Monday",
    val todayWorkoutCompleted: Boolean = false
)
