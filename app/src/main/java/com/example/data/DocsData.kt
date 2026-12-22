package com.example.data

data class DisclosureStage(
    val tier: Int,
    val title: String,
    val tokenCost: String,
    val timing: String,
    val summary: String,
    val samplePayloadLabel: String,
    val samplePayload: String
)

data class SpecField(
    val name: String,
    val required: Boolean,
    val constraint: String,
    val summary: String,
    val validExample: String,
    val invalidExample: String? = null
)

sealed interface GuideBlock {
    data class Heading(val text: String, val level: Int = 2) : GuideBlock
    data class Paragraph(val text: String) : GuideBlock
    data class Bullets(val items: List<String>) : GuideBlock
    data class Callout(val kind: String, val text: String) : GuideBlock
    data class Code(val language: String, val label: String? = null, val code: String) : GuideBlock
}

data class DocGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val readMinutes: Int,
    val sampleSkillId: String? = null,
    val blocks: List<GuideBlock>
)

object DocsData {

    val disclosureStages = listOf(
        DisclosureStage(
            tier = 1,
            title = "Discovery",
            tokenCost = "~50–100 tokens / skill",
            timing = "At session startup",
            summary = "Agents load only the name and description of each available skill into the catalog—just enough to know when a skill might be relevant.",
            samplePayloadLabel = "System Prompt Catalog (<available_skills>)",
            samplePayload = """
                <available_skills>
                  <skill>
                    <name>pdf-processing</name>
                    <description>Extract PDF text, fill forms, merge files. Use when handling PDFs.</description>
                    <location>/home/user/.agents/skills/pdf-processing/SKILL.md</location>
                  </skill>
                </available_skills>
            """.trimIndent()
        ),
        DisclosureStage(
            tier = 2,
            title = "Activation",
            tokenCost = "<5,000 tokens recommended",
            timing = "When a task matches",
            summary = "When a user request matches a skill's description, the agent reads the full SKILL.md instructions (<500 lines recommended) into context.",
            samplePayloadLabel = "Activated Skill Instructions (SKILL.md body)",
            samplePayload = """
                <skill_content name="pdf-processing">
                # PDF Processing
                Use `pdfplumber` for text extraction. For scanned documents, fall back to `pdf2image` with `pytesseract`.

                Skill directory: /home/user/.agents/skills/pdf-processing
                <skill_resources>
                  <file>scripts/extract.py</file>
                  <file>references/REFERENCE.md</file>
                </skill_resources>
                </skill_content>
            """.trimIndent()
        ),
        DisclosureStage(
            tier = 3,
            title = "Execution",
            tokenCost = "Loaded on demand",
            timing = "When referenced",
            summary = "Agents execute bundled scripts in scripts/ or load detailed docs from references/ and templates from assets/ only when the task requires them.",
            samplePayloadLabel = "On-Demand Script / Reference Execution",
            samplePayload = """
                $ uv run scripts/extract.py --input invoice.pdf
                {
                  "pages": 4,
                  "tables_extracted": 2,
                  "status": "ok"
                }
            """.trimIndent()
        )
    )

