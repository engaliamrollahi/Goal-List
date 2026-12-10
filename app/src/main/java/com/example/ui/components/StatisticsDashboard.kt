package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguageTone
import com.example.model.EconomyState
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.ui.theme.LocalAppPreferences
import com.example.util.LocalizationHelper

@Composable
fun StatsDashboardScreen(
    goals: List<Goal>,
    economy: EconomyState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "stats_header") {
                Beveled3DCard(enableShimmer = true, contentPadding = PaddingValues(14.dp)) { palette ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.testTag("stats_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isEnglish) "Back" else "بازگشت",
                                    tint = palette.accentColor
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = if (isEnglish) "Analytics & Streaks Dashboard" else "داشبورد آمار، نمودارها و استریک",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.contentColor
                                )
                                Text(
                                    text = if (isEnglish) "Live completion graphs, streaks & category breakdown" else "تحلیل تصویری نرخ تکمیل، روند روزانه و دسته‌بندی اهداف",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.secondaryContentColor
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = palette.accentColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            item(key = "streak_momentum_card") {
                StreakMomentumCard(goals = goals, economy = economy)
            }

            item(key = "completion_donut_card") {
                CompletionDonutCard(goals = goals)
            }

            item(key = "activity_trend_card") {
                DailyActivityTrendCard(economy = economy)
            }

            item(key = "category_breakdown_card") {
                CategoryBreakdownChartCard(goals = goals)
            }
        }
    }
}

@Composable
fun StreakMomentumCard(
    goals: List<Goal>,
    economy: EconomyState
) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    val totalMilestones = goals.sumOf { it.milestones.size }
    val doneMilestones = goals.sumOf { it.completedMilestones.size }
    val recent14 = remember(economy.dailyActivityMap) {
        LocalizationHelper.recentDateKeys(14).map { (key, label) ->
            Triple(key, label, economy.dailyActivityMap[key] ?: 0)
        }
    }

    Beveled3DCard(modifier = Modifier.testTag("streak_momentum_card")) { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEnglish) "Streaks & 14-Day Activity" else "استریک روزانه و فعالیت ۱۴ روز اخیر",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentColor
                )
            }
            Surface(
                color = Color(0x33F97316),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFFDBA74))
            ) {
                Text(
                    text = "${LocalizationHelper.formatNumber(economy.currentStreakDays, usePersian)} ${if (isEnglish) "days" else "روز متوالی"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFED7AA),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatTile(
                title = if (isEnglish) "Current Streak" else "استریک فعلی",
                value = "${LocalizationHelper.formatNumber(economy.currentStreakDays, usePersian)} روز",
                accent = Color(0xFFF97316),
                modifier = Modifier.weight(1f)
            )
            MiniStatTile(
                title = if (isEnglish) "Best Streak" else "بهترین رکورد",
                value = "${LocalizationHelper.formatNumber(economy.bestStreakDays, usePersian)} روز",
                accent = Color(0xFFFBBF24),
                modifier = Modifier.weight(1f)
            )
            MiniStatTile(
                title = if (isEnglish) "Sub-tasks" else "زیرمراحل انجام‌شده",
                value = "${LocalizationHelper.formatNumber(doneMilestones, usePersian)}/${LocalizationHelper.formatNumber(totalMilestones, usePersian)}",
                accent = Color(0xFF34D399),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (isEnglish) "14-Day Heatmap" else "نقشه حرارتی فعالیت ۱۴ روزه",
            style = MaterialTheme.typography.labelSmall,
            color = palette.secondaryContentColor
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            recent14.forEach { (_, label, count) ->
                val bg = when {
                    count >= 4 -> Color(0xFF10B981)
                    count >= 2 -> Color(0xFF34D399).copy(alpha = 0.78f)
                    count == 1 -> Color(0xFF6EE7B7).copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.14f)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(bg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (count > 0) {
                            Text(
                                text = LocalizationHelper.formatNumber(count, usePersian),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF06281E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label.substringAfter('/'),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryContentColor
                    )
                }
            }
        }
    }
}

