package com.example.cattleinsurance.ui.officeattender.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemAttenderAttachmentBinding
import com.example.cattleinsurance.model.AttenderAttachment

class AttenderAttachmentsAdapter(
    private var attachments: MutableList<AttenderAttachment> = mutableListOf(),
    private val isEditable: Boolean = true,
    private val onRemoveClick: ((AttenderAttachment) -> Unit)? = null
) : RecyclerView.Adapter<AttenderAttachmentsAdapter.ViewHolder>() {

    fun updateData(newAttachments: List<AttenderAttachment>) {
        attachments = newAttachments.toMutableList()
        notifyDataSetChanged()
    }

    fun addAttachment(attachment: AttenderAttachment) {
        attachments.add(attachment)
        notifyItemInserted(attachments.size - 1)
    }

    fun removeAttachment(attachment: AttenderAttachment) {
        val index = attachments.indexOf(attachment)
        if (index != -1) {
            attachments.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getAttachments(): List<AttenderAttachment> = attachments

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttenderAttachmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(attachments[position])
    }

    override fun getItemCount(): Int = attachments.size

    inner class ViewHolder(private val binding: ItemAttenderAttachmentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttenderAttachment) {
            binding.tvFileName.text = item.name
            binding.tvFileSize.text = item.displaySize

            if (item.mimeType.contains("pdf", true)) {
                binding.ivFileTypeIcon.setImageResource(R.drawable.ic_pdf)
            } else {
                binding.ivFileTypeIcon.setImageResource(R.drawable.ic_role_farmer)
            }

            if (isEditable) {
                binding.btnRemove.visibility = View.VISIBLE
                binding.btnRemove.setOnClickListener {
                    onRemoveClick?.invoke(item)
                }
            } else {
                binding.btnRemove.visibility = View.GONE
            }
        }
    }
}
