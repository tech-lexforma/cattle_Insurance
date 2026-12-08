package com.example.cattleinsurance.ui.farmer

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.RequestModel
import com.example.cattleinsurance.model.RequestStatus

class RequestAdapter(
    private var requestList: List<RequestModel>
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    fun updateList(newList: List<RequestModel>) {
        requestList = newList
        notifyDataSetChanged()
    }

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRequestId: TextView = itemView.findViewById(R.id.tvRequestId)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvRequestTitle: TextView = itemView.findViewById(R.id.tvRequestTitle)
        val tvAnimalDetail: TextView = itemView.findViewById(R.id.tvAnimalDetail)
        val tvUpdatedDate: TextView = itemView.findViewById(R.id.tvUpdatedDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request_card, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val item = requestList[position]
        holder.tvRequestId.text = item.requestId
        holder.tvRequestTitle.text = item.title
        holder.tvAnimalDetail.text = item.animalDetail
        holder.tvUpdatedDate.text = if (item.updatedDate.startsWith("Submitted") || item.updatedDate.startsWith("Updated")) item.updatedDate else "Updated: ${item.updatedDate}"
        holder.tvStatusBadge.text = item.statusLabel

        when (item.status) {
            RequestStatus.OPEN -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
            RequestStatus.IN_PROGRESS -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_inprogress)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#92400E"))
            }
            RequestStatus.RESOLVED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            RequestStatus.CANCELED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_uninsured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, RequestDetailsActivity::class.java).apply {
                putExtra("REQUEST_ID", item.requestId)
                putExtra("TITLE", item.title)
                putExtra("ANIMAL", item.animalDetail)
                putExtra("DATE", item.updatedDate.replace("Updated: ", ""))
                putExtra("STATUS_LABEL", item.statusLabel)
                putExtra("STATUS_NAME", item.status.name)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = requestList.size
}
