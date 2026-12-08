package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AssignerWorkModel

class AssignerWorksAdapter(
    private val context: Context,
    private var worksList: List<AssignerWorkModel>,
    private val onItemClick: (AssignerWorkModel) -> Unit
) : RecyclerView.Adapter<AssignerWorksAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWorkId: TextView = itemView.findViewById(R.id.tvWorkId)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvWorkTitle: TextView = itemView.findViewById(R.id.tvWorkTitle)
        val layoutDetailsContainer: LinearLayout = itemView.findViewById(R.id.layoutDetailsContainer)
    }

    fun updateList(newList: List<AssignerWorkModel>) {
        worksList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assigner_work_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = worksList[position]
        holder.tvWorkId.text = item.workId
        holder.tvWorkTitle.text = item.title

        val statusStr = item.status
        when {
            statusStr.contains("In Progress", ignoreCase = true) || statusStr.contains("in_progress", ignoreCase = true) -> {
                holder.tvStatusBadge.text = "In Progress"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_inprogress)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
            statusStr.contains("Assigned", ignoreCase = true) -> {
                holder.tvStatusBadge.text = "Assigned"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
            statusStr.contains("Pending", ignoreCase = true) -> {
                holder.tvStatusBadge.text = "Pending"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#D97706"))
            }
            statusStr.contains("Completed", ignoreCase = true) -> {
                holder.tvStatusBadge.text = "Completed"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#16A34A"))
            }
            else -> {
                holder.tvStatusBadge.text = statusStr
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
        }

        holder.layoutDetailsContainer.removeAllViews()

        if (!item.farmerName.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Farmer", item.farmerName!!, false)
        }
        if (!item.assignedVet.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Assigned Vet", item.assignedVet!!, false)
        }
        if (!item.fieldAgent.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Field Agent", item.fieldAgent!!, false)
        }
        if (item.location.isNotBlank() && item.location != "Farmer Address Pending") {
            addDetailRow(holder.layoutDetailsContainer, "Location", item.location, false)
        } else if (!item.village.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Village", item.village!!, false)
        }
        if (!item.cattleTag.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Cattle Tag", item.cattleTag!!, false)
        }
        if (!item.dueDate.isNullOrEmpty() && item.dueDate != "-") {
            addDetailRow(holder.layoutDetailsContainer, "Visit Schedule", item.dueDate!!, false)
        } else if (!item.assignedDate.isNullOrEmpty() && item.assignedDate != "-") {
            addDetailRow(holder.layoutDetailsContainer, "Assigned Date", item.assignedDate!!, false)
        }
        if (!item.pendingReason.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Pending Reason", item.pendingReason!!, false)
        }
        if (!item.outcome.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Outcome", item.outcome!!, true)
        }
        if (!item.completedDate.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Completed Date", item.completedDate!!, false)
        }
        if (!item.description.isNullOrEmpty()) {
            addDetailRow(holder.layoutDetailsContainer, "Description", item.description!!, false)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    private fun addDetailRow(container: LinearLayout, label: String, value: String, isGreenValue: Boolean) {
        val rowLayout = RelativeLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (4 * context.resources.displayMetrics.density).toInt()
            }
        }

        val tvLabel = TextView(context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_START)
            }
            text = label
            setTextColor(Color.parseColor("#795548"))
            textSize = 14f
        }

        val tvValue = TextView(context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_END)
            }
            text = value
            setTextColor(if (isGreenValue) Color.parseColor("#16A34A") else Color.parseColor("#002A54"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }

        rowLayout.addView(tvLabel)
        rowLayout.addView(tvValue)
        container.addView(rowLayout)
    }

    override fun getItemCount(): Int = worksList.size
}
