package com.example.gymsync.presentation.activity

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.data.memory.MemoryDataRepository
import com.example.gymsync.domain.model.GymBranch
import com.example.gymsync.presentation.adapter.GymBranchAdapter
import com.example.gymsync.presentation.viewmodel.GymMapViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

/**
 * Activity for displaying and managing gym branches on map and location list.
 */
class GymMapActivity : AppCompatActivity() {

    private lateinit var viewModel: GymMapViewModel
    private lateinit var adapter: GymBranchAdapter
    private lateinit var rvBranches: RecyclerView
    private lateinit var fabAddBranch: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gym_map)

        viewModel = GymMapViewModel(MemoryDataRepository.getInstance(this))

        rvBranches = findViewById(R.id.rvBranches)
        fabAddBranch = findViewById(R.id.fabAddBranch)

        rvBranches.layoutManager = LinearLayoutManager(this)

        adapter = GymBranchAdapter(
            branches = emptyList(),
            onItemClick = { branch -> showBranchDetailsDialog(branch) },
            onDeleteClick = { branch -> showDeleteBranchDialog(branch) }
        )
        rvBranches.adapter = adapter

        fabAddBranch.setOnClickListener {
            showAddBranchDialog()
        }

        refreshBranches()
        Toast.makeText(this, getString(R.string.toast_map_loaded), Toast.LENGTH_SHORT).show()
    }

    private fun refreshBranches() {
        val branches = viewModel.getBranches()
        adapter.updateData(branches)
    }

    private fun showBranchDetailsDialog(branch: GymBranch) {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        val tvAddress = TextView(context).apply {
            val textContent = getString(R.string.branch_address_label) + ": " + branch.address
            text = textContent
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setPadding(0, 10, 0, 10)
        }

        val tvDistance = TextView(context).apply {
            val textContent = getString(R.string.branch_distance_label) + ": " + branch.distanceKm + " km"
            text = textContent
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setPadding(0, 0, 0, 10)
        }

        val tvHours = TextView(context).apply {
            val textContent = getString(R.string.branch_hours_label) + ": " + branch.openingHours
            text = textContent
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setPadding(0, 0, 0, 10)
        }

        val tvCoordinates = TextView(context).apply {
            val textContent = "GPS: " + branch.latitude + ", " + branch.longitude
            text = textContent
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall)
        }

        layout.addView(tvAddress)
        layout.addView(tvDistance)
        layout.addView(tvHours)
        layout.addView(tvCoordinates)

        MaterialAlertDialogBuilder(this)
            .setTitle(branch.name + if (branch.isOpen) " (Open Now)" else " (Closed)")
            .setView(layout)
            .setNegativeButton(getString(R.string.action_delete)) { _, _ ->
                showDeleteBranchDialog(branch)
            }
            .setPositiveButton(getString(R.string.action_close), null)
            .show()
    }

    private fun showAddBranchDialog() {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
        }

        val etName = EditText(context).apply {
            hint = getString(R.string.branch_name_label)
        }
        val etAddress = EditText(context).apply {
            hint = getString(R.string.branch_address_label)
        }
        val etDistance = EditText(context).apply {
            hint = getString(R.string.branch_distance_label)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etHours = EditText(context).apply {
            hint = getString(R.string.branch_hours_label)
        }

        layout.addView(etName)
        layout.addView(etAddress)
        layout.addView(etDistance)
        layout.addView(etHours)

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.branch_add_title))
            .setView(layout)
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_save)) { _, _ ->
                val name = etName.text.toString().trim()
                val address = etAddress.text.toString().trim()
                val distStr = etDistance.text.toString().trim()
                val dist = distStr.toDoubleOrNull() ?: 1.0
                val hours = etHours.text.toString().trim().ifBlank { "6:00 AM - 10:00 PM" }

                if (name.isNotBlank() && address.isNotBlank()) {
                    val newBranch = GymBranch(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        address = address,
                        latitude = 9.9333,
                        longitude = -84.0833,
                        distanceKm = dist,
                        isOpen = true,
                        openingHours = hours
                    )
                    viewModel.addBranch(newBranch)
                    refreshBranches()
                    Toast.makeText(this, getString(R.string.toast_exercise_saved), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.val_field_required), Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showDeleteBranchDialog(branch: GymBranch) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_title_delete))
            .setMessage(getString(R.string.dialog_message_delete))
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                viewModel.deleteBranch(branch.id)
                refreshBranches()
                Toast.makeText(this, getString(R.string.toast_exercise_deleted), Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
