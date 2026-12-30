package com.educore.teacher.ui

import android.app.Application
import android.webkit.WebView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.educore.core.model.AppClientId
import com.educore.core.model.ClassOption
import com.educore.core.model.DeviceSessionInfo
import com.educore.core.model.NoticeItem
import com.educore.core.model.NotificationItem
import com.educore.core.model.SectionOption
import com.educore.core.model.SessionState
import com.educore.core.model.SubjectOption
import com.educore.core.network.ApiClient
import com.educore.core.network.ApiResult
import com.educore.core.security.EncryptedTokenStore
import com.educore.core.security.optBoolSafe
import com.educore.core.security.optIntSafe
import com.educore.core.security.optStr
import com.educore.teacher.data.ChatGroupRow
import com.educore.teacher.data.ChatMessageRow
import com.educore.teacher.data.ClassStudentRow
import com.educore.teacher.data.DailyDiaryRow
import com.educore.teacher.data.DirectMessageRow
import com.educore.teacher.data.DirectPeerRow
import com.educore.teacher.data.ExamScheduleRow
import com.educore.teacher.data.ExamSummary
import com.educore.teacher.data.FaceCandidate
import com.educore.teacher.data.ForgotPasswordUiState
import com.educore.teacher.data.HomeworkItem
import com.educore.teacher.data.HomeworkSubmissionRow
import com.educore.teacher.data.NotSubmittedStudentRow
import com.educore.teacher.data.LeaveRow
import com.educore.teacher.data.LessonPlanRow
import com.educore.teacher.data.LoginMode
import com.educore.teacher.data.MarkEntryRow
import com.educore.teacher.data.OtpAuthUiState
import com.educore.teacher.data.SalarySlipRow
import com.educore.teacher.data.SchoolBrandingInfo
import com.educore.teacher.data.SubjectUnitOption
import com.educore.teacher.data.SyllabusTopicRow
import com.educore.teacher.data.TeacherDashboardData
import com.educore.teacher.data.TeacherRepository
import com.educore.teacher.ui.face.FaceDescriptorEngine
import com.educore.teacher.ui.face.FaceExtractOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.sqrt

enum class TeacherTab(val label: String) {
    HOME("Home"),
    MESSAGES("Messages"),
    EXAMS("Exams"),
    PROFILE("Profile")
}

enum class TeacherSubRoute(val title: String) {
    NONE(""),
    ATTENDANCE("Attendance"),
    MARKS_ENTRY("Exam Marks Entry"),
    UPCOMING_EXAMS("Upcoming Exams"),
    STUDENT_DIRECTORY("Student Directory"),
    STUDENT_PROFILE("Student Profile"),
    TIMETABLE("Time Table"),
    SALARY("Salary Slip"),
    HOMEWORK("Homework & Diary"),
    SYLLABUS("Syllabus Tracker"),
    LESSONS("Lesson Plans"),
    LEAVE("Leave Requests"),
    CHAT("Class & Staff Chat"),
    NOTIFICATIONS("Notifications & Notices"),
    SESSIONS("Active Sessions"),
    FACE_SCAN_ATTENDANCE("Face Scan Attendance")
}

data class TeacherUiState(
    val session: SessionState = SessionState(serverUrl = TeacherViewModel.DEFAULT_SERVER_URL),
    val branding: SchoolBrandingInfo = SchoolBrandingInfo(),
    val loginMode: LoginMode = LoginMode.WHATSAPP_OTP,
    val rememberMe: Boolean = true,
    val rememberedIdentifier: String = "",
    val otpLogin: OtpAuthUiState = OtpAuthUiState(),
    val forgotPassword: ForgotPasswordUiState = ForgotPasswordUiState(),
    val darkTheme: Boolean = false,
    val activeTab: TeacherTab = TeacherTab.HOME,
    val subRoute: TeacherSubRoute = TeacherSubRoute.NONE,
    val previousSubRoute: TeacherSubRoute = TeacherSubRoute.NONE,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val dashboard: TeacherDashboardData = TeacherDashboardData(),
    val classes: List<ClassOption> = emptyList(),
    val sections: List<SectionOption> = emptyList(),
    val subjects: List<SubjectOption> = emptyList(),
    val notices: List<NoticeItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val selectedClassId: Int = 0,
    val selectedSectionId: Int = 0,
    val selectedSubjectId: Int = 0,
    val attendanceDate: String = LocalDate.now().toString(),
    val attendanceSubTab: Int = 0,
    val previousAttendanceDate: String = LocalDate.now().minusDays(1).toString(),
    val showManualAttendanceSheet: Boolean = false,
    val attendanceSearchQuery: String = "",
    val attendanceStudents: List<ClassStudentRow> = emptyList(),
    val previousAttendanceStudents: List<ClassStudentRow> = emptyList(),
    val faceRoster: List<FaceCandidate> = emptyList(),
    val isVerifyingFace: Boolean = false,
    val faceMatchError: String? = null,
    val faceMatchSuccess: String? = null,
    val directorySearchQuery: String = "",
    val directoryClassFilter: Int = 0,
    val directoryStudents: List<ClassStudentRow> = emptyList(),
    val inspectedStudent: ClassStudentRow? = null,
    val inspectedStudentSubTab: Int = 0,
    val homeworks: List<HomeworkItem> = emptyList(),
    val subjectUnits: List<SubjectUnitOption> = emptyList(),
    val isLoadingUnits: Boolean = false,
    val dailyDiary: List<DailyDiaryRow> = emptyList(),
    val selectedHwSubmissions: List<HomeworkSubmissionRow> = emptyList(),
    val selectedHwNotSubmitted: List<NotSubmittedStudentRow> = emptyList(),
    val inspectingHomeworkId: Int? = null,
    val exams: List<ExamSummary> = emptyList(),
    val examSchedules: List<ExamScheduleRow> = emptyList(),
    val selectedExamId: Int = 0,
    val selectedMarksScheduleId: Int = 0,
    val hasUnsavedMarks: Boolean = false,
    val marksLocked: Boolean = false,
    val marksSearchQuery: String = "",
    val marksRows: List<MarkEntryRow> = emptyList(),
    val syllabusTopics: List<SyllabusTopicRow> = emptyList(),
    val lessonPlans: List<LessonPlanRow> = emptyList(),
    val leaves: List<LeaveRow> = emptyList(),
    val salarySlips: List<SalarySlipRow> = emptyList(),
    val chatGroups: List<ChatGroupRow> = emptyList(),
    val activeChatGroupId: Int? = null,
    val chatMessages: List<ChatMessageRow> = emptyList(),
    val directPeers: List<DirectPeerRow> = emptyList(),
    val directMessages: List<DirectMessageRow> = emptyList(),
    val activeDirectPeerId: Int? = null,
    val sessions: List<DeviceSessionInfo> = emptyList()
)

class TeacherViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = EncryptedTokenStore(application, AppClientId.TEACHER_APP)
    private val apiClient = ApiClient(AppClientId.TEACHER_APP, tokenStore) {
        chatPollJob?.cancel()
        _uiState.update { cur ->
            TeacherUiState(
                darkTheme = tokenStore.isDarkTheme(),
                rememberMe = tokenStore.isRememberMe(),
                rememberedIdentifier = tokenStore.getRememberedIdentifier(),
                branding = cur.branding,
                session = SessionState(serverUrl = tokenStore.getServerUrl().ifBlank { DEFAULT_SERVER_URL }),
                errorMessage = "Session expired. Please sign in again."
            )
        }
    }
    private val repo = TeacherRepository(apiClient)
    private val faceEngine = FaceDescriptorEngine(application.applicationContext)

    private var searchJob: Job? = null
    private var chatPollJob: Job? = null
    private var otpTimerJob: Job? = null
    private var forgotTimerJob: Job? = null

    private val _uiState = MutableStateFlow(
        TeacherUiState(
            darkTheme = tokenStore.isDarkTheme(),
            rememberMe = tokenStore.isRememberMe(),
            rememberedIdentifier = tokenStore.getRememberedIdentifier(),
            session = SessionState(serverUrl = tokenStore.getServerUrl().ifBlank { DEFAULT_SERVER_URL })
        )
    )
    val uiState: StateFlow<TeacherUiState> = _uiState.asStateFlow()

    init {
        val savedUrl = tokenStore.getServerUrl().ifBlank { DEFAULT_SERVER_URL }
        tokenStore.saveServerUrl(savedUrl)
        viewModelScope.launch {
            val branding = repo.fetchBranding(savedUrl)
            _uiState.update { it.copy(branding = branding) }
        }
        val restored = tokenStore.loadSessionSnapshot()
        if (restored != null) {
            if (restored.isDemoMode) {
                tokenStore.clearSession()
            } else {
                _uiState.update { it.copy(session = restored.copy(serverUrl = savedUrl)) }
                refreshAll()
            }
        }
    }

    fun acquireFaceHostWebView(context: android.content.Context): WebView =
        faceEngine.acquireHostWebView(context)

    fun selectTab(tab: TeacherTab) {
        chatPollJob?.cancel()
        _uiState.update {
            it.copy(
                activeTab = tab,
                subRoute = TeacherSubRoute.NONE,
                previousSubRoute = TeacherSubRoute.NONE,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            when (tab) {
                TeacherTab.MESSAGES -> {
                    val groups = repo.fetchChatGroups()
                    val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
                    _uiState.update { it.copy(chatGroups = groups, directPeers = peers, directMessages = dms) }
                }
                TeacherTab.EXAMS -> {
                    if (_uiState.value.exams.isEmpty() || _uiState.value.examSchedules.isEmpty()) {
                        val (exList, schedList) = repo.fetchExamsAndSchedules()
                        _uiState.update {
                            it.copy(
                                exams = exList.ifEmpty { it.exams },
                                examSchedules = schedList,
                                selectedExamId = it.selectedExamId.takeIf { id -> id > 0 } ?: exList.firstOrNull()?.id ?: 0
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
    }

    fun openSubRoute(route: TeacherSubRoute) {
        val prev = _uiState.value.subRoute
        if (route != TeacherSubRoute.CHAT) chatPollJob?.cancel()
        _uiState.update {
            it.copy(
                previousSubRoute = if (prev != route) prev else it.previousSubRoute,
                subRoute = route,
                errorMessage = null,
                faceMatchError = null,
                faceMatchSuccess = null
            )
        }
        viewModelScope.launch {
            when (route) {
                TeacherSubRoute.ATTENDANCE -> {
                    val s = _uiState.value
                    val attList = s.dashboard.attendanceClasses
                    if (s.session.user.role == "teacher" && attList.isNotEmpty()) {
                        val validMatch = attList.any { it.classId == s.selectedClassId && it.sectionId == s.selectedSectionId }
                        if (!validMatch) {
                            val first = attList.first()
                            loadClassStudents(first.classId, first.sectionId)
                        } else if (s.attendanceStudents.isEmpty()) {
                            loadClassStudents(s.selectedClassId, s.selectedSectionId)
                        }
                    } else if (s.attendanceStudents.isEmpty() && s.selectedClassId > 0 && s.selectedSectionId > 0) {
                        loadClassStudents(s.selectedClassId, s.selectedSectionId)
                    }
                }
                TeacherSubRoute.MARKS_ENTRY, TeacherSubRoute.UPCOMING_EXAMS -> {
                    val (exList, schedList) = repo.fetchExamsAndSchedules()
                    _uiState.update {
                        it.copy(
                            exams = exList.ifEmpty { it.exams },
                            examSchedules = schedList,
                            selectedExamId = it.selectedExamId.takeIf { id -> id > 0 } ?: exList.firstOrNull()?.id ?: 0,
                            selectedMarksScheduleId = if (route == TeacherSubRoute.MARKS_ENTRY) 0 else it.selectedMarksScheduleId
                        )
                    }
                }
                TeacherSubRoute.STUDENT_DIRECTORY -> loadDirectoryStudents(
                    _uiState.value.directorySearchQuery,
                    _uiState.value.directoryClassFilter
                )
                TeacherSubRoute.HOMEWORK -> coroutineScope {
                    val hwDef = async { repo.fetchHomework() }
                    val diaryDef = async { repo.fetchDiaryList() }
                    val hwRes = hwDef.await()
                    val diaryRows = diaryDef.await()
                    _uiState.update { cur ->
                        cur.copy(
                            homeworks = (hwRes as? ApiResult.Success)?.data ?: cur.homeworks,
                            dailyDiary = diaryRows
                        )
                    }
                }
                TeacherSubRoute.SYLLABUS -> _uiState.update { it.copy(syllabusTopics = repo.fetchSyllabus(it.selectedClassId)) }
                TeacherSubRoute.LESSONS -> _uiState.update { it.copy(lessonPlans = repo.fetchLessonPlans()) }
                TeacherSubRoute.SALARY -> _uiState.update { it.copy(salarySlips = repo.fetchSalarySlips()) }
                TeacherSubRoute.CHAT -> {
                    val groups = repo.fetchChatGroups()
                    val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
                    _uiState.update { it.copy(chatGroups = groups, directPeers = peers, directMessages = dms) }
                }
                TeacherSubRoute.SESSIONS -> _uiState.update { it.copy(sessions = repo.fetchSessions()) }
                TeacherSubRoute.NOTIFICATIONS -> coroutineScope {
                    val notifDef = async { repo.fetchNotifications() }
                    val noticeDef = async { repo.fetchNotices() }
                    _uiState.update { it.copy(notifications = notifDef.await(), notices = noticeDef.await()) }
                }
                TeacherSubRoute.FACE_SCAN_ATTENDANCE -> {
                    launch { faceEngine.ensureInitialized() }
                    val s = _uiState.value
                    if (s.selectedClassId > 0 && s.selectedSectionId > 0) {
                        ensureFaceRosterLoaded(s.selectedClassId, s.selectedSectionId)
                    }
                }
                else -> Unit
            }
        }
    }

    fun handleBackPress(): Boolean {
        val s = _uiState.value
        return when {
            s.activeChatGroupId != null && s.subRoute == TeacherSubRoute.CHAT -> {
                closeChatGroup()
                true
            }
            s.subRoute == TeacherSubRoute.STUDENT_PROFILE && s.previousSubRoute == TeacherSubRoute.STUDENT_DIRECTORY -> {
                _uiState.update { it.copy(subRoute = TeacherSubRoute.STUDENT_DIRECTORY, previousSubRoute = TeacherSubRoute.NONE) }
                true
            }
            s.subRoute != TeacherSubRoute.NONE -> {
                chatPollJob?.cancel()
                _uiState.update { it.copy(subRoute = TeacherSubRoute.NONE, previousSubRoute = TeacherSubRoute.NONE) }
                true
            }
            s.activeTab != TeacherTab.HOME -> {
                _uiState.update { it.copy(activeTab = TeacherTab.HOME) }
                true
            }
            else -> false
        }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.darkTheme
        tokenStore.setDarkTheme(next)
        _uiState.update { it.copy(darkTheme = next) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
    }

    fun setLoginMode(mode: LoginMode) {
        _uiState.update {
            it.copy(
                loginMode = mode,
                errorMessage = null,
                actionMessage = null,
                otpLogin = it.otpLogin.copy(error = null)
            )
        }
    }

    fun setRememberMe(remember: Boolean) {
        tokenStore.saveRememberedLogin(remember, _uiState.value.rememberedIdentifier)
        _uiState.update { it.copy(rememberMe = remember) }
    }

    fun login(identifier: String, password: String) {
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        if (identifier.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your Teacher ID, mobile, or email.") }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your password.") }
            return
        }
        if (_uiState.value.isLoading) return
        tokenStore.saveRememberedLogin(_uiState.value.rememberMe, identifier)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    actionMessage = null,
                    rememberedIdentifier = if (it.rememberMe) identifier.trim() else ""
                )
            }
            when (val res = apiClient.login(url, identifier.trim(), password, portal = "staff")) {
                is ApiResult.Failure -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            session = res.data,
                            branding = it.branding.copy(schoolName = res.data.school.name.ifBlank { it.branding.schoolName }),
                            activeTab = TeacherTab.HOME,
                            subRoute = TeacherSubRoute.NONE
                        )
                    }
                    refreshAll()
                }
            }
        }
    }

    fun updateOtpMobile(mobile: String) {
        val digits = mobile.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(otpLogin = it.otpLogin.copy(identifier = digits, error = null)) }
    }

    fun backToOtpPhoneStep() {
        _uiState.update { it.copy(otpLogin = it.otpLogin.copy(step = 1, error = null, info = null)) }
    }

    fun sendWhatsAppLoginOtp(channel: String = "whatsapp") {
        val mobile = _uiState.value.otpLogin.identifier.trim()
        if (mobile.length < 10) {
            _uiState.update { it.copy(otpLogin = it.otpLogin.copy(error = "Enter a valid 10-digit WhatsApp mobile number.")) }
            return
        }
        if (_uiState.value.otpLogin.isSending) return
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        viewModelScope.launch {
            _uiState.update { it.copy(otpLogin = it.otpLogin.copy(isSending = true, error = null, info = null)) }
            when (val r = repo.sendLoginOtp(url, mobile, channel)) {
                is ApiResult.Success -> {
                    val res = r.data
                    _uiState.update {
                        it.copy(
                            otpLogin = it.otpLogin.copy(
                                isSending = false,
                                step = 2,
                                channel = res.channel,
                                maskedTarget = res.maskedTarget,
                                maskedEmail = res.maskedEmail,
                                emailFallbackAvailable = res.emailFallbackAvailable,
                                cooldownSeconds = res.cooldownSeconds.coerceAtLeast(30),
                                info = res.message,
                                error = null
                            )
                        )
                    }
                    startOtpCooldown(res.cooldownSeconds.coerceAtLeast(30))
                }
                is ApiResult.Failure -> {
                    val payload = r.payload
                    val notLinked = payload?.optBoolSafe("not_linked") == true || r.httpCode == 404
                    val emailAvail = payload?.optBoolSafe("email_fallback_available") == true
                    val maskedEmail = payload?.optStr("masked_email").orEmpty()
                    val cooldown = payload?.optIntSafe("cooldown") ?: 0
                    val msg = if (notLinked && channel == "whatsapp") {
                        "This WhatsApp number is not linked with your school record. Please contact school administration."
                    } else r.message
                    _uiState.update {
                        it.copy(
                            otpLogin = it.otpLogin.copy(
                                isSending = false,
                                error = msg,
                                emailFallbackAvailable = emailAvail,
                                maskedEmail = maskedEmail,
                                cooldownSeconds = cooldown
                            )
                        )
                    }
                    if (cooldown > 0) startOtpCooldown(cooldown)
                }
            }
        }
    }

    fun verifyWhatsAppLoginOtp(otpCode: String) {
        val code = otpCode.filter { it.isDigit() }
        if (code.length != 6) {
            _uiState.update { it.copy(otpLogin = it.otpLogin.copy(error = "Enter the 6-digit OTP sent to you.")) }
            return
        }
        if (_uiState.value.otpLogin.isVerifying) return
        val mobile = _uiState.value.otpLogin.identifier.trim()
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        viewModelScope.launch {
            _uiState.update { it.copy(otpLogin = it.otpLogin.copy(isVerifying = true, error = null)) }
            when (val res = repo.verifyLoginOtp(url, mobile, code)) {
                is ApiResult.Failure -> _uiState.update {
                    it.copy(otpLogin = it.otpLogin.copy(isVerifying = false, error = res.message))
                }
                is ApiResult.Success -> {
                    otpTimerJob?.cancel()
                    _uiState.update {
                        it.copy(
                            otpLogin = OtpAuthUiState(),
                            session = res.data,
                            branding = it.branding.copy(schoolName = res.data.school.name.ifBlank { it.branding.schoolName }),
                            activeTab = TeacherTab.HOME,
                            subRoute = TeacherSubRoute.NONE
                        )
                    }
                    refreshAll()
                }
            }
        }
    }

    private fun startOtpCooldown(seconds: Int) {
        otpTimerJob?.cancel()
        otpTimerJob = viewModelScope.launch {
            var rem = seconds
            while (rem > 0) {
                delay(1000L)
                rem--
                _uiState.update { it.copy(otpLogin = it.otpLogin.copy(cooldownSeconds = rem)) }
            }
        }
    }

    fun openForgotPassword(prefill: String = "") {
        _uiState.update {
            it.copy(forgotPassword = ForgotPasswordUiState(isOpen = true, step = 1, identifier = prefill.trim()))
        }
    }

    fun closeForgotPassword() {
        forgotTimerJob?.cancel()
        _uiState.update { it.copy(forgotPassword = ForgotPasswordUiState()) }
    }

    fun sendForgotOtp(identifier: String, channel: String = "auto") {
        val clean = identifier.trim()
        if (clean.isBlank()) {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(error = "Enter your registered mobile number, email, or Teacher ID.")) }
            return
        }
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        viewModelScope.launch {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(isBusy = true, identifier = clean, error = null)) }
            when (val r = repo.sendForgotOtp(url, clean, channel)) {
                is ApiResult.Success -> {
                    val res = r.data
                    _uiState.update {
                        it.copy(
                            forgotPassword = it.forgotPassword.copy(
                                isBusy = false,
                                step = 2,
                                channel = res.channel,
                                maskedTarget = res.maskedTarget,
                                maskedEmail = res.maskedEmail,
                                emailFallbackAvailable = res.emailFallbackAvailable,
                                cooldownSeconds = res.cooldownSeconds.coerceAtLeast(30),
                                info = res.message
                            )
                        )
                    }
                    startForgotCooldown(res.cooldownSeconds.coerceAtLeast(30))
                }
                is ApiResult.Failure -> {
                    val payload = r.payload
                    _uiState.update {
                        it.copy(
                            forgotPassword = it.forgotPassword.copy(
                                isBusy = false,
                                error = r.message,
                                emailFallbackAvailable = payload?.optBoolSafe("email_fallback_available") == true,
                                maskedEmail = payload?.optStr("masked_email").orEmpty(),
                                cooldownSeconds = payload?.optIntSafe("cooldown") ?: 0
                            )
                        )
                    }
                }
            }
        }
    }

    fun verifyForgotOtpStep(otpCode: String) {
        val code = otpCode.filter { it.isDigit() }
        if (code.length != 6) {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(error = "Enter the 6-digit OTP.")) }
            return
        }
        val fp = _uiState.value.forgotPassword
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        viewModelScope.launch {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(isBusy = true, error = null)) }
            when (val r = repo.verifyResetOtp(url, fp.identifier, code)) {
                is ApiResult.Failure -> _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(isBusy = false, error = r.message)) }
                is ApiResult.Success -> _uiState.update {
                    it.copy(forgotPassword = it.forgotPassword.copy(isBusy = false, step = 3, otpCode = code, info = r.data))
                }
            }
        }
    }

    fun submitNewPasswordFromReset(newPassword: String, confirmPassword: String) {
        if (newPassword.length < 6) {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(error = "New password must be at least 6 characters.")) }
            return
        }
        if (newPassword != confirmPassword) {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(error = "Passwords do not match.")) }
            return
        }
        val fp = _uiState.value.forgotPassword
        val url = _uiState.value.session.serverUrl.trim().ifBlank { DEFAULT_SERVER_URL }
        viewModelScope.launch {
            _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(isBusy = true, error = null)) }
            when (val r = repo.resetPasswordWithOtp(url, fp.identifier, fp.otpCode, newPassword, confirmPassword)) {
                is ApiResult.Failure -> _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(isBusy = false, error = r.message)) }
                is ApiResult.Success -> _uiState.update {
                    it.copy(forgotPassword = it.forgotPassword.copy(isBusy = false, step = 4, info = r.data))
                }
            }
        }
    }

    private fun startForgotCooldown(seconds: Int) {
        forgotTimerJob?.cancel()
        forgotTimerJob = viewModelScope.launch {
            var rem = seconds
            while (rem > 0) {
                delay(1000L)
                rem--
                _uiState.update { it.copy(forgotPassword = it.forgotPassword.copy(cooldownSeconds = rem)) }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            coroutineScope {
                val metaDef = async { repo.fetchMeta() }
                val dashDef = async { repo.fetchDashboard() }
                val noticesDef = async { repo.fetchNotices() }
                val notifDef = async { repo.fetchNotifications() }

                val (classes, sections, subjects) = metaDef.await()
                val dashRes = dashDef.await()
                val notices = noticesDef.await()
                val notifications = notifDef.await()

                val dashPair = (dashRes as? ApiResult.Success)?.data
                val assigned = dashPair?.first?.assignedSubjects.orEmpty()
                val attClasses = dashPair?.first?.attendanceClasses.orEmpty()
                val isTeacherOnly = _uiState.value.session.user.role == "teacher"
                val curCid = _uiState.value.selectedClassId
                val curSec = _uiState.value.selectedSectionId
                val curInAtt = attClasses.any { it.classId == curCid && it.sectionId == curSec }
                val cid = if (isTeacherOnly && attClasses.isNotEmpty()) {
                    if (curInAtt) curCid else attClasses.first().classId
                } else {
                    curCid.takeIf { it > 0 }
                        ?: dashPair?.first?.defaultClassId?.takeIf { it > 0 }
                        ?: assigned.firstOrNull()?.classId
                        ?: classes.firstOrNull()?.id ?: 0
                }
                val secId = if (isTeacherOnly && attClasses.isNotEmpty()) {
                    if (curInAtt) curSec else attClasses.first().sectionId
                } else {
                    curSec.takeIf { it > 0 }
                        ?: dashPair?.first?.defaultSectionId?.takeIf { it > 0 }
                        ?: assigned.firstOrNull { it.classId == cid }?.sectionId?.takeIf { it > 0 }
                        ?: sections.firstOrNull { it.classId == cid }?.id ?: 0
                }
                val subId = _uiState.value.selectedSubjectId.takeIf { it > 0 }
                    ?: assigned.firstOrNull { it.classId == cid }?.subjectId?.takeIf { it > 0 }
                    ?: subjects.firstOrNull()?.id ?: 0

                _uiState.update { cur ->
                    cur.copy(
                        isLoading = false,
                        errorMessage = (dashRes as? ApiResult.Failure)?.message,
                        classes = classes,
                        sections = sections,
                        subjects = subjects,
                        selectedClassId = cid,
                        selectedSectionId = secId,
                        selectedSubjectId = subId,
                        dashboard = dashPair?.first ?: cur.dashboard,
                        leaves = dashPair?.second ?: cur.leaves,
                        exams = dashPair?.first?.upcomingExams?.ifEmpty { cur.exams } ?: cur.exams,
                        notices = notices,
                        notifications = notifications,
                        selectedExamId = cur.selectedExamId.takeIf { it > 0 }
                            ?: dashPair?.first?.upcomingExams?.firstOrNull()?.id ?: 0
                    )
                }
                if (cid > 0 && secId > 0) {
                    loadClassStudents(cid, secId)
                    val attAllowed = (dashPair?.first?.attendanceClasses?.isNotEmpty() == true) ||
                        (_uiState.value.session.user.role != "teacher")
                    if (attAllowed) {
                        launch { faceEngine.ensureInitialized() }
                        launch { ensureFaceRosterLoaded(cid, secId) }
                    }
                }
            }
        }
    }

    fun selectAttendanceSubTab(index: Int) {
        _uiState.update { it.copy(attendanceSubTab = index) }
        if (index == 1) {
            loadPreviousAttendance(_uiState.value.previousAttendanceDate)
        }
    }

    fun loadClassStudents(classId: Int, sectionId: Int) {
        _uiState.update { it.copy(selectedClassId = classId, selectedSectionId = sectionId) }
        if (classId <= 0 || sectionId <= 0) return
        viewModelScope.launch {
            when (val r = repo.fetchClassStudents(classId, sectionId, _uiState.value.attendanceDate)) {
                is ApiResult.Success -> _uiState.update { cur ->
                    cur.copy(
                        attendanceStudents = r.data,
                        directoryStudents = cur.directoryStudents.ifEmpty { r.data }
                    )
                }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun loadPreviousAttendance(date: String) {
        _uiState.update { it.copy(previousAttendanceDate = date) }
        val s = _uiState.value
        if (s.selectedClassId <= 0 || s.selectedSectionId <= 0) return
        viewModelScope.launch {
            when (val r = repo.fetchClassStudents(s.selectedClassId, s.selectedSectionId, date)) {
                is ApiResult.Success -> _uiState.update { it.copy(previousAttendanceStudents = r.data) }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun setManualSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showManualAttendanceSheet = visible) }
    }

    fun updateAttendanceSearch(query: String) {
        _uiState.update { it.copy(attendanceSearchQuery = query) }
    }

    fun setStudentAttendanceStatus(studentId: Int, status: String) {
        _uiState.update { cur ->
            val updated = cur.attendanceStudents.map { if (it.id == studentId) it.copy(status = status) else it }
            cur.copy(
                attendanceStudents = updated,
                directoryStudents = cur.directoryStudents.map { if (it.id == studentId) it.copy(status = status) else it }
            )
        }
    }

    fun markAllStudentsPresent() {
        _uiState.update { cur ->
            cur.copy(attendanceStudents = cur.attendanceStudents.map { it.copy(status = "present") })
        }
    }

    fun submitAttendance(notifyAbsent: Boolean) {
        val st = _uiState.value
        viewModelScope.launch {
            when (val r = repo.submitAttendance(st.selectedClassId, st.selectedSectionId, st.attendanceDate, st.attendanceStudents, notifyAbsent)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(showManualAttendanceSheet = false, actionMessage = r.data) }
            }
        }
    }

    private var syncedFaceRosterKey: String = ""

    private suspend fun ensureFaceRosterLoaded(cid: Int, secId: Int) {
        val key = "$cid:$secId"
        if (syncedFaceRosterKey == key && _uiState.value.faceRoster.isNotEmpty()) return
        val prefs = getApplication<Application>().getSharedPreferences("teacher_face_roster_cache", android.content.Context.MODE_PRIVATE)
        val cachedHash = prefs.getString("hash_$key", "").orEmpty()
        val cachedJson = prefs.getString("data_$key", "").orEmpty()
        if (_uiState.value.faceRoster.isEmpty() && cachedJson.isNotBlank()) {
            val cachedList = parseCachedFaceRoster(cachedJson)
            if (cachedList.isNotEmpty()) {
                _uiState.update { it.copy(faceRoster = cachedList) }
            }
        }
        when (val fr = repo.fetchClassFaceRoster(cid, secId, sinceHash = cachedHash)) {
            is ApiResult.Success -> {
                syncedFaceRosterKey = key
                if (!fr.data.unchanged) {
                    _uiState.update { it.copy(faceRoster = fr.data.faces) }
                    prefs.edit()
                        .putString("hash_$key", fr.data.rosterHash)
                        .putString("data_$key", serializeFaceRoster(fr.data.faces))
                        .apply()
                }
            }
            is ApiResult.Failure -> Unit
        }
    }

    private fun serializeFaceRoster(list: List<FaceCandidate>): String {
        val arr = org.json.JSONArray()
        for (f in list) {
            val dArr = org.json.JSONArray().apply { f.descriptor.forEach { put(it) } }
            arr.put(
                org.json.JSONObject()
                    .put("id", f.studentId)
                    .put("r", f.rollNo)
                    .put("a", f.admissionNo)
                    .put("n", f.fullName)
                    .put("d", dArr)
            )
        }
        return arr.toString()
    }

    private fun parseCachedFaceRoster(raw: String): List<FaceCandidate> = runCatching {
        val arr = org.json.JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val dArr = o.getJSONArray("d")
            FaceCandidate(
                studentId = o.getInt("id"),
                rollNo = o.optString("r"),
                admissionNo = o.optString("a"),
                fullName = o.optString("n"),
                descriptor = List(dArr.length()) { k -> dArr.getDouble(k) }
            )
        }
    }.getOrDefault(emptyList())

    fun clearFaceFeedback() {
        _uiState.update { it.copy(faceMatchError = null, faceMatchSuccess = null) }
    }

    fun verifyFaceAndMarkPresent(jpegBytes: ByteArray) {
        verifyMultiFacesAndMarkPresent(listOf(jpegBytes))
    }

    fun verifyMultiFacesAndMarkPresent(crops: List<ByteArray>) {
        val st = _uiState.value
        if (st.isVerifyingFace || crops.isEmpty()) return
        if (st.selectedClassId <= 0 || st.selectedSectionId <= 0) {
            _uiState.update { it.copy(faceMatchError = "Select a class & section before scanning.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceMatchError = null) }
            val roster = _uiState.value.faceRoster
            if (roster.isEmpty()) {
                // Fallback to server match for single face if local roster isn't loaded
                when (val out = faceEngine.extractDescriptorDetailed(crops.first())) {
                    is FaceExtractOutcome.Failure -> {
                        _uiState.update { it.copy(isVerifyingFace = false, faceMatchError = out.reason) }
                    }
                    is FaceExtractOutcome.Success -> {
                        when (val res = repo.submitFaceAttendance(st.selectedClassId, st.selectedSectionId, st.attendanceDate, out.descriptor)) {
                            is ApiResult.Failure -> _uiState.update {
                                it.copy(isVerifyingFace = false, faceMatchError = res.message)
                            }
                            is ApiResult.Success -> {
                                val (matchedId, msg) = res.data
                                _uiState.update { cur ->
                                    cur.copy(
                                        isVerifyingFace = false,
                                        faceMatchSuccess = msg,
                                        attendanceStudents = cur.attendanceStudents.map { row ->
                                            if (row.id == matchedId) row.copy(status = "present") else row
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                return@launch
            }

            // Local parallel extraction & matching for all faces in frame (~1 sec)
            val outcomes = coroutineScope {
                crops.take(4).map { bytes ->
                    async { faceEngine.extractDescriptorDetailed(bytes) }
                }.awaitAll()
            }
            val matchedCandidates = linkedMapOf<Int, FaceCandidate>()
            var firstFailure: String? = null
            for (out in outcomes) {
                when (out) {
                    is FaceExtractOutcome.Failure -> if (firstFailure == null) firstFailure = out.reason
                    is FaceExtractOutcome.Success -> {
                        var best: FaceCandidate? = null
                        var bestDist = Double.MAX_VALUE
                        for (c in roster) {
                            val d = euclideanDistance(out.descriptor, c.descriptor)
                            if (d < bestDist) {
                                bestDist = d
                                best = c
                            }
                        }
                        if (best != null && bestDist <= 0.58) {
                            matchedCandidates[best.studentId] = best
                        }
                    }
                }
            }

            if (matchedCandidates.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        faceMatchError = firstFailure ?: "Face(s) did not match any enrolled student in this class."
                    )
                }
                return@launch
            }

            val curRows = _uiState.value.attendanceStudents
            val newlyMarked = matchedCandidates.values.filter { cand ->
                curRows.none { it.id == cand.studentId && it.status == "present" }
            }
            val matchedIds = matchedCandidates.keys
            val updatedRows = curRows.map { row ->
                if (row.id in matchedIds) row.copy(status = "present") else row
            }
            val labelList = (if (newlyMarked.isNotEmpty()) newlyMarked else matchedCandidates.values.toList())
                .joinToString(", ") { "${it.rollNo}·${it.fullName}" }
            val successMsg = if (newlyMarked.isNotEmpty()) {
                "Marked Present (${newlyMarked.size}): $labelList"
            } else {
                "Already Present: $labelList"
            }

            _uiState.update { cur ->
                cur.copy(
                    isVerifyingFace = false,
                    faceMatchError = null,
                    faceMatchSuccess = successMsg,
                    attendanceStudents = updatedRows
                )
            }

            // Persist newly marked students in background without blocking next 1-sec scan
            if (newlyMarked.isNotEmpty()) {
                val toSync = updatedRows.filter { it.id in newlyMarked.map { n -> n.studentId } }
                repo.submitAttendance(
                    classId = st.selectedClassId,
                    sectionId = st.selectedSectionId,
                    date = st.attendanceDate,
                    rows = toSync,
                    notifyAbsent = false
                )
            }
        }
    }

    fun requestCorrectionForPreviousDay(student: ClassStudentRow, requestedStatus: String, reason: String) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter a reason for the attendance correction request.") }
            return
        }
        val dt = _uiState.value.previousAttendanceDate
        viewModelScope.launch {
            when (val r = repo.requestAttendanceCorrection(student.id, dt, requestedStatus, reason)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(actionMessage = r.data) }
            }
        }
    }

    fun updateDirectorySearch(query: String) {
        _uiState.update { it.copy(directorySearchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(280)
            loadDirectoryStudents(query, _uiState.value.directoryClassFilter)
        }
    }

    fun setDirectoryClassFilter(classId: Int) {
        _uiState.update { it.copy(directoryClassFilter = classId) }
        loadDirectoryStudents(_uiState.value.directorySearchQuery, classId)
    }

    private fun loadDirectoryStudents(query: String, classId: Int) {
        viewModelScope.launch {
            when (val r = repo.fetchStudentDirectory(query, classId)) {
                is ApiResult.Success -> _uiState.update { it.copy(directoryStudents = r.data) }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun openStudentProfile(student: ClassStudentRow) {
        _uiState.update {
            it.copy(
                previousSubRoute = it.subRoute,
                inspectedStudent = student,
                inspectedStudentSubTab = 0,
                subRoute = TeacherSubRoute.STUDENT_PROFILE
            )
        }
        viewModelScope.launch {
            when (val r = repo.fetchStudentProfile(student.id)) {
                is ApiResult.Success -> _uiState.update { cur ->
                    if (cur.inspectedStudent?.id == student.id) cur.copy(inspectedStudent = r.data) else cur
                }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun selectStudentProfileTab(index: Int) {
        _uiState.update { it.copy(inspectedStudentSubTab = index) }
    }

    fun postStudentBehaviour(studentId: Int, category: String, title: String, remark: String) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Note title is required.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.postBehaviour(studentId, category, 1, title, remark)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(actionMessage = "Behaviour log saved & synced to parent portal.") }
            }
        }
    }

    fun selectMarksClassAndSubject(classId: Int, subjectId: Int) {
        _uiState.update { it.copy(selectedClassId = classId, selectedSubjectId = subjectId) }
        loadExamMarks(_uiState.value.selectedExamId)
    }

    fun loadScheduleForMarks(sc: ExamScheduleRow) {
        _uiState.update {
            it.copy(
                selectedExamId = sc.examId,
                selectedMarksScheduleId = sc.id,
                selectedClassId = sc.classId,
                selectedSectionId = if (sc.sectionId > 0) sc.sectionId else it.selectedSectionId,
                selectedSubjectId = sc.subjectId,
                subRoute = TeacherSubRoute.MARKS_ENTRY
            )
        }
        loadExamMarks(sc.examId)
    }

    fun clearSelectedMarksSchedule() {
        _uiState.update { it.copy(selectedMarksScheduleId = 0, hasUnsavedMarks = false) }
    }

    fun updateMarksSearch(q: String) {
        _uiState.update { it.copy(marksSearchQuery = q) }
    }

    fun loadExamMarks(examId: Int) {
        _uiState.update { it.copy(selectedExamId = examId, hasUnsavedMarks = false) }
        val st = _uiState.value
        if (examId <= 0 || st.selectedClassId <= 0 || st.selectedSubjectId <= 0) return
        viewModelScope.launch {
            when (val r = repo.fetchExamMarks(examId, st.selectedClassId, st.selectedSubjectId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(marksRows = r.data.first, marksLocked = r.data.second, hasUnsavedMarks = false)
                }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun updateMarkValue(studentId: Int, rawInput: String) {
        if (_uiState.value.marksLocked) return
        val clean = rawInput.filter { it.isDigit() || it == '.' }
        _uiState.update { cur ->
            cur.copy(
                hasUnsavedMarks = true,
                marksRows = cur.marksRows.map { row ->
                    if (row.studentId != studentId) row
                    else {
                        val parsed = clean.toDoubleOrNull()
                        val clampedStr = if (parsed != null && parsed > row.maxMarks) {
                            row.maxMarks.toInt().toString()
                        } else clean
                        val effVal = clampedStr.toDoubleOrNull() ?: 0.0
                        val grade = TeacherRepository.computeGradeLabel(effVal, row.maxMarks, isAbsent = false)
                        row.copy(obtainedMarks = clampedStr, isAbsent = false, isExempted = false, grade = grade)
                    }
                }
            )
        }
    }

    fun toggleMarkAbsent(studentId: Int) {
        if (_uiState.value.marksLocked) return
        _uiState.update { cur ->
            cur.copy(
                hasUnsavedMarks = true,
                marksRows = cur.marksRows.map { row ->
                    if (row.studentId != studentId) row
                    else {
                        val nextAbs = !row.isAbsent
                        row.copy(
                            isAbsent = nextAbs,
                            isExempted = false,
                            obtainedMarks = if (nextAbs) "" else row.obtainedMarks,
                            grade = if (nextAbs) "AB" else TeacherRepository.computeGradeLabel(row.obtainedMarks.toDoubleOrNull() ?: 0.0, row.maxMarks, false)
                        )
                    }
                }
            )
        }
    }

    fun toggleMarkExempted(studentId: Int) {
        if (_uiState.value.marksLocked) return
        _uiState.update { cur ->
            cur.copy(
                hasUnsavedMarks = true,
                marksRows = cur.marksRows.map { row ->
                    if (row.studentId != studentId) row
                    else {
                        val nextEx = !row.isExempted
                        row.copy(
                            isExempted = nextEx,
                            isAbsent = false,
                            obtainedMarks = if (nextEx) "" else row.obtainedMarks,
                            grade = if (nextEx) "EX" else TeacherRepository.computeGradeLabel(row.obtainedMarks.toDoubleOrNull() ?: 0.0, row.maxMarks, false)
                        )
                    }
                }
            )
        }
    }

    fun saveMarksDraftLocally() {
        val st = _uiState.value
        if (!st.session.user.permissions.hasAny("exams.marks", "exams.manage")) {
            _uiState.update { it.copy(errorMessage = "Permission denied: Your account lacks exams.marks permission.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.saveMarks(st.selectedExamId, st.selectedClassId, st.selectedSubjectId, st.marksRows, saveMode = "draft")) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { cur ->
                    cur.copy(
                        hasUnsavedMarks = false,
                        marksRows = cur.marksRows.map { it.copy(isDraft = true) },
                        actionMessage = r.data
                    )
                }
            }
        }
    }

    fun saveExamMarks() {
        val st = _uiState.value
        if (!st.session.user.permissions.hasAny("exams.marks", "exams.manage")) {
            _uiState.update { it.copy(errorMessage = "Permission denied: Your account lacks exams.marks permission.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.saveMarks(st.selectedExamId, st.selectedClassId, st.selectedSubjectId, st.marksRows, saveMode = "publish")) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val (exList, schedList) = repo.fetchExamsAndSchedules()
                    _uiState.update { cur ->
                        cur.copy(
                            hasUnsavedMarks = false,
                            marksRows = cur.marksRows.map { it.copy(isDraft = false, approvalStatus = "submitted") },
                            exams = exList.ifEmpty { cur.exams },
                            examSchedules = schedList.ifEmpty { cur.examSchedules },
                            actionMessage = r.data
                        )
                    }
                }
            }
        }
    }

    fun createTest(name: String, examType: String, startDate: String) {
        val st = _uiState.value
        if (!st.session.user.permissions.hasAny("exams.create", "exams.manage")) {
            _uiState.update { it.copy(errorMessage = "Permission denied: Missing exams.create permission.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.createTest(name, examType, startDate, st.selectedClassId, st.selectedSubjectId)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val (exList, schedList) = repo.fetchExamsAndSchedules()
                    _uiState.update {
                        it.copy(
                            exams = exList,
                            examSchedules = schedList,
                            actionMessage = "Exam / test scheduled on ERP."
                        )
                    }
                }
            }
        }
    }

    fun createHomework(title: String, desc: String, dueDate: String) {
        val st = _uiState.value
        if (title.isBlank() || dueDate.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Homework title and due date are required.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.createHomework(st.selectedClassId, st.selectedSectionId, st.selectedSubjectId, title, desc, dueDate)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val hwRes = repo.fetchHomework()
                    _uiState.update {
                        it.copy(
                            homeworks = (hwRes as? ApiResult.Success)?.data ?: it.homeworks,
                            actionMessage = "Homework created & parents notified."
                        )
                    }
                }
            }
        }
    }

    fun loadSubjectUnits(classId: Int, subjectId: Int) {
        if (classId <= 0 || subjectId <= 0) {
            _uiState.update { it.copy(subjectUnits = emptyList(), isLoadingUnits = false) }
            return
        }
        _uiState.update { it.copy(isLoadingUnits = true) }
        viewModelScope.launch {
            val units = repo.fetchSubjectUnits(classId, subjectId)
            _uiState.update { it.copy(subjectUnits = units, isLoadingUnits = false) }
        }
    }

    fun createHomeworkForScope(
        classId: Int,
        sectionId: Int,
        subjectId: Int,
        title: String,
        desc: String,
        dueDate: String,
        unitName: String = "",
        attachmentBytes: ByteArray? = null,
        attachmentName: String? = null
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Homework title is required.") }
            return
        }
        viewModelScope.launch {
            when (val r = repo.createHomework(classId, sectionId, subjectId, title, desc, dueDate, unitName, attachmentBytes, attachmentName)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val hwRes = repo.fetchHomework()
                    _uiState.update { cur ->
                        cur.copy(
                            homeworks = (hwRes as? ApiResult.Success)?.data ?: cur.homeworks,
                            actionMessage = "Homework published & students notified."
                        )
                    }
                }
            }
        }
    }

    fun closeInspectHomework() {
        _uiState.update { it.copy(inspectingHomeworkId = null, selectedHwSubmissions = emptyList(), selectedHwNotSubmitted = emptyList()) }
    }

    fun inspectHomework(hwId: Int) {
        _uiState.update { it.copy(inspectingHomeworkId = hwId) }
        viewModelScope.launch {
            when (val r = repo.fetchHomeworkSubmissions(hwId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        selectedHwSubmissions = r.data.first,
                        selectedHwNotSubmitted = r.data.second
                    )
                }
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
            }
        }
    }

    fun reviewSubmission(subId: Int, status: String, marks: String, feedback: String) {
        viewModelScope.launch {
            when (val r = repo.reviewSubmission(subId, status, marks, feedback)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val hwRes = repo.fetchHomework()
                    _uiState.update { cur ->
                        cur.copy(
                            homeworks = (hwRes as? ApiResult.Success)?.data ?: cur.homeworks,
                            actionMessage = "Submission marked as $status."
                        )
                    }
                    _uiState.value.inspectingHomeworkId?.let { inspectHomework(it) }
                }
            }
        }
    }

    fun postDailyDiary(topic: String, classwork: String, nextDayPrep: String) {
        val st = _uiState.value
        if (topic.isBlank() || classwork.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Topic and classwork details are required.") }
            return
        }
        val today = LocalDate.now().toString()
        viewModelScope.launch {
            when (val r = repo.postDiary(st.selectedClassId, st.selectedSectionId, st.selectedSubjectId, today, topic, classwork, nextDayPrep)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val rows = repo.fetchDiaryList()
                    _uiState.update { it.copy(dailyDiary = rows, actionMessage = "Daily diary published.") }
                }
            }
        }
    }

    fun staffCheckIn(mode: String) {
        viewModelScope.launch {
            when (val r = repo.staffCheckIn(mode)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data) }
                    val dashRes = repo.fetchDashboard()
                    if (dashRes is ApiResult.Success) {
                        _uiState.update { it.copy(dashboard = dashRes.data.first) }
                    }
                }
            }
        }
    }

    fun updateSyllabus(topicId: Int, pct: Int) {
        viewModelScope.launch {
            when (val r = repo.updateSyllabusPct(topicId, pct)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(syllabusTopics = repo.fetchSyllabus(it.selectedClassId), actionMessage = "Syllabus updated to $pct%.") }
            }
        }
    }

    fun saveLessonPlan(title: String, date: String, objectives: String) {
        val st = _uiState.value
        viewModelScope.launch {
            when (val r = repo.saveLessonPlan(st.selectedClassId, st.selectedSubjectId, title, date, objectives)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(lessonPlans = repo.fetchLessonPlans(), actionMessage = "Lesson plan saved.") }
            }
        }
    }

    fun applyLeave(fromDate: String, toDate: String, leaveType: String, reason: String) {
        viewModelScope.launch {
            when (val r = repo.applyLeave(fromDate, toDate, leaveType, reason)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val dashRes = repo.fetchDashboard()
                    _uiState.update {
                        it.copy(
                            leaves = (dashRes as? ApiResult.Success)?.data?.second ?: it.leaves,
                            actionMessage = "Leave application submitted to Principal."
                        )
                    }
                }
            }
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { cur ->
            cur.copy(notifications = cur.notifications.map { it.copy(isRead = true) })
        }
        viewModelScope.launch { repo.markNotificationRead(all = true) }
    }

    fun openChatGroup(groupId: Int) {
        _uiState.update { it.copy(activeChatGroupId = groupId) }
        chatPollJob?.cancel()
        chatPollJob = viewModelScope.launch {
            while (isActive && _uiState.value.activeChatGroupId == groupId) {
                val msgs = repo.fetchGroupMessages(groupId)
                _uiState.update { cur ->
                    if (cur.activeChatGroupId == groupId) cur.copy(chatMessages = msgs) else cur
                }
                delay(4000)
            }
        }
    }

    fun closeChatGroup() {
        chatPollJob?.cancel()
        _uiState.update { it.copy(activeChatGroupId = null) }
    }

    fun sendChatMessage(
        body: String,
        fileBytes: ByteArray? = null,
        fileName: String? = null,
        mimeType: String? = null
    ) {
        val gid = _uiState.value.activeChatGroupId ?: return
        if (body.isBlank() && (fileBytes == null || fileBytes.isEmpty())) return
        viewModelScope.launch {
            when (val r = repo.sendGroupMessage(gid, body.trim(), fileBytes, fileName, mimeType)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(chatMessages = repo.fetchGroupMessages(gid)) }
            }
        }
    }

    fun deleteChatMessage(msgId: Int) {
        val gid = _uiState.value.activeChatGroupId ?: return
        viewModelScope.launch {
            when (val r = repo.deleteGroupMessage(gid, msgId)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(chatMessages = repo.fetchGroupMessages(gid)) }
            }
        }
    }

    fun openDirectPeer(peerId: Int) {
        _uiState.update { it.copy(activeDirectPeerId = peerId) }
        chatPollJob?.cancel()
        chatPollJob = viewModelScope.launch {
            while (isActive && _uiState.value.activeDirectPeerId == peerId) {
                val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
                _uiState.update { cur ->
                    if (cur.activeDirectPeerId == peerId) cur.copy(directPeers = peers, directMessages = dms) else cur
                }
                delay(5000)
            }
        }
    }

    fun closeDirectPeer() {
        chatPollJob?.cancel()
        _uiState.update { it.copy(activeDirectPeerId = null) }
    }

    fun sendDirectMessage(body: String) {
        val pid = _uiState.value.activeDirectPeerId ?: return
        if (body.isBlank()) return
        viewModelScope.launch {
            when (val r = repo.sendDirectMessage(pid, body.trim())) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
                    _uiState.update { it.copy(directPeers = peers, directMessages = dms) }
                }
            }
        }
    }

    fun signOut(allDevices: Boolean = false) {
        chatPollJob?.cancel()
        viewModelScope.launch {
            repo.logout(allDevices)
            tokenStore.clearSession()
            _uiState.update { cur ->
                TeacherUiState(
                    darkTheme = tokenStore.isDarkTheme(),
                    branding = cur.branding,
                    session = SessionState(serverUrl = tokenStore.getServerUrl().ifBlank { DEFAULT_SERVER_URL })
                )
            }
        }
    }

    override fun onCleared() {
        chatPollJob?.cancel()
        faceEngine.destroy()
        super.onCleared()
    }

    private fun euclideanDistance(a: List<Double>, b: List<Double>): Double {
        if (a.size != 128 || b.size != 128) return Double.MAX_VALUE
        var sum = 0.0
        for (i in 0 until 128) {
            val d = a[i] - b[i]
            sum += d * d
        }
        return sqrt(sum)
    }

    companion object {
        const val DEFAULT_SERVER_URL = "https://schoolq-erp-api.onrender.com"
    }
}
