package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CampusMateAiService
import com.example.data.AdminState
import com.example.data.AdminStudent
import com.example.data.AiTaskState
import com.example.data.AppLockSettings
import com.example.data.BrandAccent
import com.example.data.CampusMateRepository
import com.example.data.ChatMessage
import com.example.data.DailyGoal
import com.example.data.DefaultSeedData
import com.example.data.FlashcardItem
import com.example.data.LogoIconChoice
import com.example.data.NoteBreakdownData
import com.example.data.OwnerAccessCode
import com.example.data.OwnerSession
import com.example.data.PlannerTask
import com.example.data.ProAccessRequest
import com.example.data.SavedBookmark
import com.example.data.StudentSession
import com.example.data.StudyHabit
import com.example.data.SubjectSummary
import com.example.data.ThemeSettings
import com.example.data.ThemeVibe
import com.example.data.TimetableSlot
import com.example.data.VaultItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "CampusMateViewModel"

data class CampusMateUiState(
    val plan: String = "Free Plan",
    val ownerPass: Boolean = false,
    val uploadsUsedToday: Int = 0,
    val studentSession: StudentSession = StudentSession(),
    val ownerSession: OwnerSession = OwnerSession(),
    val themeSettings: ThemeSettings = ThemeSettings(),
    val appLockSettings: AppLockSettings = AppLockSettings(),
    val isAppLockedOverlayVisible: Boolean = false,
    val subjects: List<SubjectSummary> = emptyList(),
    val goals: List<DailyGoal> = emptyList(),
    val bookmarks: List<SavedBookmark> = emptyList(),
    val vaultItems: List<VaultItem> = emptyList(),
    val tasks: List<PlannerTask> = emptyList(),
    val habits: List<StudyHabit> = emptyList(),
    val timetableSlots: List<TimetableSlot> = emptyList(),
    val adminState: AdminState = AdminState(),
    // Upload & Breakdown state
    val uploadedFileName: String? = null,
    val uploadedImageUri: Uri? = null,
    val selectedUploadSubject: String = "General",
    val activeBreakdown: NoteBreakdownData? = null,
    val breakdownAiState: AiTaskState = AiTaskState.Idle,
    // AI Tutor Chat state
    val selectedChatSubject: String = "General",
    val chatMessages: List<ChatMessage> = emptyList(),
    val chatAiState: AiTaskState = AiTaskState.Idle,
    // Quick Home Ask Modal state
    val quickChatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "qm0",
            isUser = false,
            senderLabel = "CampusMate AI",
            text = "Hi! Stuck on a topic? Ask anything in plain English—I'll break it down step by step."
        )
    ),
    val quickChatAiState: AiTaskState = AiTaskState.Idle,
    // Study Hub state
    val currentFlashcard: FlashcardItem? = null,
    val flashcardFlipped: Boolean = false,
    val flashcardAiState: AiTaskState = AiTaskState.Idle,
    val expectedMarks: Int = 75,
    // Planner Pomodoro Timer
    val focusSecondsLeft: Int = 25 * 60,
    val focusTimerRunning: Boolean = false,
    val focusCompleted: Boolean = false
) {
    val isPro: Boolean get() = plan == "CampusMate Pro"
    val remainingUploads: Int get() = (adminState.freeLimit - uploadsUsedToday).coerceAtLeast(0)
    val completedGoalsCount: Int get() = goals.count { it.completed }
    val goalsPercent: Int
        get() = if (goals.isEmpty()) 0 else ((completedGoalsCount * 100f) / goals.size).toInt()
    val hasPendingProRequest: Boolean
        get() = adminState.proRequests.any { it.status == "Pending" }
    val subjectNames: List<String>
        get() = subjects.map { it.name }
}

class CampusMateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CampusMateRepository(application.applicationContext)
    private val aiService = CampusMateAiService()

    private val _uiState = MutableStateFlow(CampusMateUiState())
    val uiState: StateFlow<CampusMateUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var initialLockApplied = false

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { persisted ->
                _uiState.update { current ->
                    val shouldShowInitialLock = !initialLockApplied && persisted.appLockSettings.enabled && persisted.appLockSettings.pin.length == 4
                    initialLockApplied = true
                    val firstSubj = persisted.subjects.firstOrNull()?.name ?: "General"
                    val resolvedUploadSubj = if (current.selectedUploadSubject == "General" && persisted.subjects.isNotEmpty()) {
                        firstSubj
                    } else current.selectedUploadSubject
                    val resolvedChatSubj = if (current.selectedChatSubject == "General" && persisted.subjects.isNotEmpty()) {
                        firstSubj
                    } else current.selectedChatSubject

                    current.copy(
                        plan = persisted.plan,
                        ownerPass = persisted.ownerPass,
                        uploadsUsedToday = persisted.uploadsUsedToday,
                        studentSession = persisted.studentSession,
                        ownerSession = persisted.ownerSession,
                        themeSettings = persisted.themeSettings,
                        appLockSettings = persisted.appLockSettings,
                        isAppLockedOverlayVisible = if (shouldShowInitialLock) true else current.isAppLockedOverlayVisible,
                        subjects = persisted.subjects,
                        goals = persisted.goals,
                        bookmarks = persisted.bookmarks,
                        vaultItems = persisted.vaultItems,
                        tasks = persisted.tasks,
                        habits = persisted.habits,
                        timetableSlots = persisted.timetableSlots,
                        adminState = persisted.adminState,
                        selectedUploadSubject = resolvedUploadSubj,
                        selectedChatSubject = resolvedChatSubj
                    )
                }
            }
        }
    }

    // --- Dynamic Subjects ---

    fun addSubject(name: String, subtitle: String = ""): Boolean {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return false
        val current = _uiState.value.subjects
        if (current.any { it.name.equals(cleanName, ignoreCase = true) }) return false
        val newSubj = SubjectSummary(
            id = "subj_${System.currentTimeMillis()}",
            name = cleanName,
            progressPercent = 0,
            subtitle = subtitle.trim().ifBlank { "New subject" },
            usesSecondaryAccent = current.size % 2 == 1
        )
        val updated = current + newSubj
        _uiState.update { state ->
            state.copy(
                subjects = updated,
                selectedUploadSubject = if (state.selectedUploadSubject == "General") cleanName else state.selectedUploadSubject,
                selectedChatSubject = if (state.selectedChatSubject == "General") cleanName else state.selectedChatSubject
            )
        }
        viewModelScope.launch { repository.saveSubjects(updated) }
        return true
    }

    fun removeSubject(subjectId: String) {
        val current = _uiState.value.subjects
        val removed = current.firstOrNull { it.id == subjectId }
        val updated = current.filterNot { it.id == subjectId }
        val fallback = updated.firstOrNull()?.name ?: "General"
        _uiState.update { state ->
            state.copy(
                subjects = updated,
                selectedUploadSubject = if (removed != null && state.selectedUploadSubject == removed.name) fallback else state.selectedUploadSubject,
                selectedChatSubject = if (removed != null && state.selectedChatSubject == removed.name) fallback else state.selectedChatSubject
            )
        }
        viewModelScope.launch { repository.saveSubjects(updated) }
    }

    // --- Home Goals & Bookmarks ---

    fun addGoal(title: String, durationLabel: String = "15m") {
        val clean = title.trim()
        if (clean.isBlank()) return
        val newGoal = DailyGoal(
            id = "g_${System.currentTimeMillis()}",
            title = clean,
            durationLabel = durationLabel.trim().ifBlank { "15m" },
            completed = false
        )
        val updated = _uiState.value.goals + newGoal
        _uiState.update { it.copy(goals = updated) }
        viewModelScope.launch { repository.saveGoals(updated) }
    }

    fun toggleGoal(goalId: String) {
        val updated = _uiState.value.goals.map { g ->
            if (g.id == goalId) g.copy(completed = !g.completed) else g
        }
        _uiState.update { it.copy(goals = updated) }
        viewModelScope.launch { repository.saveGoals(updated) }
    }

    fun toggleHomeBookmark(bookmarkId: String) {
        val updated = _uiState.value.bookmarks.map { b ->
            if (b.id == bookmarkId) b.copy(isBookmarked = !b.isBookmarked) else b
        }
        _uiState.update { it.copy(bookmarks = updated) }
        viewModelScope.launch { repository.saveBookmarks(updated) }
    }

    // --- Plans & Ask Owner Workflow ---

    fun selectFreePlan() {
        _uiState.update { it.copy(plan = "Free Plan", ownerPass = false) }
        viewModelScope.launch { repository.savePlan("Free Plan", false) }
    }

    fun requestProFromOwner(studentNameInput: String, noteInput: String): Pair<Boolean, String> {
        val session = _uiState.value.studentSession
        val resolvedName = studentNameInput.trim()
            .ifBlank { session.name }
            .ifBlank { "Student" }
        val resolvedEmail = session.email.ifBlank { "Device User" }
        val cleanNote = noteInput.trim().ifBlank { "Requesting CampusMate Pro access" }

        val newReq = ProAccessRequest(
            id = "req_${System.currentTimeMillis()}",
            studentName = resolvedName,
            studentEmail = resolvedEmail,
            note = cleanNote,
            status = "Pending"
        )
        val currentAdmin = _uiState.value.adminState
        val updatedAdmin = currentAdmin.copy(proRequests = listOf(newReq) + currentAdmin.proRequests)
        updateAdmin(updatedAdmin)
        return true to "Request sent to owner! Once approved or given an access code, CampusMate Pro will unlock."
    }

    fun approveProRequest(requestId: String) {
        val currentAdmin = _uiState.value.adminState
        val target = currentAdmin.proRequests.firstOrNull { it.id == requestId } ?: return
        val updatedReqs = currentAdmin.proRequests.map { r ->
            if (r.id == requestId) r.copy(status = "Approved") else r
        }
        val allFeatureKeys = DefaultSeedData.proFeatures.map { it.first }
        val existingStudentIdx = currentAdmin.students.indexOfFirst {
            it.email.equals(target.studentEmail, ignoreCase = true) ||
                it.name.equals(target.studentName, ignoreCase = true)
        }
        val updatedStudents = if (existingStudentIdx >= 0) {
            currentAdmin.students.mapIndexed { idx, st ->
                if (idx == existingStudentIdx) st.copy(pro = true, allowedFeatures = allFeatureKeys) else st
            }
        } else {
            val added = AdminStudent(
                id = "CM-${1001 + currentAdmin.students.size}",
                name = target.studentName,
                email = target.studentEmail,
                password = "User@2026",
                college = _uiState.value.studentSession.branch.ifBlank { "Student" },
                pro = true,
                allowedFeatures = allFeatureKeys
            )
            listOf(added) + currentAdmin.students
        }
        val updatedAdmin = currentAdmin.copy(proRequests = updatedReqs, students = updatedStudents)
        _uiState.update {
            it.copy(
                plan = "CampusMate Pro",
                ownerPass = true,
                adminState = updatedAdmin
            )
        }
        viewModelScope.launch {
            repository.savePlan("CampusMate Pro", true)
            repository.saveAdminState(updatedAdmin)
        }
    }

    fun declineProRequest(requestId: String) {
        val currentAdmin = _uiState.value.adminState
        val updatedReqs = currentAdmin.proRequests.map { r ->
            if (r.id == requestId) r.copy(status = "Declined") else r
        }
        updateAdmin(currentAdmin.copy(proRequests = updatedReqs))
    }

    fun redeemOwnerCode(rawCode: String): Pair<Boolean, String> {
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) {
            return false to "Please enter an owner access code."
        }
        val currentAdmin = _uiState.value.adminState
        val matchedIndex = currentAdmin.codes.indexOfFirst { it.code.equals(code, ignoreCase = true) && it.active }
        return if (matchedIndex >= 0) {
            val updatedCodes = currentAdmin.codes.mapIndexed { idx, item ->
                if (idx == matchedIndex) item.copy(uses = item.uses + 1) else item
            }
            val updatedAdmin = currentAdmin.copy(codes = updatedCodes)
            _uiState.update {
                it.copy(
                    plan = "CampusMate Pro",
                    ownerPass = true,
                    adminState = updatedAdmin
                )
            }
            viewModelScope.launch {
                repository.savePlan("CampusMate Pro", true)
                repository.saveAdminState(updatedAdmin)
            }
            true to "Owner code verified! CampusMate Pro is now unlocked."
        } else {
            false to "Invalid or inactive owner code. Ask the owner for an active code."
        }
    }

    // --- Upload & Gemini Multimodal / Topic Breakdown ---

    fun selectUploadSubject(subject: String) {
        _uiState.update { it.copy(selectedUploadSubject = subject) }
    }

    fun toggleBreakdownBookmark() {
        val bd = _uiState.value.activeBreakdown ?: return
        val toggled = bd.copy(isBookmarked = !bd.isBookmarked)
        _uiState.update { it.copy(activeBreakdown = toggled) }
        if (toggled.isBookmarked) {
            val exists = _uiState.value.bookmarks.any { it.title == toggled.title }
            if (!exists) {
                val newBm = SavedBookmark(
                    id = "bm_${System.currentTimeMillis()}",
                    subjectUnit = toggled.subjectTag,
                    title = toggled.title,
                    subtitle = toggled.subtitle,
                    usesSecondaryAccent = true,
                    isBookmarked = true
                )
                val updated = listOf(newBm) + _uiState.value.bookmarks
                _uiState.update { it.copy(bookmarks = updated) }
                viewModelScope.launch { repository.saveBookmarks(updated) }
            }
        }
    }

    fun analyzeUploadedMedia(uri: Uri?, displayName: String, subject: String = _uiState.value.selectedUploadSubject) {
        val state = _uiState.value
        val activeSubject = subject.ifBlank { "General" }
        if (!state.isPro && state.uploadsUsedToday >= state.adminState.freeLimit) {
            _uiState.update {
                it.copy(
                    breakdownAiState = AiTaskState.Error(
                        "Daily Free Plan upload limit (${state.adminState.freeLimit}) reached. Ask the owner for CampusMate Pro access."
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                uploadedFileName = displayName,
                uploadedImageUri = uri,
                selectedUploadSubject = activeSubject,
                breakdownAiState = AiTaskState.Loading
            )
        }

        viewModelScope.launch {
            try {
                val bitmap: Bitmap? = if (uri != null) {
                    withContext(Dispatchers.IO) { decodeScaledBitmap(uri) }
                } else null

                val result = aiService.analyzeNoteBreakdown(
                    subject = activeSubject,
                    fileOrTopicName = displayName,
                    bitmap = bitmap,
                    beginnerMode = _uiState.value.adminState.beginnerMode
                )

                val newUploads = _uiState.value.uploadsUsedToday + 1
                val newVaultItem = VaultItem(
                    id = "i_${System.currentTimeMillis()}",
                    subject = activeSubject,
                    type = "AI Solution",
                    title = result.title,
                    meta = "AI Breakdown · Just now",
                    bookmarked = false
                )
                val updatedVault = listOf(newVaultItem) + _uiState.value.vaultItems

                _uiState.update {
                    it.copy(
                        activeBreakdown = result,
                        uploadsUsedToday = newUploads,
                        vaultItems = updatedVault,
                        breakdownAiState = AiTaskState.Idle
                    )
                }
                repository.saveUploadsUsed(newUploads)
                repository.saveVaultItems(updatedVault)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Note breakdown timed out", e)
                _uiState.update {
                    it.copy(breakdownAiState = AiTaskState.Error("Analysis timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Note breakdown failed", e)
                _uiState.update {
                    it.copy(
                        breakdownAiState = AiTaskState.Error(
                            e.localizedMessage ?: "Failed to analyze note with Gemini AI."
                        )
                    )
                }
            }
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? = runCatching {
        val resolver = getApplication<Application>().contentResolver
        val mime = resolver.getType(uri).orEmpty()
        if (!mime.startsWith("image/") && !uri.toString().endsWith(".jpg", true) && !uri.toString().endsWith(".png", true)) {
            return null
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val maxDim = 1024
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
    }.getOrNull()

    // --- AI Tutor Chat (Full Screen) ---

    fun selectChatSubject(subject: String) {
        _uiState.update { it.copy(selectedChatSubject = subject) }
    }

    fun toggleChatMessageBookmark(messageId: String) {
        val target = _uiState.value.chatMessages.firstOrNull { it.id == messageId }
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == messageId) msg.copy(isBookmarked = !msg.isBookmarked) else msg
                }
            )
        }
        if (target != null && !target.isBookmarked && target.text.isNotBlank()) {
            val newBm = SavedBookmark(
                id = "bm_${System.currentTimeMillis()}",
                subjectUnit = target.title ?: _uiState.value.selectedChatSubject,
                title = target.text.lines().firstOrNull()?.take(60) ?: "AI Explanation",
                subtitle = "Saved from AI Tutor Chat",
                usesSecondaryAccent = true,
                isBookmarked = true
            )
            val updated = listOf(newBm) + _uiState.value.bookmarks
            _uiState.update { it.copy(bookmarks = updated) }
            viewModelScope.launch { repository.saveBookmarks(updated) }
        }
    }

    fun clearChatHistory() {
        _uiState.update {
            it.copy(
                chatAiState = AiTaskState.Idle,
                chatMessages = emptyList()
            )
        }
    }

    fun sendChatMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        val subject = _uiState.value.selectedChatSubject.ifBlank { "General" }
        val priorHistory = _uiState.value.chatMessages

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            senderLabel = "You · $subject",
            text = trimmed
        )
        val aiMsgId = "ai_${System.currentTimeMillis() + 1}"
        val placeholderAi = ChatMessage(
            id = aiMsgId,
            isUser = false,
            senderLabel = "Beginner Mode · Step-by-Step",
            title = "CampusMate AI · $subject",
            text = "",
            isStreaming = true
        )

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg + placeholderAi,
                chatAiState = AiTaskState.Loading
            )
        }

        viewModelScope.launch {
            try {
                val reply = aiService.streamTutorReply(
                    subject = subject,
                    historyMessages = priorHistory,
                    userQuestion = trimmed,
                    beginnerMode = _uiState.value.adminState.beginnerMode
                ) { partial ->
                    _uiState.update { state ->
                        state.copy(
                            chatAiState = AiTaskState.Idle,
                            chatMessages = state.chatMessages.map { msg ->
                                if (msg.id == aiMsgId) msg.copy(text = partial, isStreaming = true) else msg
                            }
                        )
                    }
                }
                if (reply.isBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            chatAiState = AiTaskState.Error("AI returned an empty response. Please try again."),
                            chatMessages = state.chatMessages.filterNot { it.id == aiMsgId }
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            chatAiState = AiTaskState.Idle,
                            chatMessages = state.chatMessages.map { msg ->
                                if (msg.id == aiMsgId) msg.copy(text = reply, isStreaming = false) else msg
                            }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _uiState.update { state ->
                    state.copy(
                        chatAiState = AiTaskState.Error("Tutor response timed out. Please try again."),
                        chatMessages = state.chatMessages.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _uiState.update { state ->
                    state.copy(
                        chatAiState = AiTaskState.Error(e.localizedMessage ?: "Failed to reach CampusMate AI."),
                        chatMessages = state.chatMessages.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    )
                }
            }
        }
    }

    // --- Quick Ask Modal on Home Dashboard ---

    fun sendQuickAskPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        val prior = _uiState.value.quickChatMessages
        val userMsg = ChatMessage(
            id = "qu_${System.currentTimeMillis()}",
            isUser = true,
            senderLabel = "You",
            text = trimmed
        )
        val aiMsgId = "qa_${System.currentTimeMillis() + 1}"
        val aiPlaceholder = ChatMessage(
            id = aiMsgId,
            isUser = false,
            senderLabel = "CampusMate AI",
            text = "",
            isStreaming = true
        )
        _uiState.update {
            it.copy(
                quickChatMessages = it.quickChatMessages + userMsg + aiPlaceholder,
                quickChatAiState = AiTaskState.Loading
            )
        }
        viewModelScope.launch {
            try {
                val subjContext = _uiState.value.selectedChatSubject.ifBlank { "General Studies" }
                val reply = aiService.streamTutorReply(
                    subject = subjContext,
                    historyMessages = prior,
                    userQuestion = trimmed,
                    beginnerMode = _uiState.value.adminState.beginnerMode
                ) { partial ->
                    _uiState.update { state ->
                        state.copy(
                            quickChatAiState = AiTaskState.Idle,
                            quickChatMessages = state.quickChatMessages.map { m ->
                                if (m.id == aiMsgId) m.copy(text = partial, isStreaming = true) else m
                            }
                        )
                    }
                }
                if (reply.isBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            quickChatAiState = AiTaskState.Error("Model returned an empty response."),
                            quickChatMessages = state.quickChatMessages.filterNot { it.id == aiMsgId }
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            quickChatAiState = AiTaskState.Idle,
                            quickChatMessages = state.quickChatMessages.map { m ->
                                if (m.id == aiMsgId) m.copy(text = reply, isStreaming = false) else m
                            }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quick chat timed out", e)
                _uiState.update { state ->
                    state.copy(
                        quickChatAiState = AiTaskState.Error("Request timed out. Please try again."),
                        quickChatMessages = state.quickChatMessages.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick chat failed", e)
                _uiState.update { state ->
                    state.copy(
                        quickChatAiState = AiTaskState.Error(e.localizedMessage ?: "Failed to get AI reply."),
                        quickChatMessages = state.quickChatMessages.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    )
                }
            }
        }
    }

    // --- Subject Vault & PDFs ---

    fun addVaultItem(subject: String, type: String, title: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        val resolvedSubj = subject.trim().ifBlank { "General" }
        val newItem = VaultItem(
            id = "i_${System.currentTimeMillis()}",
            subject = resolvedSubj,
            type = type,
            title = clean,
            meta = "Saved just now",
            bookmarked = false
        )
        val updated = listOf(newItem) + _uiState.value.vaultItems
        _uiState.update { it.copy(vaultItems = updated) }
        viewModelScope.launch { repository.saveVaultItems(updated) }
    }

    fun toggleVaultBookmark(id: String) {
        val updated = _uiState.value.vaultItems.map { item ->
            if (item.id == id) item.copy(bookmarked = !item.bookmarked) else item
        }
        _uiState.update { it.copy(vaultItems = updated) }
        viewModelScope.launch { repository.saveVaultItems(updated) }
    }

    // --- Study & Exam Hub ---

    fun flipFlashcard() {
        if (_uiState.value.currentFlashcard == null) return
        _uiState.update { it.copy(flashcardFlipped = !it.flashcardFlipped) }
    }

    fun generateAiFlashcard(subject: String) {
        val activeSubject = subject.ifBlank { "General Engineering" }
        _uiState.update { it.copy(flashcardAiState = AiTaskState.Loading) }
        viewModelScope.launch {
            try {
                val card = aiService.generateFlashcard(activeSubject)
                _uiState.update {
                    it.copy(
                        currentFlashcard = card,
                        flashcardFlipped = false,
                        flashcardAiState = AiTaskState.Idle
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Flashcard generation timed out", e)
                _uiState.update {
                    it.copy(flashcardAiState = AiTaskState.Error("Flashcard generation timed out. Tap retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Flashcard generation failed", e)
                _uiState.update {
                    it.copy(flashcardAiState = AiTaskState.Error(e.localizedMessage ?: "Unable to generate flashcard."))
                }
            }
        }
    }

    fun updateExpectedMarks(marks: Int) {
        _uiState.update { it.copy(expectedMarks = marks.coerceIn(45, 98)) }
    }

    // --- Study Planner & Focus Timer ---

    fun addTask(title: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        val newTask = PlannerTask(
            id = "t_${System.currentTimeMillis()}",
            title = clean,
            due = "Reminder set · Today",
            done = false,
            reminder = true
        )
        val updated = listOf(newTask) + _uiState.value.tasks
        _uiState.update { it.copy(tasks = updated) }
        viewModelScope.launch { repository.saveTasks(updated) }
    }

    fun toggleTask(id: String) {
        val updated = _uiState.value.tasks.map { t ->
            if (t.id == id) t.copy(done = !t.done) else t
        }
        _uiState.update { it.copy(tasks = updated) }
        viewModelScope.launch { repository.saveTasks(updated) }
    }

    fun addHabit(title: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        val newHabit = StudyHabit(
            id = "h_${System.currentTimeMillis()}",
            title = clean,
            completed = false
        )
        val updated = _uiState.value.habits + newHabit
        _uiState.update { it.copy(habits = updated) }
        viewModelScope.launch { repository.saveHabits(updated) }
    }

    fun toggleHabit(id: String) {
        val updated = _uiState.value.habits.map { h ->
            if (h.id == id) h.copy(completed = !h.completed) else h
        }
        _uiState.update { it.copy(habits = updated) }
        viewModelScope.launch { repository.saveHabits(updated) }
    }

    fun addTimetableSlot(dayIndex: Int, title: String, subtitle: String, time: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val existingForDay = _uiState.value.timetableSlots.count { it.dayIndex == dayIndex }
        val newSlot = TimetableSlot(
            id = "slot_${System.currentTimeMillis()}",
            dayIndex = dayIndex,
            title = cleanTitle,
            subtitle = subtitle.trim().ifBlank { "Study session" },
            time = time.trim().ifBlank { "06:00 PM" },
            usesSecondaryAccent = existingForDay % 2 == 1
        )
        val updated = _uiState.value.timetableSlots + newSlot
        _uiState.update { it.copy(timetableSlots = updated) }
        viewModelScope.launch { repository.saveTimetableSlots(updated) }
    }

    fun toggleFocusTimer() {
        if (_uiState.value.focusTimerRunning) {
            timerJob?.cancel()
            timerJob = null
            _uiState.update { it.copy(focusTimerRunning = false) }
        } else {
            if (_uiState.value.focusSecondsLeft <= 0) {
                _uiState.update { it.copy(focusSecondsLeft = 25 * 60, focusCompleted = false) }
            }
            _uiState.update { it.copy(focusTimerRunning = true, focusCompleted = false) }
            timerJob = viewModelScope.launch {
                while (_uiState.value.focusSecondsLeft > 0) {
                    delay(1000L)
                    _uiState.update { state ->
                        val next = (state.focusSecondsLeft - 1).coerceAtLeast(0)
                        state.copy(
                            focusSecondsLeft = next,
                            focusTimerRunning = next > 0,
                            focusCompleted = next == 0
                        )
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(
                focusSecondsLeft = 25 * 60,
                focusTimerRunning = false,
                focusCompleted = false
            )
        }
    }

    // --- Settings: Theme, Brand, App Lock ---

    fun setDarkMode(dark: Boolean) {
        val updated = _uiState.value.themeSettings.copy(isDarkMode = dark)
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun setThemeVibe(vibe: ThemeVibe) {
        val current = _uiState.value.themeSettings
        val updated = current.copy(
            vibe = vibe,
            customBgHex = vibe.bgHex ?: "#F8FAFC",
            customSurfaceHex = vibe.surfaceHex ?: "#FFFFFF",
            customAccentHex = vibe.accentHex ?: "#2563EB"
        )
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun setCustomColors(bgHex: String, surfaceHex: String, accentHex: String) {
        val updated = _uiState.value.themeSettings.copy(
            vibe = ThemeVibe.Custom,
            customBgHex = bgHex,
            customSurfaceHex = surfaceHex,
            customAccentHex = accentHex
        )
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun resetThemeColors() {
        val updated = _uiState.value.themeSettings.copy(
            vibe = ThemeVibe.Default,
            customBgHex = "#F8FAFC",
            customSurfaceHex = "#FFFFFF",
            customAccentHex = "#2563EB"
        )
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun setBrandAccent(accent: BrandAccent) {
        val updated = _uiState.value.themeSettings.copy(accent = accent)
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun setLogoIcon(icon: LogoIconChoice) {
        val updated = _uiState.value.themeSettings.copy(logoIcon = icon)
        _uiState.update { it.copy(themeSettings = updated) }
        viewModelScope.launch { repository.saveThemeSettings(updated) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        val current = _uiState.value.appLockSettings
        val pin = if (enabled && current.pin.isBlank()) "1234" else current.pin
        val updated = current.copy(enabled = enabled, pin = pin)
        _uiState.update { it.copy(appLockSettings = updated) }
        viewModelScope.launch { repository.saveAppLock(updated) }
    }

    fun saveAppPin(pin: String): Boolean {
        if (!Regex("^\\d{4}$").matches(pin)) return false
        val updated = AppLockSettings(enabled = true, pin = pin)
        _uiState.update { it.copy(appLockSettings = updated) }
        viewModelScope.launch { repository.saveAppLock(updated) }
        return true
    }

    fun removeAppLock() {
        val updated = AppLockSettings(enabled = false, pin = "")
        _uiState.update { it.copy(appLockSettings = updated, isAppLockedOverlayVisible = false) }
        viewModelScope.launch { repository.saveAppLock(updated) }
    }

    fun setLockOverlayVisible(visible: Boolean) {
        _uiState.update { it.copy(isAppLockedOverlayVisible = visible) }
    }

    // --- Student Auth & Owner Auth ---

    fun signInStudent(emailOrPhone: String) {
        val clean = emailOrPhone.trim()
        val derivedName = clean.substringBefore("@")
            .replace(".", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Student" }
        val session = StudentSession(
            signedIn = true,
            name = derivedName,
            branch = "Student",
            email = clean
        )
        _uiState.update { it.copy(studentSession = session) }
        viewModelScope.launch { repository.saveStudentSession(session) }
    }

    fun signUpStudent(name: String, branch: String, email: String) {
        val session = StudentSession(
            signedIn = true,
            name = name.trim().ifBlank { "Student" },
            branch = branch.trim().ifBlank { "Student" },
            email = email.trim()
        )
        val currentAdmin = _uiState.value.adminState
        val updatedStudents = if (currentAdmin.students.none { it.email.equals(session.email, ignoreCase = true) }) {
            val newStudent = AdminStudent(
                id = "CM-${1001 + currentAdmin.students.size}",
                name = session.name,
                email = session.email,
                password = "User@2026",
                college = session.branch,
                pro = false,
                allowedFeatures = emptyList()
            )
            listOf(newStudent) + currentAdmin.students
        } else currentAdmin.students
        val updatedAdmin = currentAdmin.copy(students = updatedStudents)
        _uiState.update { it.copy(studentSession = session, adminState = updatedAdmin) }
        viewModelScope.launch {
            repository.saveStudentSession(session)
            repository.saveAdminState(updatedAdmin)
        }
    }

    fun signOutStudent() {
        val session = _uiState.value.studentSession.copy(signedIn = false)
        _uiState.update { it.copy(studentSession = session) }
        viewModelScope.launch { repository.saveStudentSession(session) }
    }

    fun signInOwner(email: String) {
        val session = OwnerSession(signedIn = true, email = email.trim().ifBlank { "owner@campusmate.ai" })
        _uiState.update { it.copy(ownerSession = session) }
        viewModelScope.launch { repository.saveOwnerSession(session) }
    }

    fun signOutOwner() {
        val session = _uiState.value.ownerSession.copy(signedIn = false)
        _uiState.update { it.copy(ownerSession = session) }
        viewModelScope.launch { repository.saveOwnerSession(session) }
    }

    // --- Owner Admin Console ---

    fun addCustomOwnerCode(raw: String) {
        val formatted = raw.trim().uppercase().replace(Regex("\\s+"), "-")
        if (formatted.isBlank()) return
        val current = _uiState.value.adminState
        if (current.codes.any { it.code == formatted }) return
        val updated = current.copy(codes = listOf(OwnerAccessCode(formatted, true, 0)) + current.codes)
        updateAdmin(updated)
    }

    fun generateRandomOwnerCode() {
        val suffix = (1000..9999).random()
        addCustomOwnerCode("CM-FREE-$suffix")
    }

    fun toggleOwnerCodeActive(code: String) {
        val current = _uiState.value.adminState
        val updated = current.copy(
            codes = current.codes.map { if (it.code == code) it.copy(active = !it.active) else it }
        )
        updateAdmin(updated)
    }

    fun toggleStudentPro(studentId: String) {
        val allFeatureKeys = DefaultSeedData.proFeatures.map { it.first }
        val current = _uiState.value.adminState
        val updated = current.copy(
            students = current.students.map { st ->
                if (st.id == studentId) {
                    val nextPro = !st.pro
                    st.copy(pro = nextPro, allowedFeatures = if (nextPro) allFeatureKeys else emptyList())
                } else st
            }
        )
        updateAdmin(updated)
    }

    fun toggleStudentFeature(studentId: String, featureKey: String) {
        val allCount = DefaultSeedData.proFeatures.size
        val current = _uiState.value.adminState
        val updated = current.copy(
            students = current.students.map { st ->
                if (st.id == studentId) {
                    val nextFeats = if (featureKey in st.allowedFeatures) {
                        st.allowedFeatures - featureKey
                    } else {
                        st.allowedFeatures + featureKey
                    }
                    st.copy(allowedFeatures = nextFeats, pro = nextFeats.size == allCount)
                } else st
            }
        )
        updateAdmin(updated)
    }

    fun resetStudentPassword(studentId: String): String {
        val tempPass = "Temp#${(1000..9999).random()}"
        val current = _uiState.value.adminState
        val updated = current.copy(
            students = current.students.map { st ->
                if (st.id == studentId) st.copy(password = tempPass) else st
            }
        )
        updateAdmin(updated)
        return tempPass
    }

    fun adjustFreeUploadLimit(delta: Int) {
        val current = _uiState.value.adminState
        val next = (current.freeLimit + delta).coerceIn(1, 10)
        updateAdmin(current.copy(freeLimit = next))
    }

    fun setOcrEnabled(enabled: Boolean) {
        updateAdmin(_uiState.value.adminState.copy(ocrEnabled = enabled))
    }

    fun setBeginnerMode(enabled: Boolean) {
        updateAdmin(_uiState.value.adminState.copy(beginnerMode = enabled))
    }

    private fun updateAdmin(next: AdminState) {
        _uiState.update { it.copy(adminState = next) }
        viewModelScope.launch { repository.saveAdminState(next) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
