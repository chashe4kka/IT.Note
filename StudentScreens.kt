package com.example.itnote

import android.content.Intent
import android.content.res.Configuration
import android.nfc.NfcAdapter
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.itnote.*
import com.example.to_do_menedzer.BgDark
import com.example.to_do_menedzer.TextPrimary
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun StudentProfileScreen(
    onOpenStudentCard: () -> Unit,
    onOpenCollegePass: () -> Unit,
    onEditClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    fun checkNfc(): Boolean = NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
    var isNfcEnabled by remember { mutableStateOf(checkNfc()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) isNfcEnabled = checkNfc()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Студенческий", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Surface(
                onClick = onOpenStudentCard,
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, Color(0xFF28355E))
            ) {
                Icon(Icons.Outlined.Badge, "Билет", tint = Color(0xFF8EA8FF), modifier = Modifier.padding(10.dp).size(20.dp))
            }
        }

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StudentInfoCard(modifier = Modifier.weight(1f), onEditClick = onEditClick)
                StudentActionsCard(
                    modifier = Modifier.weight(1f),
                    isNfcEnabled = isNfcEnabled,
                    onOpenCollegePass = onOpenCollegePass,
                    onOpenStudentCard = onOpenStudentCard,
                    onLogoutClick = onLogoutClick
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StudentInfoCard(modifier = Modifier.fillMaxWidth(), onEditClick = onEditClick)
                StudentActionsCard(
                    modifier = Modifier.fillMaxWidth(),
                    isNfcEnabled = isNfcEnabled,
                    onOpenCollegePass = onOpenCollegePass,
                    onOpenStudentCard = onOpenStudentCard,
                    onLogoutClick = onLogoutClick
                )
            }
        }
    }
}
@Composable
private fun StudentInfoCard(modifier: Modifier = Modifier, onEditClick: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CardDark,
        border = BorderStroke(1.dp, Color(0xFF222A44))
    ) {
        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF1E2D5B), Color(0xFF3E63DD), Color(0xFF5682FB)))
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 52.dp, bottom = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF5682FB),
                    border = BorderStroke(3.dp, CardDark),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("ММ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("Маслов Максим Андреевич", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Группа ИП7-26", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(12.dp),
                    color = CardBlueTint,
                    border = BorderStroke(1.dp, Color(0xFF2E4380))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Person, null, tint = Color(0xFF8EA8FF), modifier = Modifier.size(16.dp))
                        Text("Редактировать", color = Color(0xFF8EA8FF), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentActionsCard(
    modifier: Modifier = Modifier,
    isNfcEnabled: Boolean,
    onOpenCollegePass: () -> Unit,
    onOpenStudentCard: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CardDark,
        border = BorderStroke(1.dp, Color(0xFF222A44))
    ) {
        Column {
            StudentMenuRow(Icons.Outlined.Badge, "Пропуск в колледж", if (isNfcEnabled) "NFC включён" else "NFC выключен", true, onClick = onOpenCollegePass)
            HorizontalDivider(color = Color(0xFF1F263D), thickness = 1.dp)
            StudentMenuRow(Icons.Outlined.QrCode2, "Студенческий билет", "Динамический QR-код", true, onClick = onOpenStudentCard)
            HorizontalDivider(color = Color(0xFF1F263D), thickness = 1.dp)
            StudentMenuRow(Icons.Outlined.StarBorder, "Шабурята", "Баланс: 150", true, onClick = {})
            HorizontalDivider(color = Color(0xFF1F263D), thickness = 1.dp)
            StudentMenuRow(Icons.AutoMirrored.Outlined.ExitToApp, "Выйти", null, false, Color(0xFFFF6B6B), Color(0xFFFF6B6B), onClick = onLogoutClick)
        }
    }
}

@Composable
private fun StudentMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    showArrow: Boolean,
    iconTint: Color = Color(0xFF5682FB),
    titleColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(10.dp), color = CardBlueTint, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        if (showArrow) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}
