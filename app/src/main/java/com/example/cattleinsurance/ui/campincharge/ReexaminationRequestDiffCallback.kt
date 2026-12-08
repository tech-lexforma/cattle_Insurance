package com.example.cattleinsurance.ui.campincharge

import androidx.recyclerview.widget.DiffUtil
import com.example.cattleinsurance.model.ReexaminationRequest

class ReexaminationRequestDiffCallback : DiffUtil.ItemCallback<ReexaminationRequest>() {
    override fun areItemsTheSame(oldItem: ReexaminationRequest, newItem: ReexaminationRequest): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: ReexaminationRequest, newItem: ReexaminationRequest): Boolean {
        return oldItem == newItem
    }
}
