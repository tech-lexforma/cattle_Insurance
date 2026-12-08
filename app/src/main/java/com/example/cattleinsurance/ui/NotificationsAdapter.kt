package com.example.cattleinsurance.ui

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.NotificationModel

class NotificationsAdapter(
    private val notificationList: MutableList<NotificationModel>,
    private val onItemClick: (NotificationModel) -> Unit,
    private val onItemDelete: (Int) -> Unit
) : RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder>() {

    fun removeItem(position: Int) {
        if (position in 0 until notificationList.size) {
            notificationList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivNotifIcon: ImageView = itemView.findViewById(R.id.ivNotifIcon)
        val viewUnreadDot: View = itemView.findViewById(R.id.viewUnreadDot)
        val tvNotifText: TextView = itemView.findViewById(R.id.tvNotifText)
        val tvNotifTime: TextView = itemView.findViewById(R.id.tvNotifTime)
        val ivDeleteNotif: ImageView = itemView.findViewById(R.id.ivDeleteNotif)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = notificationList[position]

        holder.tvNotifText.text = item.body
        holder.tvNotifTime.text = item.time

        holder.viewUnreadDot.visibility = if (item.isUnread) View.VISIBLE else View.GONE

        when (item.iconType) {
            "stethoscope" -> holder.ivNotifIcon.setImageResource(R.drawable.ic_stethoscope)
            "shield" -> holder.ivNotifIcon.setImageResource(R.drawable.ic_shield_check)
            "search" -> holder.ivNotifIcon.setImageResource(R.drawable.ic_search)
            else -> holder.ivNotifIcon.setImageResource(R.drawable.ic_bell)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        holder.ivDeleteNotif.setOnClickListener {
            onItemDelete(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = notificationList.size
}
