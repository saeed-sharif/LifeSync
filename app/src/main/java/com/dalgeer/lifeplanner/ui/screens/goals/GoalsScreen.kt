package com.dalgeer.lifeplanner.ui.screens.goals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dalgeer.lifeplanner.data.model.GoalModel
import com.dalgeer.lifeplanner.data.model.GoalType
import com.dalgeer.lifeplanner.data.model.calculateProgressRatio
import com.dalgeer.lifeplanner.presentation.uiState.UiState
import com.dalgeer.lifeplanner.presentation.viewmodel.GoalViewModel
import com.dalgeer.lifeplanner.ui.theme.*
import org.koin.androidx.compose.koinViewModel

private val GoalPurpleStart = Color(0xFF9038FF)
private val GoalPurpleMid = Color(0xFF7322F2)
private val GoalPurpleEnd = Color(0xFF5308D2)
private val GoalPurpleAccentLight = Color(0xFF651FFF)
private val GoalPurpleTintLight = Color(0xFFF1ECFF)
private val GoalBorderLight = Color(0xFFEBE7F8)
private val GoalGreenAccent = Color(0xFF009E52)
private val GoalGreenTintLight = Color(0xFFE2F7EC)
private val GoalOrangeAccent = Color(0xFFF59E0B)
private val GoalOrangeTintLight = Color(0xFFFFF2DC)

private enum class GoalFilterTab { All, Active, Completed }
private enum class GoalSortOption(val label: String) {
    Recent("Recent"),
    HighProgress("Highest %"),
    LowProgress("Lowest %"),
    Alphabetical("A–Z")
}

