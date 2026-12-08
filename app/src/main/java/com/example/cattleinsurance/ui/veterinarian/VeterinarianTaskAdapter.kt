package com.example.cattleinsurance.ui.veterinarian

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.VeterinarianTaskModel

class VeterinarianTaskAdapter(
    private var taskList: List<VeterinarianTaskModel>,
    private val onItemClick: (VeterinarianTaskModel) -> Unit
) : RecyclerView.Adapter<VeterinarianTaskAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWorkId: TextView = itemView.findViewById(R.id.tvWorkId)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvWorkTitle: TextView = itemView.findViewById(R.id.tvWorkTitle)
        val tvFarmerTag: TextView = itemView.findViewById(R.id.tvFarmerTag)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvScheduleTime: TextView = itemView.findViewById(R.id.tvScheduleTime)
        val tvClaimInfo: TextView = itemView.findViewById(R.id.tvClaimInfo)
        val tvViewDetailsLink: TextView = itemView.findViewById(R.id.tvViewDetailsLink)
    }

    fun updateData(newList: List<VeterinarianTaskModel>) {
        taskList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_veterinarian_task_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = taskList[position]
        holder.tvWorkId.text = item.workId
        holder.tvStatusBadge.text = item.status

        when {
            item.status.equals("Assigned", ignoreCase = true) || item.status.equals("Approved", ignoreCase = true) -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
            item.status.equals("Declined", ignoreCase = true) -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            item.status.equals("In progress", ignoreCase = true) || item.status.equals("Pending", ignoreCase = true) -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_inprogress)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#D97706"))
            }
            item.status.equals("Completed", ignoreCase = true) -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#16A34A"))
            }
            else -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_pending)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#795548"))
            }
        }

        holder.tvWorkTitle.text = item.title
        holder.tvFarmerTag.text = "${item.farmerName} • ${item.cattleTag}"
        holder.tvLocation.text = item.location
        holder.tvScheduleTime.text = item.scheduleTime

        if (!item.claimInfo.isNullOrBlank()) {
            holder.tvClaimInfo.visibility = View.VISIBLE
            holder.tvClaimInfo.text = item.claimInfo
        } else {
            holder.tvClaimInfo.visibility = View.GONE
        }

        val clickListener = View.OnClickListener { onItemClick(item) }
        holder.tvViewDetailsLink.setOnClickListener(clickListener)
        holder.itemView.setOnClickListener(clickListener)
    }

    override fun getItemCount(): Int = taskList.size
}
