package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemSeniorOfficerTaskBinding
import com.example.cattleinsurance.model.SeniorOfficerCaseItem

class SeniorOfficerTasksAdapter(
    private var items: List<SeniorOfficerCaseItem> = emptyList(),
    private val onItemClick: (SeniorOfficerCaseItem) -> Unit
) : RecyclerView.Adapter<SeniorOfficerTasksAdapter.ViewHolder>() {

    fun updateData(newItems: List<SeniorOfficerCaseItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSeniorOfficerTaskBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemSeniorOfficerTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SeniorOfficerCaseItem) {
            val context = binding.root.context
            // Queue cards must identify the live case in terms a reviewer can
            // recognise.  A UUID is useful internally but not for a UAT user.
            binding.tvCaseId.text = item.category
            binding.tvFarmerName.text = item.farmerName
            binding.tvSubtitle.text = if (item.isFarmerSummary) item.statusText
            else "${item.farmerId} • Ear tag: ${item.cattleTag} • ${item.campName}"
            binding.tvUpdatedTime.text = if (item.isFarmerSummary) "Last activity: ${item.updatedTime}" else item.updatedTime

            binding.tvStatusBadge.text = item.status
            when (item.status.lowercase()) {
                "assigned" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.blue))
                }
                "in progress" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
                }
                "completed" -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_green)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.successGreen))
                }
                else -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                    binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.blue))
                }
            }

            binding.btnReview.text = if (item.isFarmerSummary) "View journey ›" else "Review ›"
            binding.btnReview.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
