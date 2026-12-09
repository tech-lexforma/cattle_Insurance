package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemSeniorOfficerFarmerBinding
import com.example.cattleinsurance.model.FarmerRecord

class SeniorOfficerFarmersAdapter(
    private var items: List<FarmerRecord> = emptyList(),
    private val onItemClick: (FarmerRecord) -> Unit
) : RecyclerView.Adapter<SeniorOfficerFarmersAdapter.ViewHolder>() {

    fun updateData(newItems: List<FarmerRecord>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSeniorOfficerFarmerBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemSeniorOfficerFarmerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FarmerRecord) {
            val context = binding.root.context
            binding.tvFarmerName.text = item.name
            binding.tvFarmerIdVillage.text = "${item.farmerId} • ${item.village}"
            val isFieldWorker = item.campName.equals("Veterinarian", ignoreCase = true) || item.campName.equals("Extension Agent", ignoreCase = true)
            binding.tvCattleCases.visibility = if (isFieldWorker) android.view.View.VISIBLE else android.view.View.GONE
            binding.tvStatusSummary.visibility = if (isFieldWorker) android.view.View.VISIBLE else android.view.View.GONE
            if (isFieldWorker) {
                binding.tvCattleCases.text = "Assigned ${item.cattleCount} • In progress ${item.casesCount}"
                binding.tvStatusSummary.text = item.statusSummary
            }

            if (item.statusSummary.contains("completed", true)) {
                binding.tvStatusSummary.setTextColor(ContextCompat.getColor(context, R.color.successGreen))
            } else {
                binding.tvStatusSummary.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
            }

            binding.btnView.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
