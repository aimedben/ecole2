package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeMid
import com.example.ui.viewmodel.HistoryRow
import com.example.ui.viewmodel.HistorySummary
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    summary: HistorySummary,
    onDateChanged: (String) -> Unit,
    onExportCsv: (String) -> Unit,
    onToggleAttendance: (HistoryRow, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }
    var statusFilter by remember { mutableStateOf("TOUS") } // TOUS, PRESENTS, ABSENTS
    var searchQuery by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val displayDate = remember(summary.dateKey, locale) {
        runCatching {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("dd/MM/yyyy", locale)
            outFmt.format(inFmt.parse(summary.dateKey)!!)
        }.getOrDefault(summary.dateKey)
    }

    val filteredRows = remember(summary.rows, statusFilter, searchQuery) {
        summary.rows.filter { row ->
            val matchesStatus = when (statusFilter) {
                "PRESENTS" -> row.isPresent
                "ABSENTS" -> !row.isPresent
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                row.student.firstName.contains(searchQuery, ignoreCase = true) ||
                row.student.lastName.contains(searchQuery, ignoreCase = true) ||
                row.student.fullName.contains(searchQuery, ignoreCase = true) ||
                row.student.className.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesQuery
        }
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
                .padding(horizontal = hPad, vertical = vPad),
            verticalArrangement = Arrangement.spacedBy(if (isPhone) 10.dp else 14.dp)
        ) {
            if (isPhone) {
                // MOBILE HEADER: Title stacked cleanly above Date + CSV buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.historyTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("history_date_picker_button")
                                .clickable { showDatePicker = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = displayDate,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = strings.pickDateDesc,
                                    tint = PrimaryViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onExportCsv(summary.dateKey) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.csvButton, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // TABLET HEADER: Exact prototype layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.historyTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onExportCsv(summary.dateKey) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.csvButton)
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("history_date_picker_button")
                                .clickable { showDatePicker = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayDate,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = strings.pickDateDesc,
                                    tint = PrimaryViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3 Summary Cards
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 480.dp
                val isVeryNarrow = maxWidth < 320.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HistorySummaryCard(
                            value = "${summary.presentCount}",
                            label = strings.presentPlural,
                            bgColor = AcceptedGreenBgSoft,
                            accentColor = AcceptedGreenMid,
                            isPersonIcon = false,
                            modifier = Modifier.weight(1f)
                        )
                        HistorySummaryCard(
                            value = "${summary.absentCount}",
                            label = strings.absentPlural,
                            bgColor = WarningOrangeBgSoft,
                            accentColor = WarningOrangeMid,
                            isPersonIcon = true,
                            modifier = Modifier.weight(1f)
                        )
                        HistorySummaryCard(
                            value = "${summary.attendanceRatePercent}%",
                            label = strings.attendanceRateLabel,
                            bgColor = KpiPurpleBg,
                            accentColor = PrimaryViolet,
                            isPersonIcon = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (isVeryNarrow) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HistorySummaryCard(
                            value = "${summary.presentCount}",
                            label = strings.presentPlural,
                            bgColor = AcceptedGreenBgSoft,
                            accentColor = AcceptedGreenMid,
                            isPersonIcon = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HistorySummaryCard(
                            value = "${summary.absentCount}",
                            label = strings.absentPlural,
                            bgColor = WarningOrangeBgSoft,
                            accentColor = WarningOrangeMid,
                            isPersonIcon = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HistorySummaryCard(
                            value = "${summary.attendanceRatePercent}%",
                            label = strings.attendanceRateLabel,
                            bgColor = KpiPurpleBg,
                            accentColor = PrimaryViolet,
                            isPersonIcon = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HistorySummaryCard(
                                value = "${summary.presentCount}",
                                label = strings.presentPlural,
                                bgColor = AcceptedGreenBgSoft,
                                accentColor = AcceptedGreenMid,
                                isPersonIcon = false,
                                modifier = Modifier.weight(1f)
                            )
                            HistorySummaryCard(
                                value = "${summary.absentCount}",
                                label = strings.absentPlural,
                                bgColor = WarningOrangeBgSoft,
                                accentColor = WarningOrangeMid,
                                isPersonIcon = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HistorySummaryCard(
                            value = "${summary.attendanceRatePercent}%",
                            label = strings.attendanceRateLabel,
                            bgColor = KpiPurpleBg,
                            accentColor = PrimaryViolet,
                            isPersonIcon = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Filters + Search
            if (isPhone) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchHistoryPlaceholder) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusFilter == "TOUS",
                            onClick = { statusFilter = "TOUS" },
                            label = { Text("${strings.filterAll} (${summary.rows.size})") }
                        )
                        FilterChip(
                            selected = statusFilter == "PRESENTS",
                            onClick = { statusFilter = "PRESENTS" },
                            label = { Text("${strings.presentPlural} (${summary.presentCount})") }
                        )
                        FilterChip(
                            selected = statusFilter == "ABSENTS",
                            onClick = { statusFilter = "ABSENTS" },
                            label = { Text("${strings.absentPlural} (${summary.absentCount})") }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = statusFilter == "TOUS",
                        onClick = { statusFilter = "TOUS" },
                        label = { Text(strings.filterAll) }
                    )
                    FilterChip(
                        selected = statusFilter == "PRESENTS",
                        onClick = { statusFilter = "PRESENTS" },
                        label = { Text(strings.presentPlural) }
                    )
                    FilterChip(
                        selected = statusFilter == "ABSENTS",
                        onClick = { statusFilter = "ABSENTS" },
                        label = { Text(strings.absentPlural) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchShortPlaceholder) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (isPhone) {
                // MOBILE CARDS LIST
                if (filteredRows.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.noMatchingAttendance,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 4.dp)
                    ) {
                        items(filteredRows, key = { it.student.id }) { row ->
                            MobileHistoryCard(
                                row = row,
                                onToggleStatus = { onToggleAttendance(row, !row.isPresent) }
                            )
                        }
                    }
                }
            } else {
                // TABLET TABLE: Preserves the validated 4-column prototype
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 5.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                strings.tableHeaderTime,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(74.dp)
                            )
                            Text(
                                strings.tableHeaderStudent,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.5f)
                            )
                            Text(
                                strings.tableHeaderClass,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.8f)
                            )
                            Text(
                                strings.tableHeaderStatus,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = SubtleBorder)

                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(filteredRows, key = { it.student.id }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.timeFormatted ?: "—",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.width(74.dp)
                                    )
                                    Column(modifier = Modifier.weight(1.5f)) {
                                        Text(
                                            text = row.student.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (row.method != null) {
                                            Text(
                                                text = when (row.method) {
                                                    "QR_BADGE" -> strings.methodQrBadge
                                                    "MANUEL" -> strings.methodManual
                                                    else -> strings.methodFacial
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = row.student.className,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        HistoryStatusTogglePill(
                                            isPresent = row.isPresent,
                                            testTag = "history_toggle_status_${row.student.id}",
                                            onClick = { onToggleAttendance(row, !row.isPresent) }
                                        )
                                    }
                                }
                                HorizontalDivider(color = SubtleBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onDateChanged(fmt.format(Date(selectedMillis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.validateButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancelButton)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun HistoryStatusTogglePill(
    isPresent: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val actionDesc = if (isPresent) strings.markAbsentActionDesc else strings.markPresentActionDesc
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isPresent) AcceptedGreenBgSoft else ErrorRedBgSoft,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPresent) AcceptedGreenMid.copy(alpha = 0.45f) else ErrorRedMid.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClickLabel = actionDesc, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isPresent) AcceptedGreenMid else ErrorRedMid)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isPresent) strings.statusPresent else strings.statusAbsent,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPresent) AcceptedGreenDark else ErrorRedMid,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = actionDesc,
                tint = if (isPresent) AcceptedGreenDark else ErrorRedMid,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun MobileHistoryCard(
    row: HistoryRow,
    onToggleStatus: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = row.student.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SoftLavender) {
                        Text(
                            text = row.student.className,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryViolet,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (row.method != null) {
                        Text(
                            text = when (row.method) {
                                "QR_BADGE" -> strings.methodQrBadge
                                "MANUEL" -> strings.methodManualShort
                                else -> strings.methodFacialShort
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HistoryStatusTogglePill(
                    isPresent = row.isPresent,
                    testTag = "history_toggle_status_${row.student.id}",
                    onClick = onToggleStatus
                )

                Text(
                    text = row.timeFormatted ?: "—",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryViolet
                )
            }
        }
    }
}

@Composable
private fun HistorySummaryCard(
    value: String,
    label: String,
    bgColor: Color,
    accentColor: Color,
    isPersonIcon: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPersonIcon) Icons.Rounded.Person else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = com.example.ui.theme.TextPrimaryNavy,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = com.example.ui.theme.TextSecondarySlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
