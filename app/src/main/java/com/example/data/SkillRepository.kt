package com.example.data

import android.content.Context
import com.example.skillsref.SkillBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Local JSON-backed persistence for the user's Skill Lab workspace.
 */
class SkillRepository(context: Context) {
    private val workspaceFile = File(context.filesDir, "skills_workspace.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun loadSkills(): List<SkillBundle> = withContext(Dispatchers.IO) {
        if (!workspaceFile.exists()) {
            val defaults = defaultSampleSkills()
            saveSkillsInternal(defaults)
            return@withContext defaults
        }
        return@withContext try {
            val text = workspaceFile.readText()
            json.decodeFromString<List<SkillBundle>>(text)
        } catch (_: Exception) {
            val defaults = defaultSampleSkills()
            saveSkillsInternal(defaults)
            defaults
        }
    }

    suspend fun saveSkills(skills: List<SkillBundle>) = withContext(Dispatchers.IO) {
        saveSkillsInternal(skills)
    }

    private fun saveSkillsInternal(skills: List<SkillBundle>) {
        val tempFile = File(workspaceFile.parentFile, "${workspaceFile.name}.tmp")
        tempFile.writeText(json.encodeToString(skills))
        tempFile.renameTo(workspaceFile)
    }

    suspend fun resetToSamples(): List<SkillBundle> = withContext(Dispatchers.IO) {
        val defaults = defaultSampleSkills()
        saveSkillsInternal(defaults)
        defaults
    }

    companion object {
        fun newBlankSkill(index: Int): SkillBundle {
            val slug = "custom-skill-$index"
            return SkillBundle(
                id = UUID.randomUUID().toString(),
                directoryName = slug,
                skillMdFileName = "SKILL.md",
                skillMdContent = """
                    ---
                    name: $slug
                    description: Describe what this skill does and when an agent should activate it.
                    ---

                    # Custom Skill

                    ## Workflow
                    1. Step one
                    2. Step two
                """.trimIndent(),
                isBuiltInSample = false
            )
        }

        fun defaultSampleSkills(): List<SkillBundle> = listOf(
            SkillBundle(
                id = "sample-roll-dice",
                directoryName = "roll-dice",
                skillMdFileName = "SKILL.md",
                skillMdContent = """
                    ---
                    name: roll-dice
                    description: Roll dice using a random number generator. Use when asked to roll a die (d6, d20, etc.), roll dice, or generate a random dice roll.
                    ---

                    To roll a die, use the following command that generates a random number from 1 to the given number of sides:

                    ```bash
                    echo ${'$'}((RANDOM % <sides> + 1))
                    ```

                    Replace `<sides>` with the number of sides on the die (e.g., 6 for a standard die, 20 for a d20).
                """.trimIndent(),
                isBuiltInSample = true
            ),
            SkillBundle(
                id = "sample-pdf-processing",
                directoryName = "pdf-processing",
                skillMdFileName = "SKILL.md",
                skillMdContent = """
                    ---
                    name: pdf-processing
                    description: Extracts text and tables from PDF files, fills PDF forms, and merges multiple PDFs. Use when working with PDF documents or when the user mentions PDFs, forms, or document extraction.
                    license: Apache-2.0
                    compatibility: Requires Python 3.12+ and pdfplumber
                    allowed-tools: Bash(python3:*) Read
                    metadata:
                      author: example-org
                      version: "1.0"
                    ---

                    # PDF Processing

                    Use `pdfplumber` for text extraction. For scanned documents requiring OCR, fall back to `pdf2image` with `pytesseract`.

                    ## Available scripts
                    - `scripts/extract.py` — Extract text and tables from PDF files
                    - `scripts/merge.py` — Merge multiple PDFs into a single file

                    See [reference guide](references/REFERENCE.md) for advanced form filling rules.
                """.trimIndent(),
                scripts = listOf("extract.py", "merge.py"),
                references = listOf("REFERENCE.md"),
                isBuiltInSample = true
            ),
            SkillBundle(
                id = "sample-csv-analyzer",
                directoryName = "csv-analyzer",
                skillMdFileName = "SKILL.md",
                skillMdContent = """
                    ---
                    name: csv-analyzer
                    description: Analyze CSV and tabular data files — compute summary statistics, add derived columns, generate charts, and clean messy data. Use this skill when the user has a CSV, TSV, or Excel file and wants to explore, transform, or visualize the data, even if they don't explicitly mention "CSV" or "analysis."
                    license: MIT
                    metadata:
                      author: data-team
                      version: "2.1"
                    ---

                    # CSV Analyzer

                    ## Workflow
                    - [ ] Inspect column headers and missing values
                    - [ ] Clean malformed rows and normalize types
                    - [ ] Produce summary statistics and charts

                    ## Gotchas
                    - Never assume UTF-8 encoding without checking for BOM or Latin-1 CSV exports.
                """.trimIndent(),
                scripts = listOf("analyze.py"),
                assets = listOf("report_template.md"),
                isBuiltInSample = true
            ),
            SkillBundle(
                id = "sample-invalid-demo",
                directoryName = "my-broken-skill",
                skillMdFileName = "SKILL.md",
                skillMdContent = """
                    ---
                    name: My--Broken_Skill
                    description: Helps with things.
                    extra_flag: unsupported
                    ---

                    # Broken Demo

                    Notice the validator catches uppercase letters, consecutive hyphens, invalid characters, directory mismatch, and unexpected frontmatter fields!
                """.trimIndent(),
                isBuiltInSample = true
            )
        )
    }
}
