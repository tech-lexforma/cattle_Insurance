package com.example.cattleinsurance.ui.campincharge

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.CampInchargeRequestModel

class CampInchargeRequestsAdapter(
    private var requestsList: List<CampInchargeRequestModel>,
    private val onItemClick: (CampInchargeRequestModel) -> Unit
) : RecyclerView.Adapter<CampInchargeRequestsAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWorkTitle: TextView = itemView.findViewById(R.id.tvWorkTitle)
        val tvWorkCode: TextView = itemView.findViewById(R.id.tvWorkCode)
        val tvStatusText: TextView = itemView.findViewById(R.id.tvStatusText)
        val tvFarmerName: TextView = itemView.findViewById(R.id.tvFarmerName)
        val tvCattleTag: TextView = itemView.findViewById(R.id.tvCattleTag)
        val tvRequestedBy: TextView = itemView.findViewById(R.id.tvRequestedBy)
        val tvReasonNote: TextView = itemView.findViewById(R.id.tvReasonNote)
        val btnReviewRequest: View = itemView.findViewById(R.id.btnReviewRequest)
    }

    fun updateData(newList: List<CampInchargeRequestModel>) {
        requestsList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_camp_incharge_request_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = requestsList[position]
        holder.tvWorkTitle.text = item.title
        holder.tvWorkCode.text = item.workCode
        holder.tvStatusText.text = item.statusText
        holder.tvFarmerName.text = item.farmerName
        holder.tvCattleTag.text = item.cattleTag
        holder.tvRequestedBy.text = item.requestedBy
        holder.tvReasonNote.text = item.reasonNote

        when {
            item.statusText.contains("Approved", ignoreCase = true) -> {
                holder.tvStatusText.setTextColor(Color.parseColor("#16A34A"))
            }
            item.statusText.contains("Declined", ignoreCase = true) -> {
                holder.tvStatusText.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                holder.tvStatusText.setTextColor(Color.parseColor("#D97706"))
            }
        }

        val clickListener = View.OnClickListener { onItemClick(item) }
        holder.btnReviewRequest.setOnClickListener(clickListener)
        holder.itemView.setOnClickListener(clickListener)
    }

    override fun getItemCount(): Int = requestsList.size
}
