package com.example.gymsync.presentation.activity

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.data.memory.MemoryDataRepository
import com.example.gymsync.domain.model.Exercise
import com.example.gymsync.domain.model.Routine
import com.example.gymsync.presentation.adapter.RoutineAdapter
import com.example.gymsync.presentation.viewmodel.RoutineViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

/**
 * Activity for displaying and managing workout routines organized by day.
 */
class RoutineListActivity : AppCompatActivity() {

    private lateinit var viewModel: RoutineViewModel
    private lateinit var adapter: RoutineAdapter
    private lateinit var rvRoutines: RecyclerView
    private lateinit var fabAddRoutine: FloatingActionButton

    private val daysOptions = arrayOf(
        "Day 1 - Monday",
        "Day 2 - Tuesday",
        "Day 3 - Wednesday",
        "Day 4 - Thursday",
        "Day 5 - Friday",
        "Day 6 - Saturday",
        "Day 7 - Sunday"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_routine_list)

        viewModel = RoutineViewModel(MemoryDataRepository.getInstance(this))

        rvRoutines = findViewById(R.id.rvRoutines)
        fabAddRoutine = findViewById(R.id.fabAddRoutine)

        rvRoutines.layoutManager = LinearLayoutManager(this)
        adapter = RoutineAdapter(
            routines = emptyList(),
            onEditClick = { routine -> showEditRoutineDialog(routine) },
            onDeleteClick = { routine -> showDeleteRoutineDialog(routine) },
            onExerciseClick = { exercise -> showExerciseDetailsDialog(exercise) }
        )
        rvRoutines.adapter = adapter

        fabAddRoutine.setOnClickListener {
            showAddRoutineDialog()
        }

