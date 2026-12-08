package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemFarmerLivestockBinding
import com.example.cattleinsurance.model.LivestockItem

class FarmerLivestockAdapter(
    private var items: List<LivestockItem> = emptyList(),
    private val onItemClick: ((LivestockItem) -> Unit)? = null
) : RecyclerView.Adapter<FarmerLivestockAdapter.ViewHolder>() {

    fun updateData(newItems: List<LivestockItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFarmerLivestockBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemFarmerLivestockBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LivestockItem) {
            binding.tvLivestockTag.text = "${item.tagNumber} · ${item.breed}"
            binding.tvLivestockAge.text = item.age
            binding.root.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }
}
