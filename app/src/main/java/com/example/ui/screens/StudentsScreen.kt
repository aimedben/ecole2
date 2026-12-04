package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.components.StudentAvatar
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeDark
import kotlinx.coroutines.launch

private const val FILTER_ALL_CLASSES = "__ALL_CLASSES__"

private enum class StudentSortOption(val labelSelector: (HorizonStrings) -> String) {
    NAME({ it.sortByName }),
    CLASS({ it.sortByClass }),
    BIOMETRIC({ it.sortByBiometric })
}

@Composable
fun StudentsScreen(
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    onSaveStudent: suspend (StudentEntity) -> Int,
    onSaveProfilePhoto: suspend (Uri) -> String?,
    onDeleteStudent: (StudentEntity) -> Unit,
    onClearFaceVector: (StudentEntity) -> Unit,
    onStartFaceCapture: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedClassFilter by remember { mutableStateOf(FILTER_ALL_CLASSES) }
    var sortOption by remember { mutableStateOf(StudentSortOption.NAME) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(1) }
    var detailStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<StudentEntity?>(null) }

    val classNames = remember(classes) {
        listOf(FILTER_ALL_CLASSES) + classes.map { it.name }.distinct()
    }

    val filtered = remember(students, searchQuery, selectedClassFilter, sortOption) {
        val base = students.filter { stu ->
            val matchesClass = selectedClassFilter == FILTER_ALL_CLASSES || stu.className == selectedClassFilter
            val matchesQuery = searchQuery.isBlank() ||
                stu.firstName.contains(searchQuery, ignoreCase = true) ||
                stu.lastName.contains(searchQuery, ignoreCase = true) ||
                stu.fullName.contains(searchQuery, ignoreCase = true) ||
                stu.className.contains(searchQuery, ignoreCase = true) ||
                stu.badgeCode.contains(searchQuery, ignoreCase = true)
            matchesClass && matchesQuery
        }
        when (sortOption) {
            StudentSortOption.NAME -> base.sortedWith(
                compareBy(
                    { it.resolvedLastName.lowercase() },
                    { it.resolvedFirstName.lowercase() },
                    { it.fullName.lowercase() }
                )
            )
            StudentSortOption.CLASS -> base.sortedWith(
                compareBy(
                    { it.className },
                    { it.resolvedLastName.lowercase() },
                    { it.resolvedFirstName.lowercase() }
                )
            )
            StudentSortOption.BIOMETRIC -> base.sortedWith(
                compareByDescending<StudentEntity> { it.hasEnrolledFace }
                    .thenBy { it.resolvedLastName.lowercase() }
                    .thenBy { it.resolvedFirstName.lowercase() }
            )
        }
    }

    val pageSize = 6
    val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(1, totalPages)
    val pageItems = remember(filtered, safePage) {
        val from = (safePage - 1) * pageSize
        val to = (from + pageSize).coerceAtMost(filtered.size)
        if (from < to) filtered.subList(from, to) else emptyList()
    }

    val openNewStudent = {
        isCreatingNew = true
        editingStudent = StudentEntity(
            firstName = "",
            lastName = "",
            fullName = "",
            className = classes.firstOrNull()?.name ?: "CP A",
            gender = "F",
            isActive = true,
            badgeCode = "HORIZON-${(students.size + 1).toString().padStart(3, '0')}"
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val isNarrowPhone = maxWidth < 380.dp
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isNarrowPhone) strings.studentsTitleShort else strings.studentsTitle,
                        style = if (isPhone) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isPhone) {
                        Text(
                            text = String.format(strings.studentsCountFmt, filtered.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Search bar
            Surface(
                shape = RoundedCornerShape(if (isPhone) 18.dp else 50.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        currentPage = 1
                    },
                    placeholder = { Text(strings.searchStudentPlaceholder) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                currentPage = 1
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(if (isPhone) 18.dp else 50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_search_field")
                )
            }

            // Class filter chips + Sort selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    classNames.forEach { cls ->
                        FilterChip(
                            selected = selectedClassFilter == cls,
                            onClick = {
                                selectedClassFilter = cls
                                currentPage = 1
                            },
                            label = { Text(if (cls == FILTER_ALL_CLASSES) strings.filterAllClasses else cls) }
                        )
                    }
                }

                Box {
                    FilterChip(
                        selected = sortOption != StudentSortOption.NAME,
                        onClick = { sortMenuExpanded = true },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = strings.sortPrefix,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            val currentSortLabel = sortOption.labelSelector(strings)
                            Text(
                                text = if (isPhone) currentSortLabel else "${strings.sortPrefix}: $currentSortLabel",
                                maxLines = 1
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        StudentSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${strings.sortByPrefix} ${option.labelSelector(strings)}",
                                        fontWeight = if (option == sortOption) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    sortOption = option
                                    sortMenuExpanded = false
                                    currentPage = 1
                                }
                            )
                        }
                    }
                }
            }

            if (isPhone) {
                // MOBILE VIEW: Clean individual student cards replacing the wide 5-column table
                if (pageItems.isEmpty()) {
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
                                text = strings.noStudentsFound,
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
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(pageItems, key = { it.id }) { stu ->
                            MobileStudentCard(
                                student = stu,
                                onOpenDetail = { detailStudent = stu },
                                onEdit = {
                                    isCreatingNew = false
                                    editingStudent = stu
                                },
                                onCaptureFace = {
                                    if (stu.biometricConsent && stu.fullName.isNotBlank()) {
                                        onStartFaceCapture(stu)
                                    } else {
                                        isCreatingNew = false
                                        editingStudent = stu
                                    }
                                },
                                onDelete = { deleteCandidate = stu }
                            )
                        }

                        if (totalPages > 1) {
                            item {
                                StudentPaginationBar(
                                    safePage = safePage,
                                    totalPages = totalPages,
                                    onPageSelected = { currentPage = it }
                                )
                            }
                        }
                    }
                }
            } else {
                // TABLET / DESKTOP VIEW: Preserves the validated 5-column prototype table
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
                                strings.tableHeaderAvatar,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(56.dp)
                            )
                            Text(
                                strings.tableHeaderFullName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.6f)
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
                                modifier = Modifier.weight(0.9f)
                            )
                            Text(
                                strings.tableHeaderActions,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(126.dp)
                            )
                        }
                        HorizontalDivider(color = SubtleBorder)

                        if (pageItems.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.noStudentsFound,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 84.dp)
                            ) {
                                items(pageItems, key = { it.id }) { stu ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isCreatingNew = false
                                                editingStudent = stu
                                            }
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.width(56.dp)) {
                                            StudentAvatar(student = stu, size = 40.dp)
                                        }

                                        Column(modifier = Modifier.weight(1.6f)) {
                                            Text(
                                                text = stu.fullName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (stu.hasEnrolledFace) {
                                                    String.format(strings.encryptedVectorBadgeFmt, stu.badgeCode)
                                                } else {
                                                    String.format(strings.badgeCodeSubFmt, stu.badgeCode)
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (stu.hasEnrolledFace) AcceptedGreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = stu.className,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(0.8f)
                                        )

                                        Box(modifier = Modifier.weight(0.9f)) {
                                            StudentStatusPill(isActive = stu.isActive)
                                        }

                                        Row(
                                            modifier = Modifier.width(126.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            IconButton(onClick = {
                                                isCreatingNew = false
                                                editingStudent = stu
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Edit,
                                                    contentDescription = "${strings.editOption} ${stu.fullName}",
                                                    tint = PrimaryBlue
                                                )
                                            }
                                            IconButton(onClick = { deleteCandidate = stu }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = "${strings.deleteOption} ${stu.fullName}",
                                                    tint = ErrorRedMid
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.55f))
                                }
                            }
                        }

                        StudentPaginationBar(
                            safePage = safePage,
                            totalPages = totalPages,
                            onPageSelected = { currentPage = it }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = openNewStudent,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
                .testTag("add_student_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.addStudentButton
            )
        }
    }

    // Keep detail dialog synced with latest student state (e.g., after face capture)
    val currentSyncedDetail = detailStudent?.let { draft ->
        students.find { it.id == draft.id } ?: draft
    }

    currentSyncedDetail?.let { target ->
        StudentDetailDialog(
            student = target,
            onCaptureFace = {
                if (target.biometricConsent && target.fullName.isNotBlank()) {
                    onStartFaceCapture(target)
                } else {
                    detailStudent = null
                    isCreatingNew = false
                    editingStudent = target
                }
            },
            onEdit = {
                detailStudent = null
                isCreatingNew = false
                editingStudent = target
            },
            onClearFaceVector = { onClearFaceVector(target) },
            onDelete = {
                detailStudent = null
                deleteCandidate = target
            },
            onDismiss = { detailStudent = null }
        )
    }

    // Keep editing dialog synced if enrollment just finished!
    val currentSyncedStudent = editingStudent?.let { draft ->
        if (draft.id != 0) students.find { it.id == draft.id } ?: draft else draft
    }

    currentSyncedStudent?.let { target ->
        StudentEditorDialog(
            initialStudent = target,
            isNew = isCreatingNew,
            classes = classes,
            onSaveProfilePhoto = onSaveProfilePhoto,
            onSave = { updated ->
                scope.launch {
                    onSaveStudent(updated)
                    editingStudent = null
                }
            },
            onCaptureFaceClicked = { draft ->
                scope.launch {
                    val savedId = onSaveStudent(draft)
                    val savedStudent = draft.copy(id = savedId)
                    isCreatingNew = false
                    editingStudent = savedStudent
                    onStartFaceCapture(savedStudent)
                }
            },
            onClearFaceVector = { stu ->
                onClearFaceVector(stu)
            },
            onDismiss = { editingStudent = null }
        )
    }

    deleteCandidate?.let { stu ->
        ResponsiveModalDialog(onDismissRequest = { deleteCandidate = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.deleteStudentConfirmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format(strings.deleteStudentConfirmBodyFmt, stu.fullName, stu.className),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { deleteCandidate = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(strings.cancelButton)
                    }
                    Button(
                        onClick = {
                            onDeleteStudent(stu)
                            deleteCandidate = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRedMid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(strings.deleteOption, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileStudentCard(
    student: StudentEntity,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onCaptureFace: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDetail)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentAvatar(student = student, size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftLavender
                        ) {
                            Text(
                                text = student.className,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        StudentStatusPill(isActive = student.isActive)
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "${strings.mainMenuDesc} ${student.fullName}"
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.viewProfileOption) },
                            onClick = {
                                menuExpanded = false
                                onOpenDetail()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.editOption) },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.captureFaceOption) },
                            leadingIcon = { Icon(Icons.Rounded.FaceRetouchingNatural, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onCaptureFace()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.deleteOption, color = ErrorRedMid) },
                            leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ErrorRedMid) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (student.hasEnrolledFace) AcceptedGreenBgSoft else WarningOrangeBgSoft,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (student.hasEnrolledFace) Icons.Rounded.CheckCircle else Icons.Outlined.FaceRetouchingNatural,
                            contentDescription = null,
                            tint = if (student.hasEnrolledFace) AcceptedGreenDark else WarningOrangeDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (student.hasEnrolledFace) {
                                String.format(strings.encryptedFaceChipFmt, student.badgeCode)
                            } else {
                                String.format(strings.toCaptureChipFmt, student.badgeCode)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (student.hasEnrolledFace) AcceptedGreenDark else WarningOrangeDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onCaptureFace,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FaceRetouchingNatural,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (student.hasEnrolledFace) strings.recaptureButton else strings.captureShortButton,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryViolet
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentStatusPill(isActive: Boolean) {
    val strings = LocalHorizonStrings.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isActive) AcceptedGreenBgSoft else SoftLavender
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) AcceptedGreenMid else Color.Gray)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isActive) strings.statusActive else strings.statusInactive,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) AcceptedGreenDark else Color.DarkGray
            )
        }
    }
}

