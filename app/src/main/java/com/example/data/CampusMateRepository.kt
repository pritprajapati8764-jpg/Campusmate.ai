package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.campusMateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "campusmate_prefs_v2"
)

data class PersistedAppState(
    val plan: String = "Free Plan",
    val ownerPass: Boolean = false,
    val uploadsUsedToday: Int = 0,
    val studentSession: StudentSession = StudentSession(),
    val ownerSession: OwnerSession = OwnerSession(),
    val themeSettings: ThemeSettings = ThemeSettings(),
    val appLockSettings: AppLockSettings = AppLockSettings(),
    val subjects: List<SubjectSummary> = emptyList(),
    val goals: List<DailyGoal> = emptyList(),
    val bookmarks: List<SavedBookmark> = emptyList(),
    val vaultItems: List<VaultItem> = emptyList(),
    val tasks: List<PlannerTask> = emptyList(),
    val habits: List<StudyHabit> = emptyList(),
    val timetableSlots: List<TimetableSlot> = emptyList(),
    val adminState: AdminState = AdminState()
)

class CampusMateRepository(private val context: Context) {

    private object Keys {
        val PLAN = stringPreferencesKey("plan")
        val OWNER_PASS = booleanPreferencesKey("owner_pass")
        val UPLOADS_USED = intPreferencesKey("uploads_used")
        val STUDENT_SESSION = stringPreferencesKey("student_session_json")
        val OWNER_SESSION = stringPreferencesKey("owner_session_json")
        val THEME_SETTINGS = stringPreferencesKey("theme_settings_json")
        val APP_LOCK = stringPreferencesKey("app_lock_json")
        val SUBJECTS = stringPreferencesKey("subjects_json")
        val GOALS = stringPreferencesKey("goals_json")
        val BOOKMARKS = stringPreferencesKey("bookmarks_json")
        val VAULT_ITEMS = stringPreferencesKey("vault_items_json")
        val TASKS = stringPreferencesKey("tasks_json")
        val HABITS = stringPreferencesKey("habits_json")
        val TIMETABLE_SLOTS = stringPreferencesKey("timetable_slots_json")
        val ADMIN_STATE = stringPreferencesKey("admin_state_json")
    }

    val stateFlow: Flow<PersistedAppState> = context.campusMateDataStore.data.map { prefs ->
        PersistedAppState(
            plan = prefs[Keys.PLAN] ?: "Free Plan",
            ownerPass = prefs[Keys.OWNER_PASS] ?: false,
            uploadsUsedToday = prefs[Keys.UPLOADS_USED] ?: 0,
            studentSession = prefs[Keys.STUDENT_SESSION]?.let(::parseStudentSession) ?: StudentSession(),
            ownerSession = prefs[Keys.OWNER_SESSION]?.let(::parseOwnerSession) ?: OwnerSession(),
            themeSettings = prefs[Keys.THEME_SETTINGS]?.let(::parseThemeSettings) ?: ThemeSettings(),
            appLockSettings = prefs[Keys.APP_LOCK]?.let(::parseAppLock) ?: AppLockSettings(),
            subjects = prefs[Keys.SUBJECTS]?.let(::parseSubjects) ?: emptyList(),
            goals = prefs[Keys.GOALS]?.let(::parseGoals) ?: emptyList(),
            bookmarks = prefs[Keys.BOOKMARKS]?.let(::parseBookmarks) ?: emptyList(),
            vaultItems = prefs[Keys.VAULT_ITEMS]?.let(::parseVaultItems) ?: emptyList(),
            tasks = prefs[Keys.TASKS]?.let(::parseTasks) ?: emptyList(),
            habits = prefs[Keys.HABITS]?.let(::parseHabits) ?: emptyList(),
            timetableSlots = prefs[Keys.TIMETABLE_SLOTS]?.let(::parseTimetableSlots) ?: emptyList(),
            adminState = prefs[Keys.ADMIN_STATE]?.let(::parseAdminState) ?: AdminState()
        )
    }

