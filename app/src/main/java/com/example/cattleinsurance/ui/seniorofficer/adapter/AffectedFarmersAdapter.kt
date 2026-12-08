package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemAffectedFarmerBinding
import com.example.cattleinsurance.model.AffectedFarmerSummary

class AffectedFarmersAdapter(
    private var items: List<AffectedFarmerSummary> = emptyList(),
    private val onItemClick: (AffectedFarmerSummary) -> Unit
) : RecyclerView.Adapter<AffectedFarmersAdapter.ViewHolder>() {

    fun updateData(newItems: List<AffectedFarmerSummary>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAffectedFarmerBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemAffectedFarmerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AffectedFarmerSummary) {
            binding.tvFarmerName.text = item.name
            binding.tvFarmerDetails.text = "${item.livestockCount} livestock • ${item.activeCasesCount} active case${if (item.activeCasesCount > 1) "s" else ""}"

            binding.btnViewCases.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
