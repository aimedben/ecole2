package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DualDbUploadInspection
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder

@Composable
fun DualDatabaseUploadDialog(
    inspection: DualDbUploadInspection,
    onPickDatabaseFile: () -> Unit,
    onPickVisagesFile: () -> Unit,
    onPickMultipleDbFiles: () -> Unit,
    onLoadFromEcoleFolder: () -> Unit,
    onConfirmApply: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.FileUpload, contentDescription = null, tint = PrimaryViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.uploadDualDbTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            Text(
                text = strings.uploadDualDbSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Slot 1: database.db
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (inspection.hasSchoolDb) AcceptedGreenBgSoft else SoftLavender.copy(alpha = 0.45f),
                border = BorderStroke(
                    1.dp,
                    if (inspection.hasSchoolDb) AcceptedGreenDark.copy(alpha = 0.35f) else SubtleBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (inspection.hasSchoolDb) Icons.Rounded.CheckCircle else Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = if (inspection.hasSchoolDb) AcceptedGreenDark else PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "database.db",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (inspection.hasSchoolDb) {
                                    String.format(
                                        strings.dualDbSchoolReadyFmt,
                                        inspection.schoolFileName ?: "database.db",
                                        inspection.classesCount,
                                        inspection.studentsCount,
                                        inspection.attendanceCount
                                    )
                                } else {
                                    strings.dualDbNoFileSelected
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (inspection.hasSchoolDb) AcceptedGreenDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onPickDatabaseFile,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pick_database_file_button")
                    ) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.pickDatabaseFileButton, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Slot 2: visages.db
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (inspection.hasFacesDb) AcceptedGreenBgSoft else SoftLavender.copy(alpha = 0.45f),
                border = BorderStroke(
                    1.dp,
                    if (inspection.hasFacesDb) AcceptedGreenDark.copy(alpha = 0.35f) else SubtleBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (inspection.hasFacesDb) Icons.Rounded.CheckCircle else Icons.Rounded.Face,
                            contentDescription = null,
                            tint = if (inspection.hasFacesDb) AcceptedGreenDark else PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "visages.db",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (inspection.hasFacesDb) {
                                    String.format(
                                        strings.dualDbVisagesReadyFmt,
                                        inspection.facesFileName ?: "visages.db",
                                        inspection.faceVectorsCount
                                    )
                                } else {
                                    strings.dualDbNoFileSelected
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (inspection.hasFacesDb) AcceptedGreenDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onPickVisagesFile,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pick_visages_file_button")
                    ) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.pickVisagesFileButton, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Quick multi-select or /ecole/ folder load
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackActions = maxWidth < 380.dp
                if (stackActions) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = onPickMultipleDbFiles,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pick_multiple_db_button")
                        ) {
                            Text(strings.pickBothDbFilesButton, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = onLoadFromEcoleFolder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("load_from_ecole_folder_button")
                        ) {
                            Text(strings.loadFromEcoleFolderButton, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onPickMultipleDbFiles,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pick_multiple_db_button")
                        ) {
                            Text(strings.pickBothDbFilesButton, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = onLoadFromEcoleFolder,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("load_from_ecole_folder_button")
                        ) {
                            Text(strings.loadFromEcoleFolderButton, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (inspection.unrecognizedFilesCount > 0) {
                Text(
                    text = strings.snackDualDbInvalidFiles,
                    color = ErrorRedMid,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = strings.dualDbReplaceWarning,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                    onClick = onConfirmApply,
                    enabled = inspection.hasAnyValidDb,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("confirm_upload_db_button")
                ) {
                    Text(strings.confirmLoadDatabaseButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
