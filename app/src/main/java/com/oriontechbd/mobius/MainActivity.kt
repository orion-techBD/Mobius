package com.oriontechbd.mobius

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobiusApp()
        }
    }
}

private val Charcoal = Color(0xFF0B0F14)
private val Glass = Color(0x99121826)
private val GlassLight = Color(0x331F2937)
private val Cyan = Color(0xFF00E5FF)
private val Purple = Color(0xFFA855F7)
private val Warning = Color(0xFFFF3B3B)
private val Success = Color(0xFF22C55E)
private val TextPrimary = Color.White
private val TextSecondary = Color(0xFF9CA3AF)
private val SoftBlue = Color(0xFF38BDF8)

private enum class Screen(val label: String, val symbol: String) {
    Dashboard("Home", "⌂"),
    Add("Add", "+"),
    Stats("Stats", "◌"),
    Settings("Settings", "⚙"),
}

private data class SmartTask(
    val title: String,
    val time: String,
    val category: String,
    val priority: Priority,
    val progress: Float,
)

private enum class Priority(val label: String, val color: Color) {
    Focus("High", Warning),
    Flow("Medium", Purple),
    Calm("Low", Success),
}

@Composable
private fun MobiusApp() {
    var selectedScreen by remember { mutableStateOf(Screen.Dashboard) }

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Charcoal),
        ) {
            AmbientGradient()
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    BottomNav(selectedScreen = selectedScreen, onSelected = { selectedScreen = it })
                },
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    when (selectedScreen) {
                        Screen.Dashboard -> DashboardScreen(onAddTask = { selectedScreen = Screen.Add })
                        Screen.Add -> AddTaskScreen()
                        Screen.Stats -> StatsScreen()
                        Screen.Settings -> SettingsScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientGradient() {
    val transition = rememberInfiniteTransition(label = "ambient")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Cyan.copy(alpha = 0.20f * pulse), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.06f),
                        radius = size.width * 0.86f,
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Purple.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 1.04f, size.height * 0.18f),
                        radius = size.width * 0.76f,
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Cyan.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.7f, size.height * 0.92f),
                        radius = size.width,
                    ),
                )
            },
    )
}

@Composable
private fun DashboardScreen(onAddTask: () -> Unit) {
    val tasks = remember {
        listOf(
            SmartTask("Deep work: product roadmap", "09:30", "Strategy", Priority.Focus, 0.72f),
            SmartTask("Standup sync with design", "11:15", "Team", Priority.Flow, 0.42f),
            SmartTask("Review notification engine", "14:00", "Engineering", Priority.Focus, 0.18f),
            SmartTask("Evening planning ritual", "20:45", "Personal", Priority.Calm, 0.90f),
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                GreetingHeader()
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Total", "18", Cyan, Modifier.weight(1f))
                    SummaryCard("Done", "12", Success, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Pending", "5", Purple, Modifier.weight(1f))
                    SummaryCard("Missed", "1", Warning, Modifier.weight(1f))
                }
            }
            item {
                SectionTitle(title = "Today’s Focus", subtitle = "Priority ordered timeline")
            }
            items(tasks) { task ->
                TaskCard(task = task)
            }
            item {
                NotificationPreview()
            }
            item {
                Spacer(modifier = Modifier.height(84.dp))
            }
        }
        NeonFab(onClick = onAddTask)
    }
}

