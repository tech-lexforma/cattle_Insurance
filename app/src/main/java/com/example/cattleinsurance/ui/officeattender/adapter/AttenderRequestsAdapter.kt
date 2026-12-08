package com.example.cattleinsurance.ui.officeattender.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemAttenderRequestBinding
import com.example.cattleinsurance.model.AttenderRequestItem

class AttenderRequestsAdapter(
    private var requests: List<AttenderRequestItem> = emptyList(),
    private val onItemClick: (AttenderRequestItem) -> Unit
) : RecyclerView.Adapter<AttenderRequestsAdapter.ViewHolder>() {

    fun updateData(newRequests: List<AttenderRequestItem>) {
        requests = newRequests
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttenderRequestBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(requests[position])
    }

    override fun getItemCount(): Int = requests.size

    inner class ViewHolder(private val binding: ItemAttenderRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttenderRequestItem) {
            binding.tvRequestId.text = item.requestId
            binding.tvTypeName.text = item.typeName

            val tagText = if (!item.earTagNumber.isNullOrBlank()) {
                "Ear tag: ${item.earTagNumber}"
            } else {
                "Farmer: ${item.farmerName} (${item.farmerId})"
            }
            binding.tvEarTag.text = tagText
            binding.tvUpdatedDate.text = "Updated: ${item.lastUpdatedDate}"

            when (item.status.lowercase()) {
                "open" -> {
                    binding.tvStatusBadge.text = "Open"
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                    binding.tvStatusBadge.setTextColor(Color.parseColor("#C65D3A"))
                }
                "in_progress" -> {
                    binding.tvStatusBadge.text = "In Progress"
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                    binding.tvStatusBadge.setTextColor(Color.parseColor("#0072BC"))
                }
                "resolved" -> {
                    binding.tvStatusBadge.text = "Resolved"
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_green)
                    binding.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
                }
                else -> {
                    binding.tvStatusBadge.text = item.statusDisplay
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                    binding.tvStatusBadge.setTextColor(Color.parseColor("#C65D3A"))
                }
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}
