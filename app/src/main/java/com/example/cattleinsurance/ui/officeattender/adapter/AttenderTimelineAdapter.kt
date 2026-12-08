package com.example.cattleinsurance.ui.officeattender.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemAttenderTimelineBinding
import com.example.cattleinsurance.model.AttenderTimelineEvent

class AttenderTimelineAdapter(
    private var timelineEvents: List<AttenderTimelineEvent> = emptyList()
) : RecyclerView.Adapter<AttenderTimelineAdapter.ViewHolder>() {

    fun updateData(newEvents: List<AttenderTimelineEvent>) {
        timelineEvents = newEvents
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttenderTimelineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(timelineEvents[position], position == timelineEvents.size - 1)
    }

    override fun getItemCount(): Int = timelineEvents.size

    inner class ViewHolder(private val binding: ItemAttenderTimelineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttenderTimelineEvent, isLastItem: Boolean) {
            binding.tvTimelineTitle.text = item.title
            binding.tvTimelineTime.text = item.timestamp
            binding.tvTimelineDesc.text = item.description

            if (isLastItem) {
                binding.lineTimeline.visibility = View.INVISIBLE
            } else {
                binding.lineTimeline.visibility = View.VISIBLE
            }

            when (item.status.lowercase()) {
                "resolved" -> binding.ivTimelineDot.setImageResource(R.drawable.ic_green_dot)
                "in_progress" -> binding.ivTimelineDot.setImageResource(R.drawable.ic_blue_dot)
                else -> binding.ivTimelineDot.setImageResource(R.drawable.ic_red_alert)
            }
        }
    }
}