@Composable
private fun GreetingHeader() {
    val transition = rememberInfiniteTransition(label = "greeting")
    val glow by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Cyan.copy(alpha = 0.16f * glow), Color.Transparent),
                    ),
                    radius = size.width * 0.58f,
                    center = Offset(size.width * 0.45f, size.height * 0.18f),
                )
            },
    ) {
        Text(
            text = "Good Morning, User",
            color = TextPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.7).sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your time system is calibrated for deep focus.",
            color = TextSecondary,
            fontSize = 15.sp,
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier.height(118.dp),
        borderColor = color.copy(alpha = 0.44f),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f))
                    .border(1.dp, color.copy(alpha = 0.32f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            }
            Column {
                Text(text = value, color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(text = label, color = TextSecondary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column {
            Text(text = title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = TextSecondary, fontSize = 13.sp)
        }
        Text(text = "Live", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TaskCard(task: SmartTask) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, label = "taskScale")

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(interactionSource = interaction, indication = null) {},
        borderColor = task.priority.color.copy(alpha = 0.28f),
        contentPadding = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                task.priority.color.copy(alpha = 0.15f),
                                task.priority.color,
                                task.priority.color.copy(alpha = 0.15f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(7.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = task.time,
                                color = Cyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Pill(text = task.category, color = Purple)
                        }
                    }
                    Pill(text = task.priority.label, color = task.priority.color)
                }
                Spacer(modifier = Modifier.height(16.dp))
                ProgressTrack(progress = task.progress, color = task.priority.color)
            }
        }
    }
}

@Composable
private fun ProgressTrack(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(7.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(color, Cyan))),
        )
    }
}

@Composable
private fun NeonFab(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "fabScale")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 24.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomEnd,
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .scale(scale)
                .drawBehind {
                    drawCircle(Cyan.copy(alpha = 0.24f), radius = size.width * 0.7f)
                    drawCircle(Purple.copy(alpha = 0.16f), radius = size.width)
                }
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Cyan, Purple)))
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "+", color = Charcoal, fontSize = 34.sp, fontWeight = FontWeight.Light)
        }
    }
}

@Composable
private fun AddTaskScreen() {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Focus") }
    var selectedPriority by remember { mutableStateOf(Priority.Focus) }
    var repeatExpanded by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf("Weekdays") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            ScreenHeader(
                title = "Create Task",
                subtitle = "Design a focused reminder with intelligent context.",
            )
        }
        item {
            GlassTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title",
                minLines = 1,
                textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary),
            )
        }
        item {
            GlassTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description",
                minLines = 4,
            )
        }
        item {
            GlassCard {
                Text(text = "Date & Time", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(16.dp))
                TimeWheel()
            }
        }
        item {
            FormSection(title = "Category") {
                PillRow(
                    options = listOf("Focus", "Work", "Health", "Personal", "Finance"),
                    selected = selectedCategory,
                    onSelected = { selectedCategory = it },
                )
            }
        }
        item {
            FormSection(title = "Priority") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Priority.entries.forEach { priority ->
                        ToggleChip(
                            text = priority.label,
                            color = priority.color,
                            selected = selectedPriority == priority,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPriority = priority },
                        )
                    }
                }
            }
        }
        item {
            FormSection(title = "Repeat") {
                Box {
                    DropdownSelector(text = repeat, onClick = { repeatExpanded = true })
                    DropdownMenu(
                        expanded = repeatExpanded,
                        onDismissRequest = { repeatExpanded = false },
                        containerColor = Color(0xFF111827),
                    ) {
                        listOf("Never", "Daily", "Weekdays", "Weekly", "Monthly").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option, color = TextPrimary) },
                                onClick = {
                                    repeat = option
                                    repeatExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        }
        item {
            FormSection(title = "Notification Sound") {
                SoundSelector()
            }
        }
        item {
            GradientButton(text = "Save Task")
        }
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 20.dp)) {
        Text(text = title, color = TextPrimary, fontSize = 31.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = subtitle, color = TextSecondary, fontSize = 15.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int,
    textStyle: TextStyle = TextStyle(fontSize = 16.sp, color = TextPrimary),
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Glass),
        label = { Text(label, color = TextSecondary) },
        minLines = minLines,
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Cyan.copy(alpha = 0.62f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
            cursorColor = Cyan,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = Glass,
            unfocusedContainerColor = Glass,
        ),
        shape = RoundedCornerShape(24.dp),
    )
}

