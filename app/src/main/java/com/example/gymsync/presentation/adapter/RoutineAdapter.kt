package com.example.gymsync.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.domain.model.Exercise
import com.example.gymsync.domain.model.Routine
import com.google.android.material.chip.Chip

/**
 * RecyclerView Adapter for displaying workout routines organized by day.
 */
class RoutineAdapter(
    private var routines: List<Routine>,
    private val onEditClick: (Routine) -> Unit,
    private val onDeleteClick: (Routine) -> Unit,
    private val onExerciseClick: ((Exercise) -> Unit)? = null
) : RecyclerView.Adapter<RoutineAdapter.RoutineViewHolder>() {

    fun updateData(newRoutines: List<Routine>) {
        routines = newRoutines
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoutineViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_routine, parent, false)
        return RoutineViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoutineViewHolder, position: Int) {
        holder.bind(routines[position], onEditClick, onDeleteClick, onExerciseClick)
    }

    override fun getItemCount(): Int = routines.size

    class RoutineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val chipDay: Chip = itemView.findViewById(R.id.chipDay)
        private val tvRoutineName: TextView = itemView.findViewById(R.id.tvRoutineName)
        private val chipDifficulty: Chip = itemView.findViewById(R.id.chipDifficulty)
        private val tvRoutineDescription: TextView = itemView.findViewById(R.id.tvRoutineDescription)
        private val tvExerciseCount: TextView = itemView.findViewById(R.id.tvExerciseCount)
        private val layoutExercisesContainer: LinearLayout = itemView.findViewById(R.id.layoutExercisesContainer)
        private val btnEditRoutine: Button = itemView.findViewById(R.id.btnEditRoutine)
        private val btnDeleteRoutine: Button = itemView.findViewById(R.id.btnDeleteRoutine)

        fun bind(
            routine: Routine,
            onEditClick: (Routine) -> Unit,
            onDeleteClick: (Routine) -> Unit,
            onExerciseClick: ((Exercise) -> Unit)?
        ) {
            chipDay.text = routine.dayOfWeek
            tvRoutineName.text = routine.name
            chipDifficulty.text = routine.difficultyLevel
            tvRoutineDescription.text = routine.description

            val countText = "Suggested Exercises (" + routine.exercises.size + "):"
            tvExerciseCount.text = countText

            layoutExercisesContainer.removeAllViews()
            val inflater = LayoutInflater.from(itemView.context)

            if (routine.exercises.isEmpty()) {
                val emptyTv = TextView(itemView.context).apply {
                    text = context.getString(R.string.routine_no_exercises)
                    setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
                    setPadding(16, 8, 16, 8)
                }
                layoutExercisesContainer.addView(emptyTv)
            } else {
                for (exercise in routine.exercises) {
                    val exView = inflater.inflate(R.layout.item_exercise, layoutExercisesContainer, false)

                    val ivIcon = exView.findViewById<ImageView>(R.id.ivMuscleGroupIcon)
                    val tvName = exView.findViewById<TextView>(R.id.tvExerciseName)
                    val chipCategory = exView.findViewById<Chip>(R.id.chipCategory)
                    val tvDesc = exView.findViewById<TextView>(R.id.tvExerciseDescription)
                    val tvSetsReps = exView.findViewById<TextView>(R.id.tvSetsReps)
                    val tvWeight = exView.findViewById<TextView>(R.id.tvWeight)
                    val tvInstructions = exView.findViewById<TextView>(R.id.tvInstructions)
                    val btnEdit = exView.findViewById<Button>(R.id.btnEditExercise)
                    val btnDelete = exView.findViewById<Button>(R.id.btnDeleteExercise)

                    ivIcon.setImageResource(exercise.getMuscleDrawableRes())
                    tvName.text = exercise.name
                    chipCategory.text = exercise.muscleGroup.name
                    tvDesc.text = exercise.description

                    val srText = exercise.sets.toString() + " sets x " + exercise.reps + " reps"
                    tvSetsReps.text = srText

                    val wText = exercise.weightKg.toString() + " kg"
                    tvWeight.text = wText

                    tvInstructions.text = exercise.instructions.ifBlank { "No specific instructions provided." }

                    // Hide inner CRUD buttons inside routine view to keep it clean
                    btnEdit.visibility = View.GONE
                    btnDelete.visibility = View.GONE

                    exView.setOnClickListener {
                        onExerciseClick?.invoke(exercise)
                    }

                    layoutExercisesContainer.addView(exView)
                }
            }

            btnEditRoutine.setOnClickListener { onEditClick(routine) }
            btnDeleteRoutine.setOnClickListener { onDeleteClick(routine) }
        }
    }
}
