package com.example.skillsref

import java.text.Normalizer
import java.util.Locale

/**
 * Skill validation engine mirroring skills-ref/validator.py.
 * Supports Unicode NFKC normalization, i18n lowercase checks, hyphen rules,
 * directory-name matching, allowed frontmatter fields, and length bounds.
 */
object SkillValidator {
    const val MAX_SKILL_NAME_LENGTH = 64
    const val MAX_DESCRIPTION_LENGTH = 1024
    const val MAX_COMPATIBILITY_LENGTH = 500
    const val RECOMMENDED_MAX_BODY_LINES = 500

    val ALLOWED_FIELDS = setOf(
        "name",
        "description",
        "license",
        "allowed-tools",
        "metadata",
        "compatibility"
    )

    data class RuleCheck(
        val id: String,
        val label: String,
        val passed: Boolean,
        val detail: String
    )

    data class ValidationReport(
        val isValid: Boolean,
        val errors: List<String>,
        val warnings: List<String>,
        val parsedProperties: SkillProperties?,
        val body: String,
        val bodyLineCount: Int,
        val ruleChecks: List<RuleCheck>
    )

    fun validateName(nameValue: Any?, skillDirName: String?): List<String> {
        val errors = mutableListOf<String>()

        if (nameValue !is String || nameValue.isBlank()) {
            errors.add("Field 'name' must be a non-empty string")
            return errors
        }

        val normalized = Normalizer.normalize(nameValue.trim(), Normalizer.Form.NFKC)

        if (normalized.length > MAX_SKILL_NAME_LENGTH) {
            errors.add(
                "Skill name '$normalized' exceeds $MAX_SKILL_NAME_LENGTH character limit " +
                    "(${normalized.length} chars)"
            )
        }

        if (normalized != normalized.lowercase(Locale.ROOT)) {
            errors.add("Skill name '$normalized' must be lowercase")
        }

        if (normalized.startsWith("-") || normalized.endsWith("-")) {
            errors.add("Skill name cannot start or end with a hyphen")
        }

        if ("--" in normalized) {
            errors.add("Skill name cannot contain consecutive hyphens")
        }

        val allValidChars = normalized.codePoints().allMatch { cp ->
            Character.isLetterOrDigit(cp) || cp == '-'.code
        }
        if (!allValidChars) {
            errors.add(
                "Skill name '$normalized' contains invalid characters. " +
                    "Only letters, digits, and hyphens are allowed."
            )
        }

        if (!skillDirName.isNullOrBlank()) {
            val normalizedDir = Normalizer.normalize(skillDirName.trim(), Normalizer.Form.NFKC)
            if (normalizedDir != normalized) {
                errors.add("Directory name '$skillDirName' must match skill name '$normalized'")
            }
        }

        return errors
    }

    fun validateDescription(descValue: Any?): List<String> {
        val errors = mutableListOf<String>()

        if (descValue !is String || descValue.isBlank()) {
            errors.add("Field 'description' must be a non-empty string")
            return errors
        }

        if (descValue.length > MAX_DESCRIPTION_LENGTH) {
            errors.add(
                "Description exceeds $MAX_DESCRIPTION_LENGTH character limit " +
                    "(${descValue.length} chars)"
            )
        }

        return errors
    }

    fun validateCompatibility(compatValue: Any?): List<String> {
        val errors = mutableListOf<String>()

        if (compatValue !is String) {
            errors.add("Field 'compatibility' must be a string")
            return errors
        }

        if (compatValue.length > MAX_COMPATIBILITY_LENGTH) {
            errors.add(
                "Compatibility exceeds $MAX_COMPATIBILITY_LENGTH character limit " +
                    "(${compatValue.length} chars)"
            )
        }

        return errors
    }

    fun validateMetadataFields(metadata: Map<String, Any?>): List<String> {
        val errors = mutableListOf<String>()
        val extraFields = metadata.keys - ALLOWED_FIELDS
        if (extraFields.isNotEmpty()) {
            val sortedExtra = extraFields.sorted().joinToString(", ")
            val sortedAllowed = ALLOWED_FIELDS.sorted().joinToString(", ")
            errors.add(
                "Unexpected fields in frontmatter: $sortedExtra. " +
                    "Only [$sortedAllowed] are allowed."
            )
        }
        return errors
    }

