package com.example.itnote

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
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

data class GroupPeer(
    val id: String,
    val name: String,
    val initials: String,
    val role: String,
    val status: String,
    val isOnline: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(tasks: List<TaskItem>) {
    val context = LocalContext.current
    var selectedPeer by remember { mutableStateOf<GroupPeer?>(null) }

    val peers = remember {
        listOf(
            GroupPeer("1", "Даниил Козлов", "ДК", "Староста • Android Dev", "В сети", true),
            GroupPeer("2", "Алина Смирнова", "АС", "UI/UX Дизайнер", "В сети", true),
            GroupPeer("3", "Максим Волков", "МВ", "Backend Разработчик", "Был 15 мин назад", false),
            GroupPeer("4", "София Новикова", "СН", "QA Инженер", "В сети", true),
            GroupPeer("5", "Артём Морозов", "АМ", "Аналитик", "На паре", false)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "IT. NOTE",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Группа ИП-7-26",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardBlueTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Group,
                            contentDescription = null,
                            tint = Color(0xFF5682FB),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${peers.size} чел.",
                            color = Color(0xFF8EA8FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        items(peers) { peer ->
            val peerTasksCount = tasks.count { it.authorName.equals(peer.name, ignoreCase = true) }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { selectedPeer = peer },
                shape = RoundedCornerShape(18.dp),
                color = CardDark
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CardBlueTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = peer.initials,
                                color = Color(0xFF8EA8FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        if (peer.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6BCB77))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = peer.name,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = peer.role,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (peerTasksCount > 0) "Задач в трекере: $peerTasksCount" else peer.status,
                            color = if (peer.isOnline) Color(0xFF6BCB77) else TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    selectedPeer?.let { peer ->
        val peerTasks = tasks.filter { it.authorName.equals(peer.name, ignoreCase = true) }

        ModalBottomSheet(
            onDismissRequest = { selectedPeer = null },
            containerColor = CardDark,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = peer.name,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${peer.role} • Группа ИП-7-26",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Задачи участника (${peerTasks.size}):",
                    color = Color(0xFF8EA8FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (peerTasks.isEmpty()) {
                    Text(
                        text = "Активных задач с тегами пока нет",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                } else {
                    peerTasks.forEach { task ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BgDark
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = task.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (task.tag.isNotBlank()) {
                                    Text(
                                        text = task.tag,
                                        color = Color(0xFF5682FB),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        TeamIntegrationBridge.openChatForTag(context, "#ИП-7-26")
                        selectedPeer = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5682FB)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Написать в чат группы ИП-7-26",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
