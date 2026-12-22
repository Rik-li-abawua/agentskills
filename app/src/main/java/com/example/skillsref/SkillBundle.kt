package com.example.skillsref

import kotlinx.serialization.Serializable

/**
 * Represents a local skill directory bundle in the Skills Lab workspace.
 */
@Serializable
data class SkillBundle(
    val id: String,
    val directoryName: String,
    val skillMdFileName: String = "SKILL.md",
    val skillMdContent: String,
    val scripts: List<String> = emptyList(),
    val references: List<String> = emptyList(),
    val assets: List<String> = emptyList(),
    val isBuiltInSample: Boolean = false
) {
    val locationPath: String
        get() = "/skills/$directoryName/$skillMdFileName"

    val allRelativeResources: List<String>
        get() = scripts.map { "scripts/$it" } +
            references.map { "references/$it" } +
            assets.map { "assets/$it" }
}
