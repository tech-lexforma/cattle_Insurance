package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemSeniorOfficerRequestBinding
import com.example.cattleinsurance.model.SeniorOfficerCaseItem

class SeniorOfficerRequestsAdapter(
    private var items: List<SeniorOfficerCaseItem> = emptyList(),
    private val onItemClick: (SeniorOfficerCaseItem) -> Unit
) : RecyclerView.Adapter<SeniorOfficerRequestsAdapter.ViewHolder>() {

    fun updateData(newItems: List<SeniorOfficerCaseItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSeniorOfficerRequestBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemSeniorOfficerRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SeniorOfficerCaseItem) {
            val context = binding.root.context
            binding.tvCaseId.text = item.caseId
            binding.tvFarmerName.text = item.farmerName
            binding.tvSubtitle.text = "${item.category} • ${item.statusText}"
            binding.tvUpdatedTime.text = item.updatedTime

            binding.tvStatusBadge.text = item.status
            when (item.status.lowercase()) {
                "approved" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_green)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.successGreen))
                }
                "pending" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
                }
                "declined", "rejected" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_red)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
                }
                else -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.blue))
                }
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
