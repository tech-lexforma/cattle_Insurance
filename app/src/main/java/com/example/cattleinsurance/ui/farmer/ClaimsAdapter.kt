package com.example.cattleinsurance.ui.farmer

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.ClaimModel
import com.example.cattleinsurance.model.ClaimStatus
import com.google.gson.Gson

class ClaimsAdapter(
    private var claimsList: List<ClaimModel>
) : RecyclerView.Adapter<ClaimsAdapter.ClaimViewHolder>() {

    fun updateList(newList: List<ClaimModel>) {
        claimsList = newList
        notifyDataSetChanged()
    }

    class ClaimViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvClaimId: TextView = itemView.findViewById(R.id.tvClaimId)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvFarmerName: TextView = itemView.findViewById(R.id.tvFarmerName)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvPendingDays: TextView = itemView.findViewById(R.id.tvPendingDays)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClaimViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_claim_card, parent, false)
        return ClaimViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClaimViewHolder, position: Int) {
        val claim = claimsList[position]
        holder.tvClaimId.text = claim.claimId
        holder.tvFarmerName.text = claim.farmerName
        holder.tvAmount.text = claim.amount
        holder.tvStatusBadge.text = claim.statusLabel

        if (!claim.pendingDays.isNullOrBlank()) {
            holder.tvPendingDays.visibility = View.VISIBLE
            holder.tvPendingDays.text = claim.pendingDays
        } else {
            holder.tvPendingDays.visibility = View.GONE
        }

        val labelLower = claim.statusLabel.lowercase()
        val isRejected = claim.status == ClaimStatus.REJECTED || labelLower.contains("reject")
        val isPaid = claim.status == ClaimStatus.PAID || labelLower.contains("paid")
        val isApproved = claim.status == ClaimStatus.APPROVED

        when {
            isRejected -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            isPaid -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_paid)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#D84315"))
            }
            isApproved -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            else -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ClaimDetailsActivity::class.java).apply {
                putExtra("CLAIM_ID", claim.claimId)
                putExtra("FARMER_NAME", claim.farmerName)
                putExtra("AMOUNT", claim.amount)
                putExtra("CLAIM_STATUS", claim.status.name)
                putExtra("STATUS_LABEL", claim.statusLabel)
                putExtra("DATE_SUBMITTED", claim.dateSubmitted)
                putExtra("ANIMAL_ID", claim.animalId)
                putExtra("DESCRIPTION", claim.description)
                putExtra("TIMELINE_JSON", Gson().toJson(claim.timelineSteps))
                putExtra("IS_LIVE_WORKFLOW", true)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = claimsList.size
}
