package com.example.ui.screens

import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.CustomMealItemEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class StatsPeriodFilter {
    DAY,
    WEEK,
    MONTH,
    QUARTER,
    YEAR,
    CUSTOM
}

data class StatsDateRange(
    val startDateKey: String,
    val endDateKey: String,
    val displayLabel: String,
    val startMillis: Long,
    val endMillis: Long
)

data class StatsBarPoint(
    val label: String,
    val count: Int
)

data class ClassConsumptionStat(
    val className: String,
    val teacherName: String,
    val colorHex: Long,
    val servingsCount: Int,
    val sharePercent: Int,
    val attendanceRatePercent: Int,
    val activeStudentCount: Int
)

data class MealChoiceStat(
    val name: String,
    val count: Int,
    val percentage: Int,
    val category: String,
    val styleKey: String,
    val photoUri: String?
)

data class StatsComputationResult(
    val range: StatsDateRange,
    val filteredRecords: List<AttendanceEntity>,
    val totalCheckIns: Int,
    val activeDaysCount: Int,
    val averageAttendanceRatePercent: Int,
    val facialCount: Int,
    val qrCount: Int,
    val manualCount: Int,
    val dailyBars: List<StatsBarPoint>,
    val classConsumption: List<ClassConsumptionStat>,
    val mainDishChoices: List<MealChoiceStat>,
    val sideDishChoices: List<MealChoiceStat>,
    val dessertChoices: List<MealChoiceStat>
)

object StatisticsAggregator {

    private fun dateKeyFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun parseDateKeyMillis(dateKey: String): Long? {
        return runCatching {
            val parsed = dateKeyFormatter().parse(dateKey) ?: return@runCatching null
            parsed.time
        }.getOrNull()
    }

    fun formatDateKey(millis: Long): String =
        dateKeyFormatter().format(Date(millis))