@Composable
private fun StudentPaginationBar(
    safePage: Int,
    totalPages: Int,
    onPageSelected: (Int) -> Unit
) {
    val strings = LocalHorizonStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (safePage > 1) onPageSelected(safePage - 1) },
            enabled = safePage > 1
        ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.previousPageDesc)
        }

        val visiblePages = if (totalPages <= 5) {
            (1..totalPages).toList()
        } else {
            val start = (safePage - 2).coerceIn(1, totalPages - 4)
            (start..(start + 4)).toList()
        }

        visiblePages.forEach { p ->
            val selected = p == safePage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) PrimaryViolet else Color.Transparent)
                    .clickable { onPageSelected(p) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$p",
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        IconButton(
            onClick = { if (safePage < totalPages) onPageSelected(safePage + 1) },
            enabled = safePage < totalPages
        ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextPageDesc)
        }
    }
}

@Composable
private fun StudentDetailDialog(
    student: StudentEntity,
    onCaptureFace: () -> Unit,
    onEdit: () -> Unit,
    onClearFaceVector: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    ResponsiveModalDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentAvatar(student = student, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = SoftLavender) {
                            Text(
                                text = student.className,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        StudentStatusPill(isActive = student.isActive)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            HorizontalDivider(color = SubtleBorder)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftLavender.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (student.resolvedFirstName.isNotBlank()) {
                        DetailLine(strings.firstNameFieldLabel, student.resolvedFirstName)
                    }
                    if (student.resolvedLastName.isNotBlank()) {
                        DetailLine(strings.lastNameFieldLabel, student.resolvedLastName)
                    }
                    DetailLine(
                        strings.studentDetailPhotoLabel,
                        if (!student.profilePhotoUri.isNullOrBlank()) strings.studentDetailPhotoSet else strings.studentDetailPhotoDefault
                    )
                    DetailLine(strings.studentDetailBadgeLabel, student.badgeCode)
                    DetailLine(strings.studentDetailGenderLabel, if (student.gender == "F") strings.genderGirl else strings.genderBoy)
                    DetailLine(
                        strings.studentDetailConsentLabel,
                        if (student.biometricConsent) strings.consentGranted else strings.consentPending
                    )
                    DetailLine(
                        strings.studentDetailBiometricLabel,
                        if (student.hasEnrolledFace) {
                            String.format(strings.vectorDimensionsFmt, student.embeddingDimension, student.embeddingModelVersion)
                        } else {
                            strings.notEnrolled
                        }
                    )
                }
            }

            Button(
                onClick = onCaptureFace,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.FaceRetouchingNatural, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (student.biometricConsent) strings.captureFaceButton else strings.enableConsentAndCapture,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.editOption, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRedMid),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.deleteOption, fontWeight = FontWeight.SemiBold)
                }
            }

            if (student.hasEnrolledFace) {
                TextButton(
                    onClick = onClearFaceVector,
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRedMid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.clearFaceVectorOnly)
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StudentEditorDialog(
    initialStudent: StudentEntity,
    isNew: Boolean,
    classes: List<SchoolClassEntity>,
    onSaveProfilePhoto: suspend (Uri) -> String?,
    onSave: (StudentEntity) -> Unit,
    onCaptureFaceClicked: (StudentEntity) -> Unit,
    onClearFaceVector: (StudentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val scope = rememberCoroutineScope()
    var firstName by remember(initialStudent.id) { mutableStateOf(initialStudent.resolvedFirstName) }
    var lastName by remember(initialStudent.id) { mutableStateOf(initialStudent.resolvedLastName) }
    var className by remember(initialStudent.id) { mutableStateOf(initialStudent.className) }
    var gender by remember(initialStudent.id) { mutableStateOf(initialStudent.gender) }
    var isActive by remember(initialStudent.id) { mutableStateOf(initialStudent.isActive) }
    var biometricConsent by remember(initialStudent.id) { mutableStateOf(initialStudent.biometricConsent) }
    var badgeCode by remember(initialStudent.id) { mutableStateOf(initialStudent.badgeCode) }
    var profilePhotoUri by remember(initialStudent.id) { mutableStateOf(initialStudent.profilePhotoUri) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var classMenuExpanded by remember { mutableStateOf(false) }
    val hasValidName = firstName.isNotBlank() || lastName.isNotBlank()
    val composedName = StudentEntity.composeFullName(firstName, lastName, initialStudent.fullName)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            scope.launch {
                isSavingPhoto = true
                val storedPath = onSaveProfilePhoto(pickedUri)
                if (storedPath != null) {
                    profilePhotoUri = storedPath
                }
                isSavingPhoto = false
            }
        }
    }

    ResponsiveModalDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isNew) strings.addStudentDialogTitle else strings.studentProfileDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            // Student Profile Photo Field (zero-permission Android Photo Picker)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftLavender.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudentAvatar(
                        student = initialStudent.copy(
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            fullName = composedName.ifBlank { "?" },
                            gender = gender,
                            profilePhotoUri = profilePhotoUri
                        ),
                        overridePhotoUri = profilePhotoUri,
                        size = 64.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.profilePhotoFieldLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (!profilePhotoUri.isNullOrBlank()) {
                                strings.profilePhotoActiveHint
                            } else {
                                strings.profilePhotoDefaultHint
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isSavingPhoto,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pick_profile_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (profilePhotoUri.isNullOrBlank()) {
                                        strings.profilePhotoChooseButton
                                    } else {
                                        strings.profilePhotoChangeButton
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (!profilePhotoUri.isNullOrBlank()) {
                                TextButton(
                                    onClick = { profilePhotoUri = null },
                                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRedMid),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("remove_profile_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.profilePhotoRemoveButton)
                                }
                            }
                        }
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackNameFields = maxWidth < 340.dp
                if (stackNameFields) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text(strings.lastNameFieldLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_last_name_input")
                        )
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text(strings.firstNameFieldLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_first_name_input")
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text(strings.lastNameFieldLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("student_last_name_input")
                        )
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text(strings.firstNameFieldLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("student_first_name_input")
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = classMenuExpanded,
                onExpandedChange = { classMenuExpanded = !classMenuExpanded }
            ) {
                OutlinedTextField(
                    value = className,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.classFieldLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = classMenuExpanded,
                    onDismissRequest = { classMenuExpanded = false }
                ) {
                    classes.map { it.name }.distinct().forEach { cls ->
                        DropdownMenuItem(
                            text = { Text(cls) },
                            onClick = {
                                className = cls
                                classMenuExpanded = false
                            }
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = gender == "F",
                    onClick = { gender = "F" },
                    label = { Text(strings.genderGirlPresent) }
                )
                FilterChip(
                    selected = gender == "M",
                    onClick = { gender = "M" },
                    label = { Text(strings.genderBoyPresent) }
                )
            }

            OutlinedTextField(
                value = badgeCode,
                onValueChange = { badgeCode = it },
                label = { Text(strings.badgeQrFieldLabel) },
                leadingIcon = { Icon(Icons.Outlined.QrCode2, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.activeCanteenSwitchLabel,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.parentalConsentSwitchLabel, fontWeight = FontWeight.SemiBold)
                    Text(
                        strings.parentalConsentSwitchSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = biometricConsent, onCheckedChange = { biometricConsent = it })
            }

            // Prominent "Capturer le visage" card (Requirement 1)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftLavender.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.FaceRetouchingNatural,
                            contentDescription = null,
                            tint = PrimaryViolet
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.biometricModelTitle,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (initialStudent.hasEnrolledFace) {
                                    String.format(
                                        strings.vectorDimensionsFmt,
                                        initialStudent.embeddingDimension,
                                        initialStudent.embeddingModelVersion
                                    )
                                } else {
                                    strings.noVectorRecorded
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (initialStudent.hasEnrolledFace) AcceptedGreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (initialStudent.hasEnrolledFace) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.biometricModelTitle,
                                tint = AcceptedGreenMid
                            )
                        }
                    }

                    // Prominent elegant "Capturer le visage" button
                    val canCapture = hasValidName && biometricConsent
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (canCapture) {
                                    Brush.horizontalGradient(listOf(PrimaryViolet, PrimaryBlue))
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Gray, Color.Gray))
                                }
                            )
                            .testTag("capture_face_button")
                            .clickable(enabled = canCapture) {
                                val cleanFirst = firstName.trim()
                                val cleanLast = lastName.trim()
                                onCaptureFaceClicked(
                                    initialStudent.copy(
                                        firstName = cleanFirst,
                                        lastName = cleanLast,
                                        fullName = StudentEntity.composeFullName(cleanFirst, cleanLast),
                                        className = className,
                                        gender = gender,
                                        isActive = isActive,
                                        biometricConsent = biometricConsent,
                                        badgeCode = badgeCode.trim().ifEmpty { initialStudent.badgeCode },
                                        profilePhotoUri = profilePhotoUri
                                    )
                                )
                            }
                            .padding(vertical = 13.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FaceRetouchingNatural,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.captureFaceButton,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AcceptedGreenMid,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.noOriginalPhotoStored,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (initialStudent.hasEnrolledFace) {
                        TextButton(
                            onClick = { onClearFaceVector(initialStudent) },
                            colors = ButtonDefaults.textButtonColors(contentColor = ErrorRedMid),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.deleteFaceVectorButton)
                        }
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackButtons = maxWidth < 320.dp
                val doSave = {
                    if (hasValidName) {
                        val cleanFirst = firstName.trim()
                        val cleanLast = lastName.trim()
                        onSave(
                            initialStudent.copy(
                                firstName = cleanFirst,
                                lastName = cleanLast,
                                fullName = StudentEntity.composeFullName(cleanFirst, cleanLast),
                                className = className,
                                gender = gender,
                                isActive = isActive,
                                biometricConsent = biometricConsent,
                                badgeCode = badgeCode.trim().ifEmpty { initialStudent.badgeCode },
                                profilePhotoUri = profilePhotoUri
                            )
                        )
                    }
                }

                if (stackButtons) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = doSave,
                            enabled = hasValidName && !isSavingPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(strings.saveButton, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(strings.closeButton)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(strings.closeButton)
                        }
                        Button(
                            onClick = doSave,
                            enabled = hasValidName && !isSavingPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(strings.saveButton, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
