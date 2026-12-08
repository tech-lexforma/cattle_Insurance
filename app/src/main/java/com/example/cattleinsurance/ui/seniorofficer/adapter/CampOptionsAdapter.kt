package com.example.cattleinsurance.ui.seniorofficer.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ItemCampOptionBinding
import com.example.cattleinsurance.model.CampVillageOption

class CampOptionsAdapter(
    private var items: List<CampVillageOption> = emptyList(),
    private val onItemClick: (CampVillageOption) -> Unit
) : RecyclerView.Adapter<CampOptionsAdapter.ViewHolder>() {

    fun updateData(newItems: List<CampVillageOption>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCampOptionBinding.inflate(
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

    inner class ViewHolder(private val binding: ItemCampOptionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CampVillageOption) {
            val context = binding.root.context
            binding.tvOptionName.text = item.name

            if (item.isSelected) {
                binding.cardOption.setCardBackgroundColor(ContextCompat.getColor(context, R.color.background))
                binding.tvOptionName.setTextColor(ContextCompat.getColor(context, R.color.terracotta))
                binding.tvOptionName.setTypeface(null, android.graphics.Typeface.BOLD)
                binding.ivCheck.visibility = View.VISIBLE
            } else {
                binding.cardOption.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
                binding.tvOptionName.setTextColor(ContextCompat.getColor(context, R.color.darkText))
                binding.tvOptionName.setTypeface(null, android.graphics.Typeface.NORMAL)
                binding.ivCheck.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
