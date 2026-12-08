package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemCaseHistoryTimelineBinding
import com.example.cattleinsurance.model.TimelineEvent

class CaseHistoryAdapter(
    private var items: List<TimelineEvent> = emptyList()
) : RecyclerView.Adapter<CaseHistoryAdapter.ViewHolder>() {

    fun updateData(newItems: List<TimelineEvent>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCaseHistoryTimelineBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemCaseHistoryTimelineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TimelineEvent) {
            binding.tvTimelineTimestamp.text = item.timestamp
            binding.tvTimelineTitle.text = item.title
            binding.tvTimelineDescription.text = item.description
        }
    }
}
