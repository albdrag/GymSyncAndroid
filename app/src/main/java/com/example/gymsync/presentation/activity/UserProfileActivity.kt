package com.example.gymsync.presentation.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gymsync.R
import com.example.gymsync.data.memory.MemoryDataRepository
import com.example.gymsync.domain.model.UserProfile
import com.example.gymsync.domain.repository.GymSyncRepository
import com.example.gymsync.util.ValidationUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch

/**
 * Activity for displaying and editing user profile metrics and tracking daily activity.
 */
class UserProfileActivity : AppCompatActivity() {

    private lateinit var repository: GymSyncRepository
    private lateinit var ivProfileAvatar: ImageView
    private lateinit var btnChangeAvatar: Button
    private lateinit var etProfileName: EditText
    private lateinit var etProfileEmail: EditText
    private lateinit var etProfilePhone: EditText
    private lateinit var etProfileAge: EditText
    private lateinit var etProfileWeight: EditText
    private lateinit var etProfileHeight: EditText
    private lateinit var switchWorkoutCompleted: MaterialSwitch
    private lateinit var tvProfileStreak: TextView
    private lateinit var btnSaveProfile: Button
    private lateinit var btnCancelProfile: Button

    private lateinit var currentProfile: UserProfile

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        repository = MemoryDataRepository.getInstance(this)

        ivProfileAvatar = findViewById(R.id.ivProfileAvatar)
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar)
        etProfileName = findViewById(R.id.etProfileName)
        etProfileEmail = findViewById(R.id.etProfileEmail)
        etProfilePhone = findViewById(R.id.etProfilePhone)
        etProfileAge = findViewById(R.id.etProfileAge)
        etProfileWeight = findViewById(R.id.etProfileWeight)
        etProfileHeight = findViewById(R.id.etProfileHeight)
        switchWorkoutCompleted = findViewById(R.id.switchWorkoutCompleted)
        tvProfileStreak = findViewById(R.id.tvProfileStreak)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
        btnCancelProfile = findViewById(R.id.btnCancelProfile)

        loadUserProfile()

        btnChangeAvatar.setOnClickListener {
            Toast.makeText(this, getString(R.string.profile_change_photo), Toast.LENGTH_SHORT).show()
        }

        btnCancelProfile.setOnClickListener {
            finish()
        }

        btnSaveProfile.setOnClickListener {
            confirmAndSaveProfile()
        }
    }

    private fun loadUserProfile() {
        currentProfile = repository.getUserProfile()

        etProfileName.setText(currentProfile.name)
        etProfileEmail.setText(currentProfile.email)
        etProfilePhone.setText(currentProfile.phoneNumber)

        // Display age, weight, and height if already entered, otherwise leave blank for user input
        etProfileAge.setText(currentProfile.age?.toString() ?: "")
        etProfileWeight.setText(currentProfile.weightKg?.toString() ?: "")
        etProfileHeight.setText(currentProfile.heightCm?.toString() ?: "")

        switchWorkoutCompleted.isChecked = currentProfile.todayWorkoutCompleted

        val streakText = getString(R.string.dashboard_streak, currentProfile.streakDays)
        tvProfileStreak.text = streakText
    }

    private fun confirmAndSaveProfile() {
        val name = etProfileName.text.toString().trim()
        val email = etProfileEmail.text.toString().trim()
        val phone = etProfilePhone.text.toString().trim()
        val ageStr = etProfileAge.text.toString().trim()
        val weightStr = etProfileWeight.text.toString().trim()
        val heightStr = etProfileHeight.text.toString().trim()

        if (!ValidationUtils.isNotBlank(name)) {
            etProfileName.error = getString(R.string.val_field_required)
            return
        }

        val age = ageStr.toIntOrNull()
        val weight = weightStr.toDoubleOrNull()
        val height = heightStr.toDoubleOrNull()
        val isCompleted = switchWorkoutCompleted.isChecked

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_title_update))
            .setMessage(getString(R.string.dialog_message_update))
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_save)) { _, _ ->
                val updatedProfile = currentProfile.copy(
                    name = name,
                    email = email,
                    phoneNumber = phone,
                    age = age,
                    weightKg = weight,
                    heightCm = height,
                    todayWorkoutCompleted = isCompleted,
                    streakDays = if (isCompleted && !currentProfile.todayWorkoutCompleted) currentProfile.streakDays + 1 else currentProfile.streakDays
                )
                repository.updateUserProfile(updatedProfile)
                Toast.makeText(this, getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }
}
