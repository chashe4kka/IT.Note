package com.example.itnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_do_menedzer.BgDark
import com.example.to_do_menedzer.CardBlueTint
import com.example.to_do_menedzer.CardDark
import com.example.to_do_menedzer.TextPrimary
import com.example.to_do_menedzer.TextSecondary
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgDark,
                    surface = CardDark,
                    primary = Color(0xFF5682FB),
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                MainAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val storage = remember { TaskStorage(context) }
    var tasks by remember { mutableStateOf(storage.loadTasks()) }
    var currentTab by remember { mutableIntStateOf(0) }
    var showStudentCard by remember { mutableStateOf(false) }
    var showCollegePass by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTaskForDetails by remember { mutableStateOf<TaskItem?>(null) }
    var completedNotificationTask by remember { mutableStateOf<TaskItem?>(null) }

    LaunchedEffect(completedNotificationTask) {
        if (completedNotificationTask != null) {
            delay(4.seconds)
            completedNotificationTask = null
        }
    }

    fun updateTasks(newList: List<TaskItem>) {
        tasks = newList
        storage.saveTasks(newList)
    }

    fun handleToggleComplete(task: TaskItem) {
        val nowCompleted = !task.isCompleted
        val updatedTask = task.copy(isCompleted = nowCompleted)
        updateTasks(tasks.map { if (it.id == task.id) updatedTask else it })

        if (nowCompleted) {
            completedNotificationTask = updatedTask
            TeamIntegrationBridge.notifyTeamTaskCompleted(updatedTask)
        }
    }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF131522),
                contentColor = TextSecondary
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = "Задачи") },
                    label = { Text("Задачи", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF5682FB),
                        selectedTextColor = Color(0xFF5682FB),
                        indicatorColor = CardBlueTint,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Outlined.DateRange, contentDescription = "Календарь") },
                    label = { Text("Календарь", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF5682FB),
                        selectedTextColor = Color(0xFF5682FB),
                        indicatorColor = CardBlueTint,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Outlined.Group, contentDescription = "Группа") },
                    label = { Text("Группа", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF5682FB),
                        selectedTextColor = Color(0xFF5682FB),
                        indicatorColor = CardBlueTint,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = {
                        currentTab = 3
                        showStudentCard = false
                        showCollegePass = false
                    },
                    icon = { Icon(Icons.Outlined.Badge, contentDescription = "Студенческий") },
                    label = { Text("Студенческий", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF5682FB),
                        selectedTextColor = Color(0xFF5682FB),
                        indicatorColor = CardBlueTint,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentTab) {
                0 -> TasksScreen(
                    tasks = tasks,
                    onToggleComplete = { handleToggleComplete(it) },
                    onAddClick = { showAddDialog = true },
                    onTaskClick = { selectedTaskForDetails = it }
                )
                1 -> CalendarScreen(
                    tasks = tasks,
                    onTaskClick = { selectedTaskForDetails = it }
                )
                2 -> GroupScreen(tasks = tasks)
                3 -> {
                    when {
                        showStudentCard -> StudentCardScreen(
                            onBackClick = { showStudentCard = false }
                        )
                        showCollegePass -> StudentPassScreen(
                            onBackClick = { showCollegePass = false }
                        )
                        else -> StudentProfileScreen(
                            onOpenStudentCard = { showStudentCard = true },
                            onOpenCollegePass = { showCollegePass = true }
                        )
                    }
                }
            }

            ConfettiOverlay(triggerKey = completedNotificationTask)

            completedNotificationTask?.let { doneTask ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopCenter),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF28355E),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doneTask.authorName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(doneTask.title, color = TextSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Статус: Выполнил", color = Color(0xFF8EA8FF), fontSize = 12.sp)
                        }
                        if (doneTask.tag.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1D243B)
                            ) {
                                Text(
                                    text = doneTask.tag.removePrefix("#"),
                                    color = Color(0xFF8EA8FF),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            ModalBottomSheet(
                onDismissRequest = { showAddDialog = false },
                containerColor = CardDark,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                AddTaskSheetContent(
                    onDismiss = { showAddDialog = false },
                    onCreateTask = { title, desc, tag, priority, deadline ->
                        val newTask = TaskItem(
                            title = title,
                            description = desc,
                            tag = tag,
                            priority = priority,
                            deadlineMillis = deadline
                        )
                        updateTasks(tasks + newTask)
                        showAddDialog = false
                    }
                )
            }
        }

        selectedTaskForDetails?.let { task ->
            val hasMatchingTagPeers = task.tag.isNotBlank() && tasks.any {
                it.id != task.id && it.tag.equals(task.tag, ignoreCase = true)
            }

            TaskDetailsDialog(
                task = task,
                hasMatchingTagPeers = hasMatchingTagPeers,
                onOpenChatClick = {
                    TeamIntegrationBridge.openChatForTag(context, task.tag)
                },
                onDismiss = { selectedTaskForDetails = null },
                onDelete = {
                    updateTasks(tasks.filterNot { it.id == task.id })
                    selectedTaskForDetails = null
                },
                onToggleComplete = {
                    handleToggleComplete(task)
                    selectedTaskForDetails = null
                }
            )
        }
    }
}
