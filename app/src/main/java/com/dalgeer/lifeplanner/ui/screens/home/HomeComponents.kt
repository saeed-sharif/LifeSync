package com.dalgeer.lifeplanner.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dalgeer.lifeplanner.data.model.*
import com.dalgeer.lifeplanner.ui.theme.*

internal val HomePurpleStart = Color(0xFF8B2EFF)
internal val HomePurpleEnd = Color(0xFF5608D6)
internal val HomePurpleAccentLight = Color(0xFF651FFF)
internal val HomePurpleTintLight = Color(0xFFF1ECFF)
internal val HomeBorderLight = Color(0xFFEBE7F8)
internal val HomeTealAccent = Color(0xFF00B686)

@Composable
fun DailyProgressHeroCard(
    completedToday: Int,
    totalToday: Int,
    maxStreak: Int,
    totalTasks: Int,
    totalCompleted: Int,
    onClick: () -> Unit = {}
) {
    val rawProgress = if (totalToday > 0) completedToday.toFloat() / totalToday.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "homeDailyProgressAnim"
    )
    val percent = (rawProgress * 100).toInt()
    val trackColor = if (isDarkTheme) DividerColorDark else Color(0xFFE7E2F6)
    val dividerColor = if (isDarkTheme) DividerColorDark else Color(0xFFEEEAF8)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else HomePurpleAccentLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 4.dp else 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = HomePurpleEnd.copy(alpha = 0.12f),
                spotColor = HomePurpleEnd.copy(alpha = 0.15f)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Circular Progress Gauge
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.5.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(inset, inset)

                    // Base track circle (at 0% only the empty track is shown)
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
                                colors = listOf(HomePurpleEnd, HomePurpleStart)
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

                Column(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$percent%",
                        fontFamily = PoppinsFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Daily\nProgress",
                        fontFamily = InterFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray,
                        lineHeight = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Vertical hairline divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(66.dp)
                    .background(dividerColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Right details column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextDark)) {
                            append("$completedToday of $totalToday")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TextGray)) {
                            append(" tasks completed")
                        }
                    },
                    fontFamily = InterFamily,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(9.dp))

                // Linear gradient progress bar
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
                                        colors = listOf(HomePurpleEnd, HomePurpleStart)
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3 inline mini-stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeroMiniStatItem(
                        icon = Icons.Filled.LocalFireDepartment,
                        iconTint = Color(0xFFFF7A00),
                        value = "$maxStreak",
                        label = "Day Streak",
                        valueColor = accentPurple
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(dividerColor)
                    )

                    HeroMiniStatItem(
                        icon = Icons.Outlined.TrackChanges,
                        iconTint = accentPurple,
                        value = "$totalTasks",
                        label = "Total Tasks",
                        valueColor = accentPurple
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(dividerColor)
                    )

                    HeroMiniStatItem(
                        icon = Icons.Outlined.CheckCircle,
                        iconTint = accentPurple,
                        value = "$totalCompleted",
                        label = "Completed",
                        valueColor = accentPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStatItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                fontFamily = PoppinsFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                lineHeight = 14.sp,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = TextGray,
            lineHeight = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun QuickActionGridRow(
    onAddTask: () -> Unit,
    onAddRoutine: () -> Unit,
    onAddGoal: () -> Unit,
    onViewProgress: () -> Unit
) {
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else HomePurpleAccentLight

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionCard(
            label = "Add Task",
            isHighlightedPrimary = true,
            icon = Icons.Rounded.Add,
            iconTint = Color.White,
            onClick = onAddTask,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Add Routine",
            isHighlightedPrimary = false,
            icon = Icons.Outlined.CalendarToday,
            iconTint = accentPurple,
            onClick = onAddRoutine,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Add Goal",
            isHighlightedPrimary = false,
            icon = Icons.Outlined.TrackChanges,
            iconTint = accentPurple,
            onClick = onAddGoal,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Progress",
            isHighlightedPrimary = false,
            icon = Icons.Outlined.BarChart,
            iconTint = accentPurple,
            onClick = onViewProgress,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    isHighlightedPrimary: Boolean,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .pressScaleClickable(pressedScale = 0.94f, onClick = onClick)
            .shadow(
                elevation = if (isDarkTheme) 3.dp else 6.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = HomePurpleEnd.copy(alpha = 0.10f),
                spotColor = HomePurpleEnd.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isHighlightedPrimary) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(HomePurpleStart, HomePurpleEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun TodayPlanCardList(
    tasks: List<TaskModel>,
    onToggleTask: (String) -> Unit,
    onTaskClick: (String) -> Unit
) {
    if (tasks.isEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDarkTheme) 2.dp else 6.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = HomePurpleEnd.copy(alpha = 0.08f),
                    spotColor = HomePurpleEnd.copy(alpha = 0.1f)
                ),
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tasks planned for today. Tap Add Task to start!",
                    fontFamily = InterFamily,
                    fontSize = 13.sp,
                    color = TextGray
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tasks.take(5).forEach { task ->
            TodayPlanTaskRow(
                task = task,
                onToggle = { onToggleTask(task.id) },
                onClick = { onTaskClick(task.id) }
            )
        }
    }
}

@Composable
private fun TodayPlanTaskRow(
    task: TaskModel,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val isCompleted = task.status == TaskStatus.Completed
    val isDark = isDarkTheme

    val targetRowBg = if (isCompleted) {
        if (isDark) Color(0xFF132D26) else Color(0xFFEAF9F2)
    } else {
        CardSurface
    }
    val rowBg by animateColorAsState(
        targetValue = targetRowBg,
        animationSpec = tween(250),
        label = "planRowBg"
    )

    val leftAccent = when {
        isCompleted -> HomeTealAccent
        task.isOverdue() -> ErrorRed
        else -> when (task.category) {
            TaskCategory.Work -> if (isDark) PrimaryPurpleDark else Color(0xFF7B2FFF)
            TaskCategory.Health -> HomeTealAccent
            TaskCategory.Personal -> Color(0xFFEC4899)
            TaskCategory.Utilities -> Color(0xFFF59E0B)
            TaskCategory.Finance -> Color(0xFF10B981)
            TaskCategory.Shopping -> Color(0xFF8D6E63)
            TaskCategory.General -> Color(0xFF6366F1)
        }
    }

    val categoryMiniIcon = when (task.category) {
        TaskCategory.Work -> Icons.Filled.Work
        TaskCategory.Health -> Icons.Filled.Favorite
        TaskCategory.Personal -> Icons.Filled.Person
        TaskCategory.Utilities -> Icons.Filled.FlashOn
        TaskCategory.Finance -> Icons.Filled.AccountBalanceWallet
        TaskCategory.Shopping -> Icons.Filled.ShoppingCart
        TaskCategory.General -> Icons.AutoMirrored.Filled.Assignment
    }

    val timePillBg = if (isDark) PrimaryContainerDark else HomePurpleTintLight
    val timePillTint = if (isDark) PrimaryPurpleDark else Color(0xFF5818D8)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(250))
            .shadow(
                elevation = if (isDark) 2.dp else 6.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = HomePurpleEnd.copy(alpha = 0.08f),
                spotColor = HomePurpleEnd.copy(alpha = 0.11f)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = BorderStroke(
            width = 0.75.dp,
            color = if (isCompleted) {
                if (isDark) Color(0xFF1F473B) else Color(0xFFD0F2E4)
            } else {
                if (isDark) DividerColorDark else Color(0xFFF0ECFA)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Curved Accent Strip
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(leftAccent)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 11.dp, vertical = if (isCompleted) 9.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Custom Rounded Checkbox
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(RoundedCornerShape(5.5.dp))
                        .background(if (isCompleted) HomeTealAccent else Color.Transparent)
                        .border(
                            width = if (isCompleted) 0.dp else 1.6.dp,
                            color = if (isCompleted) Color.Transparent else (if (isDark) TextGray else Color(0xFF6B7280)),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Done",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title + Category Sub-row
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        fontFamily = PoppinsFamily,
                        fontSize = 14.sp,
                        fontWeight = if (isCompleted) FontWeight.Medium else FontWeight.Bold,
                        color = if (isCompleted) TextGray else TextDark,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!isCompleted) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = categoryMiniIcon,
                                contentDescription = null,
                                tint = leftAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = task.category.name,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextGray,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right Badge: ✓ Done (completed) OR Time Pill (pending)
                if (isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = HomeTealAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Done",
                            fontFamily = InterFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HomeTealAccent
                        )
                    }
                } else {
                    Surface(
                        color = timePillBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = timePillTint,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = task.time,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = timePillTint,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YourOverviewRow(
    tasksLeftCount: Int,
    routinesCount: Int,
    activeGoalsCount: Int,
    onTasksClick: () -> Unit,
    onRoutinesClick: () -> Unit,
    onGoalsClick: () -> Unit
) {
    val isDark = isDarkTheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OverviewStatCard(
            icon = Icons.AutoMirrored.Outlined.FactCheck,
            iconTint = if (isDark) PrimaryPurpleDark else HomePurpleAccentLight,
            backgroundColor = if (isDark) Color(0xFF231C3E) else Color(0xFFF2ECFF),
            borderColor = if (isDark) Color(0xFF352B5C) else Color(0xFFE7DFFF),
            count = tasksLeftCount,
            label = "Tasks Left",
            onClick = onTasksClick,
            modifier = Modifier.weight(1f)
        )
        OverviewStatCard(
            icon = Icons.Outlined.CalendarToday,
            iconTint = if (isDark) SuccessGreenDark else HomeTealAccent,
            backgroundColor = if (isDark) Color(0xFF132C25) else Color(0xFFE7F8F1),
            borderColor = if (isDark) Color(0xFF1E4439) else Color(0xFFD2F1E5),
            count = routinesCount,
            label = "Routines",
            onClick = onRoutinesClick,
            modifier = Modifier.weight(1f)
        )
        OverviewStatCard(
            icon = Icons.Outlined.TrackChanges,
            iconTint = if (isDark) Color(0xFFFFB74D) else Color(0xFFE87A00),
            backgroundColor = if (isDark) Color(0xFF302414) else Color(0xFFFFF4E2),
            borderColor = if (isDark) Color(0xFF4A371E) else Color(0xFFFFE6C2),
            count = activeGoalsCount,
            label = if (activeGoalsCount == 1) "Goal Active" else "Goals Active",
            onClick = onGoalsClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun OverviewStatCard(
    icon: ImageVector,
    iconTint: Color,
    backgroundColor: Color,
    borderColor: Color,
    count: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .pressScaleClickable(pressedScale = 0.94f, onClick = onClick)
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 5.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = iconTint.copy(alpha = 0.12f),
                spotColor = iconTint.copy(alpha = 0.14f)
            ),
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                fontFamily = PoppinsFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OverdueTaskAlertCard(
    overdueTasks: List<TaskModel>,
    onViewClick: () -> Unit
) {
    if (overdueTasks.isEmpty()) return
    val latestTask = overdueTasks.first()
    val count = overdueTasks.size

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewClick() },
        shape = RoundedCornerShape(18.dp),
        color = if (isDarkTheme) Color(0xFF2C161D) else Color(0xFFFFF0F0),
        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF4A1F2B) else Color(0xFFFFD0D0))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isDarkTheme) Color(0xFF3D1B24) else Color(0xFFFFD6D6)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$count Overdue Task${if (count > 1) "s" else ""}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = latestTask.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${latestTask.category.name} • ${latestTask.date} • ${latestTask.time}",
                    fontSize = 11.sp,
                    color = TextGray,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF4A1F2B) else Color(0xFFFFC0C0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeProgressSummaryBottomSheet(
    tasks: List<TaskModel>,
    routines: List<RoutineModel>,
    goals: List<GoalModel>,
    onDismiss: () -> Unit,
    onOpenCompletedTasks: () -> Unit
) {
    val completedTasks = tasks.count { it.status == TaskStatus.Completed }
    val completedRoutines = routines.count { it.isCompletedToday }
    val activeGoals = goals.filter { !it.isCompleted }
    val avgGoalProgress = if (goals.isNotEmpty()) {
        (goals.map { it.calculateProgressRatio() }.average() * 100).toInt()
    } else 0
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else HomePurpleAccentLight

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(DividerColor)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Progress Summary",
                    fontFamily = PoppinsFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextDark)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ProgressMetricRow(
                title = "Tasks Completed",
                subtitle = "$completedTasks of ${tasks.size} total tasks",
                progress = if (tasks.isNotEmpty()) completedTasks.toFloat() / tasks.size else 0f,
                color = accentPurple
            )
            Spacer(modifier = Modifier.height(12.dp))
            ProgressMetricRow(
                title = "Today's Routines",
                subtitle = "$completedRoutines of ${routines.size} habits done today",
                progress = if (routines.isNotEmpty()) completedRoutines.toFloat() / routines.size else 0f,
                color = HomeTealAccent
            )
            Spacer(modifier = Modifier.height(12.dp))
            ProgressMetricRow(
                title = "Goals Momentum",
                subtitle = "${activeGoals.size} active • $avgGoalProgress% avg progress",
                progress = avgGoalProgress / 100f,
                color = Color(0xFFE87A00)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    onDismiss()
                    onOpenCompletedTasks()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentPurple)
            ) {
                Text(
                    text = "View Completed Tasks",
                    fontFamily = InterFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ProgressMetricRow(
    title: String,
    subtitle: String,
    progress: Float,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isDarkTheme) SurfaceVariantDark else Color(0xFFF8F7FD),
        border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else HomeBorderLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = PoppinsFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                    fontFamily = PoppinsFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                color = TextGray
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = color,
                trackColor = if (isDarkTheme) DividerColorDark else Color(0xFFE8E4F5)
            )
        }
    }
}
