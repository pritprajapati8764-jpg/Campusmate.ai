package com.example.data

enum class AppRoute(val route: String) {
    Home("home_dashboard"),
    Upload("upload_breakdown"),
    AiChat("ai_chat_explanation"),
    Vault("subject_vault"),
    StudyHub("study_exam_hub"),
    Planner("study_planner"),
    Plans("plans_pro"),
    Settings("app_settings"),
    StudentAuth("student_auth"),
    OwnerSignIn("owner_sign_in"),
    OwnerConsole("owner_admin_console")
}

enum class ThemeVibe(
    val id: String,
    val label: String,
    val bgHex: String?,
    val surfaceHex: String?,
    val accentHex: String?
) {
    Default("default", "Default", null, null, null),
    Aesthetic("aesthetic", "Aesthetic", "#FDF7FA", "#FFFFFF", "#9D4EDD"),
    Casual("casual", "Casual", "#F3FAF6", "#FFFFFF", "#0D9488"),
    Professional("professional", "Professional", "#EFF3F8", "#FFFFFF", "#1E3A8A"),
    Custom("custom", "Custom", "#F8FAFC", "#FFFFFF", "#2563EB")
}

enum class BrandAccent(val id: String, val label: String) {
    Primary("primary", "Cobalt Blue"),
    Secondary("secondary", "Academic Violet"),
    Success("success", "Campus Emerald"),
    Warning("warning", "Warm Amber")
}

enum class LogoIconChoice(val id: String, val label: String) {
    School("school", "Graduation Cap"),
    Book("auto_stories", "Open Book"),
    Terminal("terminal", "Code Terminal"),
    Brain("psychology", "AI Brain")
}

data class ThemeSettings(
    val isDarkMode: Boolean = false,
    val vibe: ThemeVibe = ThemeVibe.Default,
    val customBgHex: String = "#F8FAFC",
    val customSurfaceHex: String = "#FFFFFF",
    val customAccentHex: String = "#2563EB",
    val accent: BrandAccent = BrandAccent.Primary,
    val logoIcon: LogoIconChoice = LogoIconChoice.School
)

data class AppLockSettings(
    val enabled: Boolean = false,
    val pin: String = "1234"
)

data class StudentSession(
    val signedIn: Boolean = false,
    val name: String = "",
    val branch: String = "Student",
    val email: String = ""
)

data class OwnerSession(
    val signedIn: Boolean = false,
    val email: String = "owner@campusmate.ai"
)

data class DailyGoal(
    val id: String,
    val title: String,
    val durationLabel: String,
    val completed: Boolean
)

data class SubjectSummary(
    val id: String,
    val name: String,
    val progressPercent: Int = 0,
    val subtitle: String = "0 notes",
    val usesSecondaryAccent: Boolean = false
)

data class SavedBookmark(
    val id: String,
    val subjectUnit: String,
    val title: String,
    val subtitle: String,
    val usesSecondaryAccent: Boolean,
    val isBookmarked: Boolean = true
)

data class BreakdownStep(
    val stepNumber: Int,
    val title: String,
    val explanation: String,
    val usesSecondaryBadge: Boolean = false
)

data class FormulaItem(
    val tag: String,
    val expression: String,
    val description: String,
    val usesSecondaryTag: Boolean = false
)

data class PracticeQuestion(
    val label: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctFeedback: String,
    val wrongFeedback: String
)

data class NoteBreakdownData(
    val subjectTag: String,
    val title: String,
    val subtitle: String,
    val isBookmarked: Boolean,
    val steps: List<BreakdownStep>,
    val formulas: List<FormulaItem>,
    val revisionPoints: List<String>,
    val practice: PracticeQuestion
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val senderLabel: String,
    val title: String? = null,
    val text: String,
    val analogy: String? = null,
    val steps: List<String> = emptyList(),
    val formula: String? = null,
    val isBookmarked: Boolean = false,
    val isStreaming: Boolean = false
)

data class VaultItem(
    val id: String,
    val subject: String,
    val type: String,
    val title: String,
    val meta: String,
    val bookmarked: Boolean
)

data class PlannerTask(
    val id: String,
    val title: String,
    val due: String,
    val done: Boolean,
    val reminder: Boolean
)

data class StudyHabit(
    val id: String,
    val title: String,
    val completed: Boolean
)

data class TimetableSlot(
    val id: String,
    val dayIndex: Int,
    val title: String,
    val subtitle: String,
    val time: String,
    val usesSecondaryAccent: Boolean
)

data class FlashcardItem(
    val question: String,
    val answer: String,
    val subject: String
)

data class WeakTopic(
    val title: String,
    val subjectAccuracy: String,
    val subject: String
)

data class OwnerAccessCode(
    val code: String,
    val active: Boolean,
    val uses: Int
)

data class AdminStudent(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val college: String,
    val pro: Boolean,
    val allowedFeatures: List<String>
)

data class ProAccessRequest(
    val id: String,
    val studentName: String,
    val studentEmail: String,
    val note: String,
    val status: String = "Pending"
)

data class AdminState(
    val codes: List<OwnerAccessCode> = emptyList(),
    val students: List<AdminStudent> = emptyList(),
    val proRequests: List<ProAccessRequest> = emptyList(),
    val freeLimit: Int = 3,
    val ocrEnabled: Boolean = true,
    val beginnerMode: Boolean = true
)

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Error(val message: String) : AiTaskState
}

object DefaultSeedData {
    val proFeatures = listOf(
        "flashcards" to "Flashcards",
        "mock_tests" to "Mock Tests",
        "cgpa" to "CGPA Predictor",
        "ai_teacher" to "AI Teacher",
        "pdf_prep" to "PDF Exam Prep",
        "unlimited" to "Unlimited Scans"
    )
}