    suspend fun savePlan(plan: String, ownerPass: Boolean) {
        context.campusMateDataStore.edit {
            it[Keys.PLAN] = plan
            it[Keys.OWNER_PASS] = ownerPass
        }
    }

    suspend fun saveUploadsUsed(count: Int) {
        context.campusMateDataStore.edit { it[Keys.UPLOADS_USED] = count }
    }

    suspend fun saveStudentSession(session: StudentSession) {
        val obj = JSONObject().apply {
            put("signedIn", session.signedIn)
            put("name", session.name)
            put("branch", session.branch)
            put("email", session.email)
        }
        context.campusMateDataStore.edit { it[Keys.STUDENT_SESSION] = obj.toString() }
    }

    suspend fun saveOwnerSession(session: OwnerSession) {
        val obj = JSONObject().apply {
            put("signedIn", session.signedIn)
            put("email", session.email)
        }
        context.campusMateDataStore.edit { it[Keys.OWNER_SESSION] = obj.toString() }
    }

    suspend fun saveThemeSettings(settings: ThemeSettings) {
        val obj = JSONObject().apply {
            put("isDarkMode", settings.isDarkMode)
            put("vibe", settings.vibe.id)
            put("customBgHex", settings.customBgHex)
            put("customSurfaceHex", settings.customSurfaceHex)
            put("customAccentHex", settings.customAccentHex)
            put("accent", settings.accent.id)
            put("logoIcon", settings.logoIcon.id)
        }
        context.campusMateDataStore.edit { it[Keys.THEME_SETTINGS] = obj.toString() }
    }

    suspend fun saveAppLock(settings: AppLockSettings) {
        val obj = JSONObject().apply {
            put("enabled", settings.enabled)
            put("pin", settings.pin)
        }
        context.campusMateDataStore.edit { it[Keys.APP_LOCK] = obj.toString() }
    }

