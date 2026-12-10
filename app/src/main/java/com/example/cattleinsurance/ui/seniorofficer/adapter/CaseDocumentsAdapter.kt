package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemCaseDocumentBinding
import com.example.cattleinsurance.model.WorkflowDocumentDto

class CaseDocumentsAdapter(
    private var items: List<WorkflowDocumentDto> = emptyList(),
    private val onItemClick: (WorkflowDocumentDto) -> Unit
) : RecyclerView.Adapter<CaseDocumentsAdapter.ViewHolder>() {

    fun updateData(newItems: List<WorkflowDocumentDto>) {
        // Put decision-critical files first, before individual photo evidence.
        // This makes the policy and signed report immediately visible without
        // requiring a reviewer to scan through every image.
        items = newItems.sortedBy(::displayPriority)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCaseDocumentBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemCaseDocumentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WorkflowDocumentDto) {
            binding.tvDocumentTitle.text = item.evidenceTitle()
            binding.tvDocumentMeta.text = (item.contentType ?: "Document").replaceFirstChar { it.uppercase() } + " • Available for review"

            binding.btnOpen.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}

private fun displayPriority(item: WorkflowDocumentDto): Int {
    val key = "${item.storagePath.orEmpty()} ${item.id}".lowercase()
    return when {
        "postmortem_signed_veterinary_report" in key -> 0
        item.id.startsWith("policy-") || "policy-documents/" in key -> 1
        "postmortem_owner_signature" in key || "postmortem_veterinarian_signature" in key -> 2
        else -> 3
    }
}

private fun WorkflowDocumentDto.evidenceTitle(): String {
    val key = "${storagePath.orEmpty()} ${id}".lowercase()
    return when {
        "postmortem_signed_veterinary_report" in key -> "Signed veterinary postmortem report"
        "postmortem_veterinarian_signature" in key -> "Veterinarian e-signature"
        "postmortem_owner_signature" in key -> "Owner acknowledgement signature"
        "postmortem_ear_tag_verification" in key -> "Ear-tag verification photo"
        "postmortem_carcass_evidence" in key -> "Carcass / animal identity photo"
        "postmortem_muzzle_verification" in key -> "Muzzle verification photo"
        "postmortem_examination_evidence" in key -> "Examination evidence photo"
        "postmortem_finding" in key -> "Postmortem finding photo"
        "postmortem_additional_supporting_document" in key -> "Additional supporting evidence"
        key.startsWith("claim-settlements/") -> "Claim settlement advice"
        key.contains("insurance-policy") || key.contains("policy-documents/") || id.startsWith("policy-") -> "Insurance policy"
        else -> "Submitted document"
    }
}
