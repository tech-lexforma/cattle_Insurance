package com.example.cattleinsurance.ui.extendedagent

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R

class ExtendedAgentTaskAdapter(
    private var tasks: List<ExtendedAgentTaskModel>,
    private val onItemClick: (ExtendedAgentTaskModel) -> Unit
) : RecyclerView.Adapter<ExtendedAgentTaskAdapter.TaskViewHolder>() {

    fun updateList(newList: List<ExtendedAgentTaskModel>) {
        tasks = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_extended_agent_task_card, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTaskAppId: TextView = itemView.findViewById(R.id.tvTaskAppId)
        private val tvTaskBadge: TextView = itemView.findViewById(R.id.tvTaskBadge)
        private val tvTaskTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        private val tvTaskSchedule: TextView = itemView.findViewById(R.id.tvTaskSchedule)
        private val tvTaskDistance: TextView = itemView.findViewById(R.id.tvTaskDistance)
        private val cardTaskItem: View = itemView.findViewById(R.id.cardTaskItem)

        fun bind(task: ExtendedAgentTaskModel) {
            tvTaskAppId.text = task.id
            tvTaskBadge.text = task.badgeText
            tvTaskTitle.text = task.title
            tvTaskSchedule.text = task.scheduleTime
            tvTaskDistance.text = task.distanceText

            when (task.status) {
                TaskStatus.COMPLETED -> {
                    tvTaskBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                    tvTaskBadge.setTextColor(Color.parseColor("#16A34A"))
                }
                TaskStatus.IN_PROGRESS -> {
                    tvTaskBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FDE8E0"))
                    tvTaskBadge.setTextColor(Color.parseColor("#C85A32"))
                }
                TaskStatus.ASSIGNED -> {
                    tvTaskBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FDE8E0"))
                    tvTaskBadge.setTextColor(Color.parseColor("#C85A32"))
                }
                TaskStatus.ALL -> {
                    tvTaskBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                    tvTaskBadge.setTextColor(Color.parseColor("#16A34A"))
                }
            }

            cardTaskItem.setOnClickListener {
                onItemClick(task)
            }
        }
    }
}
