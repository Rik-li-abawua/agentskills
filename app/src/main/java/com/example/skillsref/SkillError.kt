package com.example.skillsref

/**
 * Exception hierarchy mirroring Python skills-ref errors.py.
 */
sealed class SkillError(message: String) : Exception(message) {
    class ParseError(message: String) : SkillError(message)

    class ValidationError(
        message: String,
        val errors: List<String> = listOf(message)
    ) : SkillError(message)
}
