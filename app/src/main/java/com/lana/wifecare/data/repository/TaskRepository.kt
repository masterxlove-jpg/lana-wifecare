package com.lana.wifecare.data.repository

import com.lana.wifecare.data.DailyCareTask
import com.lana.wifecare.data.DataManager
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dataManager: DataManager) {
    fun getDailyTasks(): List<DailyCareTask> = dataManager.getDailyTasks()
    fun toggleTask(taskId: String): List<DailyCareTask> = dataManager.toggleTask(taskId)
    fun addTask(title: String, category: String): List<DailyCareTask> = dataManager.addTask(title, category)
    fun deleteTask(taskId: String): List<DailyCareTask> = dataManager.deleteTask(taskId)
    fun observeTasks(): Flow<List<DailyCareTask>> = dataManager.observeDailyTasks()
}
