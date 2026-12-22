package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DocsData
import com.example.data.SpecField
import com.example.ui.components.CodeBlock
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedColors

enum class SpecSectionFilter(val label: String) {
    ALL("All"),
    FIELDS("Frontmatter Fields"),
    DIRECTORIES("Optional Dirs"),
    REFERENCES("File Refs & CLI")
}

@Composable
fun SpecScreen(
    modifier: Modifier = Modifier
) {
    var filter by rememberSaveable { mutableStateOf(SpecSectionFilter.ALL) }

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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Format Specification",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Complete schema, frontmatter constraints, directory conventions, and skills-ref validation rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecSectionFilter.entries.forEach { option ->
                            FilterChip(
                                selected = filter == option,
                                onClick = { filter = option },
                                label = { Text(option.label) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("spec_filter_${option.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (filter == SpecSectionFilter.ALL || filter == SpecSectionFilter.FIELDS) {
                item {
                    Text(
                        text = "SKILL.md Frontmatter Fields",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(DocsData.specFields, key = { it.name }) { field ->
                    SpecFieldCard(field = field)
                }
            }

            if (filter == SpecSectionFilter.ALL || filter == SpecSectionFilter.DIRECTORIES) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Optional Subdirectories",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "• scripts/ — Self-contained executable code (Python PEP 723, Bash, JS/TS) with clear --help and error messages.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "• references/ — Focused markdown manuals (REFERENCE.md, FORMS.md, legal.md) loaded on demand.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "• assets/ — Static templates, diagrams, lookup tables, or JSON schemas.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (filter == SpecSectionFilter.ALL || filter == SpecSectionFilter.REFERENCES) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "File References & Size Budget",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Keep SKILL.md under 500 lines and 5,000 tokens. Reference bundled files one level deep using relative paths from the skill root:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            CodeBlock(
                                code = """
                                    See [the reference guide](references/REFERENCE.md) for details.

                                    Run the extraction script:
                                    scripts/extract.py
                                """.trimIndent(),
                                language = "markdown",
                                label = "SKILL.md",
                                testTag = "spec_refs_code"
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Terminal,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "skills-ref Reference CLI",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                text = "All three reference commands are built natively into the Skills Lab tab:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CodeBlock(
                                code = """
                                    # Validate a skill directory
                                    skills-ref validate ./my-skill

                                    # Read skill properties (outputs JSON)
                                    skills-ref read-properties ./my-skill

                                    # Generate <available_skills> XML for agent prompts
                                    skills-ref to-prompt ./skill-a ./skill-b
                                """.trimIndent(),
                                language = "bash",
                                label = "CLI Reference",
                                testTag = "spec_cli_code"
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SpecFieldCard(field: SpecField) {
    var expanded by rememberSaveable(field.name) { mutableStateOf(field.required) }
    val ext = LocalExtendedColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .testTag("spec_field_${field.name}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = field.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    StatusPill(
                        text = if (field.required) "REQUIRED" else "OPTIONAL",
                        containerColor = if (field.required) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (field.required) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        mono = true
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse ${field.name}" else "Expand ${field.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = field.constraint,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = field.summary,
                style = MaterialTheme.typography.bodyMedium
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CodeBlock(
                        code = field.validExample,
                        language = "yaml",
                        label = "Valid",
                        testTag = "spec_valid_${field.name}"
                    )
                    if (field.invalidExample != null) {
                        Text(
                            text = "Invalid examples",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        CodeBlock(
                            code = field.invalidExample,
                            language = "yaml",
                            label = "Invalid",
                            testTag = "spec_invalid_${field.name}"
                        )
                    }
                    if (field.name == "name") {
                        Text(
                            text = "Tip: Unicode lowercase letters & NFKC normalization are supported.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.passColor
                        )
                    }
                }
            }
        }
    }
}
