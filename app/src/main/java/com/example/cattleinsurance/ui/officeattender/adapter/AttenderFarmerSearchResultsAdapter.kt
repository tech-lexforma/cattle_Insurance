package com.example.cattleinsurance.ui.officeattender.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ItemAttenderFarmerSearchBinding
import com.example.cattleinsurance.model.AttenderFarmerInfo

class AttenderFarmerSearchResultsAdapter(
    private var farmers: List<AttenderFarmerInfo> = emptyList(),
    private val onFarmerSelected: (AttenderFarmerInfo) -> Unit
) : RecyclerView.Adapter<AttenderFarmerSearchResultsAdapter.ViewHolder>() {

    fun updateData(newFarmers: List<AttenderFarmerInfo>) {
        farmers = newFarmers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttenderFarmerSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(farmers[position])
    }

    override fun getItemCount(): Int = farmers.size

    inner class ViewHolder(private val binding: ItemAttenderFarmerSearchBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttenderFarmerInfo) {
            binding.tvFarmerName.text = item.farmerName
            binding.tvFarmerId.text = item.farmerId
            binding.tvFarmerMobile.text = "Mobile: ${item.mobile}"
            binding.tvFarmerLocation.text = "${item.village} • ${item.society}"

            binding.root.setOnClickListener {
                onFarmerSelected(item)
            }
        }
    }
}
