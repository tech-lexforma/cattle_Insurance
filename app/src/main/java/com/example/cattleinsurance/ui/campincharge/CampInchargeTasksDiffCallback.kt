package com.example.cattleinsurance.ui.campincharge

import androidx.recyclerview.widget.DiffUtil
import com.example.cattleinsurance.model.CampInchargeTaskModel

class CampInchargeTasksDiffCallback : DiffUtil.ItemCallback<CampInchargeTaskModel>() {
    override fun areItemsTheSame(oldItem: CampInchargeTaskModel, newItem: CampInchargeTaskModel): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: CampInchargeTaskModel, newItem: CampInchargeTaskModel): Boolean {
        return oldItem == newItem
    }
}
