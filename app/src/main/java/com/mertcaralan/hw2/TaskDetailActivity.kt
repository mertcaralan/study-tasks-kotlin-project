package com.mertcaralan.hw2

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mertcaralan.hw2.data.AppDatabase
import com.mertcaralan.hw2.data.TaskEntity
import com.mertcaralan.hw2.data.TaskRepository
import com.mertcaralan.hw2.databinding.ActivityTaskDetailBinding
import com.mertcaralan.hw2.util.PriorityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private lateinit var repository: TaskRepository
    private var currentTask: TaskEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(AppDatabase.getDatabase(this).taskDao())
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, -1)
        if (taskId == -1) {
            finish()
            return
        }
        observeTask(taskId)
        setupButtons()
    }

    private fun observeTask(taskId: Int) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getTaskById(taskId).collect { task ->
                    if (task == null) {
                        finish()
                    } else {
                        currentTask = task
                        bindTask(task)
                    }
                }
            }
        }
    }

    private fun bindTask(task: TaskEntity) {
        binding.detailTitle.text = task.title
        binding.detailCourse.text = task.course
        binding.detailPriority.text = PriorityUtils.toLabel(this, task.priority)
        binding.detailPriorityBadge.setPriorityLevel(task.priority)
        binding.detailDoneStatus.text =
            if (task.isDone) getString(R.string.done_status_yes) else getString(R.string.done_status_no)
        binding.detailCreatedAt.text = formatDate(task.createdAt)
        binding.detailNote.text = if (task.note.isEmpty()) getString(R.string.no_note_placeholder) else task.note
    }

    private fun setupButtons() {
        binding.btnEdit.setOnClickListener {
            currentTask?.let { task -> openEditDialog(task) }
        }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        binding.btnToggleDone.setOnClickListener {
            currentTask?.let { task ->
                val updated = task.copy(isDone = !task.isDone)
                lifecycleScope.launch(Dispatchers.IO) { repository.update(updated) }
            }
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_delete_title))
            .setMessage(getString(R.string.confirm_delete_message))
            .setPositiveButton(getString(R.string.btn_yes)) { _, _ ->
                currentTask?.let { task ->
                    lifecycleScope.launch(Dispatchers.IO) { repository.delete(task) }
                    Toast.makeText(this, getString(R.string.toast_task_deleted), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun openEditDialog(task: TaskEntity) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_task, null)
        val titleInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.titleInput)
        val courseInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.courseInput)
        val noteInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.noteInput)
        val priorityGroup = dialogView.findViewById<android.widget.RadioGroup>(R.id.priorityGroup)
        val priorityLow = dialogView.findViewById<RadioButton>(R.id.priorityLow)
        val priorityMed = dialogView.findViewById<RadioButton>(R.id.priorityMed)
        val priorityHigh = dialogView.findViewById<RadioButton>(R.id.priorityHigh)

        titleInput.setText(task.title)
        courseInput.setText(task.course)
        noteInput.setText(task.note)
        when (task.priority) {
            PriorityUtils.PRIORITY_LOW -> priorityLow.isChecked = true
            PriorityUtils.PRIORITY_HIGH -> priorityHigh.isChecked = true
            else -> priorityMed.isChecked = true
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.edit_task))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.dialog_update), null)
            .setNegativeButton(getString(R.string.btn_cancel)) { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val updateButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            updateButton.setOnClickListener {
                val title = titleInput.text?.toString()?.trim().orEmpty()
                val course = courseInput.text?.toString()?.trim().orEmpty()
                val note = noteInput.text?.toString()?.trim().orEmpty()
                val priority = when (priorityGroup.checkedRadioButtonId) {
                    R.id.priorityLow -> PriorityUtils.PRIORITY_LOW
                    R.id.priorityHigh -> PriorityUtils.PRIORITY_HIGH
                    R.id.priorityMed -> PriorityUtils.PRIORITY_MEDIUM
                    else -> null
                }

                if (title.isEmpty()) {
                    Toast.makeText(this, getString(R.string.toast_title_required), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (course.isEmpty()) {
                    Toast.makeText(this, getString(R.string.toast_course_required), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (priority == null) {
                    Toast.makeText(this, getString(R.string.toast_priority_required), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (note.length > 200) {
                    Toast.makeText(this, getString(R.string.toast_note_too_long), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val updated = task.copy(
                    title = title,
                    course = course,
                    priority = priority,
                    note = note
                )
                lifecycleScope.launch(Dispatchers.IO) { repository.update(updated) }
                Toast.makeText(this, getString(R.string.toast_task_updated), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun formatDate(timestamp: Long): String {
        val formatter = SimpleDateFormat(getString(R.string.date_format), Locale.getDefault())
        return formatter.format(Date(timestamp))
    }

    companion object {
        const val EXTRA_TASK_ID = "task_id"
    }
}

