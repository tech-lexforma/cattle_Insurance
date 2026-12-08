package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemCaseDocumentBinding
import com.example.cattleinsurance.model.CaseDocumentItem

class CaseDocumentsAdapter(
    private var items: List<CaseDocumentItem> = emptyList(),
    private val onItemClick: (CaseDocumentItem) -> Unit
) : RecyclerView.Adapter<CaseDocumentsAdapter.ViewHolder>() {

    fun updateData(newItems: List<CaseDocumentItem>) {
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

        fun bind(item: CaseDocumentItem) {
            binding.tvDocumentTitle.text = item.title
            val verifiedText = if (item.isVerified) " • Verified" else ""
            binding.tvDocumentMeta.text = "${item.typeText} • ${item.sizeText}$verifiedText"

            binding.btnOpen.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
