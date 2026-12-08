package com.example.cattleinsurance.ui.assigner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AssignerRequestItemDto

class AssignerRequestsAdapter(
    private var requests: List<AssignerRequestItemDto>,
    private val onItemClick: (AssignerRequestItemDto) -> Unit
) : RecyclerView.Adapter<AssignerRequestsAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRequestId: TextView = itemView.findViewById(R.id.tvRequestId)
        val tvRequestTitle: TextView = itemView.findViewById(R.id.tvRequestTitle)
        val tvFarmerName: TextView = itemView.findViewById(R.id.tvFarmerName)
        val tvCattleTag: TextView = itemView.findViewById(R.id.tvCattleTag)
        val tvSubmittedDate: TextView = itemView.findViewById(R.id.tvSubmittedDate)
    }

    fun updateData(newRequests: List<AssignerRequestItemDto>) {
        requests = newRequests
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assigner_request_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = requests[position]
        holder.tvRequestId.text = item.id
        holder.tvRequestTitle.text = item.requestType ?: "Farmer Request"
        holder.tvFarmerName.text = item.farmerName ?: "-"
        holder.tvCattleTag.text = item.animalId ?: "-"
        holder.tvSubmittedDate.text = item.submittedDate ?: "-"

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = requests.size
}
