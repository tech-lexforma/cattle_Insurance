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
        items = newItems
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
            binding.tvDocumentTitle.text = when {
                item.storagePath?.startsWith("claim-settlements/") == true -> "Claim settlement advice"
                item.id.startsWith("policy-") -> "Insurance policy"
                else -> "Submitted document"
            }
            binding.tvDocumentMeta.text = (item.contentType ?: "Document").replaceFirstChar { it.uppercase() } + " • Available for review"

            binding.btnOpen.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
