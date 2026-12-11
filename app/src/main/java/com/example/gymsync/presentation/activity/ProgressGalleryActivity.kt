package com.example.gymsync.presentation.activity

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.data.memory.MemoryDataRepository
import com.example.gymsync.domain.model.ProgressPhoto
import com.example.gymsync.presentation.adapter.ProgressPhotoAdapter
import com.example.gymsync.presentation.viewmodel.ProgressGalleryViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

/**
 * Activity for displaying and managing progress gallery photos.
 */
class ProgressGalleryActivity : AppCompatActivity() {

    private lateinit var viewModel: ProgressGalleryViewModel
    private lateinit var adapter: ProgressPhotoAdapter
    private lateinit var rvGallery: RecyclerView
    private lateinit var fabAddPhoto: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress_gallery)

        viewModel = ProgressGalleryViewModel(MemoryDataRepository.getInstance(this))

        rvGallery = findViewById(R.id.rvGallery)
        fabAddPhoto = findViewById(R.id.fabAddPhoto)

        rvGallery.layoutManager = GridLayoutManager(this, 2)
        adapter = ProgressPhotoAdapter(
            photos = emptyList(),
            onDeleteClick = { photo -> showDeletePhotoDialog(photo) }
        )
        rvGallery.adapter = adapter

        fabAddPhoto.setOnClickListener {
            showAddPhotoDialog()
        }

        refreshGallery()
    }

    private fun refreshGallery() {
        val photos = viewModel.getProgressPhotos()
        adapter.updateData(photos)
    }

    private fun showAddPhotoDialog() {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
        }

        val etWeight = EditText(context).apply {
            hint = getString(R.string.exercise_weight_label)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etNotes = EditText(context).apply {
            hint = getString(R.string.gallery_notes_hint)
        }

        layout.addView(etWeight)
        layout.addView(etNotes)

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.gallery_add_photo))
            .setView(layout)
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_save)) { _, _ ->
                val weightStr = etWeight.text.toString().trim()
                val weight = weightStr.toDoubleOrNull() ?: 70.0
                val notes = etNotes.text.toString().trim()

                val newPhoto = ProgressPhoto(
                    id = UUID.randomUUID().toString(),
                    photoUri = "android.resource://" + packageName + "/drawable/ic_launcher_background",
                    weightKg = weight,
                    notes = notes
                )
                viewModel.addPhoto(newPhoto)
                refreshGallery()
                Toast.makeText(this, getString(R.string.action_save), Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showDeletePhotoDialog(photo: ProgressPhoto) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_title_delete))
            .setMessage(getString(R.string.gallery_delete_confirm))
            .setNegativeButton(getString(R.string.action_cancel), null)
            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                viewModel.deletePhoto(photo.id)
                refreshGallery()
                Toast.makeText(this, getString(R.string.toast_exercise_deleted), Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
