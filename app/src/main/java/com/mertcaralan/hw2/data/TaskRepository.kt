package com.mertcaralan.hw2.data

class TaskRepository(private val taskDao: TaskDao) {

    fun getAllTasks() = taskDao.getAll()

    fun getTaskById(id: Int) = taskDao.getById(id)

    suspend fun insert(task: TaskEntity) = taskDao.insert(task)

    suspend fun update(task: TaskEntity) = taskDao.update(task)

    suspend fun delete(task: TaskEntity) = taskDao.delete(task)
}