@Composable
private fun TimeWheel() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WheelColumn("APR", listOf("25", "26", "27", "28", "29"), Modifier.weight(1f))
        WheelColumn("HOUR", listOf("08", "09", "10", "11", "12"), Modifier.weight(1f))
        WheelColumn("MIN", listOf("00", "15", "30", "45", "50"), Modifier.weight(1f))
    }
}

@Composable
private fun WheelColumn(label: String, values: List<String>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        values.forEachIndexed { index, value ->
            Text(
                text = value,
                color = if (index == 2) Cyan else TextSecondary.copy(alpha = 0.72f),
                fontFamily = FontFamily.Monospace,
                fontSize = if (index == 2) 24.sp else 15.sp,
                fontWeight = if (index == 2) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun FormSection(title: String, content: @Composable () -> Unit) {
    GlassCard {
        Text(text = title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun PillRow(options: List<String>, selected: String, onSelected: (String) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        options.forEach { option ->
            ToggleChip(
                text = option,
                color = if (option == "Focus") Cyan else Purple,
                selected = selected == option,
                onClick = { onSelected(option) },
            )
        }
    }
}

@Composable
private fun ToggleChip(
    text: String,
    color: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val selectedAlpha by animateFloatAsState(if (selected) 0.25f else 0.06f, label = "chipAlpha")
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = selectedAlpha))
            .border(1.dp, color.copy(alpha = if (selected) 0.8f else 0.22f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) TextPrimary else TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DropdownSelector(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, color = TextPrimary, fontSize = 15.sp)
        Text(text = "⌄", color = Cyan, fontSize = 22.sp)
    }
}

@Composable
private fun SoundSelector() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.045f))
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
                .padding(18.dp),
        ) {
            Text(text = "Aurora Pulse.wav", color = TextSecondary, fontSize = 14.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Cyan.copy(alpha = 0.12f))
                .border(1.dp, Cyan.copy(alpha = 0.46f), RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 17.dp),
        ) {
            Text(text = "Pick", color = Cyan, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GradientButton(text: String) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "buttonScale")

    Button(
        onClick = {},
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .scale(scale)
            .drawBehind {
                drawRoundRect(
                    color = Cyan.copy(alpha = 0.24f),
                    size = Size(size.width, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx()),
                )
            },
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Cyan, Purple))),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, color = Charcoal, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NotificationPreview() {
    var visible by remember { mutableStateOf(true) }

    SectionTitle(title = "Notification Preview", subtitle = "In-app reminder interaction")
    Spacer(modifier = Modifier.height(12.dp))
    AnimatedVisibility(visible = visible) {
        GlassCard(borderColor = Warning.copy(alpha = 0.36f)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(136.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Warning, Purple))),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Review notification engine",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = "High priority task starts in 10 minutes. Prepare your workspace.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlowActionButton("OK, I’m Going", Success, Modifier.weight(1f)) { visible = false }
                        GlowActionButton("Snooze", SoftBlue, Modifier.weight(1f)) { visible = false }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowActionButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatsScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            ScreenHeader(
                title = "Progress",
                subtitle = "Your productivity signal, simplified into focused metrics.",
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RingMetric("Completion", 0.86f, "86%", Cyan, Modifier.weight(1f))
                RingMetric("Productivity", 0.74f, "74%", Purple, Modifier.weight(1f))
            }
        }
        item {
            GlassCard {
                Text(text = "Weekly Flow", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(18.dp))
                NeonBarChart(values = listOf(0.42f, 0.76f, 0.58f, 0.88f, 0.68f, 0.95f, 0.72f))
            }
        }
        item {
            GlassCard {
                Text(text = "Streak Tracker", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(18.dp))
                WeekDots()
            }
        }
        item {
            GlassCard(
                borderColor = Success.copy(alpha = 0.34f),
                modifier = Modifier.drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Success.copy(alpha = 0.16f), Color.Transparent)),
                        radius = size.width * 0.58f,
                        center = Offset(size.width * 0.85f, 0f),
                    )
                },
            ) {
                Text(text = "Momentum", color = Success, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "You are 85% more productive this week 🔥",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Keep your focus windows short, intentional, and protected.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun RingMetric(label: String, progress: Float, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.height(210.dp), borderColor = color.copy(alpha = 0.34f)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(120.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.08f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(color, Cyan, color)),
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = value, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(text = label, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun NeonBarChart(values: List<Float>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        values.forEachIndexed { index, value ->
            val color = if (index == 5) Cyan else Purple
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height((132 * value).dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0.18f))))
                        .drawBehind {
                            drawCircle(color.copy(alpha = 0.22f), radius = size.width * 1.3f)
                        },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = listOf("M", "T", "W", "T", "F", "S", "S")[index],
                    color = TextSecondary,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun WeekDots() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { index, day ->
            val active = index != 2
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(if (active) 30.dp else 22.dp)
                        .clip(CircleShape)
                        .background(if (active) Cyan.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                        .border(
                            1.dp,
                            if (active) Cyan.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.11f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (active) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Cyan),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = day, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    var darkMode by remember { mutableStateOf(true) }
    var sound by remember { mutableStateOf(true) }
    var repeat by remember { mutableStateOf(true) }
    var battery by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                title = "Settings",
                subtitle = "Keep Mobius quiet, focused, and always reliable.",
            )
        }
        item {
            SettingsToggle("Dark mode", "Default system-grade charcoal interface", darkMode) { darkMode = it }
        }
        item {
            SettingsToggle("Notification sound", "Use premium alert tones for reminders", sound) { sound = it }
        }
        item {
            SettingsAction("Custom sound picker", "Upload a precise sound for priority tasks", "Select")
        }
        item {
            SettingsToggle("Battery optimization warning", "Show reliability alerts for restricted background use", battery) { battery = it }
        }
        item {
            SettingsToggle("Repeat task settings", "Keep rituals active across your weekly system", repeat) { repeat = it }
        }
        item {
            GlassCard(borderColor = Warning.copy(alpha = 0.32f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Warning.copy(alpha = 0.13f))
                            .border(1.dp, Warning.copy(alpha = 0.42f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "!", color = Warning, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Battery Optimization", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Allow unrestricted reminders for time-critical notifications.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun SettingsToggle(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(5.dp))
                Text(text = subtitle, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Spacer(modifier = Modifier.width(18.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Charcoal,
                    checkedTrackColor = Cyan,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.10f),
                    uncheckedBorderColor = Color.White.copy(alpha = 0.14f),
                ),
            )
        }
    }
}

@Composable
private fun SettingsAction(title: String, subtitle: String, action: String) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(5.dp))
                Text(text = subtitle, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Spacer(modifier = Modifier.width(18.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Purple.copy(alpha = 0.13f))
                    .border(1.dp, Purple.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 11.dp),
            ) {
                Text(text = action, color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Pill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.34f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(text = text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    contentPadding: Dp = 18.dp,
    content: ColumnScopeContent,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Glass)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(borderColor, Color.White.copy(alpha = 0.05f), borderColor.copy(alpha = 0.34f)),
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .drawBehind {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.24f),
                    topLeft = Offset(0f, 10.dp.toPx()),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
                )
            }
            .padding(contentPadding),
        content = content,
    )
}

private typealias ColumnScopeContent = @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit

@Composable
private fun BottomNav(selectedScreen: Screen, onSelected: (Screen) -> Unit) {
    Surface(color = Color.Transparent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Glass)
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(28.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Screen.entries.forEach { screen ->
                BottomNavItem(
                    screen = screen,
                    selected = selectedScreen == screen,
                    onClick = { onSelected(screen) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(screen: Screen, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (selected) 1f else 0.58f, label = "navAlpha")
    val color = if (selected) Cyan else TextSecondary

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) Cyan.copy(alpha = 0.12f) else Color.Transparent)
            .border(
                1.dp,
                if (selected) Cyan.copy(alpha = 0.30f) else Color.Transparent,
                RoundedCornerShape(22.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = screen.symbol, color = color.copy(alpha = alpha), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = screen.label, color = color.copy(alpha = alpha), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}