    fun validateMetadata(metadata: Map<String, Any?>, skillDirName: String? = null): List<String> {
        val errors = mutableListOf<String>()
        errors.addAll(validateMetadataFields(metadata))

        if (!metadata.containsKey("name")) {
            errors.add("Missing required field in frontmatter: name")
        } else {
            errors.addAll(validateName(metadata["name"], skillDirName))
        }

        if (!metadata.containsKey("description")) {
            errors.add("Missing required field in frontmatter: description")
        } else {
            errors.addAll(validateDescription(metadata["description"]))
        }

        if (metadata.containsKey("compatibility")) {
            errors.addAll(validateCompatibility(metadata["compatibility"]))
        }

        return errors
    }

    fun validate(directoryName: String, content: String, hasSkillMd: Boolean = true): ValidationReport {
        if (!hasSkillMd) {
            val msg = "Missing required file: SKILL.md"
            return ValidationReport(
                isValid = false,
                errors = listOf(msg),
                warnings = emptyList(),
                parsedProperties = null,
                body = "",
                bodyLineCount = 0,
                ruleChecks = listOf(
                    RuleCheck("skill_md", "SKILL.md present", false, msg)
                )
            )
        }

        val parsed = try {
            SkillParser.parseFrontmatter(content)
        } catch (e: SkillError.ParseError) {
            val msg = e.message ?: "Parse error"
            return ValidationReport(
                isValid = false,
                errors = listOf(msg),
                warnings = emptyList(),
                parsedProperties = null,
                body = "",
                bodyLineCount = 0,
                ruleChecks = listOf(
                    RuleCheck("frontmatter", "YAML Frontmatter", false, msg)
                )
            )
        }

        val metadata = parsed.metadata
        val body = parsed.body
        val bodyLines = if (body.isEmpty()) 0 else body.lines().size

        val fieldErrors = validateMetadataFields(metadata)
        val nameErrors = if (metadata.containsKey("name")) {
            validateName(metadata["name"], directoryName)
        } else {
            listOf("Missing required field in frontmatter: name")
        }
        val descErrors = if (metadata.containsKey("description")) {
            validateDescription(metadata["description"])
        } else {
            listOf("Missing required field in frontmatter: description")
        }
        val compatErrors = if (metadata.containsKey("compatibility")) {
            validateCompatibility(metadata["compatibility"])
        } else {
            emptyList()
        }

        val allErrors = fieldErrors + nameErrors + descErrors + compatErrors
        val warnings = mutableListOf<String>()
        if (bodyLines > RECOMMENDED_MAX_BODY_LINES) {
            warnings.add(
                "Body has $bodyLines lines (recommended < $RECOMMENDED_MAX_BODY_LINES lines; consider moving details to references/)."
            )
        }
        if (body.isBlank()) {
            warnings.add("Markdown body is empty — add instructions so agents know how to execute this skill.")
        }

        val properties = try {
            SkillParser.readProperties(content)
        } catch (_: SkillError) {
            null
        }

        val checks = buildList {
            add(RuleCheck("frontmatter", "YAML Frontmatter", true, "Valid YAML mapping"))
            add(
                RuleCheck(
                    "fields",
                    "Allowed Fields",
                    fieldErrors.isEmpty(),
                    fieldErrors.firstOrNull() ?: "Only spec-defined fields present"
                )
            )
            add(
                RuleCheck(
                    "name",
                    "Name & Directory Match",
                    nameErrors.isEmpty(),
                    nameErrors.firstOrNull() ?: "Lowercase i18n/hyphenated & matches '$directoryName'"
                )
            )
            add(
                RuleCheck(
                    "description",
                    "Description",
                    descErrors.isEmpty(),
                    descErrors.firstOrNull() ?: "${(metadata["description"] as? String)?.length ?: 0} / $MAX_DESCRIPTION_LENGTH chars"
                )
            )
            if (metadata.containsKey("compatibility")) {
                add(
                    RuleCheck(
                        "compatibility",
                        "Compatibility",
                        compatErrors.isEmpty(),
                        compatErrors.firstOrNull() ?: "${(metadata["compatibility"] as? String)?.length ?: 0} / $MAX_COMPATIBILITY_LENGTH chars"
                    )
                )
            }
        }

        return ValidationReport(
            isValid = allErrors.isEmpty(),
            errors = allErrors,
            warnings = warnings,
            parsedProperties = properties,
            body = body,
            bodyLineCount = bodyLines,
            ruleChecks = checks
        )
    }
}
