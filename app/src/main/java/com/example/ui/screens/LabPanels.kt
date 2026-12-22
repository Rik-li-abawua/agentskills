package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillsref.SkillBundle
import com.example.skillsref.SkillParser
import com.example.ui.LabUiState
import com.example.ui.PropertiesResult
import com.example.ui.components.CodeBlock
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedColors

@Composable
fun PropertiesPanel(
    result: PropertiesResult?,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (result) {
            null -> {
                Text(
                    text = "Select or create a skill to inspect its parsed frontmatter properties.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is PropertiesResult.Failure -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Parse error",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = result.errorType,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = result.message,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            is PropertiesResult.Success -> {
                val props = result.properties
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Parsed SkillProperties",
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatusPill(
                                text = "Exit 0",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = ext.passColor,
                                icon = Icons.Outlined.CheckCircle,
                                mono = true
                            )
                        }
                        PropertyRow("name", props.name)
                        PropertyRow("description", props.description)
                        props.license?.let { PropertyRow("license", it) }
                        props.compatibility?.let { PropertyRow("compatibility", it) }
                        props.allowedTools?.let { PropertyRow("allowed-tools", it) }
                        if (props.metadata.isNotEmpty()) {
                            PropertyRow(
                                "metadata",
                                props.metadata.entries.joinToString("\n") { "${it.key}: ${it.value}" }
                            )
                        }
                    }
                }

                CodeBlock(
                    code = result.json,
                    language = "json",
                    label = "skills-ref read-properties",
                    testTag = "properties_json_code"
                )
            }
        }
    }
}

@Composable
private fun PropertyRow(key: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = key,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun PromptXmlPanel(
    state: LabUiState,
    onToggleSkill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = LocalExtendedColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select Skills for Agent Catalog",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Only skills with valid name and description can be included in <available_skills>.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                state.skills.forEach { bundle: SkillBundle ->
                    val parseable = runCatching {
                        SkillParser.readProperties(bundle.skillMdContent)
                    }.isSuccess
                    val checked = bundle.id in state.selectedPromptIds && parseable

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = parseable) { onToggleSkill(bundle.id) }
                            .padding(vertical = 2.dp)
                            .testTag("prompt_select_${bundle.directoryName}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = if (parseable) {
                                { onToggleSkill(bundle.id) }
                            } else null,
                            enabled = parseable
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bundle.directoryName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = if (parseable) bundle.locationPath else "Missing valid name/description",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (parseable) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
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
            StatusPill(
                text = "Catalog: ~${state.promptCatalogTokens} tokens",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = ext.passColor,
                mono = true
            )
            StatusPill(
                text = "Full files: ~${state.promptFullBodyTokens} tokens",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                mono = true
            )
        }

        CodeBlock(
            code = state.promptXml,
            language = "xml",
            label = "skills-ref to-prompt",
            testTag = "prompt_xml_code"
        )

        FilledTonalButton(
            onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "available_skills.xml")
                    putExtra(Intent.EXTRA_TEXT, state.promptXml)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Prompt XML"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("share_prompt_xml_btn")
        ) {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Share <available_skills> XML")
        }
    }
}