@Composable
fun StudentPassScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkNfcEnabled(): Boolean = NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
    var isNfcEnabled by remember { mutableStateOf(checkNfcEnabled()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) isNfcEnabled = checkNfcEnabled()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBackClick,
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, Color(0xFF28355E))
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = TextPrimary, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text("Пропуск", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (!isNfcEnabled) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardDark,
                border = BorderStroke(1.dp, Color(0xFF222A44))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.Contactless, null, tint = Color(0xFF8EA8FF), modifier = Modifier.size(44.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Включите NFC", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Карточка откроется после включения NFC.", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5682FB), contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text("Настройки NFC", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E4380))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF1A2A56), Color(0xFF233975), Color(0xFF16203E)))
                            )
                            .padding(22.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row {
                                    Text("IT.", color = Color(0xFF5682FB), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("МОСКВА", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Icon(Icons.Outlined.Contactless, "NFC активен", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(36.dp))
                            Text("Маслов Максим Андреевич", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Группа ИП7-26", color = Color(0xFFB8C7F0), fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(28.dp))
                            Text("№  IT-637A59888CB8F022", color = Color(0xFF8EA8FF), fontSize = 12.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, Color(0xFF222A44))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF143529),
                            border = BorderStroke(1.dp, Color(0xFF225C46))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.size(7.dp).background(Color(0xFF4ADE80), CircleShape))
                                Text("NFC включён", color = Color(0xFF4ADE80), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Демонстрационный пропуск для тестового считывателя.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
@Composable
fun StudentCardScreen(onBackClick: () -> Unit) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var secondsLeft by remember { mutableIntStateOf(60) }
    var qrSeed by remember { mutableIntStateOf(1) }

    LaunchedEffect(qrSeed) {
        secondsLeft = 60
        while (secondsLeft > 0) {
            delay(1.seconds)
            secondsLeft--
        }
        qrSeed++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBackClick,
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, Color(0xFF28355E))
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = TextPrimary, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text("Студенческий билет", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TicketDetailsCard(modifier = Modifier.weight(1f))
                TicketQrCard(modifier = Modifier.weight(1f), secondsLeft = secondsLeft, qrSeed = qrSeed)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TicketDetailsCard(modifier = Modifier.fillMaxWidth())
                TicketQrCard(modifier = Modifier.fillMaxWidth(), secondsLeft = secondsLeft, qrSeed = qrSeed)
            }
        }
    }
}

@Composable
private fun TicketDetailsCard(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = CardDark, border = BorderStroke(1.dp, Color(0xFF222A44))) {
        Column(modifier = Modifier.padding(20.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF5682FB), modifier = Modifier.size(60.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("ММ", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Маслов Максим Андреевич", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Группа ИП7-26", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text("Специальность", color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text("Информационные системы и программирование", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(14.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF143529), border = BorderStroke(1.dp, Color(0xFF225C46))) {
                Text("Статус: активен", color = Color(0xFF4ADE80), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
            }
        }
    }
}
@Composable
private fun TicketQrCard(modifier: Modifier = Modifier, secondsLeft: Int, qrSeed: Int) {
    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = CardDark, border = BorderStroke(1.dp, Color(0xFF222A44))) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("QR-код студенческого билета", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.size(180.dp)) {
                DemoQrCanvas(seed = qrSeed, modifier = Modifier.fillMaxSize().padding(16.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = CardBlueTint, border = BorderStroke(1.dp, Color(0xFF2E4380))) {
                Text("Обновится через $secondsLeft сек", color = Color(0xFF8EA8FF), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Демонстрационный QR-код", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun DemoQrCanvas(seed: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val grid = 15
        val cell = size.width / grid
        val dark = Color(0xFF131522)

        fun drawFinder(startX: Int, startY: Int) {
            drawRect(dark, Offset(startX * cell, startY * cell), Size(5 * cell, 5 * cell))
            drawRect(Color.White, Offset((startX + 1) * cell, (startY + 1) * cell), Size(3 * cell, 3 * cell))
            drawRect(dark, Offset((startX + 1.5f) * cell, (startY + 1.5f) * cell), Size(2 * cell, 2 * cell))
        }

        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                if ((r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)) continue
                val hash = (r * 31 + c * 17 + seed * 13) % 5
                if (hash == 0 || hash == 2) {
                    drawRect(dark, Offset(c * cell, r * cell), Size(cell * 0.92f, cell * 0.92f))
                }
            }
        }
    }
}
