package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemCaseActivityBinding
import com.example.cattleinsurance.model.CaseActivityItem

class CaseActivitiesAdapter(
    private var items: List<CaseActivityItem> = emptyList(),
    private val onItemClick: (CaseActivityItem) -> Unit
) : RecyclerView.Adapter<CaseActivitiesAdapter.ViewHolder>() {

    fun updateData(newItems: List<CaseActivityItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCaseActivityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemCaseActivityBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CaseActivityItem) {
            val context = binding.root.context
            when (item.activityType) {
                "SUBMITTED" -> {
                    binding.tvActivityTitle.text = "Case submitted"
                    binding.tvActivityTitle.setTextColor(ContextCompat.getColor(context, R.color.blue))
                }
                "REEXAMINATION" -> {
                    binding.tvActivityTitle.text = "Sent for re-examination"
                    binding.tvActivityTitle.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
                }
                "FINAL_DECISION" -> {
                    binding.tvActivityTitle.text = "Final decision recorded"
                    binding.tvActivityTitle.setTextColor(ContextCompat.getColor(context, R.color.successGreen))
                }
                else -> {
                    binding.tvActivityTitle.text = item.activityType
                    binding.tvActivityTitle.setTextColor(ContextCompat.getColor(context, R.color.blue))
                }
            }

            binding.tvActivityTime.text = item.timeText
            binding.tvCaseName.text = "${item.caseNumber} • ${item.farmerName}"
            binding.tvActivitySubtitle.text = item.subtitle
            binding.tvCampName.text = item.campName

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
