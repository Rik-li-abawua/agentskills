package com.example.skillsref

/**
 * Generates the <available_skills> XML prompt block for agent system prompts.
 * Mirrors skills-ref/prompt.py.
 */
object PromptGenerator {

    fun escapeXml(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&#x27;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPrompt(skills: List<SkillBundle>): String {
        if (skills.isEmpty()) {
            return "<available_skills>\n</available_skills>"
        }

        val lines = mutableListOf("<available_skills>")
        for (skill in skills) {
            val props = SkillParser.readProperties(skill.skillMdContent)
            lines.add("<skill>")
            lines.add("<name>")
            lines.add(escapeXml(props.name))
            lines.add("</name>")
            lines.add("<description>")
            lines.add(escapeXml(props.description))
            lines.add("</description>")
            lines.add("<location>")
            lines.add(escapeXml(skill.locationPath))
            lines.add("</location>")
            lines.add("</skill>")
        }
        lines.add("</available_skills>")
        return lines.joinToString("\n")
    }

    /**
     * Rough ~4 chars/token estimate to illustrate progressive disclosure savings.
     */
    fun estimateTokens(text: String): Int = ((text.length + 3) / 4).coerceAtLeast(1)
}
