package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.skillsref.SkillValidator
import com.example.ui.LabSubTab
import com.example.ui.LabViewModel
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedColors

@Composable
fun LabScreen(
    viewModel: LabViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importSkillFromUri(uri)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Skills Lab",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Interactive skills-ref validator, JSON reader & XML prompt builder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                importLauncher.launch(arrayOf("text/*", "application/octet-stream"))
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("lab_import_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileOpen,
                                contentDescription = "Import SKILL.md file"
                            )
                        }
                        IconButton(
                            onClick = viewModel::resetSamples,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("lab_reset_samples_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Restore sample skills"
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.skills.forEach { bundle ->
                        val isSelected = bundle.id == state.selectedSkill?.id
                        val valid = SkillValidator.validate(
                            bundle.directoryName,
                            bundle.skillMdContent
                        ).isValid
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectSkill(bundle.id) },
                            label = {
                                Text(
                                    text = bundle.directoryName.ifBlank { "unnamed" },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (valid) {
                                        Icons.Outlined.CheckCircle
                                    } else {
                                        Icons.Outlined.ErrorOutline
                                    },
                                    contentDescription = if (valid) "Valid" else "Has errors",
                                    modifier = Modifier.size(16.dp),
                                    tint = if (valid) {
                                        LocalExtendedColors.current.passColor
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("lab_skill_chip_${bundle.directoryName}")
                        )
                    }

                    OutlinedButton(
                        onClick = viewModel::createNewSkill,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("lab_new_skill_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }

            if (state.skills.isEmpty() && !state.isLoading) {
                item {
                    EmptyLabCard(
                        onCreateSkill = viewModel::createNewSkill,
                        onRestoreSamples = viewModel::resetSamples
                    )
                }
            } else if (state.selectedSkill != null) {
                item {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lab_subtab_row")
                    ) {
                        LabSubTab.entries.forEachIndexed { index, tab ->
                            SegmentedButton(
                                selected = state.activeSubTab == tab,
                                onClick = { viewModel.selectSubTab(tab) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = LabSubTab.entries.size
                                ),
                                modifier = Modifier.testTag("lab_tab_${tab.name.lowercase()}")
                            ) {
                                Text(tab.label, maxLines = 1)
                            }
                        }
                    }
                }

                item {
                    val active = state.selectedSkill!!
                    when (state.activeSubTab) {
                        LabSubTab.VALIDATE -> {
                            ValidateEditorPanel(
                                directoryName = active.directoryName,
                                skillMdFileName = active.skillMdFileName,
                                content = active.skillMdContent,
                                report = state.validationReport,
                                onDirectoryChange = viewModel::updateDirectoryName,
                                onToggleFileName = viewModel::toggleSkillMdFilename,
                                onContentChange = viewModel::updateSkillContent,
                                onFixDirectory = viewModel::fixDirectoryMatch,
                                onDeleteSkill = viewModel::deleteSelectedSkill,
                                onShareSkill = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/markdown"
                                        putExtra(Intent.EXTRA_SUBJECT, "${active.directoryName}/SKILL.md")
                                        putExtra(Intent.EXTRA_TEXT, active.skillMdContent)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share SKILL.md"))
                                }
                            )
                        }
                        LabSubTab.PROPERTIES -> {
                            PropertiesPanel(result = state.propertiesResult)
                        }
                        LabSubTab.PROMPT -> {
                            PromptXmlPanel(
                                state = state,
                                onToggleSkill = viewModel::togglePromptSelection
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ValidateEditorPanel(
    directoryName: String,
    skillMdFileName: String,
    content: String,
    report: SkillValidator.ValidationReport?,
    onDirectoryChange: (String) -> Unit,
    onToggleFileName: () -> Unit,
    onContentChange: (String) -> Unit,
    onFixDirectory: () -> Unit,
    onDeleteSkill: () -> Unit,
    onShareSkill: () -> Unit
) {
    val ext = LocalExtendedColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (report != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (report.isValid) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (report.isValid) ext.passColor else MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.testTag("validation_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (report.isValid) {
                                    Icons.Outlined.CheckCircle
                                } else {
                                    Icons.Outlined.ErrorOutline
                                },
                                contentDescription = if (report.isValid) "Valid skill" else "Validation failed",
                                tint = if (report.isValid) ext.passColor else MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (report.isValid) {
                                    "Valid skill: ./$directoryName"
                                } else {
                                    "${report.errors.size} validation error(s)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (report.isValid) ext.passColor else MaterialTheme.colorScheme.error
                            )
                        }
                        StatusPill(
                            text = "Body ${report.bodyLineCount}/${SkillValidator.RECOMMENDED_MAX_BODY_LINES}L",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = if (report.bodyLineCount > SkillValidator.RECOMMENDED_MAX_BODY_LINES) {
                                ext.warnColor
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            mono = true
                        )
                    }

                    report.errors.forEach { err ->
                        Text(
                            text = "• $err",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (report.errors.any { "must match skill name" in it }) {
                        TextButton(
                            onClick = onFixDirectory,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("fix_directory_match_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Sync folder name to match skill name")
                        }
                    }

                    report.warnings.forEach { warn ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = ext.warnColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = warn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = directoryName,
                onValueChange = onDirectoryChange,
                label = { Text("Skill directory name") },
                singleLine = true,
                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("lab_directory_input")
            )
            OutlinedButton(
                onClick = onToggleFileName,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("lab_toggle_filename_btn")
            ) {
                Text(
                    text = skillMdFileName,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                )
            }
        }

        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            label = { Text("$directoryName/$skillMdFileName") },
            minLines = 12,
            maxLines = 24,
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lab_skillmd_editor")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onDeleteSkill,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("lab_delete_skill_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(6.dp))
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = onShareSkill,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("lab_share_skill_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Share SKILL.md")
            }
        }
    }
}

@Composable
private fun EmptyLabCard(
    onCreateSkill: () -> Unit,
    onRestoreSamples: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_workspace),
                contentDescription = stringResource(R.string.empty_workspace_cd),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "Your Skills Workspace is Empty",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Create a custom SKILL.md bundle or restore the built-in specification samples.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCreateSkill,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("empty_create_skill_btn")
                ) {
                    Text("Create Skill")
                }
                OutlinedButton(
                    onClick = onRestoreSamples,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("empty_restore_samples_btn")
                ) {
                    Text("Restore Samples")
                }
            }
        }
    }
}
