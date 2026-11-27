package com.example.itnote


import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TeamIntegrationBridge {
    fun openChatForTag(context: Context, tag: String) {
        Toast.makeText(context, "Открытие чата по тегу $tag...", Toast.LENGTH_SHORT).show()
    }

    fun notifyTeamTaskCompleted(task: TaskItem) {
        // TODO: Подключите отправку push-уведомления / API-запроса другим участникам
    }
}

@Composable
fun AddTaskSheetContent(
    onDismiss: () -> Unit,
    onCreateTask: (title: String, desc: String, tag: String, priority: String, deadline: Long) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Средний") }
    var deadline by remember { mutableLongStateOf(System.currentTimeMillis() + 86400000L) }

    val dateFormatter = remember { SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru")) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("ru")) }

    fun showDateTimePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = deadline }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        deadline = calendar.timeInMillis
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Новая задача", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
        Text("Освободи голову — запиши важное.", fontSize = 13.sp, color = TextSecondary)

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название задачи") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = tag,
            onValueChange = { input ->
                tag = if (input.isNotEmpty() && !input.startsWith("#")) "#$input" else input
            },
            label = { Text("Тег") },
            placeholder = { Text("#ХакатонХаб") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Приоритет", fontSize = 13.sp, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val priorities = listOf(
                    Triple("Высокий", Color(0xFFFF6B6B), Color(0xFFFF6B6B)),
                    Triple("Средний", Color(0xFFE0B458), Color(0xFFE0B458)),
                    Triple("Низкий", TextSecondary, BorderColor)
                )
                priorities.forEach { (label, textColor, activeBorder) ->
                    val isSelected = priority == label
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) activeBorder.copy(alpha = 0.15f) else BgDark)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) activeBorder else BorderColor,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { priority = label }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Дедлайн", fontSize = 13.sp, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgDark)
                    .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                    .clickable { showDateTimePicker() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1D243B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Выбрать дату",
                            tint = Color(0xFF5682FB),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = dateFormatter.format(Date(deadline)),
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = timeFormatter.format(Date(deadline)),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
        }

        Text(
            text = "Задача сохранится на этом устройстве",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onCreateTask(title.trim(), description.trim(), tag.trim(), priority, deadline)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5682FB))
        ) {
            Text("Создать задачу", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
@Composable
fun TaskDetailsDialog(
    task: TaskItem,
    hasMatchingTagPeers: Boolean,
    onOpenChatClick: () -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(task.authorName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    if (task.tag.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1D243B)
                        ) {
                            Text(
                                text = task.tag.removePrefix("#"),
                                color = Color(0xFF8EA8FF),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                TextButton(onClick = onDelete) {
                    Text("Удалить", color = Color(0xFFFF6B6B), fontSize = 13.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(task.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                if (task.description.isNotBlank()) {
                    Text(task.description, fontSize = 14.sp, color = TextSecondary)
                }

                if (hasMatchingTagPeers) {
                    Button(
                        onClick = onOpenChatClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28355E))
                    ) {
                        Text("Написать в чат (${task.tag})", color = Color(0xFF8EA8FF))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onToggleComplete,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5682FB))
            ) {
                Text(if (task.isCompleted) "Вернуть в работу" else "Выполнено", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = TextSecondary)
            }
        }
    )
}
