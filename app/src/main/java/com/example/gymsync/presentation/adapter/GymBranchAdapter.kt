package com.example.gymsync.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymsync.R
import com.example.gymsync.domain.model.GymBranch
import com.google.android.material.chip.Chip

/**
 * RecyclerView Adapter for displaying physical gym branch locations.
 */
class GymBranchAdapter(
    private var branches: List<GymBranch>,
    private val onItemClick: (GymBranch) -> Unit,
    private val onDeleteClick: ((GymBranch) -> Unit)? = null
) : RecyclerView.Adapter<GymBranchAdapter.GymBranchViewHolder>() {

    fun updateData(newBranches: List<GymBranch>) {
        branches = newBranches
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GymBranchViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gym_branch, parent, false)
        return GymBranchViewHolder(view)
    }

    override fun onBindViewHolder(holder: GymBranchViewHolder, position: Int) {
        holder.bind(branches[position], onItemClick, onDeleteClick)
    }

    override fun getItemCount(): Int = branches.size

    class GymBranchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvBranchName: TextView = itemView.findViewById(R.id.tvBranchName)
        private val chipBranchStatus: Chip = itemView.findViewById(R.id.chipBranchStatus)
        private val tvBranchAddress: TextView = itemView.findViewById(R.id.tvBranchAddress)
        private val tvBranchDistance: TextView = itemView.findViewById(R.id.tvBranchDistance)
        private val tvBranchHours: TextView = itemView.findViewById(R.id.tvBranchHours)

        fun bind(
            branch: GymBranch,
            onItemClick: (GymBranch) -> Unit,
            onDeleteClick: ((GymBranch) -> Unit)?
        ) {
            tvBranchName.text = branch.name
            chipBranchStatus.text = if (branch.isOpen) "Open Now" else "Closed"
            tvBranchAddress.text = branch.address

            val distText = branch.distanceKm.toString() + " km away"
            tvBranchDistance.text = distText

            val hoursText = "Hours: " + branch.openingHours
            tvBranchHours.text = hoursText

            itemView.setOnClickListener { onItemClick(branch) }

            onDeleteClick?.let { longClickListener ->
                itemView.setOnLongClickListener {
                    longClickListener(branch)
                    true
                }
            }
        }
    }
}