        refreshRoutines()
    }

    private fun refreshRoutines() {
        val routines = viewModel.getRoutines()
        adapter.updateData(routines)
    }

    private fun showExerciseDetailsDialog(exercise: Exercise) {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        val headerLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val ivIcon = ImageView(context).apply {
            setImageResource(exercise.getMuscleDrawableRes())
            layoutParams = LinearLayout.LayoutParams(100, 100).apply {
                marginEnd = 24
            }
        }

        val tvMeta = TextView(context).apply {
            val textContent = exercise.muscleGroup.name + " | " + exercise.sets + " sets x " + exercise.reps + " reps (" + exercise.weightKg + " kg)"
            text = textContent
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall)
        }

        headerLayout.addView(ivIcon)
        headerLayout.addView(tvMeta)

        val tvDescTitle = TextView(context).apply {
            text = getString(R.string.exercise_desc_label)
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
            setPadding(0, 20, 0, 4)
        }

        val tvDesc = TextView(context).apply {
            text = exercise.description
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
        }

        val tvInstTitle = TextView(context).apply {
            text = getString(R.string.exercise_instructions_label)
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
            setPadding(0, 20, 0, 4)
        }

        val tvInstructions = TextView(context).apply {
            text = exercise.instructions.ifBlank { "No specific instructions provided." }
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall)
        }

        layout.addView(headerLayout)
        layout.addView(tvDescTitle)
        layout.addView(tvDesc)
        layout.addView(tvInstTitle)
        layout.addView(tvInstructions)

        MaterialAlertDialogBuilder(this)
            .setTitle(exercise.name)
            .setView(layout)
            .setPositiveButton(getString(R.string.action_close), null)
            .show()
    }

    private fun showAddRoutineDialog() {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
        }

        val tvDayLabel = TextView(context).apply {
            text = getString(R.string.routine_day_label)
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setPadding(0, 10, 0, 4)
        }

        val spinnerDay = Spinner(context)
        val dayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, daysOptions)
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDay.adapter = dayAdapter

        val etName = EditText(context).apply {
            hint = getString(R.string.exercise_name_label)
        }
        val etDescription = EditText(context).apply {
            hint = getString(R.string.exercise_desc_label)
        }

        val allExercises = MemoryDataRepository.getInstance(this).getExercises()
        val selectedExercises = mutableListOf<Exercise>()

        val btnSelectExercises = Button(context).apply {
            text = getString(R.string.routine_select_exercises) + " (0)"
        }

        btnSelectExercises.setOnClickListener {
            val exerciseNames = allExercises.map { it.name + " (" + it.muscleGroup.name + ")" }.toTypedArray()
            val checkedItems = BooleanArray(allExercises.size) { false }

            MaterialAlertDialogBuilder(context)
                .setTitle(getString(R.string.routine_select_exercises))
                .setMultiChoiceItems(exerciseNames, checkedItems) { _, which, isChecked ->
                    checkedItems[which] = isChecked
                }
                .setPositiveButton(getString(R.string.action_confirm)) { _, _ ->
                    selectedExercises.clear()
                    for (i in checkedItems.indices) {
                        if (checkedItems[i]) {
                            selectedExercises.add(allExercises[i])
                        }
                    }
                    btnSelectExercises.text = getString(R.string.routine_select_exercises) + " (" + selectedExercises.size + ")"
                }
                .setNegativeButton(getString(R.string.action_cancel), null)
                .show()
        }

        layout.addView(tvDayLabel)
        layout.addView(spinnerDay)
        layout.addView(etName)
        layout.addView(etDescription)
        layout.addView(btnSelectExercises)

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.routine_add_title))
            .setView(layout)
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_save)) { _, _ ->
                val selectedDay = spinnerDay.selectedItem.toString()
                val name = etName.text.toString().trim()
                val desc = etDescription.text.toString().trim()

                if (name.isNotBlank()) {
                    val finalExercises = if (selectedExercises.isEmpty()) allExercises.take(3) else selectedExercises.toList()

                    val newRoutine = Routine(
                        id = UUID.randomUUID().toString(),
                        dayOfWeek = selectedDay,
                        name = name,
                        description = desc,
                        exercises = finalExercises,
                        difficultyLevel = "Intermediate"
                    )
                    viewModel.addRoutine(newRoutine)
                    refreshRoutines()
                    Toast.makeText(this, getString(R.string.toast_exercise_saved), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.val_field_required), Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showEditRoutineDialog(routine: Routine) {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
        }

        val tvDayLabel = TextView(context).apply {
            text = getString(R.string.routine_day_label)
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setPadding(0, 10, 0, 4)
        }

        val spinnerDay = Spinner(context)
        val dayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, daysOptions)
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDay.adapter = dayAdapter

        val dayIndex = daysOptions.indexOf(routine.dayOfWeek)
        if (dayIndex != -1) {
            spinnerDay.setSelection(dayIndex)
        }

        val etName = EditText(context).apply {
            hint = getString(R.string.exercise_name_label)
            setText(routine.name)
        }
        val etDescription = EditText(context).apply {
            hint = getString(R.string.exercise_desc_label)
            setText(routine.description)
        }

        val allExercises = MemoryDataRepository.getInstance(this).getExercises()
        val selectedExercises = routine.exercises.toMutableList()

        val btnSelectExercises = Button(context).apply {
            text = getString(R.string.routine_select_exercises) + " (" + selectedExercises.size + ")"
        }

        btnSelectExercises.setOnClickListener {
            val exerciseNames = allExercises.map { it.name + " (" + it.muscleGroup.name + ")" }.toTypedArray()
            val checkedItems = BooleanArray(allExercises.size) { i ->
                selectedExercises.any { it.id == allExercises[i].id }
            }

            MaterialAlertDialogBuilder(context)
                .setTitle(getString(R.string.routine_select_exercises))
                .setMultiChoiceItems(exerciseNames, checkedItems) { _, which, isChecked ->
                    checkedItems[which] = isChecked
                }
                .setPositiveButton(getString(R.string.action_confirm)) { _, _ ->
                    selectedExercises.clear()
                    for (i in checkedItems.indices) {
                        if (checkedItems[i]) {
                            selectedExercises.add(allExercises[i])
                        }
                    }
                    btnSelectExercises.text = getString(R.string.routine_select_exercises) + " (" + selectedExercises.size + ")"
                }
                .setNegativeButton(getString(R.string.action_cancel), null)
                .show()
        }

        layout.addView(tvDayLabel)
        layout.addView(spinnerDay)
        layout.addView(etName)
        layout.addView(etDescription)
        layout.addView(btnSelectExercises)

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.routine_edit_title))
            .setView(layout)
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_save)) { _, _ ->
                val selectedDay = spinnerDay.selectedItem.toString()
                val name = etName.text.toString().trim()
                val desc = etDescription.text.toString().trim()

                if (name.isNotBlank()) {
                    val updatedRoutine = routine.copy(
                        dayOfWeek = selectedDay,
                        name = name,
                        description = desc,
                        exercises = selectedExercises.toList()
                    )
                    viewModel.updateRoutine(updatedRoutine)
                    refreshRoutines()
                    Toast.makeText(this, getString(R.string.toast_exercise_updated), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.val_field_required), Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showDeleteRoutineDialog(routine: Routine) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_title_delete))
            .setMessage(getString(R.string.dialog_message_delete))
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                viewModel.deleteRoutine(routine.id)
                refreshRoutines()
                Toast.makeText(this, getString(R.string.toast_exercise_deleted), Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
