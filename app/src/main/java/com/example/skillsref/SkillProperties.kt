package com.example.skillsref

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * Properties parsed from a skill's SKILL.md frontmatter.
 * Mirrors SkillProperties in skills-ref/models.py.
 */
data class SkillProperties(
    val name: String,
    val description: String,
    val license: String? = null,
    val compatibility: String? = null,
    val allowedTools: String? = null,
    val metadata: Map<String, String> = emptyMap()
) {
    fun toMap(): Map<String, Any> {
        val result = linkedMapOf<String, Any>(
            "name" to name,
            "description" to description
        )
        if (license != null) {
            result["license"] = license
        }
        if (compatibility != null) {
            result["compatibility"] = compatibility
        }
        if (allowedTools != null) {
            result["allowed-tools"] = allowedTools
        }
        if (metadata.isNotEmpty()) {
            result["metadata"] = metadata
        }
        return result
    }

    fun toJson(pretty: Boolean = true): String {
        val jsonObject: JsonObject = buildJsonObject {
            put("name", JsonPrimitive(name))
            put("description", JsonPrimitive(description))
            if (license != null) {
                put("license", JsonPrimitive(license))
            }
            if (compatibility != null) {
                put("compatibility", JsonPrimitive(compatibility))
            }
            if (allowedTools != null) {
                put("allowed-tools", JsonPrimitive(allowedTools))
            }
            if (metadata.isNotEmpty()) {
                put("metadata", buildJsonObject {
                    metadata.forEach { (k, v) ->
                        put(k, JsonPrimitive(v))
                    }
                })
            }
        }
        val formatter = Json { prettyPrint = pretty }
        return formatter.encodeToString(JsonObject.serializer(), jsonObject)
    }
}
