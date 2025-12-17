package com.mertcaralan.hw2

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mertcaralan.hw2.data.AppDatabase
import com.mertcaralan.hw2.data.TaskEntity
import com.mertcaralan.hw2.data.TaskRepository
import com.mertcaralan.hw2.databinding.ActivityMainBinding
import com.mertcaralan.hw2.ui.TaskAdapter
import com.mertcaralan.hw2.ui.TaskItemListener
import com.mertcaralan.hw2.util.PriorityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), TaskItemListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: TaskRepository
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(AppDatabase.getDatabase(this).taskDao())
        setupRecycler()
        setupFab()
        observeTasks()
    }

    private fun setupRecycler() {
        adapter = TaskAdapter(this)
        binding.taskRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.taskRecyclerView.adapter = adapter
    }

    private fun setupFab() {
        binding.addTaskFab.setOnClickListener {
            openAddEditDialog(null)
        }
    }

    private fun observeTasks() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getAllTasks().collect { tasks ->
                    adapter.submitList(tasks)
                    binding.emptyText.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                    updateProgress(tasks)
                }
            }
        }
    }

    private fun updateProgress(tasks: List<TaskEntity>) {
        val doneCount = tasks.count { it.isDone }
        binding.progressView.setData(doneCount, tasks.size)
    }

    override fun onTaskClick(taskId: Int) {
        val intent = Intent(this, TaskDetailActivity::class.java)
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId)
        startActivity(intent)
    }

    override fun onToggleDone(task: TaskEntity) {
        lifecycleScope.launch(Dispatchers.IO) {
            repository.update(task)
        }
        Toast.makeText(this, getString(R.string.toast_toggle_done), Toast.LENGTH_SHORT).show()
    }

    private fun openAddEditDialog(existingTask: TaskEntity?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_task, null)
        val titleInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.titleInput)
        val courseInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.courseInput)
        val noteInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.noteInput)
        val priorityGroup = dialogView.findViewById<android.widget.RadioGroup>(R.id.priorityGroup)
        val priorityLow = dialogView.findViewById<RadioButton>(R.id.priorityLow)
        val priorityMed = dialogView.findViewById<RadioButton>(R.id.priorityMed)
        val priorityHigh = dialogView.findViewById<RadioButton>(R.id.priorityHigh)

        existingTask?.let { task ->
            titleInput.setText(task.title)
            courseInput.setText(task.course)
            noteInput.setText(task.note)
            when (task.priority) {
                PriorityUtils.PRIORITY_LOW -> priorityLow.isChecked = true
                PriorityUtils.PRIORITY_HIGH -> priorityHigh.isChecked = true
                else -> priorityMed.isChecked = true
            }
        } ?: run {
            priorityMed.isChecked = true
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (existingTask == null) getString(R.string.add_task) else getString(R.string.edit_task))
            .setView(dialogView)
            .setPositiveButton(
                if (existingTask == null) getString(R.string.dialog_save) else getString(R.string.dialog_update),
                null
            )
            .setNegativeButton(getString(R.string.btn_cancel)) { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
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

                lifecycleScope.launch(Dispatchers.IO) {
                    if (existingTask == null) {
                        repository.insert(
                            TaskEntity(
                                title = title,
                                course = course,
                                priority = priority,
                                isDone = false,
                                note = note,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                    } else {
                        repository.update(
                            existingTask.copy(
                                title = title,
                                course = course,
                                priority = priority,
                                note = note
                            )
                        )
                    }
                }
                val toastText = if (existingTask == null) {
                    getString(R.string.toast_task_added)
                } else {
                    getString(R.string.toast_task_updated)
                }
                Toast.makeText(this, toastText, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

}

