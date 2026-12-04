package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AttendanceEntity
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartPurple
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.KpiBlueBg
import com.example.ui.theme.KpiGreenBg
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.PrimaryViolet
import com.example.ui.viewmodel.ClassShareSlice
import com.example.ui.viewmodel.DailyTrendPoint

@Composable
fun DashboardScreen(
    presentCount: Int,
    absentCount: Int,
    attendanceRate: Int,
    weeklyTrend: List<DailyTrendPoint>,
    classDistribution: List<ClassShareSlice>,
    recentAttendance: List<AttendanceEntity>,
    onOpenTvDisplay: () -> Unit,
    onCreateBackup: () -> Unit,
    onGoToCheckIn: () -> Unit,
    onCastToTv: () -> Unit = onOpenTvDisplay,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val strings = LocalHorizonStrings.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val isVeryNarrow = maxWidth < 360.dp
        val hPad = if (isPhone) 14.dp else 22.dp
        val vPad = if (isPhone) 12.dp else 16.dp

        LightScreenBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isPhone) Modifier else Modifier.statusBarsPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = vPad),
            verticalArrangement = Arrangement.spacedBy(if (isPhone) 14.dp else 18.dp)
        ) {
            // Top bar with "Tableau de bord" and "Directeur v" profile pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.dashboardTitle,
                    style = if (isPhone) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .heightIn(min = 44.dp)
                            .testTag("director_menu_chip")
                            .clickable { menuExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isVeryNarrow) 10.dp else 12.dp,
                                vertical = 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isVeryNarrow) 26.dp else 30.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryViolet.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = PrimaryViolet,
                                    modifier = Modifier.size(if (isVeryNarrow) 16.dp else 18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.directorRole,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = strings.directorMenuDesc,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.directorCastToTvButton, fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Rounded.Cast, contentDescription = null, tint = PrimaryViolet) },
                            onClick = {
                                menuExpanded = false
                                onCastToTv()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.launchTv169) },
                            leadingIcon = { Icon(Icons.Rounded.Tv, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenTvDisplay()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.switchToCheckIn) },
                            onClick = {
                                menuExpanded = false
                                onGoToCheckIn()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.immediateLocalBackup) },
                            onClick = {
                                menuExpanded = false
                                onCreateBackup()
                            }
                        )
                    }
                }
            }

            // 3 KPI Cards matching Middle-Right prototype
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 560.dp
                val stackAll = maxWidth < 330.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        KpiStatCard(
                            value = "$presentCount",
                            label = strings.dashboardCheckedInToday,
                            icon = Icons.Rounded.Groups,
                            iconColor = ChartBlue,
                            tintBg = KpiBlueBg,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            value = "$absentCount",
                            label = strings.dashboardAbsent,
                            icon = Icons.Outlined.EventAvailable,
                            iconColor = AcceptedGreenMid,
                            tintBg = KpiGreenBg,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            value = "$attendanceRate%",
                            label = strings.dashboardAttendanceRate,
                            icon = Icons.Rounded.TrendingUp,
                            iconColor = ChartPurple,
                            tintBg = KpiPurpleBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (stackAll) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiStatCard(
                            value = "$presentCount",
                            label = strings.dashboardCheckedInToday,
                            icon = Icons.Rounded.Groups,
                            iconColor = ChartBlue,
                            tintBg = KpiBlueBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                        KpiStatCard(
                            value = "$absentCount",
                            label = strings.dashboardAbsent,
                            icon = Icons.Outlined.EventAvailable,
                            iconColor = AcceptedGreenMid,
                            tintBg = KpiGreenBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                        KpiStatCard(
                            value = "$attendanceRate%",
                            label = strings.dashboardAttendanceRate,
                            icon = Icons.Rounded.TrendingUp,
                            iconColor = ChartPurple,
                            tintBg = KpiPurpleBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiStatCard(
                            value = "$presentCount",
                            label = strings.dashboardCheckedInToday,
                            icon = Icons.Rounded.Groups,
                            iconColor = ChartBlue,
                            tintBg = KpiBlueBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiStatCard(
                                value = "$absentCount",
                                label = strings.dashboardAbsent,
                                icon = Icons.Outlined.EventAvailable,
                                iconColor = AcceptedGreenMid,
                                tintBg = KpiGreenBg,
                                modifier = Modifier.weight(1f)
                            )
                            KpiStatCard(
                                value = "$attendanceRate%",
                                label = strings.dashboardAttendanceRate,
                                icon = Icons.Rounded.TrendingUp,
                                iconColor = ChartPurple,
                                tintBg = KpiPurpleBg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2 Charts Row: "Évolution des pointages" + "Par classe"
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TrendLineChartCard(
                            points = weeklyTrend,
                            modifier = Modifier.weight(1.35f)
                        )
                        ClassDonutChartCard(
                            slices = classDistribution,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TrendLineChartCard(
                            points = weeklyTrend,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ClassDonutChartCard(
                            slices = classDistribution,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Recent passages live summary card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(if (isPhone) 14.dp else 18.dp)) {
                    Text(
                        text = strings.recentPassagesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (recentAttendance.isEmpty()) {
                        Text(
                            text = strings.noRecentPassages,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        recentAttendance.take(4).forEach { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(AcceptedGreenMid)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = rec.studentName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = rec.className,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rec.timeFormatted,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryViolet,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    iconColor: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(tintBg.copy(alpha = 0.65f), MaterialTheme.colorScheme.surface)
                    )
                )
        ) {
            val compactCard = maxWidth < 190.dp
            if (compactCard) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(iconColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = value,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(iconColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = iconColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendLineChartCard(
    points: List<DailyTrendPoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = LocalHorizonStrings.current.attendanceTrendTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))

            val maxVal = (points.maxOfOrNull { it.count } ?: 30).coerceAtLeast(10)
            val yTicks = listOf(maxVal, (maxVal * 2) / 3, maxVal / 3, 0)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.height(148.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { t ->
                        Text(
                            text = "$t",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val gridColor = Color(0xFFE2E8F0)

                        for (i in 0..3) {
                            val y = h * (i / 3f)
                            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                        }

                        if (points.isNotEmpty()) {
                            val stepX = if (points.size > 1) w / (points.size - 1) else w
                            val coords = points.mapIndexed { idx, pt ->
                                val x = if (points.size > 1) idx * stepX else w / 2f
                                val ratio = (pt.count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                val y = h - (ratio * (h - 12f)) - 6f
                                Offset(x, y)
                            }

                            val linePath = Path().apply {
                                coords.forEachIndexed { idx, offset ->
                                    if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                                }
                            }
                            drawPath(
                                path = linePath,
                                color = ChartBlue,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )

                            coords.forEach { pt ->
                                drawCircle(Color.White, radius = 5.5.dp.toPx(), center = pt)
                                drawCircle(
                                    color = ChartBlue,
                                    radius = 4.dp.toPx(),
                                    center = pt,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        points.forEach { pt ->
                            Text(
                                text = pt.dayLabel,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassDonutChartCard(
    slices: List<ClassShareSlice>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isVeryCompact = maxWidth < 290.dp
            val isCompactCard = maxWidth < 380.dp
            val donutSize = if (isCompactCard) 108.dp else 134.dp
            val strokeDp = if (isCompactCard) 19.dp else 24.dp

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = LocalHorizonStrings.current.byClassTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (isVeryCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DonutCanvas(slices = slices, donutSize = donutSize, strokeDp = strokeDp)
                        DonutLegend(slices = slices, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DonutCanvas(slices = slices, donutSize = donutSize, strokeDp = strokeDp)
                        Spacer(modifier = Modifier.width(14.dp))
                        DonutLegend(slices = slices, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutCanvas(
    slices: List<ClassShareSlice>,
    donutSize: androidx.compose.ui.unit.Dp,
    strokeDp: androidx.compose.ui.unit.Dp
) {
    Canvas(
        modifier = Modifier
            .size(donutSize)
            .padding(6.dp)
    ) {
        val strokeW = strokeDp.toPx()
        val diameter = size.minDimension - strokeW
        val topLeft = Offset(strokeW / 2f, strokeW / 2f)
        val total = slices.sumOf { it.count }.coerceAtLeast(1)
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = (slice.count.toFloat() / total.toFloat()) * 360f
            drawArc(
                color = Color(slice.colorHex),
                startAngle = startAngle,
                sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun DonutLegend(
    slices: List<ClassShareSlice>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        slices.forEach { slice ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(slice.colorHex))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = slice.level,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${slice.percentage}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