@Composable
fun GoalsScreen(
    viewModel: GoalViewModel = koinViewModel()
) {
    var showNewGoalSheet by remember { mutableStateOf(false) }
    var selectedGoalForProgress by remember { mutableStateOf<GoalModel?>(null) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterTab by remember { mutableStateOf(GoalFilterTab.All) }
    var selectedSort by remember { mutableStateOf(GoalSortOption.Recent) }
    var showSortMenu by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val screenBg = if (isDarkTheme) ScreenBackground else Color(0xFFFAF9FF)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else GoalPurpleAccentLight
    val subtleBorder = if (isDarkTheme) DividerColorDark else GoalBorderLight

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
            // FIXED Header: Title + Subtitle + Search & Purple "+" Circle Buttons
            StaggeredFadeSlideIn(index = 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Goals",
                        fontFamily = PoppinsFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "Turn your dreams into achievements.",
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        color = TextGray
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search Circle Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(
                                elevation = if (isDarkTheme) 2.dp else 4.dp,
                                shape = CircleShape,
                                ambientColor = GoalPurpleEnd.copy(alpha = 0.12f),
                                spotColor = GoalPurpleEnd.copy(alpha = 0.14f)
                            )
                            .clip(CircleShape)
                            .background(if (isSearchVisible || searchQuery.isNotBlank()) (if (isDarkTheme) PrimaryContainerDark else GoalPurpleTintLight) else CardSurface)
                            .border(1.dp, subtleBorder, CircleShape)
                            .clickable {
                                isSearchVisible = !isSearchVisible
                                if (!isSearchVisible) searchQuery = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSearchVisible) Icons.Default.Close else Icons.Rounded.Search,
                            contentDescription = "Search goals",
                            tint = accentPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Add Goal Gradient Circle Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .pressScaleClickable(pressedScale = 0.90f) { showNewGoalSheet = true }
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = GoalPurpleEnd.copy(alpha = 0.4f),
                                spotColor = GoalPurpleEnd.copy(alpha = 0.45f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(GoalPurpleStart, GoalPurpleEnd)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Goal",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            }

            // Expandable Search Bar (collapsed by default)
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
                    placeholder = { Text("Search goals...", color = TextGray, fontSize = 14.sp) },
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
                        val allGoals = state.data
                        val activeCount = allGoals.count { !it.isCompleted }
                        val completedCount = allGoals.count { it.isCompleted }
                        val overallProgress = if (allGoals.isNotEmpty()) {
                            (allGoals.map { it.calculateProgressRatio() }.average() * 100).toInt()
                        } else 0

                        // 1. Clean Compact Goal Overview Card (no mountain/flag graphic)
                        StaggeredFadeSlideIn(index = 1) {
                            CompactGoalOverviewCard(
                                activeCount = activeCount,
                                completedCount = completedCount,
                                overallProgressPercent = overallProgress
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 2. 3 Filter Pills Row: All | Active | Completed
                        StaggeredFadeSlideIn(index = 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoalFilterPill(
                                    label = "All (${allGoals.size})",
                                    icon = null,
                                    isSelected = selectedFilterTab == GoalFilterTab.All,
                                    onClick = { selectedFilterTab = GoalFilterTab.All },
                                    modifier = Modifier.weight(0.84f)
                                )
                                GoalFilterPill(
                                    label = "Active ($activeCount)",
                                    icon = Icons.Outlined.PlayArrow,
                                    isSelected = selectedFilterTab == GoalFilterTab.Active,
                                    onClick = { selectedFilterTab = GoalFilterTab.Active },
                                    modifier = Modifier.weight(1.02f)
                                )
                                GoalFilterPill(
                                    label = "Completed ($completedCount)",
                                    icon = Icons.Outlined.CheckCircle,
                                    isSelected = selectedFilterTab == GoalFilterTab.Completed,
                                    onClick = { selectedFilterTab = GoalFilterTab.Completed },
                                    modifier = Modifier.weight(1.18f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val filteredGoals = allGoals
                            .filter { goal ->
                                val matchesTab = when (selectedFilterTab) {
                                    GoalFilterTab.All -> true
                                    GoalFilterTab.Active -> !goal.isCompleted
                                    GoalFilterTab.Completed -> goal.isCompleted
                                }
                                val matchesQuery = searchQuery.isBlank() ||
                                    goal.title.contains(searchQuery, ignoreCase = true) ||
                                    goal.type.name.contains(searchQuery, ignoreCase = true) ||
                                    goal.notes.contains(searchQuery, ignoreCase = true)
                                matchesTab && matchesQuery
                            }
                            .let { list ->
                                when (selectedSort) {
                                    GoalSortOption.Recent -> list
                                    GoalSortOption.HighProgress -> list.sortedByDescending { it.calculateProgressRatio() }
                                    GoalSortOption.LowProgress -> list.sortedBy { it.calculateProgressRatio() }
                                    GoalSortOption.Alphabetical -> list.sortedBy { it.title.lowercase() }
                                }
                            }

                        // 3. "Your Goals (N)" Header + Sort Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Goals (${filteredGoals.size})",
                                fontFamily = PoppinsFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )

                            Box {
                                Surface(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = if (isDarkTheme) 2.dp else 4.dp,
                                            shape = RoundedCornerShape(50),
                                            ambientColor = GoalPurpleEnd.copy(alpha = 0.08f),
                                            spotColor = GoalPurpleEnd.copy(alpha = 0.1f)
                                        )
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showSortMenu = true },
                                    shape = RoundedCornerShape(50),
                                    color = CardSurface,
                                    border = BorderStroke(0.75.dp, subtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.SwapVert,
                                            contentDescription = null,
                                            tint = accentPurple,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = selectedSort.label,
                                            fontFamily = InterFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = accentPurple
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Sort",
                                            tint = accentPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false },
                                    modifier = Modifier.background(CardSurface)
                                ) {
                                    GoalSortOption.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = option.label,
                                                    fontWeight = if (selectedSort == option) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (selectedSort == option) accentPurple else TextDark
                                                )
                                            },
                                            onClick = {
                                                selectedSort = option
                                                showSortMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 4. Goals List
                        if (filteredGoals.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = CardSurface,
                                border = BorderStroke(0.75.dp, subtleBorder)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 26.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No goals found. Tap + to create a new goal!",
                                        fontFamily = InterFamily,
                                        fontSize = 13.sp,
                                        color = TextGray
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredGoals.forEachIndexed { idx, goal ->
                                    StaggeredFadeSlideIn(index = 3 + idx) {
                                        CompactGoalCard(
                                            goal = goal,
                                            onUpdateProgress = { selectedGoalForProgress = goal },
                                            onToggleComplete = { viewModel.toggleGoalCompletion(goal.id) },
                                            onDelete = { viewModel.deleteGoal(goal.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        if (showNewGoalSheet) {
            NewGoalBottomSheet(
                onDismiss = { showNewGoalSheet = false },
                onSave = { goal ->
                    viewModel.addGoal(goal)
                    showNewGoalSheet = false
                }
            )
        }

        selectedGoalForProgress?.let { goal ->
            UpdateProgressBottomSheet(
                goal = goal,
                onDismiss = { selectedGoalForProgress = null },
                onSave = { newValue ->
                    viewModel.updateGoalProgress(goal.id, newValue)
                    selectedGoalForProgress = null
                }
            )
        }
    }
}

@Composable
private fun CompactGoalOverviewCard(
    activeCount: Int,
    completedCount: Int,
    overallProgressPercent: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = GoalPurpleEnd.copy(alpha = 0.35f),
                spotColor = GoalPurpleEnd.copy(alpha = 0.4f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(GoalPurpleStart, GoalPurpleMid, GoalPurpleEnd)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Goal Overview",
                    fontFamily = PoppinsFamily,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(11.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OverviewMetricBlock(
                        icon = Icons.Outlined.TrackChanges,
                        value = activeCount.toString(),
                        label = "Active",
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    )

                    OverviewMetricBlock(
                        icon = Icons.Filled.CheckCircle,
                        value = completedCount.toString(),
                        label = "Completed",
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    )

                    OverviewMetricBlock(
                        icon = Icons.Outlined.BarChart,
                        value = "$overallProgressPercent%",
                        label = "Overall Progress",
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricBlock(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = value,
                fontFamily = PoppinsFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GoalFilterPill(
    label: String,
    icon: ImageVector?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else GoalPurpleAccentLight
    val pillShape = RoundedCornerShape(50)

    val styleModifier = if (isSelected) {
        Modifier
            .shadow(
                elevation = 7.dp,
                shape = pillShape,
                ambientColor = GoalPurpleEnd.copy(alpha = 0.35f),
                spotColor = GoalPurpleEnd.copy(alpha = 0.4f)
            )
            .clip(pillShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(GoalPurpleStart, GoalPurpleEnd)
                )
            )
    } else {
        Modifier
            .shadow(
                elevation = if (isDarkTheme) 2.dp else 4.dp,
                shape = pillShape,
                ambientColor = GoalPurpleEnd.copy(alpha = 0.08f),
                spotColor = GoalPurpleEnd.copy(alpha = 0.1f)
            )
            .clip(pillShape)
            .background(CardSurface)
            .border(
                width = 0.75.dp,
                color = if (isDarkTheme) DividerColorDark else GoalBorderLight,
                shape = pillShape
            )
    }

    Box(
        modifier = modifier
            .height(38.dp)
            .then(styleModifier)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else accentPurple,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color.White else TextDark,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class GoalCardStyle(
    val accentColor: Color,
    val softBg: Color,
    val tagTextColor: Color,
    val boxIcon: ImageVector,
    val metricIcon: ImageVector
)

@Composable
private fun GoalType.toGoalCardStyle(): GoalCardStyle {
    val isDark = isDarkTheme
    return when (this) {
        GoalType.Financial -> GoalCardStyle(
            accentColor = GoalGreenAccent,
            softBg = if (isDark) Color(0xFF133026) else GoalGreenTintLight,
            tagTextColor = if (isDark) SuccessGreenDark else Color(0xFF008746),
            boxIcon = Icons.Outlined.AccountBalanceWallet,
            metricIcon = Icons.Outlined.Payments
        )
        GoalType.Fitness -> GoalCardStyle(
            accentColor = GoalOrangeAccent,
            softBg = if (isDark) Color(0xFF332613) else GoalOrangeTintLight,
            tagTextColor = if (isDark) Color(0xFFFFC14D) else Color(0xFFD97706),
            boxIcon = Icons.Outlined.FavoriteBorder,
            metricIcon = Icons.AutoMirrored.Outlined.DirectionsRun
        )
        GoalType.Career -> GoalCardStyle(
            accentColor = Color(0xFF3B82F6),
            softBg = if (isDark) Color(0xFF182842) else Color(0xFFE6F0FF),
            tagTextColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
            boxIcon = Icons.AutoMirrored.Outlined.MenuBook,
            metricIcon = Icons.Outlined.WorkOutline
        )
        GoalType.Personal -> GoalCardStyle(
            accentColor = if (isDark) PrimaryPurpleDark else GoalPurpleAccentLight,
            softBg = if (isDark) PrimaryContainerDark else GoalPurpleTintLight,
            tagTextColor = if (isDark) PrimaryPurpleDark else GoalPurpleAccentLight,
            boxIcon = Icons.Outlined.TrackChanges,
            metricIcon = Icons.Outlined.Flag
        )
    }
}

@Composable
private fun CompactGoalCard(
    goal: GoalModel,
    onUpdateProgress: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    val style = goal.type.toGoalCardStyle()
    val rawProgress = goal.calculateProgressRatio().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 450),
        label = "goalCardProgress"
    )
    val progressPercent = (rawProgress * 100).toInt()

    val accentColor = if (goal.isCompleted) GoalGreenAccent else style.accentColor
    val trackColor = if (isDarkTheme) DividerColorDark else Color(0xFFEEEAF7)
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else GoalPurpleAccentLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDarkTheme) 3.dp else 7.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = accentColor.copy(alpha = 0.10f),
                spotColor = accentColor.copy(alpha = 0.13f)
            )
            .clickable { onUpdateProgress() },
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, if (isDarkTheme) DividerColorDark else Color(0xFFF0ECFA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Curved Colored Accent Bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 10.dp, top = 12.dp, bottom = 11.dp)
            ) {
                // Header Row: Icon Box + Tags & Title + 3-dot Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (goal.isCompleted) (if (isDarkTheme) Color(0xFF133026) else GoalGreenTintLight) else style.softBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (goal.isCompleted) Icons.Filled.CheckCircle else style.boxIcon,
                            contentDescription = null,
                            tint = if (goal.isCompleted) GoalGreenAccent else style.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(11.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Category Tag
                            Surface(
                                color = style.softBg,
                                shape = RoundedCornerShape(7.dp)
                            ) {
                                Text(
                                    text = goal.type.name,
                                    fontFamily = InterFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = style.tagTextColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }

                            // Active / Completed Tag
                            Surface(
                                color = if (goal.isCompleted) {
                                    if (isDarkTheme) Color(0xFF133026) else GoalGreenTintLight
                                } else {
                                    if (isDarkTheme) PrimaryContainerDark else GoalPurpleTintLight
                                },
                                shape = RoundedCornerShape(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (goal.isCompleted) Icons.Rounded.Check else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = if (goal.isCompleted) GoalGreenAccent else accentPurple,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = if (goal.isCompleted) "Completed" else "Active",
                                        fontFamily = InterFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (goal.isCompleted) GoalGreenAccent else accentPurple
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = goal.title,
                            fontFamily = PoppinsFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 3-Dot Overflow Menu
                    Box {
                        IconButton(
                            onClick = { expandedMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Goal Options",
                                tint = TextGray,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = expandedMenu,
                            onDismissRequest = { expandedMenu = false },
                            modifier = Modifier.background(CardSurface)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Update Progress", color = TextDark, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.TrendingUp,
                                        contentDescription = null,
                                        tint = accentPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    expandedMenu = false
                                    onUpdateProgress()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (goal.isCompleted) "Mark as Active" else "Mark as Completed",
                                        color = TextDark,
                                        fontSize = 13.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = GoalGreenAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    expandedMenu = false
                                    onToggleComplete()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Goal", color = ErrorRed, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    expandedMenu = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Rounded Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                ) {
                    if (animatedProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Row: Metric Value + Colored Percentage Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = style.metricIcon,
                            contentDescription = null,
                            tint = style.tagTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${goal.currentMetricValue} / ${goal.targetMetricValue}",
                            fontFamily = InterFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                    }

                    Surface(
                        color = if (goal.isCompleted) {
                            if (isDarkTheme) Color(0xFF133026) else GoalGreenTintLight
                        } else {
                            style.softBg
                        },
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            text = "$progressPercent%",
                            fontFamily = PoppinsFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (goal.isCompleted) GoalGreenAccent else style.tagTextColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProgressBottomSheet(
    goal: GoalModel,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var currentValue by remember { mutableStateOf(goal.currentMetricValue) }
    val accentPurple = if (isDarkTheme) PrimaryPurpleDark else GoalPurpleAccentLight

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
                    text = "Update Goal Progress",
                    fontFamily = PoppinsFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextDark)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Current Progress Value",
                fontFamily = InterFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = InputFieldBg,
                border = BorderStroke(1.dp, InputFieldBorder)
            ) {
                BasicTextField(
                    value = currentValue,
                    onValueChange = { currentValue = it },
                    cursorBrush = SolidColor(TextDark),
                    textStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.padding(14.dp)) {
                            if (currentValue.isEmpty()) {
                                Text("Enter value (e.g. 50)", fontSize = 15.sp, color = TextGray)
                            }
                            inner()
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { onSave(currentValue.trim()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentPurple),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Update Progress",
                    fontFamily = InterFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
