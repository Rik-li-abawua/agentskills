package com.example.skillsref

import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor
import org.yaml.snakeyaml.error.YAMLException

/**
 * YAML frontmatter parser for SKILL.md files.
 * Mirrors skills-ref/parser.py behavior with safe strict YAML mapping checks.
 */
object SkillParser {

    data class ParsedFrontmatter(
        val metadata: Map<String, Any?>,
        val body: String
    )

    fun findSkillMdFileName(files: Collection<String>): String? {
        if ("SKILL.md" in files) return "SKILL.md"
        if ("skill.md" in files) return "skill.md"
        return null
    }

    fun parseFrontmatter(content: String): ParsedFrontmatter {
        if (!content.startsWith("---")) {
            throw SkillError.ParseError("SKILL.md must start with YAML frontmatter (---)")
        }

        val parts = content.split("---", limit = 3)
        if (parts.size < 3) {
            throw SkillError.ParseError("SKILL.md frontmatter not properly closed with ---")
        }

        val frontmatterStr = parts[1]
        val body = parts[2].trim()

        val rawParsed: Any? = try {
            val yaml = Yaml(SafeConstructor(LoaderOptions()))
            yaml.load<Any?>(frontmatterStr)
        } catch (e: YAMLException) {
            throw SkillError.ParseError("Invalid YAML in frontmatter: ${e.message ?: "syntax error"}")
        } catch (e: Exception) {
            throw SkillError.ParseError("Invalid YAML in frontmatter: ${e.message ?: "unknown error"}")
        }

        if (rawParsed !is Map<*, *>) {
            throw SkillError.ParseError("SKILL.md frontmatter must be a YAML mapping")
        }

        val normalizedMap = linkedMapOf<String, Any?>()
        for ((rawKey, rawValue) in rawParsed) {
            val key = rawKey?.toString()
                ?: throw SkillError.ParseError("YAML frontmatter contains a null key")

            if (key == "metadata" && rawValue is Map<*, *>) {
                val nested = linkedMapOf<String, String>()
                for ((nk, nv) in rawValue) {
                    if (nk != null) {
                        nested[nk.toString()] = nv?.toString() ?: ""
                    }
                }
                normalizedMap[key] = nested
            } else {
                normalizedMap[key] = rawValue
            }
        }

        return ParsedFrontmatter(metadata = normalizedMap, body = body)
    }

    fun readProperties(
        content: String,
        skillFileExists: Boolean = true,
        directoryPathLabel: String = "skill"
    ): SkillProperties {
        if (!skillFileExists) {
            throw SkillError.ParseError("SKILL.md not found in $directoryPathLabel")
        }

        val (metadata, _) = parseFrontmatter(content)

        if (!metadata.containsKey("name")) {
            throw SkillError.ValidationError("Missing required field in frontmatter: name")
        }
        if (!metadata.containsKey("description")) {
            throw SkillError.ValidationError("Missing required field in frontmatter: description")
        }

        val rawName = metadata["name"]
        val rawDescription = metadata["description"]

        if (rawName !is String || rawName.isBlank()) {
            throw SkillError.ValidationError("Field 'name' must be a non-empty string")
        }
        if (rawDescription !is String || rawDescription.isBlank()) {
            throw SkillError.ValidationError("Field 'description' must be a non-empty string")
        }

        val license = metadata["license"]?.toString()
        val compatibility = metadata["compatibility"]?.toString()
        val allowedTools = metadata["allowed-tools"]?.toString()

        @Suppress("UNCHECKED_CAST")
        val nestedMetadata = (metadata["metadata"] as? Map<String, String>) ?: emptyMap()

        return SkillProperties(
            name = rawName.trim(),
            description = rawDescription.trim(),
            license = license,
            compatibility = compatibility,
            allowedTools = allowedTools,
            metadata = nestedMetadata
        )
    }
}
