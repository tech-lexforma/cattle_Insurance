package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.VeterinarianWorkModel

class VeterinarianWorkAdapter(
    private val context: Context,
    private var workList: List<VeterinarianWorkModel>,
    private val onItemClick: (VeterinarianWorkModel) -> Unit
) : RecyclerView.Adapter<VeterinarianWorkAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWorkId: TextView = itemView.findViewById(R.id.tvWorkId)
        val tvWorkTitle: TextView = itemView.findViewById(R.id.tvWorkTitle)
        val layoutDetailsContainer: LinearLayout = itemView.findViewById(R.id.layoutDetailsContainer)
        val btnViewWork: Button = itemView.findViewById(R.id.btnViewWork)
    }

    fun updateData(newList: List<VeterinarianWorkModel>) {
        workList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_veterinarian_work_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = workList[position]
        holder.tvWorkId.text = item.workId
        holder.tvWorkTitle.text = item.title
        holder.btnViewWork.text = item.buttonText

        holder.layoutDetailsContainer.removeAllViews()

        addDetailRow(holder.layoutDetailsContainer, "Farmer", item.farmerName)
        addDetailRow(holder.layoutDetailsContainer, "Cattle tag", item.cattleTag)
        addDetailRow(holder.layoutDetailsContainer, "Location", item.location)
        addDetailRow(holder.layoutDetailsContainer, "Status", item.statusLabel)

        if (!item.linkedClaim.isNullOrBlank()) {
            addDetailRow(holder.layoutDetailsContainer, "Linked claim", item.linkedClaim)
        }

        val clickListener = View.OnClickListener { onItemClick(item) }
        holder.btnViewWork.setOnClickListener(clickListener)
        holder.itemView.setOnClickListener(clickListener)
    }

    private fun addDetailRow(container: LinearLayout, label: String, value: String) {
        val density = context.resources.displayMetrics.density
        val rowLayout = RelativeLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (6 * density).toInt()
            }
        }

        val tvLabel = TextView(context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_START)
            }
            text = label
            setTextColor(Color.parseColor("#795548"))
            textSize = 14f
        }

        val tvValue = TextView(context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_END)
            }
            text = value
            setTextColor(Color.parseColor("#002A54"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }

        rowLayout.addView(tvLabel)
        rowLayout.addView(tvValue)
        container.addView(rowLayout)
    }

    override fun getItemCount(): Int = workList.size
}
