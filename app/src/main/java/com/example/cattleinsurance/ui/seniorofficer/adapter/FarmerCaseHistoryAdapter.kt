package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemFarmerCaseBinding
import com.example.cattleinsurance.model.FarmerCaseSummary

class FarmerCaseHistoryAdapter(
    private var items: List<FarmerCaseSummary> = emptyList(),
    private val onItemClick: (FarmerCaseSummary) -> Unit
) : RecyclerView.Adapter<FarmerCaseHistoryAdapter.ViewHolder>() {

    fun updateData(newItems: List<FarmerCaseSummary>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFarmerCaseBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemFarmerCaseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FarmerCaseSummary) {
            val context = binding.root.context
            binding.tvCaseId.text = item.caseId
            binding.tvCaseDetails.text = item.category
            binding.tvCaseStatus.text = item.status

            if (item.status.lowercase().contains("completed")) {
                binding.tvCaseStatus.setTextColor(ContextCompat.getColor(context, R.color.successGreen))
            } else {
                binding.tvCaseStatus.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
            }

            binding.btnReview.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
