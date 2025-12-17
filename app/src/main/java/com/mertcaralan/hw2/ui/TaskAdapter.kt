package com.mertcaralan.hw2.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mertcaralan.hw2.R
import com.mertcaralan.hw2.data.TaskEntity

interface TaskItemListener {
    fun onTaskClick(taskId: Int)
    fun onToggleDone(task: TaskEntity)
}

class TaskAdapter(
    private val listener: TaskItemListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<TaskEntity> = emptyList()

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        return if (items[position].isDone) VIEW_DONE else VIEW_NORMAL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val layoutId = if (viewType == VIEW_DONE) R.layout.item_task_done else R.layout.item_task
        val view = inflater.inflate(layoutId, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val task = items[position]
        (holder as TaskViewHolder).bind(task)
    }

    fun submitList(newItems: List<TaskEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.titleText)
        private val courseText: TextView = itemView.findViewById(R.id.courseText)
        private val noteText: TextView = itemView.findViewById(R.id.noteText)
        private val doneCheckbox: CheckBox = itemView.findViewById(R.id.doneCheckbox)
        private val priorityBadge: PriorityBadgeView = itemView.findViewById(R.id.priorityBadge)

        fun bind(task: TaskEntity) {
            titleText.text = task.title
            courseText.text = task.course
            noteText.text = task.note
            priorityBadge.setPriorityLevel(task.priority)

            doneCheckbox.setOnCheckedChangeListener(null)
            doneCheckbox.isChecked = task.isDone
            doneCheckbox.setOnCheckedChangeListener { _, isChecked ->
                listener.onToggleDone(task.copy(isDone = isChecked))
            }
            itemView.setOnClickListener { listener.onTaskClick(task.id) }
        }
    }

    companion object {
        private const val VIEW_NORMAL = 0
        private const val VIEW_DONE = 1
    }
}

