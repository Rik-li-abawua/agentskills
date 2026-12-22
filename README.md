# Agent Skills (Android)

An Android application (Kotlin + Jetpack Compose + Material Design 3) for exploring, validating, and authoring [Agent Skills](https://agentskills.io).

## Features

- **Explore & Guides**: Interactive 3-stage Progressive Disclosure explorer (`Discovery`, `Activation`, `Execution`), skill folder anatomy (`SKILL.md`, `scripts/`, `references/`, `assets/`), and full native reader for all 6 documentation guides (*Quickstart*, *Best Practices*, *Optimizing Descriptions*, *Evaluating Skills*, *Using Scripts*, *Adding Skills Support*).
- **Format Specification**: Complete interactive schema reference for `SKILL.md` YAML frontmatter fields (`name`, `description`, `license`, `compatibility`, `metadata`, `allowed-tools`), valid/invalid examples, and directory conventions.
- **Skills Lab (`skills-ref`)**: Native Kotlin port of the `skills-ref` reference engine featuring:
  - `validate`: Live `SKILL.md` frontmatter and body editor with Unicode NFKC normalization, i18n lowercase checks, hyphen rules, directory matching, and one-tap fixes.
  - `read-properties`: Parsed `SkillProperties` inspector and formatted JSON output.
  - `to-prompt`: Multi-skill `<available_skills>` XML prompt generator with XML escaping and progressive-disclosure token estimates.
  - Local workspace persistence (`skills_workspace.json`), `.md` document import, and system sharing.
- **Client Showcase**: Searchable, filterable directory of 37 AI coding agents and platforms supporting Agent Skills, with fair Shuffle and Alphabetical sorting.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material Design 3 (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Navigation**: Type-safe Navigation Compose (`@Serializable` routes) with adaptive `NavigationBar` / `NavigationRail`
- **YAML & Serialization**: SnakeYAML (`SafeConstructor`) and `kotlinx.serialization`
- **Testing**: JUnit 4 unit tests covering parser, validator, NFKC normalization, and XML prompt generation

## License

Code in this repository is licensed under [Apache 2.0](LICENSE).
