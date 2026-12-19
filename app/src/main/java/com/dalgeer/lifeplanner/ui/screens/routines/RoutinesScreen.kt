package com.dalgeer.lifeplanner.ui.screens.routines

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dalgeer.lifeplanner.data.model.RoutineModel
import com.dalgeer.lifeplanner.data.model.RoutineTimeOfDay
import com.dalgeer.lifeplanner.presentation.uiState.UiState
import com.dalgeer.lifeplanner.presentation.viewmodel.RoutineViewModel
import com.dalgeer.lifeplanner.ui.theme.*
import com.dalgeer.lifeplanner.util.AlarmScheduler
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val RoutinePurpleStart = Color(0xFF9038FF)
private val RoutinePurpleMid = Color(0xFF7322F2)
private val RoutinePurpleEnd = Color(0xFF5308D2)
private val RoutinePurpleAccentLight = Color(0xFF651FFF)
private val RoutinePurpleTintLight = Color(0xFFF1ECFF)
private val RoutineBorderLight = Color(0xFFEBE7F8)
private val RoutineGreenAccent = Color(0xFF009E52)
private val RoutineGreenTintLight = Color(0xFFE3F7EC)

@Composable
fun RoutinesScreen(
    viewModel: RoutineViewModel = koinViewModel()
) {
    var showNewRoutineSheet by remember { mutableStateOf(false) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTimeFilter by remember { mutableStateOf<RoutineTimeOfDay?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var selectedDayOffset by remember { mutableIntStateOf(0) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val selectedCalendar = remember(selectedDayOffset) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, selectedDayOffset) }
    }
    val formattedSelectedDate = remember(selectedDayOffset) {
        SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()).format(selectedCalendar.time)
    }

    val screenBg = if (isDarkTheme) ScreenBackground else Color(0xFFFAF9FF)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else RoutinePurpleAccentLight
    val subtleBorder = if (isDarkTheme) DividerColorDark else RoutineBorderLight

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
            // FIXED Header: Title + Subtitle + Search & Filter circular buttons
            StaggeredFadeSlideIn(index = 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Routines",
                        fontFamily = PoppinsFamily,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        letterSpacing = (-0.4).sp
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "Build better habits. Stay consistent.",
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextGray
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoutineHeaderCircleButton(
                        icon = if (isSearchVisible) Icons.Default.Close else Icons.Rounded.Search,
                        contentDescription = "Search routines",
                        iconTint = accentPurple,
                        isActive = isSearchVisible || searchQuery.isNotBlank(),
                        onClick = {
                            isSearchVisible = !isSearchVisible
                            if (!isSearchVisible) searchQuery = ""
                        }
                    )

                    Box {
                        RoutineHeaderCircleButton(
                            icon = Icons.Outlined.Tune,
                            contentDescription = "Filter routines",
                            iconTint = accentPurple,
                            isActive = selectedTimeFilter != null,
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
                                        text = "All Routines",
                                        fontWeight = if (selectedTimeFilter == null) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedTimeFilter == null) accentPurple else TextDark
                                    )
                                },
                                onClick = {
                                    selectedTimeFilter = null
                                    showFilterMenu = false
                                }
                            )
                            RoutineTimeOfDay.entries.forEach { tod ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${tod.label} Routines",
                                            fontWeight = if (selectedTimeFilter == tod) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedTimeFilter == tod) accentPurple else TextDark
                                        )
                                    },
                                    onClick = {
                                        selectedTimeFilter = tod
                                        showFilterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            }

            // Expandable Search Bar (collapsed by default for clean compact layout)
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
                        .padding(bottom = 10.dp),
                    placeholder = { Text("Search routines...", color = TextGray, fontSize = 14.sp) },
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

            // SCROLLABLE Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when (val state = uiState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = accentPurple)
                        }
                    }

                    is UiState.Error -> {
                        Text(text = state.message, color = ErrorRed)
                    }

                    is UiState.Success -> {
                        val allRoutines = state.data
                        val dayScheduledRoutines = allRoutines.filter { routine ->
                            val matchesDay = selectedDayOffset == 0 || AlarmScheduler.isRoutineDay(routine, selectedCalendar)
                            val matchesQuery = searchQuery.isBlank() ||
                                routine.name.contains(searchQuery, ignoreCase = true) ||
                                routine.notes.contains(searchQuery, ignoreCase = true)
                            val matchesTime = selectedTimeFilter == null || routine.timeOfDay == selectedTimeFilter
                            matchesDay && matchesQuery && matchesTime
                        }

                        val maxStreak = allRoutines.maxOfOrNull { it.streak } ?: 0
                        val completedTodayCount = allRoutines.count { it.isCompletedToday }
                        val totalCount = allRoutines.size

                        // 1. Compact Purple Gradient Streak + Today's Progress Hero Banner
                        StaggeredFadeSlideIn(index = 1) {
                            CompactStreakProgressBanner(
                                streak = maxStreak,
                                completedCount = completedTodayCount,
                                totalCount = totalCount
                            )
                        }

                        Spacer(modifier = Modifier.height(9.dp))

                        // 2. Compact Date Selector Bar
                        StaggeredFadeSlideIn(index = 2) {
                            RoutineDateSelectorBar(
                                formattedDate = formattedSelectedDate,
                                isToday = selectedDayOffset == 0,
                                onPreviousDay = { selectedDayOffset -= 1 },
                                onTodayClick = { selectedDayOffset = 0 },
                                onNextDay = { selectedDayOffset += 1 }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3. Today's Routines Header + Gradient "+ Add Habit" Button
                        StaggeredFadeSlideIn(index = 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (selectedDayOffset == 0) "Today's Routines" else "Scheduled Routines",
                                    fontFamily = PoppinsFamily,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )

                                Box(
                                    modifier = Modifier
                                        .pressScaleClickable(pressedScale = 0.94f) { showNewRoutineSheet = true }
                                        .shadow(
                                            elevation = 6.dp,
                                            shape = RoundedCornerShape(11.dp),
                                            ambientColor = RoutinePurpleEnd.copy(alpha = 0.32f),
                                            spotColor = RoutinePurpleEnd.copy(alpha = 0.36f)
                                        )
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(RoutinePurpleStart, RoutinePurpleEnd)
                                            )
                                        )
                                        .padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Add Habit",
                                            fontFamily = InterFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(9.dp))

                        // 4. Grouped Routine Cards
                        if (dayScheduledRoutines.isEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = if (isDarkTheme) 2.dp else 6.dp,
                                        shape = RoundedCornerShape(20.dp),
                                        ambientColor = RoutinePurpleEnd.copy(alpha = 0.08f),
                                        spotColor = RoutinePurpleEnd.copy(alpha = 0.1f)
                                    ),
                                shape = RoundedCornerShape(20.dp),
                                color = CardSurface,
                                border = BorderStroke(0.75.dp, subtleBorder)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No routines found. Tap + Add Habit to build one!",
                                        fontFamily = InterFamily,
                                        fontSize = 13.sp,
                                        color = TextGray
                                    )
                                }
                            }
                        } else {
                            val timeOfDayCategories = listOf(
                                RoutineTimeOfDay.Morning to "Morning Routines",
                                RoutineTimeOfDay.Evening to "Evening Routines",
                                RoutineTimeOfDay.Night to "Night Routines",
                                RoutineTimeOfDay.Custom to "Custom Routines"
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                timeOfDayCategories.forEachIndexed { idx, (timeOfDay, title) ->
                                    val categoryRoutines = dayScheduledRoutines.filter { it.timeOfDay == timeOfDay }
                                    if (categoryRoutines.isNotEmpty()) {
                                        StaggeredFadeSlideIn(index = 4 + idx) {
                                            CompactRoutineGroupCard(
                                                timeOfDay = timeOfDay,
                                                title = title,
                                                routines = categoryRoutines,
                                                onToggle = { id -> viewModel.toggleRoutineCompletion(id) },
                                                onDelete = { id -> viewModel.deleteRoutine(id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Compact Habit Stacking Tip Card
                StaggeredFadeSlideIn(index = 6) {
                    CompactHabitStackingTipCard()
                }

                Spacer(modifier = Modifier.height(92.dp))
            }
        }

        if (showNewRoutineSheet) {
            NewRoutineBottomSheet(
                onDismiss = { showNewRoutineSheet = false },
                onSave = { routine ->
                    viewModel.addRoutine(routine)
                    showNewRoutineSheet = false
                }
            )
        }
    }
}

@Composable
private fun RoutineHeaderCircleButton(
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
        RoutineBorderLight
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 4.dp,
                shape = CircleShape,
                ambientColor = RoutinePurpleEnd.copy(alpha = 0.12f),
                spotColor = RoutinePurpleEnd.copy(alpha = 0.14f)
            )
            .clip(CircleShape)
            .background(if (isActive) (if (isDarkTheme) PrimaryContainerDark else RoutinePurpleTintLight) else CardSurface)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun CompactStreakProgressBanner(
    streak: Int,
    completedCount: Int,
    totalCount: Int
) {
    val rawProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "routineHeroProgress"
    )
    val percent = (rawProgress * 100).toInt()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = RoutinePurpleEnd.copy(alpha = 0.35f),
                spotColor = RoutinePurpleEnd.copy(alpha = 0.4f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(RoutinePurpleStart, RoutinePurpleMid, RoutinePurpleEnd)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Flame Badge + Streak Count
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlowingFlameBadge(modifier = Modifier.size(38.dp))

                    Spacer(modifier = Modifier.width(9.dp))

                    Column {
                        Text(
                            text = streak.toString(),
                            fontFamily = PoppinsFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 23.sp
                        )
                        Text(
                            text = "Day Streak",
                            fontFamily = InterFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Translucent white vertical divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(42.dp)
                        .background(Color.White.copy(alpha = 0.28f))
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Right Today's Progress + Linear Bar + %
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Today's Progress",
                        fontFamily = PoppinsFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "$completedCount of $totalCount routines completed",
                        fontFamily = InterFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f))
                        ) {
                            if (animatedProgress > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "$percent%",
                            fontFamily = PoppinsFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowingFlameBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        // Soft glowing white circular backing
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.White.copy(alpha = 0.85f)),
                center = center,
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = center
        )

        // Outer orange flame silhouette
        val outerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.62f, h * 0.30f, w * 0.77f, h * 0.46f, w * 0.74f, h * 0.67f)
            cubicTo(w * 0.72f, h * 0.82f, w * 0.62f, h * 0.89f, w * 0.50f, h * 0.89f)
            cubicTo(w * 0.36f, h * 0.89f, w * 0.26f, h * 0.80f, w * 0.26f, h * 0.65f)
            cubicTo(w * 0.26f, h * 0.52f, w * 0.34f, h * 0.42f, w * 0.40f, h * 0.34f)
            cubicTo(w * 0.42f, h * 0.42f, w * 0.45f, h * 0.44f, w * 0.46f, h * 0.40f)
            cubicTo(w * 0.48f, h * 0.31f, w * 0.46f, h * 0.22f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFB703), Color(0xFFFF6D00), Color(0xFFE63946))
            )
        )

        // Inner golden flame core
        val innerFlame = Path().apply {
            moveTo(w * 0.51f, h * 0.45f)
            cubicTo(w * 0.60f, h * 0.56f, w * 0.64f, h * 0.68f, w * 0.60f, h * 0.78f)
            cubicTo(w * 0.57f, h * 0.84f, w * 0.44f, h * 0.84f, w * 0.40f, h * 0.77f)
            cubicTo(w * 0.37f, h * 0.69f, w * 0.42f, h * 0.56f, w * 0.51f, h * 0.45f)
            close()
        }
        drawPath(
            path = innerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFB703))
            )
        )
    }
}

