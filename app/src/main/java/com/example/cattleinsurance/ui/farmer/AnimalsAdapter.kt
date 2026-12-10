package com.example.cattleinsurance.ui.farmer

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AnimalModel
import com.example.cattleinsurance.model.AnimalStatus

class AnimalsAdapter(
    private var animalsList: List<AnimalModel>
) : RecyclerView.Adapter<AnimalsAdapter.AnimalViewHolder>() {

    fun updateList(newList: List<AnimalModel>) {
        animalsList = newList
        notifyDataSetChanged()
    }

    inner class AnimalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTagNumber: TextView = itemView.findViewById(R.id.tvTagNumber)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvFarmerName: TextView = itemView.findViewById(R.id.tvFarmerName)
        val tvSpeciesAge: TextView = itemView.findViewById(R.id.tvSpeciesAge)
        val tvBreed: TextView = itemView.findViewById(R.id.tvBreed)
        val tvRightBottomDetail: TextView = itemView.findViewById(R.id.tvRightBottomDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_animal_card, parent, false)
        return AnimalViewHolder(view)
    }

    override fun onBindViewHolder(holder: AnimalViewHolder, position: Int) {
        val animal = animalsList[position]
        holder.tvTagNumber.text = animal.tagNumber
        holder.tvFarmerName.text = animal.farmerName
        holder.tvSpeciesAge.text = animal.speciesAndAge
        holder.tvBreed.text = animal.breed
        if (animal.rightBottomDetail.isNotBlank() && !animal.rightBottomDetail.contains("Valuation pending", ignoreCase = true)) {
            holder.tvRightBottomDetail.text = animal.rightBottomDetail
            holder.tvRightBottomDetail.visibility = View.VISIBLE
        } else {
            holder.tvRightBottomDetail.text = ""
            holder.tvRightBottomDetail.visibility = View.GONE
        }
        holder.tvStatusBadge.text = animal.statusLabel

        when (animal.status) {
            AnimalStatus.INSURED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            AnimalStatus.UNINSURED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_uninsured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#D84315"))
            }
            AnimalStatus.DECEASED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_deceased)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#9B2C2C"))
            }
            AnimalStatus.EXPIRING -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_pending)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#C85A32"))
            }
            AnimalStatus.EXPIRED -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, AnimalDetailsActivity::class.java).apply {
                putExtra("EAR_TAG_ID", animal.tagNumber)
                putExtra("TAG_NUMBER", animal.tagNumber)
                putExtra("FARMER_NAME", animal.farmerName)
                putExtra("SPECIES_AGE", animal.speciesAndAge)
                putExtra("BREED", animal.breed)
                putExtra("ANIMAL_STATUS", animal.status.name)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = animalsList.size
}
