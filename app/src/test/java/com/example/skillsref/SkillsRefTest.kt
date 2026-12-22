package com.example.skillsref

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillsRefTest {

    @Test
    fun parseValidFrontmatter() {
        val content = """
            ---
            name: my-skill
            description: A test skill
            ---
            # My Skill

            Instructions here.
        """.trimIndent()
        val parsed = SkillParser.parseFrontmatter(content)
        assertEquals("my-skill", parsed.metadata["name"])
        assertEquals("A test skill", parsed.metadata["description"])
        assertTrue(parsed.body.contains("# My Skill"))
    }

    @Test(expected = SkillError.ParseError::class)
    fun missingFrontmatterThrowsParseError() {
        SkillParser.parseFrontmatter("# No frontmatter here")
    }

    @Test(expected = SkillError.ParseError::class)
    fun unclosedFrontmatterThrowsParseError() {
        SkillParser.parseFrontmatter("---\nname: my-skill\n")
    }

    @Test(expected = SkillError.ParseError::class)
    fun nonDictFrontmatterThrowsParseError() {
        SkillParser.parseFrontmatter("---\n- just\n- a\n- list\n---\nBody")
    }

    @Test
    fun readAllowedToolsAndMetadata() {
        val content = """
            ---
            name: my-skill
            description: A test skill
            allowed-tools: Bash(jq:*) Bash(git:*)
            metadata:
              author: Test Author
              version: 1.0
            ---
            Body
        """.trimIndent()
        val props = SkillParser.readProperties(content)
        assertEquals("Bash(jq:*) Bash(git:*)", props.allowedTools)
        assertEquals(mapOf("author" to "Test Author", "version" to "1.0"), props.metadata)
        assertEquals("Bash(jq:*) Bash(git:*)", props.toMap()["allowed-tools"])
    }

    @Test
    fun validateValidAndInvalidNames() {
        val valid = SkillValidator.validate(
            directoryName = "my-skill",
            content = "---\nname: my-skill\ndescription: A test skill\n---\n# My Skill"
        )
        assertTrue(valid.isValid)

        val upper = SkillValidator.validate(
            directoryName = "MySkill",
            content = "---\nname: MySkill\ndescription: A test skill\n---\nBody"
        )
        assertFalse(upper.isValid)
        assertTrue(upper.errors.any { "lowercase" in it })

        val consecutiveHyphens = SkillValidator.validate(
            directoryName = "my--skill",
            content = "---\nname: my--skill\ndescription: A test skill\n---\nBody"
        )
        assertFalse(consecutiveHyphens.isValid)
        assertTrue(consecutiveHyphens.errors.any { "consecutive hyphens" in it })

        val dirMismatch = SkillValidator.validate(
            directoryName = "wrong-name",
            content = "---\nname: correct-name\ndescription: A test skill\n---\nBody"
        )
        assertFalse(dirMismatch.isValid)
        assertTrue(dirMismatch.errors.any { "must match skill name" in it })
    }

    @Test
    fun validateI18nAndNfkcNormalization() {
        val chinese = SkillValidator.validate(
            directoryName = "技能",
            content = "---\nname: 技能\ndescription: Chinese skill\n---\nBody"
        )
        assertTrue(chinese.isValid)

        val russianUpper = SkillValidator.validate(
            directoryName = "НАВЫК",
            content = "---\nname: НАВЫК\ndescription: Russian upper\n---\nBody"
        )
        assertFalse(russianUpper.isValid)
        assertTrue(russianUpper.errors.any { "lowercase" in it })

        val decomposed = "cafe\u0301"
        val composed = "café"
        val nfkc = SkillValidator.validate(
            directoryName = composed,
            content = "---\nname: $decomposed\ndescription: NFKC normalized\n---\nBody"
        )
        assertTrue(nfkc.isValid)
    }

    @Test
    fun toPromptEscapesXml() {
        val emptyXml = PromptGenerator.toPrompt(emptyList())
        assertEquals("<available_skills>\n</available_skills>", emptyXml)

        val bundle = SkillBundle(
            id = "1",
            directoryName = "special-skill",
            skillMdContent = "---\nname: special-skill\ndescription: Use <foo> & <bar> tags\n---\nBody"
        )
        val xml = PromptGenerator.toPrompt(listOf(bundle))
        assertTrue(xml.contains("&lt;foo&gt;"))
        assertTrue(xml.contains("&amp;"))
        assertTrue(xml.contains("<location>\n/skills/special-skill/SKILL.md\n</location>"))
    }
}
