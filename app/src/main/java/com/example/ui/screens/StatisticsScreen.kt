package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.CustomMealItemEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.components.MealThumbImage
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningOrangeMid
import com.example.ui.viewmodel.MainViewModel
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StatisticsScreen(
    classes: List<SchoolClassEntity>,
    students: List<StudentEntity>,
    allAttendance: List<AttendanceEntity>,
    weeklyMeals: List<MealPlanEntity>,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }

    var selectedFilter by remember { mutableStateOf(StatsPeriodFilter.MONTH) }
    var anchorMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var customStartMillis by remember { mutableStateOf<Long?>(null) }
    var customEndMillis by remember { mutableStateOf<Long?>(null) }
    var showSingleDatePicker by remember { mutableStateOf(false) }
    var showRangePicker by remember { mutableStateOf(false) }
    var selectedMealCategoryTab by remember { mutableIntStateOf(0) }

    val range = remember(
        selectedFilter,
        anchorMillis,
        customStartMillis,
        customEndMillis,
        locale,
        strings.statsQuarterFmt
    ) {
        StatisticsAggregator.computePeriodRange(
            filter = selectedFilter,
            anchorMillis = anchorMillis,
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
            locale = locale,
            quarterFmt = strings.statsQuarterFmt
        )
    }

    val stats = remember(selectedFilter, range, classes, students, allAttendance, weeklyMeals, locale) {
        StatisticsAggregator.computeStats(
            filter = selectedFilter,
            range = range,
            classes = classes,
            students = students,
            allAttendance = allAttendance,
            weeklyMeals = weeklyMeals,
            locale = locale
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val hPad = if (isPhone) 14.dp else 22.dp
        val vPad = if (isPhone) 12.dp else 16.dp

        LightScreenBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isPhone) Modifier else Modifier.statusBarsPadding())
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = hPad, vertical = vPad),
            verticalArrangement = Arrangement.spacedBy(if (isPhone) 14.dp else 16.dp)
        ) {
            Text(
                text = strings.statisticsTitle,
                style = if (isPhone) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            // Period filter selector card (Jour / Semaine / Mois / Trimestre / Année / Personnalisé)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (isPhone) 14.dp else 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val filterItems = listOf(
                        StatsPeriodFilter.DAY to strings.statsFilterDay,
                        StatsPeriodFilter.WEEK to strings.statsFilterWeek,
                        StatsPeriodFilter.MONTH to strings.statsFilterMonth,
                        StatsPeriodFilter.QUARTER to strings.statsFilterQuarter,
                        StatsPeriodFilter.YEAR to strings.statsFilterYear,
                        StatsPeriodFilter.CUSTOM to strings.statsFilterCustom
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filterItems.forEach { (filter, label) ->
                            val isSelected = selectedFilter == filter
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedFilter = filter
                                    if (filter == StatsPeriodFilter.CUSTOM && customStartMillis == null) {
                                        showRangePicker = true
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryViolet,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("stats_filter_${filter.name.lowercase(Locale.US)}")
                            )
                        }
                    }

                    // Exact date / period navigator + customizable calendar picker button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedFilter != StatsPeriodFilter.CUSTOM) {
                                IconButton(
                                    onClick = {
                                        anchorMillis = StatisticsAggregator.shiftPeriodAnchor(selectedFilter, anchorMillis, -1)
                                    },
                                    modifier = Modifier.testTag("stats_prev_period")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = strings.statsPrevPeriodDesc
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftLavender,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (selectedFilter == StatsPeriodFilter.CUSTOM) {
                                            showRangePicker = true
                                        } else {
                                            showSingleDatePicker = true
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selectedFilter == StatsPeriodFilter.CUSTOM) {
                                            Icons.Rounded.DateRange
                                        } else {
                                            Icons.Rounded.CalendarMonth
                                        },
                                        contentDescription = null,
                                        tint = PrimaryViolet,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = range.displayLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (selectedFilter != StatsPeriodFilter.CUSTOM) {
                                IconButton(
                                    onClick = {
                                        anchorMillis = StatisticsAggregator.shiftPeriodAnchor(selectedFilter, anchorMillis, +1)
                                    },
                                    modifier = Modifier.testTag("stats_next_period")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = strings.statsNextPeriodDesc
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = {
                                if (selectedFilter == StatsPeriodFilter.CUSTOM) {
                                    showRangePicker = true
                                } else {
                                    showSingleDatePicker = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("stats_pick_period_button")
                        ) {
                            Text(
                                text = if (selectedFilter == StatsPeriodFilter.CUSTOM) {
                                    strings.statsPickRangeButton
                                } else {
                                    strings.statsPickDateButton
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryViolet,
                                maxLines = 1
                            )
                        }
                    }

                    // Quick Quarter buttons when Trimestre is active
                    if (selectedFilter == StatsPeriodFilter.QUARTER) {
                        val anchorCal = remember(anchorMillis) {
                            Calendar.getInstance().apply { timeInMillis = anchorMillis }
                        }
                        val currentYear = anchorCal.get(Calendar.YEAR)
                        val activeQ = (anchorCal.get(Calendar.MONTH) / 3) + 1
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..4).forEach { q ->
                                val isQSelected = q == activeQ
                                FilterChip(
                                    selected = isQSelected,
                                    onClick = {
                                        val nextCal = Calendar.getInstance().apply {
                                            set(Calendar.YEAR, currentYear)
                                            set(Calendar.MONTH, (q - 1) * 3)
                                            set(Calendar.DAY_OF_MONTH, 1)
                                        }
                                        anchorMillis = nextCal.timeInMillis
                                    },
                                    label = {
                                        Text(
                                            text = String.format(locale, strings.statsQuarterFmt, q, currentYear),
                                            fontWeight = if (isQSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Summary KPI Row (Repas servis, Taux moyen, Jours actifs)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wideSummary = maxWidth >= 520.dp
                if (wideSummary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PeriodSummaryKpiCard(
                            value = "${stats.totalCheckIns}",
                            label = strings.statsTotalMealsServedLabel,
                            icon = Icons.Rounded.Restaurant,
                            accentColor = PrimaryViolet,
                            modifier = Modifier.weight(1f)
                        )
                        PeriodSummaryKpiCard(
                            value = "${stats.averageAttendanceRatePercent}%",
                            label = strings.statsAverageRateLabel,
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            accentColor = AcceptedGreenMid,
                            modifier = Modifier.weight(1f)
                        )
                        PeriodSummaryKpiCard(
                            value = "${stats.activeDaysCount}",
                            label = String.format(locale, strings.statsActiveDaysFmt, stats.activeDaysCount),
                            icon = Icons.Rounded.EventAvailable,
                            accentColor = ChartOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PeriodSummaryKpiCard(
                            value = "${stats.totalCheckIns}",
                            label = strings.statsTotalMealsServedLabel,
                            icon = Icons.Rounded.Restaurant,
                            accentColor = PrimaryViolet,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PeriodSummaryKpiCard(
                                value = "${stats.averageAttendanceRatePercent}%",
                                label = strings.statsAverageRateLabel,
                                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                accentColor = AcceptedGreenMid,
                                modifier = Modifier.weight(1f)
                            )
                            PeriodSummaryKpiCard(
                                value = "${stats.activeDaysCount}",
                                label = String.format(locale, strings.statsActiveDaysFmt, stats.activeDaysCount),
                                icon = Icons.Rounded.EventAvailable,
                                accentColor = ChartOrange,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Attendance Evolution Bar Chart Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (isPhone) 16.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.statsDailyBreakdownTitle,
                        style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (stats.totalCheckIns == 0) {
                        Text(
                            text = strings.statsNoPeriodRecords,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        PeriodBarChart(bars = stats.dailyBars)
                    }
                }
            }

            // Methods breakdown cards (filtered by selected period!)
            val totalPeriodRecords = stats.totalCheckIns.coerceAtLeast(1)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 560.dp
                val isVeryNarrow = maxWidth < 360.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MethodStatCard(
                            title = strings.methodStatFacial,
                            count = stats.facialCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.facialCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.FaceRetouchingNatural,
                            color = PrimaryViolet,
                            modifier = Modifier.weight(1f)
                        )
                        MethodStatCard(
                            title = strings.methodStatQr,
                            count = stats.qrCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.qrCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.QrCode2,
                            color = ChartBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MethodStatCard(
                            title = strings.methodStatManual,
                            count = stats.manualCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.manualCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.TouchApp,
                            color = WarningOrangeMid,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (isVeryNarrow) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MethodStatCard(
                            title = strings.methodStatFacial,
                            count = stats.facialCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.facialCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.FaceRetouchingNatural,
                            color = PrimaryViolet,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MethodStatCard(
                            title = strings.methodStatQr,
                            count = stats.qrCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.qrCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.QrCode2,
                            color = ChartBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MethodStatCard(
                            title = strings.methodStatManual,
                            count = stats.manualCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.manualCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.TouchApp,
                            color = WarningOrangeMid,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MethodStatCard(
                            title = strings.methodStatFacial,
                            count = stats.facialCount,
                            pct = if (stats.totalCheckIns == 0) 0 else (stats.facialCount * 100) / totalPeriodRecords,
                            icon = Icons.Rounded.FaceRetouchingNatural,
                            color = PrimaryViolet,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MethodStatCard(
                                title = strings.methodStatQr,
                                count = stats.qrCount,
                                pct = if (stats.totalCheckIns == 0) 0 else (stats.qrCount * 100) / totalPeriodRecords,
                                icon = Icons.Rounded.QrCode2,
                                color = ChartBlue,
                                modifier = Modifier.weight(1f)
                            )
                            MethodStatCard(
                                title = strings.methodStatManual,
                                count = stats.manualCount,
                                pct = if (stats.totalCheckIns == 0) 0 else (stats.manualCount * 100) / totalPeriodRecords,
                                icon = Icons.Rounded.TouchApp,
                                color = WarningOrangeMid,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Consommation par classe Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (isPhone) 16.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.statsClassConsumptionTitle,
                        style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (stats.classConsumption.isEmpty()) {
                        Text(
                            text = strings.statsNoPeriodRecords,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        stats.classConsumption.forEach { clsStat ->
                            val teacherSuffix = clsStat.teacherName.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${clsStat.className}$teacherSuffix",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = String.format(
                                            locale,
                                            strings.statsClassMealsCountFmt,
                                            clsStat.servingsCount,
                                            clsStat.sharePercent
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryViolet,
                                        maxLines = 1
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (clsStat.sharePercent / 100f).coerceIn(0f, 1f) },
                                    color = Color(clsStat.colorHex),
                                    trackColor = Color(clsStat.colorHex).copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }

            // Choix des repas servis (Plats principaux / 2èmes plats / Desserts)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (isPhone) 16.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.statsMealChoicesTitle,
                        style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val courseTabs = listOf(
                            strings.statsMainDishesSection,
                            strings.statsSidesSection,
                            strings.statsDessertsSection
                        )
                        courseTabs.forEachIndexed { idx, tabLabel ->
                            val selected = selectedMealCategoryTab == idx
                            FilterChip(
                                selected = selected,
                                onClick = { selectedMealCategoryTab = idx },
                                label = {
                                    Text(
                                        text = tabLabel,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryViolet,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("stats_meals_tab_$idx")
                            )
                        }
                    }

                    HorizontalDivider(color = SubtleBorder)

                    val activeChoices = when (selectedMealCategoryTab) {
                        1 -> stats.sideDishChoices
                        2 -> stats.dessertChoices
                        else -> stats.mainDishChoices
                    }

                    if (activeChoices.isEmpty()) {
                        Text(
                            text = strings.statsNoPeriodRecords,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        activeChoices.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = item.photoUri,
                                    styleKey = item.styleKey,
                                    contentDescription = item.name,
                                    size = 46.dp,
                                    isDessert = item.category == CustomMealItemEntity.CATEGORY_DESSERT,
                                    dessertKeyOrName = item.name,
                                    isSide = item.category == CustomMealItemEntity.CATEGORY_SIDE,
                                    sideKeyOrName = item.name
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${String.format(locale, strings.statsServingsCountFmt, item.count)} (${item.percentage}%)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryViolet,
                                            maxLines = 1
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                        color = when (item.category) {
                                            CustomMealItemEntity.CATEGORY_SIDE -> AcceptedGreenMid
                                            CustomMealItemEntity.CATEGORY_DESSERT -> GoldAccent
                                            else -> PrimaryViolet
                                        },
                                        trackColor = SoftLavender,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSingleDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = anchorMillis)
        DatePickerDialog(
            onDismissRequest = { showSingleDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { anchorMillis = it }
                        showSingleDatePicker = false
                    }
                ) {
                    Text(strings.statsApplyRangeButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSingleDatePicker = false }) {
                    Text(strings.cancelButton)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showRangePicker) {
        val rangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = customStartMillis ?: range.startMillis,
            initialSelectedEndDateMillis = customEndMillis ?: range.endMillis
        )
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val s = rangeState.selectedStartDateMillis
                        val e = rangeState.selectedEndDateMillis ?: s
                        if (s != null) {
                            customStartMillis = s
                            customEndMillis = e
                            selectedFilter = StatsPeriodFilter.CUSTOM
                        }
                        showRangePicker = false
                    }
                ) {
                    Text(strings.statsApplyRangeButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) {
                    Text(strings.cancelButton)
                }
            }
        ) {
            DateRangePicker(
                state = rangeState,
                title = {
                    Text(
                        text = strings.statsCustomRangeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                },
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Composable
private fun PeriodSummaryKpiCard(
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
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

@Composable
private fun PeriodBarChart(bars: List<StatsBarPoint>) {
    val maxVal = (bars.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val ratio = (bar.count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "${bar.count}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (bar.count > 0) PrimaryViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(92.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((92f * ratio).coerceAtLeast(if (bar.count > 0) 8f else 3f).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (bar.count > 0) PrimaryViolet else SubtleBorder)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = bar.label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MethodStatCard(
    title: String,
    count: Int,
    pct: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Text(
                text = "$count ($pct%)",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
