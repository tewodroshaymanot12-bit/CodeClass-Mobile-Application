package com.tewodros.codeclass

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// ---------- Small helpers ----------

// Same subject always gets the same color
fun subjectColor(name: String): Color {
    val base = name.replace(Regex("\\(.*?\\)"), "").replace(Regex("-.*$"), "").trim()
    var h = 0
    for (ch in base) h = (h * 31 + ch.code) % 360
    return Color.hsl(h.toFloat(), 0.7f, 0.55f)
}

@Composable
fun Header(dark: Boolean, onToggleTheme: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFF0B1020), Color(0xFF1A1F4D), Color(0xFF2B1B5E)))
            )
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("💻 CodeClass", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("4th Year Software", color = Color(0xFFC9CEF0), fontSize = 13.sp)
                }
                TextButton(onClick = onToggleTheme) {
                    Text(if (dark) "☀️" else "🌙", fontSize = 24.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("📅 " + Eth.text(LocalDate.now().toString()), color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun Chip(text: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ItemCard(
    stripe: Color,
    muted: Boolean = false,
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (muted) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(stripe)
            )
            Column(Modifier.weight(1f).padding(12.dp), content = content)
            if (onDelete != null) {
                TextButton(onClick = onDelete) {
                    Text("✕", color = Color(0xFFE5484D), fontSize = 20.sp)
                }
            }
        }
    }
}

// ---------- Tab 1: Timetable ----------

@Composable
fun TimetableScreen(
    classes: List<ClassItem>,
    message: String,
    onAdd: (ClassItem) -> Unit,
    onDelete: (Int) -> Unit
) {
    val todayIdx = LocalDate.now().dayOfWeek.value - 1
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        if (message.isNotEmpty()) {
            item {
                Text(
                    message,
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        item { AddClassBox(onAdd) }

        DAYS.forEachIndexed { d, dayName ->
            val rows = classes.withIndex().filter { it.value.day == d }
            if (rows.isNotEmpty()) {
                item(key = "day$d") {
                    Row(Modifier.padding(top = 18.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(dayName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (d == todayIdx) {
                            Spacer(Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary) {
                                Text(
                                    "Today",
                                    Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.background
                                )
                            }
                        }
                    }
                }
                items(rows, key = { "class${it.index}" }) { row ->
                    val c = row.value
                    ItemCard(
                        stripe = if (c.free) MaterialTheme.colorScheme.outline else subjectColor(c.subject),
                        muted = c.free,
                        onDelete = { onDelete(row.index) }
                    ) {
                        Text((if (c.free) "😌 " else "") + c.subject, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Chip("🕒 " + c.time + (if (c.night) " 🌙 night" else ""))
                            if (c.room != null) Chip("📍 " + c.room)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddClassBox(onAdd: (ClassItem) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var day by remember { mutableIntStateOf(0) }
    var subject by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var night by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "➕ Add a class",
                Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 6.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            if (open) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAYS.forEachIndexed { i, name ->
                        FilterChip(selected = day == i, onClick = { day = i }, label = { Text(name.take(3)) })
                    }
                }
                OutlinedTextField(
                    value = subject, onValueChange = { subject = it },
                    label = { Text("Subject (e.g. Math)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Time, Ethiopian clock (e.g. 2:00-3:40)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !night, onClick = { night = false }, label = { Text("☀️ Day class") })
                    FilterChip(selected = night, onClick = { night = true }, label = { Text("🌙 Night class") })
                }
                if (error.isNotEmpty()) Text(error, color = Color(0xFFE5484D), fontSize = 13.sp)
                Button(
                    onClick = {
                        if (subject.isBlank() || !Regex("^\\d{1,2}:\\d{2}").containsMatchIn(time.trim())) {
                            error = "Write a subject and a time like 2:00-3:40"
                        } else {
                            onAdd(ClassItem(day, subject.trim(), time.trim(), night = night))
                            subject = ""; time = ""; error = ""; open = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add class") }
            }
        }
    }
}

// ---------- Tab 2: Deadlines ----------

@Composable
fun DeadlinesScreen(
    deadlines: List<Deadline>,
    onAdd: (Deadline) -> Unit,
    onDelete: (Int) -> Unit
) {
    val sorted = deadlines.withIndex().sortedBy { it.value.iso }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item { AddDeadlineBox(onAdd) }
        if (sorted.isEmpty()) {
            item {
                Text(
                    "No deadlines yet. Add one above.",
                    Modifier.fillMaxWidth().padding(top = 20.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(sorted, key = { "dl${it.index}" }) { row ->
            val d = row.value
            val left = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(d.iso)).toInt()
            val label = if (left < 0) "Past due" else if (left == 0) "Due TODAY" else "$left day(s) left"
            val color = when {
                left < 0 -> Color(0xFF8A8F9C)
                left <= 2 -> Color(0xFFE5484D)
                left <= 7 -> Color(0xFFE08A1E)
                else -> Color(0xFF22A06B)
            }
            ItemCard(stripe = color, onDelete = { onDelete(row.index) }) {
                Text("📝 " + d.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                Chip("📅 " + Eth.text(d.iso))
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = color) {
                    Text(
                        label,
                        Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AddDeadlineBox(onAdd: (Deadline) -> Unit) {
    val today = remember { Eth.today() }
    var open by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var month by remember { mutableIntStateOf(today.m) }
    var dayText by remember { mutableStateOf(today.d.toString()) }
    var yearText by remember { mutableStateOf(today.y.toString()) }
    var error by remember { mutableStateOf("") }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "➕ Add a deadline",
                Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 6.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            if (open) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Assignment or exam name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Text(
                    "Deadline date (Ethiopian calendar): month, day, year",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ETH_MONTHS.forEachIndexed { i, name ->
                        FilterChip(selected = month == i + 1, onClick = { month = i + 1 }, label = { Text(name) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText, onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Day") }, modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = yearText, onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Year") }, modifier = Modifier.weight(1f), singleLine = true
                    )
                }
                if (error.isNotEmpty()) Text(error, color = Color(0xFFE5484D), fontSize = 13.sp)
                Button(
                    onClick = {
                        val d = dayText.toIntOrNull()
                        val y = yearText.toIntOrNull()
                        if (title.isBlank() || d == null || y == null || y < 2000 || y > 2100) {
                            error = "Write a name, a day and a year (2000-2100)"
                        } else {
                            val maxDay = Eth.maxDay(month, y)
                            if (d < 1 || d > maxDay) {
                                error = ETH_MONTHS[month - 1] + " has only $maxDay days in $y."
                            } else {
                                onAdd(Deadline(title.trim(), Eth.ethToIso(y, month, d)))
                                title = ""; error = ""; open = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add deadline") }
            }
        }
    }
}

// ---------- Tab 3: Courses ----------

@Composable
fun CoursesScreen() {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Debre Markos University\nInstitute of Technology, Software Engineering\n2019 E.C, 4th year, 1st semester",
                        fontSize = 14.sp
                    )
                    Text(
                        "🏫 Class rooms: New Building A (802, R-002), Building 21 (R-101)\n🧪 Lab rooms: B601, Lab-05",
                        fontSize = 14.sp
                    )
                }
            }
        }
        items(courses, key = { it.code }) { c ->
            ItemCard(stripe = subjectColor(c.name)) {
                Text(c.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Chip("🔖 " + c.code)
                    Chip("👤 " + c.teacher)
                    Chip("🎓 ${c.credits} CrHr")
                    Chip("📖 Lec ${c.lec} · 🧪 Lab ${c.lab}")
                }
            }
        }
    }
}

// ---------- Tab 4: Telegram ----------

@Composable
fun TelegramScreen() {
    val ctx = LocalContext.current
    Box(Modifier.fillMaxSize().padding(14.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF229ED9), Color(0xFF1B7FB8))),
                    RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 18.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("✈️", fontSize = 54.sp)
            Text("Our Class Group", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Chat with your classmates on Telegram", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_LINK))) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1B7FB8)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Open Telegram group", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}
