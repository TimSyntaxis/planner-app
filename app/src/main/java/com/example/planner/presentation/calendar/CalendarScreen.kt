package com.example.planner.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.domain.model.Task
import com.example.planner.utils.DateUtils
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onTaskClick: (Long) -> Unit,
    onCreateClick: () -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ежедневник") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(Icons.Default.Add, contentDescription = "Создать дело")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            CalendarWidget(
                selectedTimestamp = uiState.selectedDayTimestamp,
                onDaySelected = viewModel::onDaySelected
            )
            HorizontalDivider()
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                HourlyTaskList(
                    tasks = uiState.tasks,
                    dayTimestamp = uiState.selectedDayTimestamp,
                    onTaskClick = onTaskClick
                )
            }
        }
    }
}

@Composable
fun CalendarWidget(
    selectedTimestamp: Long,
    onDaySelected: (Long) -> Unit
) {
    val today = remember { Calendar.getInstance() }
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    val selectedCalendar = remember(selectedTimestamp) {
        Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                currentMonth = (currentMonth.clone() as Calendar).apply {
                    add(Calendar.MONTH, -1)
                }
            }) { Text("<") }

            Text(
                text = SimpleDateFormat("LLLL yyyy", Locale.getDefault())
                    .format(currentMonth.time)
                    .replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = {
                currentMonth = (currentMonth.clone() as Calendar).apply {
                    add(Calendar.MONTH, 1)
                }
            }) { Text(">") }
        }

        // Days of week header
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Days grid
        val days = getDaysInMonth(currentMonth)
        days.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { dayCalendar ->
                    val isSelected = dayCalendar != null &&
                            dayCalendar.get(Calendar.DAY_OF_YEAR) == selectedCalendar.get(Calendar.DAY_OF_YEAR) &&
                            dayCalendar.get(Calendar.YEAR) == selectedCalendar.get(Calendar.YEAR)
                    val isToday = dayCalendar != null &&
                            dayCalendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
                            dayCalendar.get(Calendar.YEAR) == today.get(Calendar.YEAR)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                    else -> androidx.compose.ui.graphics.Color.Transparent
                                }
                            )
                            .clickable(enabled = dayCalendar != null) {
                                dayCalendar?.let {
                                    onDaySelected(DateUtils.getStartOfDay(it.timeInMillis))
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayCalendar != null) {
                            Text(
                                text = dayCalendar.get(Calendar.DAY_OF_MONTH).toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
                repeat(7 - week.size) {
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }
    }
}

private fun getDaysInMonth(calendar: Calendar): List<Calendar?> {
    val result = mutableListOf<Calendar?>()
    val monthCal = calendar.clone() as Calendar
    monthCal.set(Calendar.DAY_OF_MONTH, 1)

    // Monday = 1 offset
    var firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 2
    if (firstDayOfWeek < 0) firstDayOfWeek = 6

    repeat(firstDayOfWeek) { result.add(null) }

    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..daysInMonth) {
        val dayCal = monthCal.clone() as Calendar
        dayCal.set(Calendar.DAY_OF_MONTH, day)
        result.add(dayCal)
    }
    return result
}

@Composable
fun HourlyTaskList(
    tasks: List<Task>,
    dayTimestamp: Long,
    onTaskClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(24) { hour ->
            HourRow(
                hour = hour,
                tasks = tasks.filter { task ->
                    DateUtils.getHourFromTimestamp(task.dateStart) == hour
                },
                onTaskClick = onTaskClick
            )
        }
    }
}

@Composable
fun HourRow(
    hour: Int,
    tasks: List<Task>,
    onTaskClick: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = "%02d:00".format(hour),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(48.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (tasks.isEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            } else {
                tasks.forEach { task ->
                    TaskBlock(task = task, onClick = { onTaskClick(task.id) })
                }
            }
        }
    }
}

@Composable
fun TaskBlock(task: Task, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = task.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${DateUtils.formatTime(task.dateStart)} - ${DateUtils.formatTime(task.dateFinish)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}