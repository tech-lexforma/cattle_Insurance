package com.example.cattleinsurance.ui.campincharge

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemCampInchargeRequestCardBinding
import com.example.cattleinsurance.model.CampReviewStatus
import com.example.cattleinsurance.model.ReexaminationRequest

class CampInchargeRequestsListAdapter(
    private val onItemClick: (ReexaminationRequest) -> Unit
) : ListAdapter<ReexaminationRequest, CampInchargeRequestsListAdapter.ViewHolder>(ReexaminationRequestDiffCallback()) {

    class ViewHolder(val binding: ItemCampInchargeRequestCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCampInchargeRequestCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvWorkTitle.text = item.title
            tvWorkCode.text = item.workCode
            tvStatusText.text = item.statusText
            tvFarmerName.text = item.farmerName
            tvCattleTag.text = item.cattleTag
            tvRequestedBy.text = item.requestedBy
            tvReasonNote.text = item.reasonNote

            when (item.status) {
                CampReviewStatus.APPROVED -> tvStatusText.setTextColor(Color.parseColor("#16A34A"))
                CampReviewStatus.DECLINED -> tvStatusText.setTextColor(Color.parseColor("#C62828"))
                else -> tvStatusText.setTextColor(Color.parseColor("#D97706"))
            }

            val clickListener = android.view.View.OnClickListener { onItemClick(item) }
            btnReviewRequest.setOnClickListener(clickListener)
            root.setOnClickListener(clickListener)
        }
    }
}