    fun shiftPeriodAnchor(
        filter: StatsPeriodFilter,
        anchorMillis: Long,
        delta: Int
    ): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = anchorMillis }
        when (filter) {
            StatsPeriodFilter.DAY -> cal.add(Calendar.DAY_OF_YEAR, delta)
            StatsPeriodFilter.WEEK -> cal.add(Calendar.WEEK_OF_YEAR, delta)
            StatsPeriodFilter.MONTH -> cal.add(Calendar.MONTH, delta)
            StatsPeriodFilter.QUARTER -> cal.add(Calendar.MONTH, delta * 3)
            StatsPeriodFilter.YEAR -> cal.add(Calendar.YEAR, delta)
            StatsPeriodFilter.CUSTOM -> Unit
        }
        return cal.timeInMillis
    }

    fun computePeriodRange(
        filter: StatsPeriodFilter,
        anchorMillis: Long,
        customStartMillis: Long?,
        customEndMillis: Long?,
        locale: Locale,
        quarterFmt: String
    ): StatsDateRange {
        val anchorCal = Calendar.getInstance().apply {
            timeInMillis = anchorMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val keyFmt = dateKeyFormatter()
        val shortFmt = SimpleDateFormat("dd MMM", locale)
        val fullDayFmt = SimpleDateFormat("dd MMM yyyy", locale)
        val monthYearFmt = SimpleDateFormat("MMMM yyyy", locale)
        val compactRangeFmt = SimpleDateFormat("dd/MM/yyyy", locale)

        return when (filter) {
            StatsPeriodFilter.DAY -> {
                val startKey = keyFmt.format(anchorCal.time)
                val label = fullDayFmt.format(anchorCal.time).replaceFirstChar { it.uppercase(locale) }
                StatsDateRange(
                    startDateKey = startKey,
                    endDateKey = startKey,
                    displayLabel = label,
                    startMillis = anchorCal.timeInMillis,
                    endMillis = anchorCal.timeInMillis
                )
            }

            StatsPeriodFilter.WEEK -> {
                // Algerian school week starts on Sunday
                val startCal = (anchorCal.clone() as Calendar).apply {
                    firstDayOfWeek = Calendar.SUNDAY
                    while (get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                        add(Calendar.DAY_OF_YEAR, -1)
                    }
                }
                val endCal = (startCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 6)
                }
                StatsDateRange(
                    startDateKey = keyFmt.format(startCal.time),
                    endDateKey = keyFmt.format(endCal.time),
                    displayLabel = "${shortFmt.format(startCal.time)} – ${fullDayFmt.format(endCal.time)}",
                    startMillis = startCal.timeInMillis,
                    endMillis = endCal.timeInMillis
                )
            }

            StatsPeriodFilter.MONTH -> {
                val startCal = (anchorCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val endCal = (startCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }
                val label = monthYearFmt.format(startCal.time).replaceFirstChar { it.uppercase(locale) }
                StatsDateRange(
                    startDateKey = keyFmt.format(startCal.time),
                    endDateKey = keyFmt.format(endCal.time),
                    displayLabel = label,
                    startMillis = startCal.timeInMillis,
                    endMillis = endCal.timeInMillis
                )
            }

            StatsPeriodFilter.QUARTER -> {
                val month = anchorCal.get(Calendar.MONTH)
                val quarterIndex = (month / 3) + 1
                val quarterStartMonth = (quarterIndex - 1) * 3
                val year = anchorCal.get(Calendar.YEAR)
                val startCal = (anchorCal.clone() as Calendar).apply {
                    set(Calendar.MONTH, quarterStartMonth)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val endCal = (startCal.clone() as Calendar).apply {
                    set(Calendar.MONTH, quarterStartMonth + 2)
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }
                val qLabel = String.format(locale, quarterFmt, quarterIndex, year)
                StatsDateRange(
                    startDateKey = keyFmt.format(startCal.time),
                    endDateKey = keyFmt.format(endCal.time),
                    displayLabel = "$qLabel (${shortFmt.format(startCal.time)} – ${shortFmt.format(endCal.time)})",
                    startMillis = startCal.timeInMillis,
                    endMillis = endCal.timeInMillis
                )
            }

            StatsPeriodFilter.YEAR -> {
                val year = anchorCal.get(Calendar.YEAR)
                val startCal = (anchorCal.clone() as Calendar).apply {
                    set(Calendar.MONTH, Calendar.JANUARY)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val endCal = (anchorCal.clone() as Calendar).apply {
                    set(Calendar.MONTH, Calendar.DECEMBER)
                    set(Calendar.DAY_OF_MONTH, 31)
                }
                StatsDateRange(
                    startDateKey = keyFmt.format(startCal.time),
                    endDateKey = keyFmt.format(endCal.time),
                    displayLabel = year.toString(),
                    startMillis = startCal.timeInMillis,
                    endMillis = endCal.timeInMillis
                )
            }

            StatsPeriodFilter.CUSTOM -> {
                val rawStart = customStartMillis ?: anchorCal.timeInMillis
                val rawEnd = customEndMillis ?: rawStart
                val minMillis = minOf(rawStart, rawEnd)
                val maxMillis = maxOf(rawStart, rawEnd)
                val startCal = Calendar.getInstance().apply {
                    timeInMillis = minMillis
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val endCal = Calendar.getInstance().apply {
                    timeInMillis = maxMillis
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startStr = compactRangeFmt.format(startCal.time)
                val endStr = compactRangeFmt.format(endCal.time)
                val label = if (startStr == endStr) startStr else "$startStr – $endStr"
                StatsDateRange(
                    startDateKey = keyFmt.format(startCal.time),
                    endDateKey = keyFmt.format(endCal.time),
                    displayLabel = label,
                    startMillis = startCal.timeInMillis,
                    endMillis = endCal.timeInMillis
                )
            }
        }
    }

    fun computeStats(
        filter: StatsPeriodFilter,
        range: StatsDateRange,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        allAttendance: List<AttendanceEntity>,
        weeklyMeals: List<MealPlanEntity>,
        locale: Locale
    ): StatsComputationResult {
        val filtered = allAttendance.filter { rec ->
            val key = rec.dateKey.trim()
            key.isNotEmpty() && key >= range.startDateKey && key <= range.endDateKey
        }
        val activeStudents = students.filter { it.isActive }
        val activeDaysCount = filtered.map { it.dateKey }.distinct().size
        val totalCheckIns = filtered.size
        val denominator = (activeStudents.size * activeDaysCount.coerceAtLeast(1)).coerceAtLeast(1)
        val avgRate = if (totalCheckIns == 0) 0 else ((totalCheckIns * 100f) / denominator).toInt().coerceIn(0, 100)

        val facialCount = filtered.count { it.method == "FACIAL" }
        val qrCount = filtered.count { it.method == "QR_BADGE" }
        val manualCount = filtered.count { it.method == "MANUEL" }

        val dailyBars = buildTrendBars(filter, range, filtered, locale)
        val classConsumption = buildClassConsumption(classes, activeStudents, filtered, activeDaysCount)

        val mealMap = MealPlanEntity.defaultWeekMeals().associateBy { it.dayIndex }.toMutableMap()
        weeklyMeals.forEach { mealMap[it.dayIndex] = it }

        val mainCounts = linkedMapOf<String, Pair<Int, MealPlanEntity>>()
        val sideCounts = linkedMapOf<String, Pair<Int, MealPlanEntity>>()
        val dessertCounts = linkedMapOf<String, Pair<Int, MealPlanEntity>>()

        filtered.forEach { rec ->
            val dayIdx = schoolDayIndexFromDateKey(rec.dateKey)
            val meal = mealMap[dayIdx] ?: MealPlanEntity.defaultWeekMeals()[dayIdx]
            val mainName = meal.mainDish.trim().ifBlank { MealPlanEntity.defaultWeekMeals()[dayIdx].mainDish }
            val sideName = meal.sideDish.trim().ifBlank { MealPlanEntity.DEFAULT_SIDE_DISH }
            val dessertName = meal.dessert.trim().ifBlank { MealPlanEntity.defaultWeekMeals()[dayIdx].dessert }

            val curMain = mainCounts[mainName]
            mainCounts[mainName] = ((curMain?.first ?: 0) + 1) to meal

            val curSide = sideCounts[sideName]
            sideCounts[sideName] = ((curSide?.first ?: 0) + 1) to meal

            val curDessert = dessertCounts[dessertName]
            dessertCounts[dessertName] = ((curDessert?.first ?: 0) + 1) to meal
        }

        val totalMeals = totalCheckIns.coerceAtLeast(1)
        val mainChoices = mainCounts.entries
            .sortedByDescending { it.value.first }
            .map { (name, pair) ->
                val (count, meal) = pair
                MealChoiceStat(
                    name = name,
                    count = count,
                    percentage = (count * 100) / totalMeals,
                    category = CustomMealItemEntity.CATEGORY_MAIN,
                    styleKey = meal.dishStyleKey,
                    photoUri = meal.mainPhotoUri
                )
            }
        val sideChoices = sideCounts.entries
            .sortedByDescending { it.value.first }
            .map { (name, pair) ->
                val (count, meal) = pair
                MealChoiceStat(
                    name = name,
                    count = count,
                    percentage = (count * 100) / totalMeals,
                    category = CustomMealItemEntity.CATEGORY_SIDE,
                    styleKey = meal.dishStyleKey,
                    photoUri = meal.sidePhotoUri
                )
            }
        val dessertChoices = dessertCounts.entries
            .sortedByDescending { it.value.first }
            .map { (name, pair) ->
                val (count, meal) = pair
                MealChoiceStat(
                    name = name,
                    count = count,
                    percentage = (count * 100) / totalMeals,
                    category = CustomMealItemEntity.CATEGORY_DESSERT,
                    styleKey = meal.dishStyleKey,
                    photoUri = meal.dessertPhotoUri
                )
            }

        return StatsComputationResult(
            range = range,
            filteredRecords = filtered,
            totalCheckIns = totalCheckIns,
            activeDaysCount = activeDaysCount,
            averageAttendanceRatePercent = avgRate,
            facialCount = facialCount,
            qrCount = qrCount,
            manualCount = manualCount,
            dailyBars = dailyBars,
            classConsumption = classConsumption,
            mainDishChoices = mainChoices,
            sideDishChoices = sideChoices,
            dessertChoices = dessertChoices
        )
    }

    fun schoolDayIndexFromDateKey(dateKey: String): Int {
        val millis = parseDateKeyMillis(dateKey) ?: return 0
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 4
            else -> 0
        }
    }

    private fun buildTrendBars(
        filter: StatsPeriodFilter,
        range: StatsDateRange,
        filtered: List<AttendanceEntity>,
        locale: Locale
    ): List<StatsBarPoint> {
        val countsByDate = filtered.groupingBy { it.dateKey }.eachCount()
        val keyFmt = dateKeyFormatter()
        return when (filter) {
            StatsPeriodFilter.DAY -> {
                val hourlyBuckets = listOf("08-11h", "11-12h", "12-13h", "13-15h")
                val counts = IntArray(4)
                filtered.forEach { rec ->
                    val hour = rec.timeFormatted.substringBefore(":").toIntOrNull() ?: 12
                    val idx = when {
                        hour < 11 -> 0
                        hour == 11 -> 1
                        hour == 12 -> 2
                        else -> 3
                    }
                    counts[idx]++
                }
                hourlyBuckets.mapIndexed { idx, lbl -> StatsBarPoint(lbl, counts[idx]) }
            }

            StatsPeriodFilter.WEEK -> {
                val dayFmt = SimpleDateFormat("EEE", locale)
                val cal = Calendar.getInstance().apply { timeInMillis = range.startMillis }
                (0..6).map { offset ->
                    val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                    val key = keyFmt.format(c.time)
                    val label = dayFmt.format(c.time).replace(".", "").take(3).replaceFirstChar { it.uppercase(locale) }
                    StatsBarPoint(label = label, count = countsByDate[key] ?: 0)
                }
            }

            StatsPeriodFilter.YEAR -> {
                val monthFmt = SimpleDateFormat("MMM", locale)
                val year = Calendar.getInstance().apply { timeInMillis = range.startMillis }.get(Calendar.YEAR)
                val countsByMonth = IntArray(12)
                filtered.forEach { rec ->
                    val monthPart = rec.dateKey.split("-").getOrNull(1)?.toIntOrNull()
                    if (monthPart != null && monthPart in 1..12) {
                        countsByMonth[monthPart - 1]++
                    }
                }
                (0..11).map { m ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, year)
                        set(Calendar.MONTH, m)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }
                    val label = monthFmt.format(cal.time).replace(".", "").take(3).replaceFirstChar { it.uppercase(locale) }
                    StatsBarPoint(label = label, count = countsByMonth[m])
                }
            }

            StatsPeriodFilter.MONTH,
            StatsPeriodFilter.QUARTER,
            StatsPeriodFilter.CUSTOM -> {
                val dayDiff = (((range.endMillis - range.startMillis) / 86_400_000L) + 1).toInt().coerceIn(1, 366)
                if (dayDiff <= 14) {
                    val shortFmt = SimpleDateFormat("dd/MM", locale)
                    val startCal = Calendar.getInstance().apply { timeInMillis = range.startMillis }
                    (0 until dayDiff).map { offset ->
                        val c = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                        val key = keyFmt.format(c.time)
                        StatsBarPoint(label = shortFmt.format(c.time), count = countsByDate[key] ?: 0)
                    }
                } else {
                    // Group into up to 8 chronological buckets
                    val bucketCount = if (filter == StatsPeriodFilter.QUARTER) 6 else 6
                    val totalSpanMs = (range.endMillis - range.startMillis + 86_400_000L).coerceAtLeast(86_400_000L)
                    val bucketSizeMs = totalSpanMs / bucketCount
                    val bucketCounts = IntArray(bucketCount)
                    filtered.forEach { rec ->
                        val ms = parseDateKeyMillis(rec.dateKey) ?: return@forEach
                        val idx = (((ms - range.startMillis) / bucketSizeMs).toInt()).coerceIn(0, bucketCount - 1)
                        bucketCounts[idx]++
                    }
                    val shortFmt = SimpleDateFormat("dd/MM", locale)
                    (0 until bucketCount).map { idx ->
                        val bucketStart = range.startMillis + idx * bucketSizeMs
                        StatsBarPoint(
                            label = shortFmt.format(Date(bucketStart)),
                            count = bucketCounts[idx]
                        )
                    }
                }
            }
        }
    }

    private fun buildClassConsumption(
        classes: List<SchoolClassEntity>,
        activeStudents: List<StudentEntity>,
        filtered: List<AttendanceEntity>,
        activeDaysCount: Int
    ): List<ClassConsumptionStat> {
        val total = filtered.size.coerceAtLeast(1)
        val effectiveDays = activeDaysCount.coerceAtLeast(1)
        val knownClassNames = classes.map { it.name }.toSet()

        val rows = classes.map { cls ->
            val stuCount = activeStudents.count { it.className == cls.name }
            val servings = filtered.count { it.className == cls.name }
            val share = if (filtered.isEmpty()) 0 else (servings * 100) / total
            val denom = (stuCount * effectiveDays).coerceAtLeast(1)
            val rate = if (stuCount == 0 || servings == 0) 0 else ((servings * 100f) / denom).toInt().coerceIn(0, 100)
            ClassConsumptionStat(
                className = cls.name,
                teacherName = cls.teacherName,
                colorHex = cls.colorHex,
                servingsCount = servings,
                sharePercent = share,
                attendanceRatePercent = rate,
                activeStudentCount = stuCount
            )
        }.toMutableList()

        // Include any records whose className isn't in classes list yet
        val extraClasses = filtered
            .map { it.className }
            .distinct()
            .filter { it.isNotBlank() && it !in knownClassNames }
        extraClasses.forEach { extraName ->
            val servings = filtered.count { it.className == extraName }
            val stuCount = activeStudents.count { it.className == extraName }
            val share = if (filtered.isEmpty()) 0 else (servings * 100) / total
            val denom = (stuCount * effectiveDays).coerceAtLeast(1)
            val rate = if (stuCount == 0 || servings == 0) 0 else ((servings * 100f) / denom).toInt().coerceIn(0, 100)
            rows.add(
                ClassConsumptionStat(
                    className = extraName,
                    teacherName = "",
                    colorHex = 0xFFEA580CL,
                    servingsCount = servings,
                    sharePercent = share,
                    attendanceRatePercent = rate,
                    activeStudentCount = stuCount
                )
            )
        }
        return rows.sortedByDescending { it.servingsCount }
    }
}
