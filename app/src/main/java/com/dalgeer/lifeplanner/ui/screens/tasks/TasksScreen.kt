package com.dalgeer.lifeplanner.ui.screens.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dalgeer.lifeplanner.data.model.*
import com.dalgeer.lifeplanner.presentation.uiState.UiState
import com.dalgeer.lifeplanner.presentation.viewmodel.TaskViewModel
import com.dalgeer.lifeplanner.ui.common.CustomDatePickerDialog
import com.dalgeer.lifeplanner.ui.theme.*
import com.dalgeer.lifeplanner.util.AlarmScheduler
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Palette tailored to match the redesigned Tasks screen
private val TaskPurpleStart = Color(0xFF8B2EFF)
private val TaskPurpleEnd = Color(0xFF5608D6)
private val TaskPurpleAccentLight = Color(0xFF651FFF)
private val TaskPurpleTintLight = Color(0xFFF1ECFF)
private val TaskBorderLight = Color(0xFFEBE7F8)
private val TaskTealAccent = Color(0xFF00B686)
private val TaskTealTintLight = Color(0xFFE7FAF3)

@Composable
fun TasksScreen(
    highlightedTaskId: String? = null,
    initialFilterChip: String = "Today",
    expandCompleted: Boolean = false,
    viewModel: TaskViewModel = koinViewModel()
) {
    val normalizedInitialChip = remember(initialFilterChip) {
        when (initialFilterChip) {
            "Upcoming" -> "Upcoming"
            "All Tasks" -> "All Tasks"
            else -> "Today"
        }
    }

    var selectedFilterChip by remember(normalizedInitialChip) { mutableStateOf(normalizedInitialChip) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPriorityFilter by remember { mutableStateOf<TaskPriority?>(null) }
    var selectedDateFilter by remember { mutableStateOf<String?>(null) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }

    var showNewTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskModel?>(null) }
    var isUpcomingExpanded by remember { mutableStateOf(false) }
    var isCompletedExpanded by remember(expandCompleted, initialFilterChip) {
        mutableStateOf(expandCompleted || initialFilterChip == "Completed")
    }

    val todayFormatted = remember {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val screenBg = if (isDarkTheme) ScreenBackground else Color(0xFFFAF9FF)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else TaskPurpleAccentLight
    val subtleBorder = if (isDarkTheme) DividerColorDark else TaskBorderLight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Top Header: Title + Subtitle on left, Search & Filter buttons on right
            StaggeredFadeSlideIn(index = 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tasks",
                        fontFamily = PoppinsFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Organize, focus, and get things done.",
                        fontFamily = InterFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextGray
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search Icon Button
                    HeaderCircleIconButton(
                        icon = if (isSearchVisible) Icons.Default.Close else Icons.Rounded.Search,
                        contentDescription = "Search tasks",
                        iconTint = accentPurple,
                        isActive = isSearchVisible || searchQuery.isNotBlank(),
                        onClick = {
                            isSearchVisible = !isSearchVisible
                            if (!isSearchVisible) searchQuery = ""
                        }
                    )

                    // Filter / Tune Icon Button
                    Box {
                        HeaderCircleIconButton(
                            icon = Icons.Outlined.Tune,
                            contentDescription = "Filter tasks",
                            iconTint = accentPurple,
                            isActive = selectedPriorityFilter != null || selectedDateFilter != null,
                            onClick = { showFilterMenu = true }
                        )

                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false },
                            modifier = Modifier.background(CardSurface)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (selectedDateFilter != null) "Date: $selectedDateFilter" else "Filter by Date...",
                                        fontWeight = if (selectedDateFilter != null) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedDateFilter != null) accentPurple else TextDark
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = accentPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showFilterMenu = false
                                    showDatePickerDialog = true
                                }
                            )

                            if (selectedDateFilter != null || selectedPriorityFilter != null) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Clear All Filters",
                                            fontWeight = FontWeight.Medium,
                                            color = ErrorRed
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = null,
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        selectedDateFilter = null
                                        selectedPriorityFilter = null
                                        showFilterMenu = false
                                    }
                                )
                            }

                            HorizontalDivider(color = subtleBorder)

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "All Priorities",
                                        fontWeight = if (selectedPriorityFilter == null) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedPriorityFilter == null) accentPurple else TextDark
                                    )
                                },
                                onClick = {
                                    selectedPriorityFilter = null
                                    showFilterMenu = false
                                }
                            )
                            TaskPriority.entries.forEach { priority ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${priority.name} Priority",
                                            fontWeight = if (selectedPriorityFilter == priority) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedPriorityFilter == priority) accentPurple else TextDark
                                        )
                                    },
                                    onClick = {
                                        selectedPriorityFilter = priority
                                        showFilterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            }

            // Expandable Search Bar (hidden by default to match clean mockup)
            AnimatedVisibility(
                visible = isSearchVisible,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    placeholder = { Text("Search tasks...", color = TextGray, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = accentPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = TextGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = accentPurple,
                        unfocusedBorderColor = subtleBorder,
                        cursorColor = TextDark,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    )
                )
            }

            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accentPurple)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = ErrorRed)
                    }
                }
                is UiState.Success -> {
                    val dayKeyFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

                    fun normalizeDateKey(rawDate: String): String? {
                        val millis = AlarmScheduler.parseDateTimeToMillis(rawDate, "12:00 PM") ?: return null
                        return dayKeyFormat.format(Date(millis))
                    }

                    val selectedDateKey = remember(selectedDateFilter) {
                        selectedDateFilter?.let { normalizeDateKey(it) }
                    }

                    val filteredTasks = state.data.filter { task ->
                        val matchesQuery = searchQuery.isBlank() ||
                            task.title.contains(searchQuery, ignoreCase = true) ||
                            task.notes.contains(searchQuery, ignoreCase = true) ||
                            task.category.name.contains(searchQuery, ignoreCase = true)
                        val matchesPriority = selectedPriorityFilter == null || task.priority == selectedPriorityFilter
                        val matchesDate = if (selectedDateFilter == null) {
                            true
                        } else {
                            val taskDateKey = normalizeDateKey(task.date)
                            (selectedDateKey != null && taskDateKey == selectedDateKey) ||
                                task.date.contains(selectedDateFilter!!, ignoreCase = true)
                        }
                        matchesQuery && matchesPriority && matchesDate
                    }

                    fun isTodayTask(task: TaskModel): Boolean {
                        val d = task.date.trim()
                        return d.equals("Today", ignoreCase = true) ||
                            d.startsWith("Today", ignoreCase = true) ||
                            d.contains(todayFormatted, ignoreCase = true)
                    }

                    val overdueTasks = filteredTasks.filter { it.isOverdue() }
                    val nonOverdueTasks = filteredTasks.filter { !it.isOverdue() }
                    val todayPendingTasks = if (selectedDateFilter != null) {
                        nonOverdueTasks.filter { it.status != TaskStatus.Completed }
                    } else {
                        nonOverdueTasks.filter { it.status != TaskStatus.Completed && isTodayTask(it) }
                    }
                    val upcomingTasks = nonOverdueTasks.filter {
                        it.status != TaskStatus.Completed && !isTodayTask(it)
                    }
                    val completedTasks = filteredTasks.filter { it.status == TaskStatus.Completed }

                    // Progress stats for Today (or Selected Date)
                    val progressTasksScope = if (selectedDateFilter != null) {
                        filteredTasks
                    } else {
                        filteredTasks.filter { isTodayTask(it) }
                    }
                    val todayCompletedCount = progressTasksScope.count { it.status == TaskStatus.Completed }
                    val todayTotalCount = progressTasksScope.size

                    // 3 Filter Pills Row: Today | Upcoming | All Tasks
                    // Give active pill wider weight so its circular count badge is always crisp and unclipped
                    val todayWeight = if (selectedFilterChip == "Today") 1.16f else 0.90f
                    val upcomingWeight = if (selectedFilterChip == "Upcoming") 1.24f else 0.96f
                    val allTasksWeight = if (selectedFilterChip == "All Tasks") 1.24f else 0.96f

                    StaggeredFadeSlideIn(index = 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TaskFilterPill(
                                label = "Today",
                                icon = Icons.Outlined.CalendarToday,
                                badgeCount = if (selectedDateFilter == null && selectedFilterChip == "Today") todayPendingTasks.size else null,
                                isSelected = selectedDateFilter == null && selectedFilterChip == "Today",
                                onClick = {
                                    selectedDateFilter = null
                                    selectedFilterChip = "Today"
                                },
                                modifier = Modifier.weight(todayWeight)
                            )
                            TaskFilterPill(
                                label = "Upcoming",
                                icon = Icons.Outlined.CalendarToday,
                                badgeCount = if (selectedDateFilter == null && selectedFilterChip == "Upcoming") upcomingTasks.size else null,
                                isSelected = selectedDateFilter == null && selectedFilterChip == "Upcoming",
                                onClick = {
                                    selectedDateFilter = null
                                    selectedFilterChip = "Upcoming"
                                },
                                modifier = Modifier.weight(upcomingWeight)
                            )
                            TaskFilterPill(
                                label = "All Tasks",
                                icon = Icons.Outlined.Layers,
                                badgeCount = if (selectedDateFilter == null && selectedFilterChip == "All Tasks") filteredTasks.size else null,
                                isSelected = selectedDateFilter == null && selectedFilterChip == "All Tasks",
                                onClick = {
                                    selectedDateFilter = null
                                    selectedFilterChip = "All Tasks"
                                },
                                modifier = Modifier.weight(allTasksWeight)
                            )
                        }
                    }

                    // Active Date / Priority Filter Indicator Chips
                    if (selectedDateFilter != null || selectedPriorityFilter != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            selectedDateFilter?.let { activeDate ->
                                ActiveFilterChip(
                                    icon = Icons.Outlined.CalendarMonth,
                                    label = activeDate,
                                    accentColor = accentPurple,
                                    onClear = { selectedDateFilter = null }
                                )
                            }
                            selectedPriorityFilter?.let { activePriority ->
                                ActiveFilterChip(
                                    icon = Icons.Outlined.Flag,
                                    label = "${activePriority.name} Priority",
                                    accentColor = accentPurple,
                                    onClear = { selectedPriorityFilter = null }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Scrollable Content
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        val activeViewMode = if (selectedDateFilter != null) "DateFilter" else selectedFilterChip
                        when (activeViewMode) {
                            "DateFilter" -> {
                                // Progress Card for Selected Date
                                item(key = "selected_date_progress_card") {
                                    TodayProgressHeroCard(
                                        completedCount = todayCompletedCount,
                                        totalCount = todayTotalCount,
                                        dateLabel = selectedDateFilter
                                    )
                                }

                                val pendingForSelectedDate = filteredTasks.filter { it.status != TaskStatus.Completed }

                                item(key = "selected_date_header") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tasks on $selectedDateFilter (${pendingForSelectedDate.size})",
                                        fontFamily = PoppinsFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }

                                if (pendingForSelectedDate.isEmpty()) {
                                    item(key = "empty_selected_date") {
                                        EmptyTasksCard(
                                            message = "No pending tasks on $selectedDateFilter."
                                        )
                                    }
                                } else {
                                    items(pendingForSelectedDate, key = { "date_${it.id}" }) { task ->
                                        RedesignedTaskCard(
                                            task = task,
                                            onToggle = { viewModel.toggleTaskStatus(task.id) },
                                            onEdit = { editingTask = task },
                                            onDelete = { viewModel.deleteTask(task.id) },
                                            isHighlighted = task.id == highlightedTaskId,
                                            isOverdueStyle = task.isOverdue()
                                        )
                                    }
                                }

                                if (completedTasks.isNotEmpty()) {
                                    item(key = "date_completed_divider") {
                                        HorizontalDivider(color = subtleBorder, thickness = 1.dp)
                                    }
                                    item(key = "date_completed_header") {
                                        CollapsibleTaskSectionHeader(
                                            icon = Icons.Outlined.CheckCircle,
                                            iconTint = TaskTealAccent,
                                            title = "Completed on $selectedDateFilter (${completedTasks.size})",
                                            isExpanded = isCompletedExpanded,
                                            onClick = { isCompletedExpanded = !isCompletedExpanded }
                                        )
                                    }
                                    if (isCompletedExpanded) {
                                        items(completedTasks, key = { "date_comp_${it.id}" }) { task ->
                                            RedesignedTaskCard(
                                                task = task,
                                                onToggle = { viewModel.toggleTaskStatus(task.id) },
                                                onEdit = { editingTask = task },
                                                onDelete = { viewModel.deleteTask(task.id) },
                                                isHighlighted = task.id == highlightedTaskId
                                            )
                                        }
                                    }
                                }
                            }

                            "Today" -> {
                                // Today's Progress Hero Card
                                item(key = "today_progress_card") {
                                    StaggeredFadeSlideIn(index = 2) {
                                        TodayProgressHeroCard(
                                            completedCount = todayCompletedCount,
                                            totalCount = todayTotalCount,
                                            dateLabel = selectedDateFilter
                                        )
                                    }
                                }

                                // Overdue Section (only shown if overdue tasks exist)
                                if (overdueTasks.isNotEmpty()) {
                                    item(key = "overdue_header") {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Overdue (${overdueTasks.size})",
                                            fontFamily = PoppinsFamily,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ErrorRed
                                        )
                                    }

                                    items(overdueTasks, key = { "overdue_${it.id}" }) { task ->
                                        RedesignedTaskCard(
                                            task = task,
                                            onToggle = { viewModel.toggleTaskStatus(task.id) },
                                            onEdit = { editingTask = task },
                                            onDelete = { viewModel.deleteTask(task.id) },
                                            isHighlighted = task.id == highlightedTaskId,
                                            isOverdueStyle = true
                                        )
                                    }
                                }

                                // Today's Tasks Section Header
                                item(key = "today_tasks_header") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (selectedDateFilter != null) {
                                            "Tasks on $selectedDateFilter (${todayPendingTasks.size})"
                                        } else {
                                            "Today's Tasks (${todayPendingTasks.size})"
                                        },
                                        fontFamily = PoppinsFamily,
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }

                                if (todayPendingTasks.isEmpty()) {
                                    item(key = "empty_today") {
                                        EmptyTasksCard(
                                            message = "No tasks left for today. Tap + to add one!"
                                        )
                                    }
                                } else {
                                    items(todayPendingTasks, key = { it.id }) { task ->
                                        Box(modifier = Modifier.animateItem()) {
                                            RedesignedTaskCard(
                                                task = task,
                                                onToggle = { viewModel.toggleTaskStatus(task.id) },
                                                onEdit = { editingTask = task },
                                                onDelete = { viewModel.deleteTask(task.id) },
                                                isHighlighted = task.id == highlightedTaskId
                                            )
                                        }
                                    }
                                }

                                // Collapsible Upcoming Tasks Section
                                item(key = "upcoming_collapsible_header") {
                                    Column(modifier = Modifier.padding(top = 6.dp)) {
                                        CollapsibleTaskSectionHeader(
                                            icon = Icons.Outlined.CalendarToday,
                                            iconTint = accentPurple,
                                            title = "Upcoming Tasks (${upcomingTasks.size})",
                                            isExpanded = isUpcomingExpanded,
                                            onClick = { isUpcomingExpanded = !isUpcomingExpanded }
                                        )
                                    }
                                }

                                if (isUpcomingExpanded) {
                                    if (upcomingTasks.isEmpty()) {
                                        item(key = "empty_upcoming_inline") {
                                            Text(
                                                text = "No upcoming tasks scheduled",
                                                fontSize = 13.sp,
                                                color = TextGray,
                                                modifier = Modifier.padding(start = 34.dp, bottom = 4.dp)
                                            )
                                        }
                                    } else {
                                        items(upcomingTasks, key = { "up_${it.id}" }) { task ->
                                            RedesignedTaskCard(
                                                task = task,
                                                onToggle = { viewModel.toggleTaskStatus(task.id) },
                                                onEdit = { editingTask = task },
                                                onDelete = { viewModel.deleteTask(task.id) },
                                                isHighlighted = task.id == highlightedTaskId
                                            )
                                        }
                                    }
                                }

                                // Subtle Divider between Upcoming Tasks and Completed Tasks
                                item(key = "sections_divider") {
                                    HorizontalDivider(
                                        color = subtleBorder,
                                        thickness = 1.dp
                                    )
                                }

                                // Collapsible Completed Tasks Section
                                item(key = "completed_collapsible_header") {
                                    CollapsibleTaskSectionHeader(
                                        icon = Icons.Outlined.CheckCircle,
                                        iconTint = TaskTealAccent,
                                        title = "Completed Tasks (${completedTasks.size})",
                                        isExpanded = isCompletedExpanded,
                                        onClick = { isCompletedExpanded = !isCompletedExpanded }
                                    )
                                }

                                if (isCompletedExpanded) {
                                    if (completedTasks.isEmpty()) {
                                        item(key = "empty_completed_inline") {
                                            Text(
                                                text = "No completed tasks yet",
                                                fontSize = 13.sp,
                                                color = TextGray,
                                                modifier = Modifier.padding(start = 34.dp, bottom = 4.dp)
                                            )
                                        }
                                    } else {
                                        items(completedTasks, key = { "comp_${it.id}" }) { task ->
                                            RedesignedTaskCard(
                                                task = task,
                                                onToggle = { viewModel.toggleTaskStatus(task.id) },
                                                onEdit = { editingTask = task },
                                                onDelete = { viewModel.deleteTask(task.id) },
                                                isHighlighted = task.id == highlightedTaskId
                                            )
                                        }
                                    }
                                }
                            }

                            "Upcoming" -> {
                                item(key = "upcoming_tab_header") {
                                    Text(
                                        text = "Upcoming Tasks (${upcomingTasks.size})",
                                        fontFamily = PoppinsFamily,
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }

                                if (upcomingTasks.isEmpty()) {
                                    item(key = "empty_upcoming_tab") {
                                        EmptyTasksCard(
                                            message = "No upcoming tasks yet. Schedule one for tomorrow or later!"
                                        )
                                    }
                                } else {
                                    items(upcomingTasks, key = { "tab_up_${it.id}" }) { task ->
                                        RedesignedTaskCard(
                                            task = task,
                                            onToggle = { viewModel.toggleTaskStatus(task.id) },
                                            onEdit = { editingTask = task },
                                            onDelete = { viewModel.deleteTask(task.id) },
                                            isHighlighted = task.id == highlightedTaskId
                                        )
                                    }
                                }
                            }

                            else -> {
                                item(key = "all_tab_header") {
                                    Text(
                                        text = "All Tasks (${filteredTasks.size})",
                                        fontFamily = PoppinsFamily,
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }

                                if (filteredTasks.isEmpty()) {
                                    item(key = "empty_all_tab") {
                                        EmptyTasksCard(
                                            message = "No tasks found. Tap + to create your first task!"
                                        )
                                    }
                                } else {
                                    items(filteredTasks, key = { "all_${it.id}" }) { task ->
                                        RedesignedTaskCard(
                                            task = task,
                                            onToggle = { viewModel.toggleTaskStatus(task.id) },
                                            onEdit = { editingTask = task },
                                            onDelete = { viewModel.deleteTask(task.id) },
                                            isHighlighted = task.id == highlightedTaskId,
                                            isOverdueStyle = task.isOverdue()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Circular Purple Gradient Floating Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 22.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .pressScaleClickable(pressedScale = 0.90f) { showNewTaskSheet = true }
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = TaskPurpleEnd.copy(alpha = 0.45f),
                        spotColor = TaskPurpleEnd.copy(alpha = 0.5f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(TaskPurpleStart, TaskPurpleEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Task",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        if (showNewTaskSheet) {
            NewTaskBottomSheet(
                onDismiss = { showNewTaskSheet = false },
                onSave = { task ->
                    viewModel.addTask(task)
                    showNewTaskSheet = false
                }
            )
        }

        editingTask?.let { taskToEdit ->
            NewTaskBottomSheet(
                existingTask = taskToEdit,
                onDismiss = { editingTask = null },
                onSave = { updatedTask ->
                    viewModel.addTask(updatedTask)
                    editingTask = null
                }
            )
        }

        if (showDatePickerDialog) {
            CustomDatePickerDialog(
                initialDate = selectedDateFilter ?: "Today",
                onDateSelected = { chosenDate ->
                    selectedDateFilter = chosenDate
                    showDatePickerDialog = false
                },
                onDismiss = { showDatePickerDialog = false }
            )
        }
    }
}

@Composable
private fun HeaderCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    iconTint: Color,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    val borderColor = if (isActive) {
        iconTint.copy(alpha = 0.45f)
    } else if (isDarkTheme) {
        DividerColorDark
    } else {
        TaskBorderLight
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 4.dp,
                shape = CircleShape,
                ambientColor = TaskPurpleEnd.copy(alpha = 0.12f),
                spotColor = TaskPurpleEnd.copy(alpha = 0.14f)
            )
            .clip(CircleShape)
            .background(if (isActive) (if (isDarkTheme) PrimaryContainerDark else TaskPurpleTintLight) else CardSurface)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun TaskFilterPill(
    label: String,
    icon: ImageVector,
    badgeCount: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else TaskPurpleAccentLight
    val pillShape = RoundedCornerShape(50)

    val backgroundModifier = if (isSelected) {
        Modifier
            .shadow(
                elevation = 8.dp,
                shape = pillShape,
                ambientColor = TaskPurpleEnd.copy(alpha = 0.35f),
                spotColor = TaskPurpleEnd.copy(alpha = 0.4f)
            )
            .clip(pillShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(TaskPurpleStart, TaskPurpleEnd)
                )
            )
    } else {
        Modifier
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 4.dp,
                shape = pillShape,
                ambientColor = TaskPurpleEnd.copy(alpha = 0.08f),
                spotColor = TaskPurpleEnd.copy(alpha = 0.1f)
            )
            .clip(pillShape)
            .background(CardSurface)
            .border(
                width = 1.dp,
                color = if (isDarkTheme) DividerColorDark else TaskBorderLight,
                shape = pillShape
            )
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .then(backgroundModifier)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else accentPurple,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color.White else TextDark,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TaskPurpleEnd,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClear: () -> Unit
) {
    Surface(
        color = if (isDarkTheme) PrimaryContainerDark else TaskPurpleTintLight,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .clickable { onClear() }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear filter",
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun TodayProgressHeroCard(
    completedCount: Int,
    totalCount: Int,
    dateLabel: String? = null
) {
    val rawProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "todayProgressAnim"
    )
    val percent = (rawProgress * 100).toInt()
    val trackColor = if (isDarkTheme) DividerColorDark else Color(0xFFE7E2F6)
    val dividerColor = if (isDarkTheme) DividerColorDark else Color(0xFFEEEAF8)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 4.dp else 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = TaskPurpleEnd.copy(alpha = 0.12f),
                spotColor = TaskPurpleEnd.copy(alpha = 0.15f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(0.5.dp, if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Circular Progress Gauge
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 7.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(inset, inset)

                    // Base track (at 0% only the empty track is shown)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    if (animatedProgress > 0f) {
                        drawArc(
                            brush = Brush.verticalGradient(
                                colors = listOf(TaskPurpleEnd, TaskPurpleStart)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$percent%",
                        fontFamily = PoppinsFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "$completedCount/$totalCount",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Vertical hairline divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(54.dp)
                    .background(dividerColor)
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Middle Title, Subtitle, and Linear Progress Bar
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (dateLabel != null) "Selected Date Progress" else "Today's Progress",
                    fontFamily = PoppinsFamily,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (dateLabel != null) {
                        "$totalCount task${if (totalCount != 1) "s" else ""} on $dateLabel"
                    } else {
                        "$totalCount task${if (totalCount != 1) "s" else ""} for today"
                    },
                    fontFamily = InterFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Linear Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                ) {
                    if (animatedProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(TaskPurpleStart, TaskPurpleEnd)
                                    )
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right Illustrated Checklist Clipboard Graphic
            ChecklistClipboardIllustration(modifier = Modifier.size(62.dp))
        }
    }
}

@Composable
private fun ChecklistClipboardIllustration(modifier: Modifier = Modifier) {
    val boardFill = if (isDarkTheme) Color(0xFF282046) else Color(0xFFF4F0FF)
    val boardOutline = if (isDarkTheme) Color(0xFFA78BFA) else Color(0xFFB388FF)
    val lineColor = if (isDarkTheme) Color(0xFF7E74A6) else Color(0xFFB8B0D8)
    val checkPurple = if (isDarkTheme) PrimaryPurpleDark else Color(0xFF6A28F0)
    val badgeBorder = if (isDarkTheme) CardSurface else Color.White

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Clipboard body
        val boardLeft = w * 0.08f
        val boardTop = h * 0.14f
        val boardW = w * 0.68f
        val boardH = h * 0.74f
        val corner = CornerRadius(w * 0.10f, w * 0.10f)

        drawRoundRect(
            color = boardFill,
            topLeft = Offset(boardLeft, boardTop),
            size = Size(boardW, boardH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = boardOutline,
            topLeft = Offset(boardLeft, boardTop),
            size = Size(boardW, boardH),
            cornerRadius = corner,
            style = Stroke(width = w * 0.055f)
        )

        // Top clip pill
        val clipW = w * 0.34f
        val clipH = h * 0.14f
        val clipLeft = boardLeft + (boardW - clipW) / 2f
        val clipTop = h * 0.07f
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFA78BFA), Color(0xFF7C3AED))),
            topLeft = Offset(clipLeft, clipTop),
            size = Size(clipW, clipH),
            cornerRadius = CornerRadius(clipH / 2f, clipH / 2f)
        )

        // Small clip notch
        drawCircle(
            color = boardOutline,
            radius = w * 0.06f,
            center = Offset(boardLeft + boardW / 2f, clipTop)
        )

        // Two checklist rows inside the clipboard
        val rowYs = listOf(boardTop + boardH * 0.38f, boardTop + boardH * 0.65f)
        rowYs.forEach { cy ->
            val circleCenter = Offset(boardLeft + boardW * 0.25f, cy)
            val r = w * 0.075f
            drawCircle(color = checkPurple, radius = r, center = circleCenter)

            val miniCheck = Path().apply {
                moveTo(circleCenter.x - r * 0.45f, circleCenter.y + r * 0.05f)
                lineTo(circleCenter.x - r * 0.1f, circleCenter.y + r * 0.38f)
                lineTo(circleCenter.x + r * 0.48f, circleCenter.y - r * 0.32f)
            }
            drawPath(
                path = miniCheck,
                color = Color.White,
                style = Stroke(width = w * 0.028f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Line bar to the right of mini check
            drawLine(
                color = lineColor,
                start = Offset(boardLeft + boardW * 0.42f, cy),
                end = Offset(boardLeft + boardW * 0.80f, cy),
                strokeWidth = w * 0.048f,
                cap = StrokeCap.Round
            )
        }

        // Bottom-right overlapping circular purple check badge
        val badgeRadius = w * 0.23f
        val badgeCenter = Offset(w * 0.75f, h * 0.74f)

        // White outer halo ring
        drawCircle(
            color = badgeBorder,
            radius = badgeRadius + w * 0.04f,
            center = badgeCenter
        )

        // Gradient badge fill
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(TaskPurpleStart, TaskPurpleEnd),
                start = Offset(badgeCenter.x - badgeRadius, badgeCenter.y - badgeRadius),
                end = Offset(badgeCenter.x + badgeRadius, badgeCenter.y + badgeRadius)
            ),
            radius = badgeRadius,
            center = badgeCenter
        )

        // Crisp white checkmark inside badge
        val checkPath = Path().apply {
            moveTo(badgeCenter.x - badgeRadius * 0.42f, badgeCenter.y + badgeRadius * 0.02f)
            lineTo(badgeCenter.x - badgeRadius * 0.10f, badgeCenter.y + badgeRadius * 0.34f)
            lineTo(badgeCenter.x + badgeRadius * 0.45f, badgeCenter.y - badgeRadius * 0.30f)
        }
        drawPath(
            path = checkPath,
            color = Color.White,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun RedesignedTaskCard(
    task: TaskModel,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isHighlighted: Boolean = false,
    isOverdueStyle: Boolean = false
) {
    val isCompleted = task.status == TaskStatus.Completed
    var showOverflowMenu by remember { mutableStateOf(false) }

    val style = task.category.toCardVisualStyle(isDarkTheme)
    val accentBarColor = if (isOverdueStyle) ErrorRed else style.accentColor
    val dividerColor = if (isDarkTheme) DividerColorDark else Color(0xFFF0EDF7)
    val cardBg = when {
        isHighlighted -> if (isDarkTheme) PrimaryContainerDark else Color(0xFFF5F1FF)
        isOverdueStyle -> if (isDarkTheme) Color(0xFF2C161D) else Color(0xFFFFF5F5)
        else -> CardSurface
    }
    val cardBorderColor = when {
        isHighlighted -> TaskPurpleAccentLight
        isOverdueStyle -> if (isDarkTheme) Color(0xFF5A2332) else Color(0xFFFFD0D0)
        else -> if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA)
    }

    val priorityColors = when (task.priority) {
        TaskPriority.High -> Triple(
            if (isDarkTheme) Color(0xFF3A1D24) else Color(0xFFFDECEC),
            Color(0xFFEF4444),
            if (isDarkTheme) Color(0xFFFF7B7B) else Color(0xFFD92D20)
        )
        TaskPriority.Medium -> Triple(
            if (isDarkTheme) Color(0xFF3A2D14) else Color(0xFFFFF3D1),
            Color(0xFFF59E0B),
            if (isDarkTheme) Color(0xFFFFC14D) else Color(0xFFD97706)
        )
        TaskPriority.Low -> Triple(
            if (isDarkTheme) Color(0xFF14322A) else Color(0xFFE7FAF3),
            Color(0xFF10B981),
            if (isDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
        )
    }

    val timePillBg = if (isDarkTheme) PrimaryContainerDark else TaskPurpleTintLight
    val timePillTint = if (isDarkTheme) PrimaryPurpleDark else Color(0xFF5818D8)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 3.dp else 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = TaskPurpleEnd.copy(alpha = 0.10f),
                spotColor = TaskPurpleEnd.copy(alpha = 0.13f)
            )
            .clickable { onEdit() },
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(if (isHighlighted) 1.5.dp else 0.75.dp, cardBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Curved Category Accent Bar
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentBarColor)
            )

            // Main Card Body
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 2.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Custom Clean Rounded Checkbox
                Box(
                    modifier = Modifier
                        .size(21.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isCompleted) TaskTealAccent else Color.Transparent
                        )
                        .border(
                            width = if (isCompleted) 0.dp else 1.7.dp,
                            color = if (isCompleted) Color.Transparent else (if (isDarkTheme) TextGray else Color(0xFF6B7280)),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Category Soft Square Icon Box (compact to give task title maximum room)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(style.iconBoxBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = style.boxIcon,
                        contentDescription = null,
                        tint = style.boxIconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(9.dp))

                // Title & Category Label (generous width + up to 3 lines so full task title displays cleanly)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        fontFamily = PoppinsFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        color = if (isCompleted) TextGray else TextDark,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = style.miniIcon,
                            contentDescription = null,
                            tint = style.miniIconTint,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = task.category.name,
                            fontFamily = InterFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle Vertical Hairline Divider
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(1.dp)
                        .height(48.dp)
                        .background(dividerColor)
                )

                // Time & Priority Pills Column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Time Pill
                    Surface(
                        color = timePillBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = timePillTint,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = task.time,
                                fontFamily = InterFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = timePillTint,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    // Priority Pill with Colored Dot
                    Surface(
                        color = priorityColors.first,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.5.dp)
                                    .clip(CircleShape)
                                    .background(priorityColors.second)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = task.priority.name,
                                fontFamily = InterFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = priorityColors.third,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // 3-Dot Overflow Menu
                Box {
                    IconButton(
                        onClick = { showOverflowMenu = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Task Options",
                            tint = TextGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        modifier = Modifier.background(CardSurface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Task", color = TextDark, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = if (isDarkTheme) PrimaryPurpleDark else TaskPurpleAccentLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isCompleted) "Mark as Pending" else "Mark as Completed",
                                    color = TextDark,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = TaskTealAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onToggle()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Task", color = ErrorRed, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = ErrorRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleTaskSectionHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "chevronRotation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = TextGray,
            modifier = Modifier
                .size(22.dp)
                .rotate(chevronRotation)
        )
    }
}

@Composable
private fun EmptyTasksCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (isDarkTheme) DividerColorDark else TaskBorderLight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 26.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                fontFamily = InterFamily,
                fontSize = 13.sp,
                color = TextGray
            )
        }
    }
}

private data class TaskCardVisualStyle(
    val accentColor: Color,
    val iconBoxBg: Color,
    val boxIcon: ImageVector,
    val boxIconTint: Color,
    val miniIcon: ImageVector,
    val miniIconTint: Color
)

private fun TaskCategory.toCardVisualStyle(isDark: Boolean): TaskCardVisualStyle = when (this) {
    TaskCategory.Work -> TaskCardVisualStyle(
        accentColor = if (isDark) PrimaryPurpleDark else Color(0xFF7B2FFF),
        iconBoxBg = if (isDark) Color(0xFF282046) else TaskPurpleTintLight,
        boxIcon = Icons.Outlined.WorkOutline,
        boxIconTint = if (isDark) PrimaryPurpleDark else TaskPurpleAccentLight,
        miniIcon = Icons.Filled.Work,
        miniIconTint = if (isDark) Color(0xFF8B9DF8) else Color(0xFF4252A8)
    )
    TaskCategory.Health -> TaskCardVisualStyle(
        accentColor = TaskTealAccent,
        iconBoxBg = if (isDark) Color(0xFF14312A) else TaskTealTintLight,
        boxIcon = Icons.Outlined.FavoriteBorder,
        boxIconTint = if (isDark) Color(0xFF2EE6B0) else Color(0xFF00A878),
        miniIcon = Icons.Filled.Favorite,
        miniIconTint = if (isDark) Color(0xFF9CA3AF) else Color(0xFF4B5563)
    )
    TaskCategory.Personal -> TaskCardVisualStyle(
        accentColor = Color(0xFFEC4899),
        iconBoxBg = if (isDark) Color(0xFF331B2A) else Color(0xFFFCE7F3),
        boxIcon = Icons.Outlined.Person,
        boxIconTint = if (isDark) Color(0xFFF472B6) else Color(0xFFDB2777),
        miniIcon = Icons.Filled.Person,
        miniIconTint = if (isDark) Color(0xFFF472B6) else Color(0xFFBE185D)
    )
    TaskCategory.Utilities -> TaskCardVisualStyle(
        accentColor = Color(0xFFF59E0B),
        iconBoxBg = if (isDark) Color(0xFF332712) else Color(0xFFFFF4DC),
        boxIcon = Icons.Outlined.Bolt,
        boxIconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
        miniIcon = Icons.Filled.FlashOn,
        miniIconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    )
    TaskCategory.Finance -> TaskCardVisualStyle(
        accentColor = Color(0xFF10B981),
        iconBoxBg = if (isDark) Color(0xFF163022) else Color(0xFFE8F7EE),
        boxIcon = Icons.Outlined.AccountBalanceWallet,
        boxIconTint = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
        miniIcon = Icons.Filled.AccountBalanceWallet,
        miniIconTint = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    )
    TaskCategory.Shopping -> TaskCardVisualStyle(
        accentColor = Color(0xFF8D6E63),
        iconBoxBg = if (isDark) Color(0xFF2E2420) else Color(0xFFEFEBE9),
        boxIcon = Icons.Outlined.ShoppingCart,
        boxIconTint = if (isDark) Color(0xFFBCAAA4) else Color(0xFF5D4037),
        miniIcon = Icons.Filled.ShoppingCart,
        miniIconTint = if (isDark) Color(0xFFBCAAA4) else Color(0xFF5D4037)
    )
    TaskCategory.General -> TaskCardVisualStyle(
        accentColor = Color(0xFF6366F1),
        iconBoxBg = if (isDark) Color(0xFF222738) else Color(0xFFEEF2FF),
        boxIcon = Icons.AutoMirrored.Outlined.Assignment,
        boxIconTint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
        miniIcon = Icons.AutoMirrored.Filled.Assignment,
        miniIconTint = if (isDark) Color(0xFF818CF8) else Color(0xFF4338CA)
    )
}