    val specFields = listOf(
        SpecField(
            name = "name",
            required = true,
            constraint = "1–64 chars • lowercase letters/digits & hyphens only • matches parent folder",
            summary = "Short identifier for the skill. Supports Unicode lowercase letters (NFKC normalized), digits, and single hyphens. Must not start/end with '-' or contain '--'.",
            validExample = """
                name: pdf-processing
                name: data-analysis
                name: 技能
            """.trimIndent(),
            invalidExample = """
                name: PDF-Processing   # uppercase not allowed
                name: -pdf             # cannot start with hyphen
                name: pdf--processing  # consecutive hyphens not allowed
            """.trimIndent()
        ),
        SpecField(
            name = "description",
            required = true,
            constraint = "1–1024 chars • non-empty string",
            summary = "Describes both what the skill does and when the agent should trigger it. Use imperative phrasing and include specific domain keywords.",
            validExample = """
                description: Extracts text and tables from PDF files, fills PDF forms, and merges multiple PDFs. Use when working with PDF documents or when the user mentions PDFs, forms, or document extraction.
            """.trimIndent(),
            invalidExample = """
                description: Helps with PDFs.  # too vague to trigger reliably
            """.trimIndent()
        ),
        SpecField(
            name = "license",
            required = false,
            constraint = "Short license identifier or bundled filename",
            summary = "Specifies the license applied to the skill (e.g., Apache-2.0, MIT, or a reference to LICENSE.txt).",
            validExample = """
                license: Apache-2.0
                # or:
                license: Proprietary. LICENSE.txt has complete terms
            """.trimIndent()
        ),
        SpecField(
            name = "compatibility",
            required = false,
            constraint = "1–500 chars if provided",
            summary = "Indicates specific environment requirements such as intended product, CLI tools, Python/Node versions, or network access. Most skills omit this.",
            validExample = """
                compatibility: Requires git, docker, jq, and access to the internet
            """.trimIndent()
        ),
        SpecField(
            name = "metadata",
            required = false,
            constraint = "Map<String, String> key-value pairs",
            summary = "Arbitrary string-to-string mapping for client-specific or organizational properties like author and version.",
            validExample = """
                metadata:
                  author: example-org
                  version: "1.0"
            """.trimIndent()
        ),
        SpecField(
            name = "allowed-tools",
            required = false,
            constraint = "Space-separated string (Experimental)",
            summary = "Pre-approved tool patterns the skill may invoke without extra permission prompts. Support varies across agent clients.",
            validExample = """
                allowed-tools: Bash(git:*) Bash(jq:*) Read
            """.trimIndent()
        )
    )

