package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SkillRepository
import com.example.skillsref.PromptGenerator
import com.example.skillsref.SkillBundle
import com.example.skillsref.SkillError
import com.example.skillsref.SkillParser
import com.example.skillsref.SkillProperties
import com.example.skillsref.SkillValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class LabSubTab(val label: String, val cliCommand: String) {
    VALIDATE("Validate", "skills-ref validate"),
    PROPERTIES("Properties", "skills-ref read-properties"),
    PROMPT("Prompt XML", "skills-ref to-prompt")
}

sealed interface PropertiesResult {
    data class Success(val properties: SkillProperties, val json: String) : PropertiesResult
    data class Failure(val errorType: String, val message: String) : PropertiesResult
}

data class LabUiState(
    val isLoading: Boolean = true,
    val skills: List<SkillBundle> = emptyList(),
    val selectedSkillId: String? = null,
    val activeSubTab: LabSubTab = LabSubTab.VALIDATE,
    val selectedPromptIds: Set<String> = emptySet(),
    val validationReport: SkillValidator.ValidationReport? = null,
    val propertiesResult: PropertiesResult? = null,
    val promptXml: String = "<available_skills>\n</available_skills>",
    val promptCatalogTokens: Int = 0,
    val promptFullBodyTokens: Int = 0,
    val statusMessage: String? = null
) {
    val selectedSkill: SkillBundle?
        get() = skills.firstOrNull { it.id == selectedSkillId } ?: skills.firstOrNull()
}

class LabViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SkillRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(LabUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadSkills()
            val defaultPromptIds = loaded
                .filter { SkillValidator.validate(it.directoryName, it.skillMdContent).isValid }
                .map { it.id }
                .toSet()
            updateWithSkills(
                skills = loaded,
                selectedId = loaded.firstOrNull()?.id,
                selectedPromptIds = defaultPromptIds,
                isLoading = false
            )
        }
    }

    fun selectSkill(skillId: String) {
        val current = _uiState.value
        updateWithSkills(
            skills = current.skills,
            selectedId = skillId,
            selectedPromptIds = current.selectedPromptIds
        )
    }

    fun selectSubTab(tab: LabSubTab) {
        _uiState.update { it.copy(activeSubTab = tab) }
    }

    fun updateDirectoryName(newDirName: String) {
        val current = _uiState.value
        val active = current.selectedSkill ?: return
        val updatedSkill = active.copy(directoryName = newDirName)
        val updatedList = current.skills.map { if (it.id == active.id) updatedSkill else it }
        persistAndRecompute(updatedList, active.id, current.selectedPromptIds)
    }

    fun toggleSkillMdFilename() {
        val current = _uiState.value
        val active = current.selectedSkill ?: return
        val nextName = if (active.skillMdFileName == "SKILL.md") "skill.md" else "SKILL.md"
        val updatedSkill = active.copy(skillMdFileName = nextName)
        val updatedList = current.skills.map { if (it.id == active.id) updatedSkill else it }
        persistAndRecompute(updatedList, active.id, current.selectedPromptIds)
    }

    fun updateSkillContent(newContent: String) {
        val current = _uiState.value
        val active = current.selectedSkill ?: return
        val updatedSkill = active.copy(skillMdContent = newContent)
        val updatedList = current.skills.map { if (it.id == active.id) updatedSkill else it }
        persistAndRecompute(updatedList, active.id, current.selectedPromptIds)
    }

    fun fixDirectoryMatch() {
        val current = _uiState.value
        val active = current.selectedSkill ?: return
        val props = try {
            SkillParser.readProperties(active.skillMdContent)
        } catch (_: SkillError) {
            null
        } ?: return
        val cleanDir = props.name.lowercase().replace(Regex("[^\\p{L}\\p{N}-]+"), "-").trim('-')
        val updatedList = current.skills.map {
            if (it.id == active.id) it.copy(directoryName = cleanDir.ifEmpty { active.directoryName }) else it
        }
        persistAndRecompute(updatedList, active.id, current.selectedPromptIds)
    }

    fun createNewSkill() {
        val current = _uiState.value
        val created = SkillRepository.newBlankSkill(current.skills.size + 1)
        val updatedList = current.skills + created
        val nextPromptIds = current.selectedPromptIds + created.id
        persistAndRecompute(updatedList, created.id, nextPromptIds, "Created '${created.directoryName}'")
    }

    fun deleteSelectedSkill() {
        val current = _uiState.value
        val active = current.selectedSkill ?: return
        val updatedList = current.skills.filterNot { it.id == active.id }
        val nextSelectedId = updatedList.firstOrNull()?.id
        val nextPromptIds = current.selectedPromptIds - active.id
        persistAndRecompute(updatedList, nextSelectedId, nextPromptIds, "Deleted '${active.directoryName}'")
    }

    fun resetSamples() {
        viewModelScope.launch {
            val samples = repository.resetToSamples()
            val validIds = samples
                .filter { SkillValidator.validate(it.directoryName, it.skillMdContent).isValid }
                .map { it.id }
                .toSet()
            updateWithSkills(
                skills = samples,
                selectedId = samples.firstOrNull()?.id,
                selectedPromptIds = validIds,
                statusMessage = "Restored sample skills"
            )
        }
    }

    fun togglePromptSelection(skillId: String) {
        val current = _uiState.value
        val nextIds = if (skillId in current.selectedPromptIds) {
            current.selectedPromptIds - skillId
        } else {
            current.selectedPromptIds + skillId
        }
        updateWithSkills(
            skills = current.skills,
            selectedId = current.selectedSkillId,
            selectedPromptIds = nextIds
        )
    }

    fun openSampleInLab(sampleId: String) {
        val current = _uiState.value
        if (current.skills.any { it.id == sampleId }) {
            updateWithSkills(current.skills, sampleId, current.selectedPromptIds)
            _uiState.update { it.copy(activeSubTab = LabSubTab.VALIDATE) }
        } else {
            val sample = SkillRepository.defaultSampleSkills().firstOrNull { it.id == sampleId } ?: return
            val updated = current.skills + sample
            persistAndRecompute(updated, sample.id, current.selectedPromptIds + sample.id)
            _uiState.update { it.copy(activeSubTab = LabSubTab.VALIDATE) }
        }
    }

    fun importSkillFromUri(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>().applicationContext
            val rawText = runCatching {
                ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()

            if (rawText.isNullOrBlank()) {
                _uiState.update { it.copy(statusMessage = "Could not read selected file") }
                return@launch
            }

            val inferredName = runCatching {
                SkillParser.readProperties(rawText).name
            }.getOrElse {
                "imported-skill-${_uiState.value.skills.size + 1}"
            }

            val imported = SkillBundle(
                id = UUID.randomUUID().toString(),
                directoryName = inferredName,
                skillMdFileName = "SKILL.md",
                skillMdContent = rawText,
                isBuiltInSample = false
            )
            val current = _uiState.value
            val updated = current.skills + imported
            persistAndRecompute(
                skills = updated,
                selectedId = imported.id,
                selectedPromptIds = current.selectedPromptIds + imported.id,
                statusMessage = "Imported '$inferredName'"
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun persistAndRecompute(
        skills: List<SkillBundle>,
        selectedId: String?,
        selectedPromptIds: Set<String>,
        statusMessage: String? = null
    ) {
        updateWithSkills(skills, selectedId, selectedPromptIds, statusMessage = statusMessage)
        viewModelScope.launch {
            repository.saveSkills(skills)
        }
    }

    private fun updateWithSkills(
        skills: List<SkillBundle>,
        selectedId: String?,
        selectedPromptIds: Set<String>,
        isLoading: Boolean = false,
        statusMessage: String? = null
    ) {
        val active = skills.firstOrNull { it.id == selectedId } ?: skills.firstOrNull()
        val report = active?.let { SkillValidator.validate(it.directoryName, it.skillMdContent) }
        val propsResult = active?.let { computeProperties(it.skillMdContent) }

        val validSelectedForPrompt = skills.filter { bundle ->
            bundle.id in selectedPromptIds && runCatching {
                SkillParser.readProperties(bundle.skillMdContent)
            }.isSuccess
        }
        val promptXml = PromptGenerator.toPrompt(validSelectedForPrompt)
        val catalogTokens = if (validSelectedForPrompt.isEmpty()) 0 else PromptGenerator.estimateTokens(promptXml)
        val fullTokens = validSelectedForPrompt.sumOf { PromptGenerator.estimateTokens(it.skillMdContent) }

        _uiState.update {
            it.copy(
                isLoading = isLoading,
                skills = skills,
                selectedSkillId = active?.id,
                selectedPromptIds = selectedPromptIds,
                validationReport = report,
                propertiesResult = propsResult,
                promptXml = promptXml,
                promptCatalogTokens = catalogTokens,
                promptFullBodyTokens = fullTokens,
                statusMessage = statusMessage
            )
        }
    }

    private fun computeProperties(content: String): PropertiesResult {
        return try {
            val props = SkillParser.readProperties(content)
            PropertiesResult.Success(props, props.toJson(pretty = true))
        } catch (e: SkillError.ParseError) {
            PropertiesResult.Failure("ParseError", e.message ?: "Parse error")
        } catch (e: SkillError.ValidationError) {
            PropertiesResult.Failure("ValidationError", e.message ?: "Validation error")
        }
    }
}
