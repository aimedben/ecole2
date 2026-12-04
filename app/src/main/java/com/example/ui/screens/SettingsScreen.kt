package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.data.local.AppSettings
import com.example.data.local.DualDbUploadInspection
import com.example.data.repository.LocalBackupSummary
import com.example.data.security.ArchiveInspectionResult
import com.example.data.security.EncryptedArchivePayload
import com.example.ui.components.DualDatabaseUploadDialog
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeMid
import com.example.ui.viewmodel.MainViewModel
import com.example.vision.FaceRecognitionEngine
import com.example.vision.SoundFeedbackPlayer
import com.example.vision.VoiceAssistantPlayer
import com.example.vision.VoiceAvailability
import com.example.vision.VoiceSpeechPreferences
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    currentSettings: AppSettings,
    backups: List<LocalBackupSummary>,
    zeroPhotosVerified: Boolean,
    enrolledFaceCount: Int,
    voiceAvailability: VoiceAvailability,
    onSaveSettings: (AppSettings) -> Unit,
    onTestVoice: (VoiceSpeechPreferences, Float) -> Unit,
    onPrecacheVoices: (VoiceSpeechPreferences) -> Unit,
    onVoicePrefsChanged: (VoiceSpeechPreferences) -> Unit,
    onSaveLocalSnapshot: (String, Boolean) -> Unit,
    onRequestExportFile: (String, Boolean) -> Unit,
    onRequestImportFile: () -> Unit,
    onInspectLocalBackup: suspend (String, String) -> ArchiveInspectionResult,
    onApplyValidatedArchive: (EncryptedArchivePayload) -> Unit,
    onExportCsv: () -> Unit,
    onExportDualDatabases: () -> Unit,
    dualDbUploadState: DualDbUploadInspection,
    onPrepareDualDbUpload: () -> Unit,
    onInspectPickedDualDbUris: (List<Uri>) -> Unit,
    onLoadPublicEcoleIntoDialog: () -> Unit,
    onConfirmApplyDualDbUpload: (() -> Unit) -> Unit,
    onClearDualDbUploadState: () -> Unit,
    onPurgeBiometrics: () -> Unit,
    onOpenTvDisplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    var draft by remember(currentSettings) { mutableStateOf(currentSettings) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        strings.tabGeneral,
        strings.tabCamera,
        strings.tabSound,
        strings.tabRecognition,
        strings.tabTvDisplay
    )

    // Encrypted Export/Import modal state
    var showExportDialog by remember { mutableStateOf(false) }
    var showDualDbUploadDialog by remember { mutableStateOf(false) }
    var exportToLocalSnapshotOnly by remember { mutableStateOf(false) }
    var pendingLocalRestoreFile by remember { mutableStateOf<String?>(null) }
    var confirmedPayload by remember { mutableStateOf<ArchiveInspectionResult.Valid?>(null) }
    var localDecryptError by remember { mutableStateOf<String?>(null) }

    val singleDbPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onInspectPickedDualDbUris(listOf(uri))
        }
    }

    val multiDbPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onInspectPickedDualDbUris(uris)
        }
    }

    LaunchedEffect(currentSettings) {
        draft = currentSettings
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val outerHPad = if (isPhone) 12.dp else 22.dp
        val outerVPad = if (isPhone) 10.dp else 16.dp
        val cardPad = if (isPhone) 14.dp else 20.dp

        LightScreenBackdrop()

        if (!isPhone) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                tint = PrimaryViolet.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 12.dp)
                    .size(150.dp)
                    .alpha(0.6f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isPhone) Modifier else Modifier.statusBarsPadding())
                .padding(horizontal = outerHPad, vertical = outerVPad),
            verticalArrangement = Arrangement.spacedBy(if (isPhone) 10.dp else 16.dp)
        ) {
            Text(
                text = strings.settingsTitle,
                style = if (isPhone) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(if (isPhone) 20.dp else 24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(cardPad),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (isPhone) 14.dp else 18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                val active = selectedTab == idx
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) SoftLavender else Color.Transparent,
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .then(
                                            if (active) Modifier.border(1.5.dp, PrimaryViolet, RoundedCornerShape(14.dp))
                                            else Modifier
                                        )
                                        .testTag("settings_tab_$idx")
                                        .clickable { selectedTab = idx }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(
                                                horizontal = if (isPhone) 14.dp else 18.dp,
                                                vertical = 10.dp
                                            ),
                                            style = if (isPhone) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) PrimaryViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SubtleBorder)

                        when (selectedTab) {
                            0 -> GeneralSettingsTab(
                                draft = draft,
                                onUpdate = { draft = it },
                                backups = backups,
                                zeroPhotosVerified = zeroPhotosVerified,
                                enrolledFaceCount = enrolledFaceCount,
                                onOpenExportArchive = { localOnly ->
                                    exportToLocalSnapshotOnly = localOnly
                                    showExportDialog = true
                                },
                                onImportExternalArchive = onRequestImportFile,
                                onRestoreLocalSnapshot = { fileName ->
                                    localDecryptError = null
                                    pendingLocalRestoreFile = fileName
                                },
                                onExportCsv = onExportCsv,
                                onExportDualDatabases = onExportDualDatabases,
                                onOpenDualDbUploadDialog = {
                                    onPrepareDualDbUpload()
                                    showDualDbUploadDialog = true
                                }
                            )
                            1 -> CameraSettingsTab(draft = draft, onUpdate = { draft = it })
                            2 -> SoundSettingsTab(
                                draft = draft,
                                voiceAvailability = voiceAvailability,
                                onUpdate = { draft = it },
                                onTestVoice = onTestVoice,
                                onPrecacheVoices = onPrecacheVoices,
                                onVoicePrefsChanged = onVoicePrefsChanged
                            )
                            3 -> RecognitionSettingsTab(
                                draft = draft,
                                enrolledFaceCount = enrolledFaceCount,
                                zeroPhotosVerified = zeroPhotosVerified,
                                onUpdate = { draft = it },
                                onPurgeBiometrics = onPurgeBiometrics
                            )
                            else -> TvSettingsTab(
                                draft = draft,
                                onUpdate = { draft = it },
                                onOpenTvDisplay = onOpenTvDisplay
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isPhone) Arrangement.Center else Arrangement.End
                    ) {
                        Button(
                            onClick = { onSaveSettings(draft) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            modifier = Modifier
                                .then(if (isPhone) Modifier.fillMaxWidth() else Modifier)
                                .height(48.dp)
                                .testTag("save_settings_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.saveButton, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        EncryptedExportPasswordDialog(
            isLocalSnapshotOnly = exportToLocalSnapshotOnly,
            onConfirm = { password, includeAttendance ->
                showExportDialog = false
                if (exportToLocalSnapshotOnly) {
                    onSaveLocalSnapshot(password, includeAttendance)
                } else {
                    onRequestExportFile(password, includeAttendance)
                }
            },
            onDismiss = { showExportDialog = false }
        )
    }

    pendingLocalRestoreFile?.let { fileName ->
        var password by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()

        ResponsiveModalDialog(onDismissRequest = { pendingLocalRestoreFile = null }) {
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
                        text = strings.decryptBackupTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { pendingLocalRestoreFile = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                    }
                }
                Text(
                    text = String.format(strings.filePrefixFmt, fileName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localDecryptError = null
                    },
                    label = { Text(strings.archivePasswordLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                localDecryptError?.let {
                    Text(it, color = ErrorRedMid, style = MaterialTheme.typography.labelMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { pendingLocalRestoreFile = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(strings.cancelButton)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                when (val res = onInspectLocalBackup(fileName, password)) {
                                    is ArchiveInspectionResult.Valid -> {
                                        pendingLocalRestoreFile = null
                                        confirmedPayload = res
                                    }
                                    ArchiveInspectionResult.CorruptedOrWrongPassword ->
                                        localDecryptError = strings.wrongPasswordOrAltered
                                    is ArchiveInspectionResult.IncompatibleModel ->
                                        localDecryptError = String.format(strings.incompatibleModelFmt, res.found, res.expected)
                                    is ArchiveInspectionResult.IncompatibleDimensions ->
                                        localDecryptError = String.format(strings.incompatibleDimensionFmt, res.found, res.expected)
                                    ArchiveInspectionResult.InvalidFormat ->
                                        localDecryptError = strings.invalidBackupFormat
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(strings.verifyButton, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    confirmedPayload?.let { valid ->
        ArchiveRestoreConfirmationDialog(
            inspection = valid,
            onConfirmRestore = {
                onApplyValidatedArchive(valid.payload)
                confirmedPayload = null
            },
            onCancel = { confirmedPayload = null }
        )
    }

    if (showDualDbUploadDialog) {
        DualDatabaseUploadDialog(
            inspection = dualDbUploadState,
            onPickDatabaseFile = { singleDbPickerLauncher.launch(arrayOf("*/*")) },
            onPickVisagesFile = { singleDbPickerLauncher.launch(arrayOf("*/*")) },
            onPickMultipleDbFiles = { multiDbPickerLauncher.launch(arrayOf("*/*")) },
            onLoadFromEcoleFolder = onLoadPublicEcoleIntoDialog,
            onConfirmApply = {
                onConfirmApplyDualDbUpload {
                    showDualDbUploadDialog = false
                }
            },
            onDismiss = {
                showDualDbUploadDialog = false
                onClearDualDbUploadState()
            }
        )
    }
}

@Composable
private fun GeneralSettingsTab(
    draft: AppSettings,
    onUpdate: (AppSettings) -> Unit,
    backups: List<LocalBackupSummary>,
    zeroPhotosVerified: Boolean,
    enrolledFaceCount: Int,
    onOpenExportArchive: (Boolean) -> Unit,
    onImportExternalArchive: () -> Unit,
    onRestoreLocalSnapshot: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportDualDatabases: () -> Unit,
    onOpenDualDbUploadDialog: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = draft.schoolName,
            onValueChange = { onUpdate(draft.copy(schoolName = it, schoolSetupCompleted = true)) },
            label = { Text(strings.schoolNameFieldLabel) },
            placeholder = { Text(strings.schoolNamePlaceholder) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_school_name_input")
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val narrowModeRow = maxWidth < 360.dp
            if (narrowModeRow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        strings.operatingModeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = SoftLavender) {
                            Text(
                                text = if (draft.autoMode) strings.modeAutomatic else strings.modeManual,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = draft.autoMode,
                            onCheckedChange = { onUpdate(draft.copy(autoMode = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryViolet)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.operatingModeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = SoftLavender) {
                            Text(
                                text = if (draft.autoMode) strings.modeAutomatic else strings.modeManual,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = draft.autoMode,
                            onCheckedChange = { onUpdate(draft.copy(autoMode = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryViolet)
                        )
                    }
                }
            }
        }

        SettingsDropdownRow(
            label = strings.appThemeLabel,
            selectedLabel = when (draft.themeMode) {
                "SOMBRE" -> strings.themeDark
                "SYSTEME" -> strings.themeSystem
                else -> strings.themeLight
            },
            options = listOf(
                strings.themeLight to "CLAIR",
                strings.themeDark to "SOMBRE",
                strings.themeSystem to "SYSTEME"
            ),
            onSelected = { onUpdate(draft.copy(themeMode = it)) }
        )

        SettingsDropdownRow(
            label = strings.languageLabel,
            selectedLabel = when (draft.language) {
                "EN" -> "🇬🇧 English"
                "AR" -> "🇸🇦 العربية"
                else -> "🇫🇷 Français"
            },
            options = listOf("🇫🇷 Français" to "FR", "🇬🇧 English" to "EN", "🇸🇦 العربية" to "AR"),
            onSelected = { onUpdate(draft.copy(language = it)) }
        )

        HorizontalDivider(color = SubtleBorder)

        // Section 2: "Sauvegarde et données faciales"
        Text(
            text = strings.backupSectionTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AcceptedGreenBgSoft,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = AcceptedGreenDark)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = String.format(
                            strings.enrolledProfilesBannerFmt,
                            enrolledFaceCount,
                            FaceRecognitionEngine.MODEL_VERSION,
                            FaceRecognitionEngine.EMBEDDING_DIMENSION
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AcceptedGreenDark
                    )
                    Text(
                        text = if (zeroPhotosVerified) {
                            strings.zeroPhotosVerifiedText
                        } else {
                            strings.tempImagesCleanupText
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = AcceptedGreenDark
                    )
                }
            }
        }

        // Fixed /ecole/database.db + /ecole/visages.db SQLite export/restore card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftLavender.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.dualDbCardTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryViolet
                )
                Text(
                    text = strings.dualDbCardSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val stackDualBtns = maxWidth < 420.dp
                    if (stackDualBtns) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onExportDualDatabases,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("export_dual_db_button")
                            ) {
                                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.exportDualDbButton, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenDualDbUploadDialog,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_dual_db_button")
                            ) {
                                Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.importDualDbButton, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onExportDualDatabases,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 48.dp)
                                    .testTag("export_dual_db_button")
                            ) {
                                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.exportDualDbButton, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenDualDbUploadDialog,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("import_dual_db_button")
                            ) {
                                Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.importDualDbButton, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackButtons = maxWidth < 460.dp
            if (stackButtons) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onOpenExportArchive(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("export_encrypted_archive_button")
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.exportBackupButton, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onImportExternalArchive,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_encrypted_archive_button")
                    ) {
                        Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.importArchiveLongButton)
                    }
                    OutlinedButton(
                        onClick = { onOpenExportArchive(true) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.localEncryptedBackupButton)
                    }
                    OutlinedButton(
                        onClick = onExportCsv,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.exportCsvCheckInsLongButton)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenExportArchive(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_encrypted_archive_button")
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.exportBackupButton)
                        }
                        OutlinedButton(
                            onClick = onImportExternalArchive,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("import_encrypted_archive_button")
                        ) {
                            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.importBackupButton)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExportArchive(true) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.localEncryptedBackupButton)
                        }
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.csvCheckInsButton)
                        }
                    }
                }
            }
        }

        if (backups.isNotEmpty()) {
            val fmt = remember(locale) { SimpleDateFormat("dd/MM/yyyy HH:mm", locale) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.recentLocalArchivesLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                backups.take(3).forEach { b ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftLavender.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fmt.format(Date(b.timestampMillis)),
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${b.fileName} (${b.sizeBytes / 1024 + 1} ${strings.kilobyteUnit})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = { onRestoreLocalSnapshot(b.fileName) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.restoreButton)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncryptedExportPasswordDialog(
    isLocalSnapshotOnly: Boolean,
    onConfirm: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var includeAttendance by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = PrimaryViolet)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLocalSnapshotOnly) strings.localEncryptedBackupDialogTitle else strings.exportEncryptedArchiveDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            Text(
                text = String.format(
                    strings.archiveEncryptionInfoFmt,
                    FaceRecognitionEngine.MODEL_VERSION,
                    FaceRecognitionEngine.EMBEDDING_DIMENSION
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { includeAttendance = !includeAttendance }
            ) {
                Checkbox(checked = includeAttendance, onCheckedChange = { includeAttendance = it })
                Text(
                    text = strings.includeAllLocalDbCheckbox,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMsg = null
                },
                label = { Text(strings.passwordMin4Label) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMsg = null
                },
                label = { Text(strings.confirmPasswordLabel) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            errorMsg?.let {
                Text(it, color = ErrorRedMid, style = MaterialTheme.typography.labelMedium)
            }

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
                    Text(strings.cancelButton)
                }
                Button(
                    onClick = {
                        when {
                            password.length < 4 -> errorMsg = strings.passwordMin4Error
                            password != confirmPassword -> errorMsg = strings.passwordMismatchError
                            else -> onConfirm(password, includeAttendance)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.encryptActionButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ArchiveRestoreConfirmationDialog(
    inspection: ArchiveInspectionResult.Valid,
    onConfirmRestore: () -> Unit,
    onCancel: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }
    val payload = inspection.payload
    val fmt = remember(locale) { SimpleDateFormat("dd/MM/yyyy HH:mm", locale) }

    ResponsiveModalDialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = PrimaryViolet)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.confirmImportTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCancel) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            Text(
                text = strings.integrityVerifiedText,
                fontWeight = FontWeight.SemiBold,
                color = AcceptedGreenDark
            )
            Text(String.format(strings.exportDateLineFmt, fmt.format(Date(payload.exportedAtMillis))))
            Text(String.format(strings.facialModelLineFmt, payload.modelVersion, payload.embeddingDimension))
            Text(String.format(strings.studentsInArchiveLineFmt, payload.students.size))
            Text(String.format(strings.vectorProfilesLineFmt, inspection.facialProfileCount))
            Text(strings.noOriginalPhotoLine)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.restoreWarningText,
                color = ErrorRedMid,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelButton)
                }
                Button(
                    onClick = onConfirmRestore,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.restoreButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CameraSettingsTab(
    draft: AppSettings,
    onUpdate: (AppSettings) -> Unit
) {
    val strings = LocalHorizonStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSwitchRow(
            label = strings.useFrontCameraLabel,
            checked = draft.useFrontCamera,
            onCheckedChange = { onUpdate(draft.copy(useFrontCamera = it)) }
        )
        SettingsSwitchRow(
            label = strings.showCyanFrameLabel,
            checked = draft.showDetectionOverlay,
            onCheckedChange = { onUpdate(draft.copy(showDetectionOverlay = it)) }
        )
        SettingsSwitchRow(
            label = strings.highResCaptureLabel,
            checked = draft.highResolution,
            onCheckedChange = { onUpdate(draft.copy(highResolution = it)) }
        )
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.autoReturnDelayLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${draft.autoReturnSeconds} ${strings.secondsUnitShort}", fontWeight = FontWeight.Bold, color = PrimaryViolet)
            }
            Slider(
                value = draft.autoReturnSeconds.toFloat(),
                onValueChange = { onUpdate(draft.copy(autoReturnSeconds = it.roundToInt().coerceIn(2, 6))) },
                valueRange = 2f..6f,
                steps = 3
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundSettingsTab(
    draft: AppSettings,
    voiceAvailability: VoiceAvailability,
    onUpdate: (AppSettings) -> Unit,
    onTestVoice: (VoiceSpeechPreferences, Float) -> Unit,
    onPrecacheVoices: (VoiceSpeechPreferences) -> Unit,
    onVoicePrefsChanged: (VoiceSpeechPreferences) -> Unit
) {
    val strings = LocalHorizonStrings.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Section 1: Notifications & Alertes sonores
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sound_notifications_section")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.settingsSoundSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryViolet
                    )
                }

                SettingsSwitchRow(
                    label = strings.notificationSoundLabel,
                    checked = draft.soundEnabled,
                    onCheckedChange = { onUpdate(draft.copy(soundEnabled = it)) },
                    switchTestTag = "notification_sound_switch"
                )

                if (draft.soundEnabled) {
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                    Text(
                        text = strings.soundPreviewHint,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SoundPreviewButton(
                            label = strings.soundPreviewAccepted,
                            containerColor = AcceptedGreenBgSoft,
                            contentColor = AcceptedGreenDark,
                            borderColor = AcceptedGreenMid.copy(alpha = 0.5f),
                            testTag = "test_sound_accepted",
                            onClick = { SoundFeedbackPlayer.playAccepted(true) }
                        )
                        SoundPreviewButton(
                            label = strings.soundPreviewAlready,
                            containerColor = WarningOrangeBgSoft,
                            contentColor = WarningOrangeDark,
                            borderColor = WarningOrangeMid.copy(alpha = 0.5f),
                            testTag = "test_sound_already",
                            onClick = { SoundFeedbackPlayer.playAlreadyCheckedIn(true) }
                        )
                        SoundPreviewButton(
                            label = strings.soundPreviewUnknown,
                            containerColor = ErrorRedBgSoft,
                            contentColor = ErrorRedDark,
                            borderColor = ErrorRedMid.copy(alpha = 0.5f),
                            testTag = "test_sound_unknown",
                            onClick = { SoundFeedbackPlayer.playUnknown(true) }
                        )
                    }
                }
            }
        }

        // Section 2: Synthèse vocale & Accueil
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sound_voice_section")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.settingsVoiceSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryViolet
                    )
                }

                SettingsSwitchRow(
                    label = strings.voiceAssistantLabel,
                    checked = draft.voiceAssistantEnabled,
                    onCheckedChange = { onUpdate(draft.copy(voiceAssistantEnabled = it)) }
                )

                if (draft.voiceAssistantEnabled) {
                    val draftVoicePrefs = VoiceSpeechPreferences.fromSettings(draft)
                    val updateVoiceDraft: (AppSettings) -> Unit = { next ->
                        onUpdate(next)
                        onVoicePrefsChanged(VoiceSpeechPreferences.fromSettings(next))
                    }
                    val previewTranscript = VoiceAssistantPlayer.buildCustomGreetingTranscript(
                        firstName = strings.voiceSampleFirstName,
                        lastName = strings.voiceSampleLastName,
                        fullName = "${strings.voiceSampleFirstName} ${strings.voiceSampleLastName}",
                        preferences = draftVoicePrefs
                    )

                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))

                    Text(
                        text = strings.voiceAssistantLanguageLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val languageChoices = listOf(
                            Triple("FR", strings.voiceLangFrench, "voice_lang_fr_button"),
                            Triple("AR", strings.voiceLangArabic, "voice_lang_ar_button")
                        )
                        languageChoices.forEach { (code, label, tag) ->
                            val isSelected = draft.voiceAssistantLanguage.equals(code, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryViolet else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) PrimaryViolet else SubtleBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag(tag)
                                    .clickable {
                                        updateVoiceDraft(draft.copy(voiceAssistantLanguage = code))
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))

                    Text(
                        text = strings.voiceReadWhatLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val orderChoices = listOf(
                            Triple(VoiceSpeechPreferences.ORDER_FIRST_ONLY, strings.voiceReadFirstOnly, "voice_order_first"),
                            Triple(VoiceSpeechPreferences.ORDER_LAST_ONLY, strings.voiceReadLastOnly, "voice_order_last"),
                            Triple(VoiceSpeechPreferences.ORDER_FIRST_LAST, strings.voiceReadFirstLast, "voice_order_first_last"),
                            Triple(VoiceSpeechPreferences.ORDER_LAST_FIRST, strings.voiceReadLastFirst, "voice_order_last_first")
                        )
                        orderChoices.forEach { (key, label, tag) ->
                            val selected = draft.voiceReadNameOrder.equals(key, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { updateVoiceDraft(draft.copy(voiceReadNameOrder = key)) },
                                label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draft.voiceCustomGreeting,
                        onValueChange = { updateVoiceDraft(draft.copy(voiceCustomGreeting = it)) },
                        label = { Text(strings.voiceCustomGreetingLabel) },
                        placeholder = { Text(strings.voiceCustomGreetingPlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_custom_greeting_input")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val greetingPresets = listOf(
                            "" to strings.voiceGreetingPresetDefault,
                            "Bonjour" to "Bonjour",
                            "Bienvenue" to "Bienvenue",
                            "السلام عليكم" to "السلام عليكم"
                        )
                        greetingPresets.forEach { (presetValue, presetLabel) ->
                            val isActivePreset = draft.voiceCustomGreeting.trim() == presetValue
                            FilterChip(
                                selected = isActivePreset,
                                onClick = { updateVoiceDraft(draft.copy(voiceCustomGreeting = presetValue)) },
                                label = { Text(presetLabel) }
                            )
                        }
                    }

                    SettingsSwitchRow(
                        label = strings.voiceClosingSwitchLabel,
                        checked = draft.voiceClosingEnabled,
                        onCheckedChange = { enabled ->
                            updateVoiceDraft(draft.copy(voiceClosingEnabled = enabled))
                        },
                        switchTestTag = "voice_closing_switch"
                    )
                    if (draft.voiceClosingEnabled) {
                        val defaultClosing = if (draft.voiceAssistantLanguage.equals("AR", ignoreCase = true)) {
                            "بالصحة و الهنا"
                        } else {
                            "Bon appétit"
                        }
                        OutlinedTextField(
                            value = draft.voiceCustomClosing,
                            onValueChange = { updateVoiceDraft(draft.copy(voiceCustomClosing = it)) },
                            label = { Text(strings.voiceCustomClosingLabel) },
                            placeholder = { Text(strings.voiceCustomClosingPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_custom_closing_input")
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val closingPresets = listOf(
                                "" to defaultClosing,
                                "Bon appétit" to "Bon appétit",
                                "Bonne dégustation" to "Bonne dégustation",
                                "بالصحة و الهنا" to "بالصحة و الهنا"
                            ).distinctBy { it.first to it.second }
                            closingPresets.forEach { (presetVal, presetLbl) ->
                                val isSelectedClosing = draft.voiceCustomClosing.trim() == presetVal
                                FilterChip(
                                    selected = isSelectedClosing,
                                    onClick = { updateVoiceDraft(draft.copy(voiceCustomClosing = presetVal)) },
                                    label = { Text(presetLbl) }
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftLavender,
                        border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = String.format(locale, strings.voicePreviewPhraseLabel, "« $previewTranscript »"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryViolet,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.voiceSpeechRateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", draft.voiceSpeechRate),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryViolet
                        )
                    }
                    Slider(
                        value = draft.voiceSpeechRate.coerceIn(
                            VoiceAssistantPlayer.MIN_SPEECH_RATE,
                            VoiceAssistantPlayer.MAX_SPEECH_RATE
                        ),
                        onValueChange = { rate ->
                            val snapped = ((rate * 20f).roundToInt() / 20f).coerceIn(
                                VoiceAssistantPlayer.MIN_SPEECH_RATE,
                                VoiceAssistantPlayer.MAX_SPEECH_RATE
                            )
                            onUpdate(draft.copy(voiceSpeechRate = snapped))
                        },
                        valueRange = VoiceAssistantPlayer.MIN_SPEECH_RATE..VoiceAssistantPlayer.MAX_SPEECH_RATE,
                        modifier = Modifier.testTag("voice_speech_rate_slider")
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcceptedGreenBgSoft,
                        border = BorderStroke(1.dp, AcceptedGreenMid.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = AcceptedGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = String.format(
                                    locale,
                                    strings.voiceNeuralCacheFmt,
                                    voiceAvailability.cachedStudentCount,
                                    voiceAvailability.totalActiveStudents
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = AcceptedGreenDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    voiceAvailability.lastNeuralError?.let { neuralErr ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarningOrangeBgSoft,
                            border = BorderStroke(1.dp, WarningOrangeMid.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = neuralErr,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningOrangeDark,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onTestVoice(draftVoicePrefs, draft.voiceSpeechRate)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SoftLavender,
                                contentColor = PrimaryViolet
                            ),
                            border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("test_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = strings.testVoiceButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.testVoiceButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = { onPrecacheVoices(draftVoicePrefs) },
                            enabled = !voiceAvailability.isPrecaching,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("precache_voices_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileDownload,
                                contentDescription = strings.precacheVoicesButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (voiceAvailability.isPrecaching) {
                                    String.format(
                                        locale,
                                        strings.precachingVoicesProgressFmt,
                                        voiceAvailability.cachedStudentCount,
                                        voiceAvailability.totalActiveStudents
                                    )
                                } else {
                                    strings.precacheVoicesButton
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecognitionSettingsTab(
    draft: AppSettings,
    enrolledFaceCount: Int,
    zeroPhotosVerified: Boolean,
    onUpdate: (AppSettings) -> Unit,
    onPurgeBiometrics: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.confidenceThresholdLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${(draft.confidenceThreshold * 100).roundToInt()}%", fontWeight = FontWeight.Bold, color = PrimaryViolet)
            }
            Slider(
                value = draft.confidenceThreshold,
                onValueChange = { onUpdate(draft.copy(confidenceThreshold = it)) },
                valueRange = 0.55f..0.92f
            )
        }

        SettingsSwitchRow(
            label = strings.qrFallbackLabel,
            checked = draft.qrFallbackEnabled,
            onCheckedChange = { onUpdate(draft.copy(qrFallbackEnabled = it)) }
        )

        SettingsSwitchRow(
            label = strings.keystoreEncryptionLabel,
            checked = draft.biometricEncryptionEnabled,
            onCheckedChange = { onUpdate(draft.copy(biometricEncryptionEnabled = it)) }
        )

        SettingsSwitchRow(
            label = strings.requireConsentLabel,
            checked = draft.requireParentalConsent,
            onCheckedChange = { onUpdate(draft.copy(requireParentalConsent = it)) }
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SoftLavender,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = AcceptedGreenMid)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = String.format(
                        strings.secureBiometricStorageFmt,
                        enrolledFaceCount,
                        if (zeroPhotosVerified) strings.verifiedWord else strings.inProgressWord
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        OutlinedButton(
            onClick = onPurgeBiometrics,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRedMid),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.purgeAllVectorsButton)
        }
    }
}

@Composable
private fun TvSettingsTab(
    draft: AppSettings,
    onUpdate: (AppSettings) -> Unit,
    onOpenTvDisplay: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = draft.tvWelcomeTitle,
            onValueChange = { onUpdate(draft.copy(tvWelcomeTitle = it)) },
            label = { Text(strings.tvWelcomeTitleLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = draft.tvWelcomeSubtitle,
            onValueChange = { onUpdate(draft.copy(tvWelcomeSubtitle = it)) },
            label = { Text(strings.tvSubtitleLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = draft.tvFooterMessage,
            onValueChange = { onUpdate(draft.copy(tvFooterMessage = it)) },
            label = { Text(strings.tvFooterMessageLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SettingsSwitchRow(
            label = strings.tvShowClassLabel,
            checked = draft.tvShowClass,
            onCheckedChange = { onUpdate(draft.copy(tvShowClass = it)) }
        )
        SettingsSwitchRow(
            label = strings.tvShowRemainingLabel,
            checked = draft.tvShowRemainingCount,
            onCheckedChange = { onUpdate(draft.copy(tvShowRemainingCount = it)) }
        )
        Button(
            onClick = onOpenTvDisplay,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.Tv, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.launchTv169, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SoundPreviewButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = label,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryViolet),
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDropdownRow(
    label: String,
    selectedLabel: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val stackVertically = maxWidth < 440.dp
        if (stackVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        options.forEach { (display, code) ->
                            DropdownMenuItem(
                                text = { Text(display) },
                                onClick = {
                                    onSelected(code)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.width(190.dp)
                ) {
                    OutlinedTextField(
                        value = selectedLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        options.forEach { (display, code) ->
                            DropdownMenuItem(
                                text = { Text(display) },
                                onClick = {
                                    onSelected(code)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
