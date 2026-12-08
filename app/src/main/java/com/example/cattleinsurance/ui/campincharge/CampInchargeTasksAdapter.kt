package com.example.cattleinsurance.ui.campincharge

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemCampInchargeTaskCardBinding
import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.CampTaskType

class CampInchargeTasksAdapter(
    private var tasksList: List<CampInchargeTaskModel>,
    private val onItemClick: (CampInchargeTaskModel) -> Unit
) : RecyclerView.Adapter<CampInchargeTasksAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCampInchargeTaskCardBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateData(newList: List<CampInchargeTaskModel>) {
        tasksList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCampInchargeTaskCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = tasksList[position]
        with(holder.binding) {
            tvTaskTitle.text = item.title
            tvTaskStatus.text = item.statusText
            tvFarmerName.text = item.farmerName
            tvVillage.text = item.village

            if (item.type == CampTaskType.ENROLLMENT) {
                tvTaskTypeBadge.text = "Enrollment Review"
            } else {
                tvTaskTypeBadge.text = "Postmortem Review"
            }

            val clickListener = android.view.View.OnClickListener { onItemClick(item) }
            btnReviewTask.setOnClickListener(clickListener)
            root.setOnClickListener(clickListener)
        }
    }

    override fun getItemCount(): Int = tasksList.size
}
