package com.dalgeer.lifeplanner.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dalgeer.lifeplanner.data.model.TaskStatus
import com.dalgeer.lifeplanner.data.model.isOverdue
import com.dalgeer.lifeplanner.data.preferences.AppPreferences
import com.dalgeer.lifeplanner.navigation.NavTab
import com.dalgeer.lifeplanner.presentation.uiState.UiState
import com.dalgeer.lifeplanner.presentation.viewmodel.GoalViewModel
import com.dalgeer.lifeplanner.presentation.viewmodel.RoutineViewModel
import com.dalgeer.lifeplanner.presentation.viewmodel.TaskViewModel
import com.dalgeer.lifeplanner.ui.screens.goals.NewGoalBottomSheet
import com.dalgeer.lifeplanner.ui.screens.profile.AVATAR_PRESETS
import com.dalgeer.lifeplanner.ui.screens.routines.NewRoutineBottomSheet
import com.dalgeer.lifeplanner.ui.screens.tasks.NewTaskBottomSheet
import com.dalgeer.lifeplanner.ui.theme.*
import org.koin.androidx.compose.koinViewModel
import java.util.Calendar

@Composable
fun HomeDashboard(
    onNavigateToProfile: () -> Unit = {},
    onNavigateToTask: (String) -> Unit = {},
    onNavigateToCompletedTasks: () -> Unit = {},
    onSelectTab: (NavTab) -> Unit = {},
    taskViewModel: TaskViewModel = koinViewModel(),
    routineViewModel: RoutineViewModel = koinViewModel(),
    goalViewModel: GoalViewModel = koinViewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AppPreferences.getRawUserName(context)
        AppPreferences.getUserAvatarIndex(context)
    }
    val rawUserName by AppPreferences.userNameState.collectAsStateWithLifecycle()
    val avatarIndex by AppPreferences.userAvatarIndexState.collectAsStateWithLifecycle()

    val displayName = remember(rawUserName) {
        val trimmed = rawUserName.trim()
        if (trimmed.isBlank() || trimmed.equals("User", ignoreCase = true)) "Welcome" else trimmed
    }
    val avatarStyle = AVATAR_PRESETS.getOrElse(avatarIndex) { AVATAR_PRESETS[0] }
    val initial = if (displayName.isNotBlank()) displayName.first().uppercase() else "W"

    val taskState by taskViewModel.uiState.collectAsStateWithLifecycle()
    val routineState by routineViewModel.uiState.collectAsStateWithLifecycle()
    val goalState by goalViewModel.uiState.collectAsStateWithLifecycle()

    val tasks = (taskState as? UiState.Success)?.data ?: emptyList()
    val routines = (routineState as? UiState.Success)?.data ?: emptyList()
    val goals = (goalState as? UiState.Success)?.data ?: emptyList()

    var showNewTaskSheet by remember { mutableStateOf(false) }
    var showNewRoutineSheet by remember { mutableStateOf(false) }
    var showNewGoalSheet by remember { mutableStateOf(false) }
    var showProgressSheet by remember { mutableStateOf(false) }

    val greetingText = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning,"
            in 12..16 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
    }

    val completedTasksCount = tasks.count { it.status == TaskStatus.Completed }
    val pendingTasksCount = tasks.count { it.status == TaskStatus.Pending }
    val overdueTasks = tasks.filter { it.isOverdue() }
    val maxStreak = routines.maxOfOrNull { it.streak } ?: 0
    val activeGoalsCount = goals.count { !it.isCompleted }

    // Sort Today's Plan so completed items sit cleanly at the top like the mockup, followed by pending items
    val planTasks = remember(tasks) {
        tasks.sortedBy { it.status != TaskStatus.Completed }
    }

    val screenBg = if (isDarkTheme) ScreenBackground else Color(0xFFFAF9FF)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else HomePurpleAccentLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .padding(horizontal = 16.dp)
    ) {
        // FIXED Top Greeting Header (Compact & Clean: Greeting + Name + Tagline + Profile Avatar)
        StaggeredFadeSlideIn(index = 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greetingText,
                        fontFamily = InterFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    Text(
                        text = displayName,
                        fontFamily = PoppinsFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "Stay consistent, stay productive.",
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextGray
                    )
                }

                // Right Header Profile Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .pressScaleClickable(pressedScale = 0.92f) { onNavigateToProfile() }
                        .clip(CircleShape)
                        .background(avatarStyle.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = avatarStyle.textColor
                    )
                }
            }
        }

        // SCROLLABLE Dashboard Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Daily Progress Hero Card
            StaggeredFadeSlideIn(index = 1) {
                DailyProgressHeroCard(
                    completedToday = completedTasksCount,
                    totalToday = tasks.size,
                    maxStreak = maxStreak,
                    totalTasks = tasks.size,
                    totalCompleted = completedTasksCount,
                    onClick = { showProgressSheet = true }
                )
            }

            // Optional Overdue Alert Card (only appears when tasks are actually overdue)
            if (overdueTasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                StaggeredFadeSlideIn(index = 2) {
                    OverdueTaskAlertCard(
                        overdueTasks = overdueTasks,
                        onViewClick = { onNavigateToTask(overdueTasks.first().id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Quick Actions Row (Add Task, Add Routine, Add Goal, Progress)
            StaggeredFadeSlideIn(index = 2) {
                QuickActionGridRow(
                    onAddTask = { showNewTaskSheet = true },
                    onAddRoutine = { showNewRoutineSheet = true },
                    onAddGoal = { showNewGoalSheet = true },
                    onViewProgress = { showProgressSheet = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Today's Plan Section
            StaggeredFadeSlideIn(index = 3) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Plan",
                            fontFamily = PoppinsFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectTab(NavTab.TASKS) }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View All",
                                fontFamily = InterFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentPurple
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "View All Tasks",
                                tint = accentPurple,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TodayPlanCardList(
                        tasks = planTasks,
                        onToggleTask = { taskId -> taskViewModel.toggleTaskStatus(taskId) },
                        onTaskClick = { taskId -> onNavigateToTask(taskId) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Your Overview Section (Tasks Left | Routines | Goal Active)
            StaggeredFadeSlideIn(index = 4) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Your Overview",
                        fontFamily = PoppinsFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    YourOverviewRow(
                        tasksLeftCount = pendingTasksCount,
                        routinesCount = routines.size,
                        activeGoalsCount = activeGoalsCount,
                        onTasksClick = { onSelectTab(NavTab.TASKS) },
                        onRoutinesClick = { onSelectTab(NavTab.ROUTINES) },
                        onGoalsClick = { onSelectTab(NavTab.GOALS) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(92.dp))
        }
    }

    if (showNewTaskSheet) {
        NewTaskBottomSheet(
            onDismiss = { showNewTaskSheet = false },
            onSave = { task ->
                taskViewModel.addTask(task)
                showNewTaskSheet = false
            }
        )
    }

    if (showNewRoutineSheet) {
        NewRoutineBottomSheet(
            onDismiss = { showNewRoutineSheet = false },
            onSave = { routine ->
                routineViewModel.addRoutine(routine)
                showNewRoutineSheet = false
            }
        )
    }

    if (showNewGoalSheet) {
        NewGoalBottomSheet(
            onDismiss = { showNewGoalSheet = false },
            onSave = { goal ->
                goalViewModel.addGoal(goal)
                showNewGoalSheet = false
            }
        )
    }

    if (showProgressSheet) {
        HomeProgressSummaryBottomSheet(
            tasks = tasks,
            routines = routines,
            goals = goals,
            onDismiss = { showProgressSheet = false },
            onOpenCompletedTasks = onNavigateToCompletedTasks
        )
    }
}
