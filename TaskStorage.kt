package com.example.itnote

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

class TaskStorage(context: Context) {
    private val prefs = context.getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE)

    fun saveTasks(tasks: List<TaskItem>) {
        val array = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("description", task.description)
                put("tag", task.tag)
                put("authorName", task.authorName)
                put("priority", task.priority)
                put("deadlineMillis", task.deadlineMillis)
                put("isCompleted", task.isCompleted)
            }
            array.put(obj)
        }
        prefs.edit { putString("tasks_list", array.toString()) }
    }

    fun loadTasks(): List<TaskItem> {
        val raw = prefs.getString("tasks_list", null) ?: return emptyList()
        val list = mutableListOf<TaskItem>()
        return try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    TaskItem(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        description = obj.optString("description"),
                        tag = obj.optString("tag", ""),
                        authorName = obj.optString("authorName", "Даниил Козлов"),
                        priority = obj.optString("priority", "Средний"),
                        deadlineMillis = obj.optLong("deadlineMillis", System.currentTimeMillis()),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
