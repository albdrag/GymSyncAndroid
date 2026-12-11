package com.example.gymsync.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.domain.model.ProgressPhoto
import com.example.gymsync.util.DateUtils

/**
 * RecyclerView Adapter for displaying progress gallery photos.
 */
class ProgressPhotoAdapter(
    private var photos: List<ProgressPhoto>,
    private val onDeleteClick: (ProgressPhoto) -> Unit
) : RecyclerView.Adapter<ProgressPhotoAdapter.ProgressPhotoViewHolder>() {

    fun updateData(newPhotos: List<ProgressPhoto>) {
        photos = newPhotos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressPhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_progress_photo, parent, false)
        return ProgressPhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgressPhotoViewHolder, position: Int) {
        holder.bind(photos[position], onDeleteClick)
    }

    override fun getItemCount(): Int = photos.size

    class ProgressPhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProgressPhoto: ImageView = itemView.findViewById(R.id.ivProgressPhoto)
        private val tvWeight: TextView = itemView.findViewById(R.id.tvWeight)
        private val tvPhotoDate: TextView = itemView.findViewById(R.id.tvPhotoDate)
        private val tvNotes: TextView = itemView.findViewById(R.id.tvNotes)

        fun bind(photo: ProgressPhoto, onDeleteClick: (ProgressPhoto) -> Unit) {
            val weightText = photo.weightKg.toString() + " kg"
            tvWeight.text = weightText
            tvPhotoDate.text = DateUtils.formatDate(photo.dateMillis)
            tvNotes.text = photo.notes.ifBlank { "No notes" }

            itemView.setOnLongClickListener {
                onDeleteClick(photo)
                true
            }
        }
    }
}