@Composable
private fun RoutineDateSelectorBar(
    formattedDate: String,
    isToday: Boolean,
    onPreviousDay: () -> Unit,
    onTodayClick: () -> Unit,
    onNextDay: () -> Unit
) {
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else RoutinePurpleAccentLight
    val pillBg = if (isDarkTheme) PrimaryContainerDark else RoutinePurpleTintLight
    val subtleBorder = if (isDarkTheme) DividerColorDark else RoutineBorderLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = RoutinePurpleEnd.copy(alpha = 0.08f),
                spotColor = RoutinePurpleEnd.copy(alpha = 0.10f)
            ),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = accentPurple,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formattedDate,
                fontFamily = InterFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable { onPreviousDay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous Day",
                        tint = accentPurple,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(if (isToday) pillBg else Color.Transparent)
                        .border(
                            width = if (isToday) 0.dp else 1.dp,
                            color = if (isToday) Color.Transparent else subtleBorder,
                            shape = CircleShape
                        )
                        .clickable { onTodayClick() }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Today",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentPurple
                    )
                }

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable { onNextDay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next Day",
                        tint = accentPurple,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

private data class RoutineGroupVisualStyle(
    val accentColor: Color,
    val iconBoxBg: Color,
    val iconTint: Color,
    val icon: ImageVector,
    val trackColor: Color
)

@Composable
private fun RoutineTimeOfDay.toGroupVisualStyle(): RoutineGroupVisualStyle {
    val isDark = isDarkTheme
    return when (this) {
        RoutineTimeOfDay.Morning -> RoutineGroupVisualStyle(
            accentColor = RoutineGreenAccent,
            iconBoxBg = if (isDark) Color(0xFF133026) else RoutineGreenTintLight,
            iconTint = if (isDark) SuccessGreenDark else RoutineGreenAccent,
            icon = Icons.Outlined.WbSunny,
            trackColor = if (isDark) Color(0xFF1E3A30) else Color(0xFFD7F2E4)
        )
        RoutineTimeOfDay.Evening -> RoutineGroupVisualStyle(
            accentColor = if (isDark) PrimaryPurpleDark else RoutinePurpleAccentLight,
            iconBoxBg = if (isDark) PrimaryContainerDark else RoutinePurpleTintLight,
            iconTint = if (isDark) PrimaryPurpleDark else RoutinePurpleAccentLight,
            icon = Icons.Outlined.DarkMode,
            trackColor = if (isDark) Color(0xFF2E264D) else Color(0xFFE5DCF9)
        )
        RoutineTimeOfDay.Night -> RoutineGroupVisualStyle(
            accentColor = if (isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
            iconBoxBg = if (isDark) Color(0xFF2A1D3D) else Color(0xFFF3E8FF),
            iconTint = if (isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
            icon = Icons.Outlined.Bedtime,
            trackColor = if (isDark) Color(0xFF3A2852) else Color(0xFFE9D8FD)
        )
        RoutineTimeOfDay.Custom -> RoutineGroupVisualStyle(
            accentColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
            iconBoxBg = if (isDark) Color(0xFF20253D) else Color(0xFFEEF2FF),
            iconTint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
            icon = Icons.Outlined.StarOutline,
            trackColor = if (isDark) Color(0xFF2B3152) else Color(0xFFE0E7FF)
        )
    }
}

@Composable
private fun CompactRoutineGroupCard(
    timeOfDay: RoutineTimeOfDay,
    title: String,
    routines: List<RoutineModel>,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(true) }
    val completedCount = routines.count { it.isCompletedToday }
    val totalCount = routines.size
    val isAllCompleted = totalCount > 0 && completedCount == totalCount
    val rawProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "groupProgressAnim"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 180f,
        animationSpec = tween(durationMillis = 200),
        label = "groupChevron"
    )

    val style = timeOfDay.toGroupVisualStyle()
    val headerAccentColor = if (isAllCompleted) RoutineGreenAccent else style.accentColor
    val subtleBorder = if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA)
    val rowDividerColor = if (isDarkTheme) DividerColorDark else Color(0xFFF1EEF8)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 3.dp else 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = headerAccentColor.copy(alpha = 0.10f),
                spotColor = headerAccentColor.copy(alpha = 0.13f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, subtleBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Header + Progress Bar section with partial left accent stripe matching mockup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clickable { isExpanded = !isExpanded }
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .background(headerAccentColor)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 11.dp, end = 12.dp, top = 10.dp, bottom = 9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Icon Box
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(style.iconBoxBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = style.iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Group Title + Count
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontFamily = PoppinsFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$completedCount / $totalCount completed",
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                color = TextGray
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Status Pill Badge
                        if (isAllCompleted) {
                            Surface(
                                color = if (isDarkTheme) Color(0xFF133026) else RoutineGreenTintLight,
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = if (isDarkTheme) SuccessGreenDark else RoutineGreenAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Completed",
                                        fontFamily = InterFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkTheme) SuccessGreenDark else Color(0xFF008746)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = if (isDarkTheme) PrimaryContainerDark else RoutinePurpleTintLight,
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Text(
                                    text = "In Progress",
                                    fontFamily = InterFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkTheme) PrimaryPurpleDark else RoutinePurpleAccentLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = TextGray,
                            modifier = Modifier
                                .size(19.dp)
                                .rotate(chevronRotation)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Group Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(style.trackColor)
                    ) {
                        if (animatedProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(headerAccentColor)
                            )
                        }
                    }
                }
            }

            // Expandable Routine Items
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = rowDividerColor,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    routines.forEachIndexed { index, routine ->
                        CompactRoutineItemRow(
                            routine = routine,
                            style = style,
                            onToggle = { onToggle(routine.id) },
                            onDelete = { onDelete(routine.id) }
                        )
                        if (index < routines.lastIndex) {
                            HorizontalDivider(
                                color = rowDividerColor,
                                thickness = 0.75.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRoutineItemRow(
    routine: RoutineModel,
    style: RoutineGroupVisualStyle,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    var showOverflowMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Custom Rounded Square Checkbox
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(RoundedCornerShape(5.5.dp))
                .background(if (routine.isCompletedToday) RoutineGreenAccent else Color.Transparent)
                .border(
                    width = if (routine.isCompletedToday) 0.dp else 1.5.dp,
                    color = if (routine.isCompletedToday) Color.Transparent else (if (isDarkTheme) TextGray else Color(0xFF6B7280)),
                    shape = RoundedCornerShape(5.5.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (routine.isCompletedToday) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Mini Soft Category Icon Box
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(style.iconBoxBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.iconTint,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Routine Name + Time & Streak
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = routine.name,
                fontFamily = PoppinsFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = TextGray,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = routine.time,
                    fontFamily = InterFamily,
                    fontSize = 11.5.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(text = "🔥", fontSize = 11.sp)
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${routine.streak}d streak",
                    fontFamily = InterFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.iconTint
                )
            }
        }

        // 3-Dot Overflow Menu
        Box {
            IconButton(
                onClick = { showOverflowMenu = true },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Routine options",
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
                    text = {
                        Text(
                            text = if (routine.isCompletedToday) "Mark Incomplete" else "Mark Completed",
                            color = TextDark,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = RoutineGreenAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        showOverflowMenu = false
                        onToggle()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Routine", color = ErrorRed, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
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

@Composable
private fun CompactHabitStackingTipCard() {
    val tips = remember {
        listOf(
            "Attach a new habit to an existing routine (e.g., read after meditation).",
            "Start tiny — a 2-minute habit is easier to keep daily than a 1-hour session.",
            "Keep visual cues in sight so your next routine starts effortlessly.",
            "Never miss twice — if you skip a day, jump right back the next morning."
        )
    }
    var tipIndex by remember { mutableIntStateOf(0) }
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else RoutinePurpleAccentLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 6.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = RoutinePurpleEnd.copy(alpha = 0.08f),
                spotColor = RoutinePurpleEnd.copy(alpha = 0.11f)
            )
            .clickable { tipIndex = (tipIndex + 1) % tips.size },
        shape = RoundedCornerShape(18.dp),
        color = if (isDarkTheme) PrimaryContainerDark else Color(0xFFF3EFFD),
        border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else Color(0xFFE7DFFA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Purple Gradient Lightbulb Square
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RoutinePurpleStart, RoutinePurpleEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Subtle vertical hairline divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(if (isDarkTheme) DividerColorDark else Color(0xFFDCD3F5))
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Habit Stacking Tip",
                    fontFamily = PoppinsFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(1.dp))
                AnimatedContent(
                    targetState = tips[tipIndex],
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    label = "habitTipAnim"
                ) { tipText ->
                    Text(
                        text = tipText,
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        color = TextGray,
                        lineHeight = 15.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next tip",
                tint = accentPurple,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
