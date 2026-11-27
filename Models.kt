package com.example.itnote

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class Priority(val label: String, val weight: Int, val color: Color) {
    HIGH("Высокий", 1, Color(0xFFFF5252)),
    MEDIUM("Средний", 2, Color(0xFFFFB74D)),
    LOW("Низкий", 3, Color(0xFF4CAF50))
}

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val tag: String = "", // <-- Новое поле для тега (например, "#ХакатонХаб")
    val authorName: String = "Даниил Козлов", // <-- Имя текущего пользователя
    val priority: String,
    val deadlineMillis: Long,
    val isCompleted: Boolean = false
)


data class StudentMember(
    val initials: String,
    val name: String,
    val role: String,
    val isOnline: Boolean
)