    suspend fun saveSubjects(subjects: List<SubjectSummary>) {
        val arr = JSONArray()
        subjects.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("progressPercent", s.progressPercent)
                put("subtitle", s.subtitle)
                put("usesSecondaryAccent", s.usesSecondaryAccent)
            })
        }
        context.campusMateDataStore.edit { it[Keys.SUBJECTS] = arr.toString() }
    }

    suspend fun saveGoals(goals: List<DailyGoal>) {
        val arr = JSONArray()
        goals.forEach { g ->
            arr.put(JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("durationLabel", g.durationLabel)
                put("completed", g.completed)
            })
        }
        context.campusMateDataStore.edit { it[Keys.GOALS] = arr.toString() }
    }

    suspend fun saveBookmarks(bookmarks: List<SavedBookmark>) {
        val arr = JSONArray()
        bookmarks.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("subjectUnit", b.subjectUnit)
                put("title", b.title)
                put("subtitle", b.subtitle)
                put("usesSecondaryAccent", b.usesSecondaryAccent)
                put("isBookmarked", b.isBookmarked)
            })
        }
        context.campusMateDataStore.edit { it[Keys.BOOKMARKS] = arr.toString() }
    }

    suspend fun saveVaultItems(items: List<VaultItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("subject", item.subject)
                put("type", item.type)
                put("title", item.title)
                put("meta", item.meta)
                put("bookmarked", item.bookmarked)
            })
        }
        context.campusMateDataStore.edit { it[Keys.VAULT_ITEMS] = arr.toString() }
    }

    suspend fun saveTasks(tasks: List<PlannerTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("due", t.due)
                put("done", t.done)
                put("reminder", t.reminder)
            })
        }
        context.campusMateDataStore.edit { it[Keys.TASKS] = arr.toString() }
    }

    suspend fun saveHabits(habits: List<StudyHabit>) {
        val arr = JSONArray()
        habits.forEach { h ->
            arr.put(JSONObject().apply {
                put("id", h.id)
                put("title", h.title)
                put("completed", h.completed)
            })
        }
        context.campusMateDataStore.edit { it[Keys.HABITS] = arr.toString() }
    }

    suspend fun saveTimetableSlots(slots: List<TimetableSlot>) {
        val arr = JSONArray()
        slots.forEach { sl ->
            arr.put(JSONObject().apply {
                put("id", sl.id)
                put("dayIndex", sl.dayIndex)
                put("title", sl.title)
                put("subtitle", sl.subtitle)
                put("time", sl.time)
                put("usesSecondaryAccent", sl.usesSecondaryAccent)
            })
        }
        context.campusMateDataStore.edit { it[Keys.TIMETABLE_SLOTS] = arr.toString() }
    }

    suspend fun saveAdminState(admin: AdminState) {
        val codesArr = JSONArray()
        admin.codes.forEach { c ->
            codesArr.put(JSONObject().apply {
                put("code", c.code)
                put("active", c.active)
                put("uses", c.uses)
            })
        }
        val studentsArr = JSONArray()
        admin.students.forEach { s ->
            val featArr = JSONArray()
            s.allowedFeatures.forEach { featArr.put(it) }
            studentsArr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("email", s.email)
                put("password", s.password)
                put("college", s.college)
                put("pro", s.pro)
                put("allowedFeatures", featArr)
            })
        }
        val reqArr = JSONArray()
        admin.proRequests.forEach { r ->
            reqArr.put(JSONObject().apply {
                put("id", r.id)
                put("studentName", r.studentName)
                put("studentEmail", r.studentEmail)
                put("note", r.note)
                put("status", r.status)
            })
        }
        val root = JSONObject().apply {
            put("codes", codesArr)
            put("students", studentsArr)
            put("proRequests", reqArr)
            put("freeLimit", admin.freeLimit)
            put("ocrEnabled", admin.ocrEnabled)
            put("beginnerMode", admin.beginnerMode)
        }
        context.campusMateDataStore.edit { it[Keys.ADMIN_STATE] = root.toString() }
    }

    private fun parseStudentSession(raw: String): StudentSession = runCatching {
        val o = JSONObject(raw)
        StudentSession(
            signedIn = o.optBoolean("signedIn", false),
            name = o.optString("name", ""),
            branch = o.optString("branch", "Student"),
            email = o.optString("email", "")
        )
    }.getOrDefault(StudentSession())

    private fun parseOwnerSession(raw: String): OwnerSession = runCatching {
        val o = JSONObject(raw)
        OwnerSession(
            signedIn = o.optBoolean("signedIn", false),
            email = o.optString("email", "owner@campusmate.ai")
        )
    }.getOrDefault(OwnerSession())

    private fun parseThemeSettings(raw: String): ThemeSettings = runCatching {
        val o = JSONObject(raw)
        val vibeId = o.optString("vibe", "default")
        val accentId = o.optString("accent", "primary")
        val iconId = o.optString("logoIcon", "school")
        ThemeSettings(
            isDarkMode = o.optBoolean("isDarkMode", false),
            vibe = ThemeVibe.entries.firstOrNull { it.id == vibeId } ?: ThemeVibe.Default,
            customBgHex = o.optString("customBgHex", "#F8FAFC"),
            customSurfaceHex = o.optString("customSurfaceHex", "#FFFFFF"),
            customAccentHex = o.optString("customAccentHex", "#2563EB"),
            accent = BrandAccent.entries.firstOrNull { it.id == accentId } ?: BrandAccent.Primary,
            logoIcon = LogoIconChoice.entries.firstOrNull { it.id == iconId } ?: LogoIconChoice.School
        )
    }.getOrDefault(ThemeSettings())

    private fun parseAppLock(raw: String): AppLockSettings = runCatching {
        val o = JSONObject(raw)
        AppLockSettings(
            enabled = o.optBoolean("enabled", false),
            pin = o.optString("pin", "1234")
        )
    }.getOrDefault(AppLockSettings())

    private fun parseSubjects(raw: String): List<SubjectSummary> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SubjectSummary(
                id = o.getString("id"),
                name = o.getString("name"),
                progressPercent = o.optInt("progressPercent", 0),
                subtitle = o.optString("subtitle", "0 notes"),
                usesSecondaryAccent = o.optBoolean("usesSecondaryAccent", false)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseGoals(raw: String): List<DailyGoal> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DailyGoal(
                id = o.getString("id"),
                title = o.getString("title"),
                durationLabel = o.getString("durationLabel"),
                completed = o.getBoolean("completed")
            )
        }
    }.getOrDefault(emptyList())

    private fun parseBookmarks(raw: String): List<SavedBookmark> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SavedBookmark(
                id = o.getString("id"),
                subjectUnit = o.getString("subjectUnit"),
                title = o.getString("title"),
                subtitle = o.getString("subtitle"),
                usesSecondaryAccent = o.optBoolean("usesSecondaryAccent", false),
                isBookmarked = o.optBoolean("isBookmarked", true)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseVaultItems(raw: String): List<VaultItem> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            VaultItem(
                id = o.getString("id"),
                subject = o.getString("subject"),
                type = o.getString("type"),
                title = o.getString("title"),
                meta = o.getString("meta"),
                bookmarked = o.optBoolean("bookmarked", false)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseTasks(raw: String): List<PlannerTask> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            PlannerTask(
                id = o.getString("id"),
                title = o.getString("title"),
                due = o.getString("due"),
                done = o.optBoolean("done", false),
                reminder = o.optBoolean("reminder", true)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseHabits(raw: String): List<StudyHabit> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            StudyHabit(
                id = o.getString("id"),
                title = o.getString("title"),
                completed = o.optBoolean("completed", false)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseTimetableSlots(raw: String): List<TimetableSlot> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            TimetableSlot(
                id = o.getString("id"),
                dayIndex = o.optInt("dayIndex", 0),
                title = o.getString("title"),
                subtitle = o.optString("subtitle", ""),
                time = o.optString("time", ""),
                usesSecondaryAccent = o.optBoolean("usesSecondaryAccent", false)
            )
        }
    }.getOrDefault(emptyList())

    private fun parseAdminState(raw: String): AdminState = runCatching {
        val root = JSONObject(raw)
        val cArr = root.optJSONArray("codes") ?: JSONArray()
        val codes = (0 until cArr.length()).map { i ->
            val o = cArr.getJSONObject(i)
            OwnerAccessCode(o.getString("code"), o.getBoolean("active"), o.getInt("uses"))
        }
        val sArr = root.optJSONArray("students") ?: JSONArray()
        val students = (0 until sArr.length()).map { i ->
            val o = sArr.getJSONObject(i)
            val fArr = o.optJSONArray("allowedFeatures")
            val feats = mutableListOf<String>()
            if (fArr != null) {
                for (j in 0 until fArr.length()) feats.add(fArr.getString(j))
            }
            AdminStudent(
                id = o.getString("id"),
                name = o.getString("name"),
                email = o.getString("email"),
                password = o.optString("password", ""),
                college = o.optString("college", ""),
                pro = o.optBoolean("pro", false),
                allowedFeatures = feats
            )
        }
        val rArr = root.optJSONArray("proRequests") ?: JSONArray()
        val requests = (0 until rArr.length()).map { i ->
            val o = rArr.getJSONObject(i)
            ProAccessRequest(
                id = o.getString("id"),
                studentName = o.getString("studentName"),
                studentEmail = o.optString("studentEmail", ""),
                note = o.optString("note", ""),
                status = o.optString("status", "Pending")
            )
        }
        AdminState(
            codes = codes,
            students = students,
            proRequests = requests,
            freeLimit = root.optInt("freeLimit", 3),
            ocrEnabled = root.optBoolean("ocrEnabled", true),
            beginnerMode = root.optBoolean("beginnerMode", true)
        )
    }.getOrDefault(AdminState())
}