    val guides = listOf(
        DocGuide(
            id = "quickstart",
            title = "Quickstart",
            subtitle = "Create your first Agent Skill (`roll-dice`) and see progressive disclosure in action.",
            category = "For skill creators",
            readMinutes = 3,
            sampleSkillId = "sample-roll-dice",
            blocks = listOf(
                GuideBlock.Paragraph(
                    "In this tutorial, you'll create a skill that gives an agent the capability to roll dice using a random number generator."
                ),
                GuideBlock.Callout(
                    "Note",
                    "Agent Skills are an open format. The same skill folder works across compatible clients including VS Code, Claude Code, Gemini CLI, Cursor, and OpenAI Codex."
                ),
                GuideBlock.Heading("1. Create the skill folder"),
                GuideBlock.Paragraph(
                    "A skill is a folder containing a SKILL.md file. Most clients scan .agents/skills/ in your project root by default."
                ),
                GuideBlock.Code(
                    language = "markdown",
                    label = ".agents/skills/roll-dice/SKILL.md",
                    code = """
                        ---
                        name: roll-dice
                        description: Roll dice using a random number generator. Use when asked to roll a die (d6, d20, etc.), roll dice, or generate a random dice roll.
                        ---

                        To roll a die, use the following command that generates a random number from 1 to the given number of sides:

                        ```bash
                        echo ${'$'}((RANDOM % <sides> + 1))
                        ```

                        Replace `<sides>` with the number of sides on the die (e.g., 6 for a standard die, 20 for a d20).
                    """.trimIndent()
                ),
                GuideBlock.Heading("2. How each part works"),
                GuideBlock.Bullets(
                    listOf(
                        "name — Short kebab-case identifier. Must match the parent folder name.",
                        "description — Tells the agent when to use this skill during discovery.",
                        "Body — Instructions loaded only when the agent activates the skill."
                    )
                ),
                GuideBlock.Heading("3. Try it out"),
                GuideBlock.Bullets(
                    listOf(
                        "Open your project in a skills-compatible agent (such as VS Code Agent mode or Claude Code).",
                        "Confirm roll-dice appears in the discovered skills list.",
                        "Ask: \"Roll a d20\" — the agent matches the description, loads SKILL.md, and runs the command."
                    )
                )
            )
        ),
        DocGuide(
            id = "best-practices",
            title = "Best practices",
            subtitle = "Write well-scoped, lean skills grounded in real expertise and calibrated control.",
            category = "For skill creators",
            readMinutes = 6,
            blocks = listOf(
                GuideBlock.Heading("Start from real expertise"),
                GuideBlock.Paragraph(
                    "Effective skills capture project-specific API patterns, failure modes, and conventions rather than generic advice. Extract skills from hands-on tasks or synthesize them from runbooks, code review comments, and incident postmortems."
                ),
                GuideBlock.Heading("Spend context wisely"),
                GuideBlock.Bullets(
                    listOf(
                        "Add what the agent lacks, omit what it already knows (don't explain what a PDF or HTTP request is).",
                        "Design coherent units of work that compose cleanly with other skills.",
                        "Keep SKILL.md under 500 lines and 5,000 tokens; move large tables or error catalogs to references/.",
                        "Tell the agent explicitly when to read each reference file (e.g., \"Read references/api-errors.md if the API returns non-200\")."
                    )
                ),
                GuideBlock.Heading("Calibrate control to fragility"),
                GuideBlock.Paragraph(
                    "Give the agent freedom when multiple approaches are valid, and be strictly prescriptive when operations are fragile (like database migrations). Pick a clear default tool instead of presenting a menu of equal alternatives."
                ),
                GuideBlock.Heading("High-value instruction patterns"),
                GuideBlock.Bullets(
                    listOf(
                        "Gotchas sections: Document environment-specific surprises directly in SKILL.md.",
                        "Output templates: Concrete structures in assets/ or inline beat prose descriptions.",
                        "Checklists: Explicit - [ ] progress steps prevent skipped validation gates.",
                        "Validation loops & Plan-validate-execute: Instruct the agent to validate intermediate JSON plans before mutating state."
                    )
                ),
                GuideBlock.Code(
                    language = "markdown",
                    label = "Gotchas example",
                    code = """
                        ## Gotchas

                        - The `users` table uses soft deletes. Always include `WHERE deleted_at IS NULL`.
                        - `/health` returns 200 even if the database is down; check `/ready` for full health.
                    """.trimIndent()
                )
            )
        ),
        DocGuide(
            id = "optimizing-descriptions",
            title = "Optimizing descriptions",
            subtitle = "Test and tune your skill's description so it triggers accurately without false positives.",
            category = "For skill creators",
            readMinutes = 5,
            sampleSkillId = "sample-csv-analyzer",
            blocks = listOf(
                GuideBlock.Paragraph(
                    "The description field carries the entire burden of Tier 1 discovery. An under-specified description misses valid tasks; an over-broad one causes false triggers."
                ),
                GuideBlock.Heading("Writing effective descriptions"),
                GuideBlock.Bullets(
                    listOf(
                        "Use imperative phrasing: \"Use this skill when...\" rather than \"This skill does...\".",
                        "Focus on user intent, not internal implementation details.",
                        "Err on the side of being pushy: explicitly list contexts even when users don't name the exact keyword.",
                        "Stay concise and strictly under the 1024-character limit."
                    )
                ),
                GuideBlock.Heading("Designing trigger eval queries"),
                GuideBlock.Paragraph(
                    "Build ~20 realistic queries: 8–10 should-trigger (varying formality, implicit intent, and multi-step chains) and 8–10 should-not-trigger near-misses that share keywords."
                ),
                GuideBlock.Code(
                    language = "json",
                    label = "eval_queries.json",
                    code = """
                        [
                          {
                            "query": "I've got a spreadsheet in ~/data/q4_results.xlsx with revenue in col C — can you add a profit margin column?",
                            "should_trigger": true
                          },
                          {
                            "query": "whats the quickest way to convert this json file to yaml",
                            "should_trigger": false
                          }
                        ]
                    """.trimIndent()
                ),
                GuideBlock.Heading("Avoid overfitting with train/validation splits"),
                GuideBlock.Paragraph(
                    "Split queries into a 60% train set (used to diagnose failures and revise the description) and a 40% validation set (used only to pick the best generalizing iteration across 3–5 runs per query)."
                )
            )
        ),
        DocGuide(
            id = "evaluating-skills",
            title = "Evaluating skills",
            subtitle = "Measure output quality with evals/evals.json, with-skill vs baseline runs, and grading.",
            category = "For skill creators",
            readMinutes = 6,
            sampleSkillId = "sample-csv-analyzer",
            blocks = listOf(
                GuideBlock.Paragraph(
                    "Structured evals verify that a skill improves output quality reliably across edge cases compared to a no-skill baseline (or an older snapshot)."
                ),
                GuideBlock.Heading("1. Define test cases in evals/evals.json"),
                GuideBlock.Code(
                    language = "json",
                    label = "evals/evals.json",
                    code = """
                        {
                          "skill_name": "csv-analyzer",
                          "evals": [
                            {
                              "id": 1,
                              "prompt": "Find the top 3 months by revenue in data/sales_2025.csv and make a bar chart.",
                              "expected_output": "Bar chart image showing top 3 months with labeled axes.",
                              "assertions": [
                                "The output includes a bar chart image file",
                                "The chart shows exactly 3 months",
                                "Both axes are labeled"
                              ]
                            }
                          ]
                        }
                    """.trimIndent()
                ),
                GuideBlock.Heading("2. Run with-skill vs baseline & capture metrics"),
                GuideBlock.Paragraph(
                    "Execute each test in an isolated session under iteration-N/eval-*/with_skill/ and without_skill/. Record timing.json (total_tokens, duration_ms), grading.json (PASS/FAIL with concrete evidence), and aggregate into benchmark.json to inspect pass-rate vs token/latency deltas."
                ),
                GuideBlock.Callout(
                    "Tip",
                    "Combine programmatic assertion checks with human review notes in feedback.json, then generalize fixes rather than patching single test prompts."
                )
            )
        ),
        DocGuide(
            id = "using-scripts",
            title = "Using scripts in skills",
            subtitle = "Bundle self-contained PEP 723, Deno, Bun, or Bash scripts designed for non-interactive agents.",
            category = "For skill creators",
            readMinutes = 5,
            blocks = listOf(
                GuideBlock.Paragraph(
                    "Skills can reference one-off commands (uvx, npx, pipx, deno run, go run) with pinned versions, or bundle reusable scripts inside scripts/."
                ),
                GuideBlock.Heading("Self-contained Python scripts (PEP 723)"),
                GuideBlock.Code(
                    language = "python",
                    label = "scripts/extract.py",
                    code = """
                        # /// script
                        # dependencies = ["beautifulsoup4>=4.12,<5"]
                        # ///

                        from bs4 import BeautifulSoup
                        print(BeautifulSoup("<p class='info'>Ready</p>", "html.parser").get_text())
                    """.trimIndent()
                ),
                GuideBlock.Heading("Design rules for agentic scripts"),
                GuideBlock.Bullets(
                    listOf(
                        "Avoid interactive prompts — accept all inputs via CLI flags, env vars, or stdin.",
                        "Provide concise --help usage and examples.",
                        "Write actionable error messages stating what failed and valid options.",
                        "Emit structured JSON/CSV to stdout and diagnostics to stderr.",
                        "Support idempotency, --dry-run for destructive actions, and bounded output sizes."
                    )
                )
            )
        ),
        DocGuide(
            id = "adding-skills-support",
            title = "Adding skills support",
            subtitle = "Implement discovery, lenient parsing, <available_skills> disclosure, activation, and compaction safety.",
            category = "For client implementors",
            readMinutes = 7,
            blocks = listOf(
                GuideBlock.Heading("Step 1: Discover skills"),
                GuideBlock.Paragraph(
                    "Scan both client-specific paths and the cross-client .agents/skills/ convention at project scope (<project>/.agents/skills/) and user scope (~/.agents/skills/). Project-level skills override user-level skills on name collisions."
                ),
                GuideBlock.Callout(
                    "Security",
                    "Gate project-level skills behind a workspace trust check so untrusted repositories cannot silently inject instructions."
                ),
                GuideBlock.Heading("Step 2: Parse SKILL.md leniently"),
                GuideBlock.Paragraph(
                    "Extract YAML frontmatter between --- delimiters. Warn on cosmetic issues (like directory mismatch or >64 chars) while still loading valid descriptions; skip only when YAML is unparseable or description is missing."
                ),
                GuideBlock.Heading("Step 3: Disclose the catalog"),
                GuideBlock.Code(
                    language = "xml",
                    label = "Recommended XML catalog",
                    code = """
                        <available_skills>
                          <skill>
                            <name>pdf-processing</name>
                            <description>Extract PDF text, fill forms, merge files.</description>
                            <location>/home/user/.agents/skills/pdf-processing/SKILL.md</location>
                          </skill>
                        </available_skills>
                    """.trimIndent()
                ),
                GuideBlock.Heading("Step 4 & 5: Activate & protect context"),
                GuideBlock.Bullets(
                    listOf(
                        "Support model-driven activation (file-read or dedicated activate_skill tool) and user-explicit /skill-name commands.",
                        "Wrap activated content in <skill_content name=\"...\"> tags and list bundled resources without eagerly reading them.",
                        "Allowlist skill directories for file reads and exempt activated skill instructions from context compaction/pruning."
                    )
                )
            )
        )
    )
}