@Composable
fun CompletionDonutCard(goals: List<Goal>) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    val total = goals.size
    val completed = goals.count { it.completed }
    val inProgress = goals.count { !it.completed && it.progress > 0L }
    val notStarted = (total - completed - inProgress).coerceAtLeast(0)
    val completionPct = if (total == 0) 0 else ((completed.toFloat() / total) * 100f).toInt().coerceIn(0, 100)

    val sweepCompleted by animateFloatAsState(
        targetValue = if (total == 0) 0f else (completed.toFloat() / total) * 360f,
        animationSpec = tween(700),
        label = "donut_completed"
    )
    val sweepInProgress by animateFloatAsState(
        targetValue = if (total == 0) 0f else (inProgress.toFloat() / total) * 360f,
        animationSpec = tween(700),
        label = "donut_progress"
    )
    val sweepNotStarted by animateFloatAsState(
        targetValue = if (total == 0) 360f else (notStarted.toFloat() / total) * 360f,
        animationSpec = tween(700),
        label = "donut_todo"
    )

    Beveled3DCard(modifier = Modifier.testTag("completion_donut_card")) { palette ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.PieChart, contentDescription = null, tint = palette.accentColor)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnglish) "Goal Completion Rate" else "نمودار نرخ تکمیل اهداف",
                style = MaterialTheme.typography.titleMedium,
                color = palette.contentColor
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 22.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    if (total > 0) {
                        var start = -90f
                        if (sweepCompleted > 0f) {
                            drawArc(
                                color = Color(0xFF10B981),
                                startAngle = start,
                                sweepAngle = sweepCompleted,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            start += sweepCompleted
                        }
                        if (sweepInProgress > 0f) {
                            drawArc(
                                color = Color(0xFF38BDF8),
                                startAngle = start,
                                sweepAngle = sweepInProgress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            start += sweepInProgress
                        }
                        if (sweepNotStarted > 0f) {
                            drawArc(
                                color = Color(0xFFF59E0B),
                                startAngle = start,
                                sweepAngle = sweepNotStarted,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${LocalizationHelper.formatNumber(completionPct, usePersian)}٪",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.contentColor
                    )
                    Text(
                        text = if (isEnglish) "Done" else "تکمیل",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryContentColor
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DonutLegendRow(
                    color = Color(0xFF10B981),
                    label = if (isEnglish) "Completed" else "تکمیل‌شده",
                    value = LocalizationHelper.formatNumber(completed, usePersian),
                    textColor = palette.contentColor
                )
                DonutLegendRow(
                    color = Color(0xFF38BDF8),
                    label = if (isEnglish) "In Progress" else "در جریان",
                    value = LocalizationHelper.formatNumber(inProgress, usePersian),
                    textColor = palette.contentColor
                )
                DonutLegendRow(
                    color = Color(0xFFF59E0B),
                    label = if (isEnglish) "Not Started" else "شروع‌نشده",
                    value = LocalizationHelper.formatNumber(notStarted, usePersian),
                    textColor = palette.contentColor
                )
                if (total == 0) {
                    Text(
                        text = if (isEnglish) "Add a goal to populate your live chart." else "برای نمایش آمار واقعی، اولین هدف را ثبت کنید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryContentColor
                    )
                }
            }
        }
    }
}

@Composable
fun DailyActivityTrendCard(economy: EconomyState) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    var windowDays by remember { mutableIntStateOf(7) }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }

    val series = remember(economy.dailyActivityMap, windowDays) {
        LocalizationHelper.recentDateKeys(windowDays).map { (key, label) ->
            Triple(key, label, economy.dailyActivityMap[key] ?: 0)
        }
    }
    val maxCount = (series.maxOfOrNull { it.third } ?: 0).coerceAtLeast(3)

    Beveled3DCard(modifier = Modifier.testTag("activity_trend_card")) { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = palette.accentColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEnglish) "Daily Progress Graph" else "نمودار روند فعالیت روزانه",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentColor
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = windowDays == 7,
                    onClick = { windowDays = 7; selectedIdx = null },
                    label = { Text(if (isEnglish) "7D" else "۷ روز") }
                )
                FilterChip(
                    selected = windowDays == 14,
                    onClick = { windowDays = 14; selectedIdx = null },
                    label = { Text(if (isEnglish) "14D" else "۱۴ روز") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val n = series.size.coerceAtLeast(2)
                val stepX = size.width / (n - 1).coerceAtLeast(1)
                val chartH = size.height - 8.dp.toPx()

                // Horizontal dashed guide lines
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                for (g in 0..2) {
                    val y = (chartH / 2f) * g
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                // Bar backdrop + trend points
                val points = series.mapIndexed { idx, (_, _, count) ->
                    val x = idx * stepX
                    val ratio = (count.toFloat() / maxCount).coerceIn(0f, 1f)
                    val y = chartH - (ratio * (chartH - 12.dp.toPx()))
                    Offset(x, y)
                }

                val barWidth = (size.width / (n * 2.2f)).coerceIn(8.dp.toPx(), 20.dp.toPx())
                points.forEachIndexed { idx, pt ->
                    val barHeight = (chartH - pt.y).coerceAtLeast(3.dp.toPx())
                    drawRoundRect(
                        color = if (selectedIdx == idx) Color(0xFFFBBF24) else palette.accentColor.copy(alpha = 0.35f),
                        topLeft = Offset((pt.x - barWidth / 2f).coerceIn(0f, size.width - barWidth), pt.y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }

                // Gradient area under trend line
                if (points.size >= 2) {
                    val areaPath = Path().apply {
                        moveTo(points.first().x, chartH)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, chartH)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF34D399).copy(alpha = 0.32f), Color.Transparent)
                        )
                    )
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = Color(0xFF34D399),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                points.forEachIndexed { idx, pt ->
                    drawCircle(
                        color = if (selectedIdx == idx) Color(0xFFFBBF24) else Color.White,
                        radius = if (selectedIdx == idx) 6.dp.toPx() else 4.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            series.forEachIndexed { idx, (_, label, count) ->
                Text(
                    text = if (windowDays == 7 || idx % 2 == 0) LocalizationHelper.formatDigits(label, usePersian) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedIdx == idx) Color(0xFFFBBF24) else palette.secondaryContentColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIdx = idx }
                )
            }
        }

        val inspected = selectedIdx?.let { series.getOrNull(it) }
        if (inspected != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isEnglish) {
                    "Day ${inspected.second}: ${inspected.third} actions recorded"
                } else {
                    "تاریخ ${LocalizationHelper.formatDigits(inspected.second, usePersian)}: ${LocalizationHelper.formatNumber(inspected.third, usePersian)} پیشرفت ثبت‌شده"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFBBF24)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryBreakdownChartCard(goals: List<Goal>) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    Beveled3DCard(modifier = Modifier.testTag("category_breakdown_card")) { palette ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnglish) "Category Breakdown & Color Coding" else "نمودار تفکیکی دسته‌بندی‌ها با کد رنگی",
                style = MaterialTheme.typography.titleMedium,
                color = palette.contentColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GoalCategory.entries.forEach { category ->
                val catGoals = goals.filter { it.categoryEnum() == category }
                val avgPct = if (catGoals.isEmpty()) 0 else (catGoals.sumOf { it.progress.toInt() } / catGoals.size).coerceIn(0, 100)
                val barRatio by animateFloatAsState(
                    targetValue = avgPct / 100f,
                    animationSpec = tween(550),
                    label = "cat_bar_${category.name}"
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(category.accentColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(category.icon, contentDescription = null, tint = category.accentColor, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isEnglish) category.englishLabel else category.persianLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.contentColor
                            )
                        }
                        Text(
                            text = "${LocalizationHelper.formatNumber(catGoals.size, usePersian)} ${if (isEnglish) "goals" else "هدف"} • ${LocalizationHelper.formatNumber(avgPct, usePersian)}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentColor
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.16f),
                            size = size,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                        if (barRatio > 0f) {
                            drawRoundRect(
                                color = category.accentColor,
                                size = Size(size.width * barRatio, size.height),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.25f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
            Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun DonutLegendRow(
    color: Color,
    label: String,
    value: String,
    textColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = textColor)
        }
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
    }
}
