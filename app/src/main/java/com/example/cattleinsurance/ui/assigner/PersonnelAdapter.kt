package com.example.cattleinsurance.ui.assigner

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.PersonnelDto
import com.google.android.material.card.MaterialCardView

class PersonnelAdapter(
    private var personnelList: List<PersonnelDto>,
    private val onItemClick: ((PersonnelDto) -> Unit)? = null
) : RecyclerView.Adapter<PersonnelAdapter.ViewHolder>() {

    private var selectedUserId: String? = null

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: MaterialCardView = itemView as MaterialCardView
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvRole: TextView = itemView.findViewById(R.id.tvRole)
        val tvWorkload: TextView = itemView.findViewById(R.id.tvWorkload)
        val tvAvailability: TextView = itemView.findViewById(R.id.tvAvailability)
        val ivCheckmark: ImageView = itemView.findViewById(R.id.ivCheckmark)
    }

    fun setSelectedUserId(id: String?) {
        selectedUserId = id
        notifyDataSetChanged()
        val currentSelected = personnelList.firstOrNull { it.userId == selectedUserId && it.availability?.lowercase() == "available" }
        if (currentSelected != null) {
            onItemClick?.invoke(currentSelected)
        }
    }

    fun getSelectedUserId(): String? = selectedUserId

    fun getSelectedPersonnel(): PersonnelDto? {
        return personnelList.firstOrNull { it.userId == selectedUserId && it.availability?.lowercase() == "available" }
    }

    fun updateData(newList: List<PersonnelDto>, preselectedId: String? = null) {
        personnelList = newList
        val targetId = selectedUserId ?: preselectedId
        val validSelectedStillAvailable = personnelList.any { it.userId == targetId && it.availability?.lowercase() == "available" }
        // Never select the first available person automatically. Assignment is
        // a deliberate decision by the Assigner, not a list-order side effect.
        selectedUserId = if (validSelectedStillAvailable) targetId else null
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_personnel_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = personnelList[position]
        holder.tvName.text = item.name

        val roleStr = item.role?.lowercase()?.trim() ?: ""
        val formattedRole = when {
            roleStr.contains("vet") -> "Veterinarian"
            roleStr.contains("field") || roleStr.contains("agent") || roleStr.contains("extension") -> "Extended Agent"
            else -> item.role ?: "Personnel"
        }
        holder.tvRole.text = formattedRole

        // Display Active Workload Cases
        val count = item.activeWorkCount
        val casesText = if (count == 1) "1 case" else "$count cases"
        holder.tvWorkload.text = "Active Workload: $casesText"

        val avail = item.availability?.lowercase()?.trim() ?: "unknown"
        val isAvailable = avail == "available"

        if (isAvailable) {
            holder.tvAvailability.text = "Available"
            holder.tvAvailability.setTextColor(Color.parseColor("#16A34A"))
            holder.tvAvailability.setBackgroundResource(R.drawable.bg_pill_insured)
            holder.cardView.alpha = 1.0f
        } else {
            val statusText = if (avail == "unavailable") "Unavailable" else "Busy"
            holder.tvAvailability.text = statusText
            holder.tvAvailability.setTextColor(Color.parseColor("#DC2626"))
            holder.tvAvailability.setBackgroundResource(R.drawable.bg_pill_expired)
            holder.cardView.alpha = 0.5f
        }

        if (onItemClick != null) {
            val isSelected = isAvailable && selectedUserId == item.userId
            val activeBorder = Color.parseColor("#0284C7")
            val inactiveBorder = Color.parseColor("#E8E0D5")
            val strokeWidthActive = (2 * holder.itemView.resources.displayMetrics.density).toInt()
            val strokeWidthInactive = (1 * holder.itemView.resources.displayMetrics.density).toInt()

            if (isSelected) {
                holder.cardView.strokeColor = activeBorder
                holder.cardView.strokeWidth = strokeWidthActive
                holder.ivCheckmark.visibility = View.VISIBLE
            } else {
                holder.cardView.strokeColor = inactiveBorder
                holder.cardView.strokeWidth = strokeWidthInactive
                holder.ivCheckmark.visibility = View.GONE
            }

            holder.itemView.isClickable = true
            holder.itemView.isFocusable = true
            holder.itemView.setOnClickListener {
                if (isAvailable) {
                    selectedUserId = item.userId
                    notifyDataSetChanged()
                    onItemClick.invoke(item)
                } else {
                    Toast.makeText(holder.itemView.context, "${item.name} is currently unavailable for assignment", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            val inactiveBorder = Color.parseColor("#E8E0D5")
            val strokeWidthInactive = (1 * holder.itemView.resources.displayMetrics.density).toInt()
            holder.cardView.strokeColor = inactiveBorder
            holder.cardView.strokeWidth = strokeWidthInactive
            holder.ivCheckmark.visibility = View.GONE
            holder.itemView.isClickable = false
            holder.itemView.isFocusable = false
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = personnelList.size
}
