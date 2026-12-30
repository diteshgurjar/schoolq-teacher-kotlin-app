package com.educore.teacher.data

enum class LoginMode {
    WHATSAPP_OTP,
    PASSWORD
}

data class OtpDispatchResult(
    val channel: String,
    val maskedTarget: String,
    val maskedEmail: String,
    val emailFallbackAvailable: Boolean,
    val cooldownSeconds: Int,
    val message: String
)

data class OtpAuthUiState(
    val identifier: String = "",
    val step: Int = 1, // 1 = enter phone, 2 = enter OTP
    val channel: String = "whatsapp",
    val maskedTarget: String = "",
    val maskedEmail: String = "",
    val emailFallbackAvailable: Boolean = false,
    val cooldownSeconds: Int = 0,
    val isSending: Boolean = false,
    val isVerifying: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

data class ForgotPasswordUiState(
    val isOpen: Boolean = false,
    val step: Int = 1, // 1 = identifier, 2 = OTP, 3 = new password, 4 = success
    val identifier: String = "",
    val channel: String = "auto",
    val maskedTarget: String = "",
    val maskedEmail: String = "",
    val emailFallbackAvailable: Boolean = false,
    val cooldownSeconds: Int = 0,
    val otpCode: String = "",
    val isBusy: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

data class SchoolBrandingInfo(
    val schoolName: String = "School Faculty Portal",
    val tagline: String = "",
    val phone: String = "",
    val email: String = "",
    val logoUrl: String = ""
)

data class TimetableSlot(
    val id: Int = 0,
    val dayOfWeek: String = "Monday",
    val periodName: String,
    val timeRange: String,
    val classId: Int = 0,
    val sectionId: Int = 0,
    val subjectId: Int = 0,
    val className: String,
    val subjectName: String,
    val room: String = "",
    val isActiveNow: Boolean = false,
    val requiresFaceScan: Boolean = false,
    val isProxyDuty: Boolean = false
)

data class AssignedSubjectScope(
    val classId: Int,
    val sectionId: Int,
    val subjectId: Int,
    val className: String,
    val sectionName: String,
    val subjectName: String,
    val stream: String = ""
)

data class AttendanceClassScope(
    val classId: Int,
    val sectionId: Int,
    val className: String,
    val sectionName: String
)

data class FaceRosterResponse(
    val unchanged: Boolean = false,
    val rosterHash: String = "",
    val faces: List<FaceCandidate> = emptyList()
)

data class TeacherDashboardData(
    val assignedClassesCount: Int = 0,
    val attendanceClasses: List<AttendanceClassScope> = emptyList(),
    val staffPhotoUrl: String = "",
    val defaultClassId: Int = 0,
    val defaultSectionId: Int = 0,
    val pendingHomeworkReviews: Int = 0,
    val pendingMarksCount: Int = 0,
    val markedTodayCount: Int = 0,
    val averageAttendancePct: Int = 0,
    val primaryClassLabel: String = "",
    val checkInStatus: String = "not_checked_in",
    val checkInTime: String = "-",
    val checkOutTime: String = "-",
    val todayTimetable: List<TimetableSlot> = emptyList(),
    val fullWeekTimetable: List<TimetableSlot> = emptyList(),
    val assignedSubjects: List<AssignedSubjectScope> = emptyList(),
    val upcomingExams: List<ExamSummary> = emptyList()
)

data class StudentExamMarkRecord(
    val examName: String,
    val subjectName: String,
    val obtained: Int,
    val maxMarks: Int,
    val grade: String,
    val examDate: String
)

data class StudentAttendanceHistoryItem(
    val date: String,
    val status: String,
    val remarks: String = ""
)

data class ClassStudentRow(
    val id: Int,
    val rollNo: String,
    val admissionNo: String,
    val fullName: String,
    val status: String = "present",
    val attendancePct: Double = 0.0,
    val classId: Int = 0,
    val sectionId: Int = 0,
    val className: String = "",
    val sectionName: String = "",
    val photoUrl: String = "",
    val presentDays: Int = 0,
    val totalDays: Int = 0,
    val recentSubjectName: String = "Recent Score",
    val recentSubjectScore: String = "-",
    val guardianName: String = "",
    val guardianRelation: String = "Father",
    val guardianPhone: String = "",
    val address: String = "",
    val busRouteLabel: String = "",
    val hasFaceDescriptor: Boolean = false,
    val marksHistory: List<StudentExamMarkRecord> = emptyList(),
    val recentAttendance: List<StudentAttendanceHistoryItem> = emptyList()
)

data class FaceCandidate(
    val studentId: Int,
    val rollNo: String,
    val admissionNo: String,
    val fullName: String,
    val descriptor: List<Double>
)

data class SubjectUnitOption(
    val id: Int,
    val unitNo: String = "",
    val unitName: String
)

data class HomeworkItem(
    val id: Int,
    val classId: Int,
    val sectionId: Int,
    val subjectId: Int,
    val className: String,
    val sectionName: String,
    val subjectName: String,
    val title: String,
    val description: String,
    val dueDate: String,
    val totalSubmissions: Int,
    val pendingReview: Int,
    val totalStudents: Int = 0,
    val checkedCount: Int = 0,
    val unitName: String = ""
)

data class HomeworkSubmissionRow(
    val id: Int,
    val studentName: String,
    val rollNo: String,
    val submittedAt: String,
    val notes: String,
    val status: String,
    val marks: String,
    val feedback: String,
    val attachmentUrl: String,
    val studentPhotoUrl: String = "",
    val attachments: List<String> = emptyList()
)

data class NotSubmittedStudentRow(
    val studentId: Int,
    val studentName: String,
    val rollNo: String,
    val admissionNo: String,
    val photoUrl: String = ""
)

data class DailyDiaryRow(
    val id: Int,
    val className: String,
    val subjectName: String,
    val diaryDate: String,
    val topic: String,
    val classwork: String,
    val nextDayPrep: String = ""
)

data class ExamSummary(
    val id: Int,
    val name: String,
    val examType: String,
    val startDate: String,
    val isPublished: Boolean,
    val timeRange: String = "09:00 AM",
    val className: String = "Assigned Classes",
    val subjectName: String = "Assigned Subject",
    val maxMarks: Double = 100.0,
    val isConducted: Boolean = false,
    val assignedSubjectOnly: Boolean = true,
    val roomNo: String = "Exam Hall"
)

data class ExamScheduleRow(
    val id: Int,
    val examId: Int,
    val examName: String,
    val classId: Int,
    val sectionId: Int = 0,
    val subjectId: Int,
    val className: String,
    val sectionName: String = "",
    val subjectName: String,
    val examDate: String,
    val timeRange: String,
    val shiftName: String = "1st Shift",
    val roomNo: String,
    val maxMarks: Double,
    val status: String = "upcoming",
    val totalStudents: Int = 0,
    val enteredCount: Int = 0,
    val pendingCount: Int = 0,
    val approvalStatus: String = "pending",
    val isCompleted: Boolean = false,
    val canEnterMarks: Boolean = false
)

data class MarkEntryRow(
    val studentId: Int,
    val rollNo: String,
    val fullName: String,
    val maxMarks: Double,
    val obtainedMarks: String,
    val isAbsent: Boolean,
    val isExempted: Boolean = false,
    val grade: String,
    val remarks: String,
    val isDraft: Boolean = false,
    val approvalStatus: String = "draft"
)

data class SyllabusTopicRow(
    val id: Int,
    val className: String,
    val subjectName: String,
    val unitNo: String,
    val chapterName: String,
    val completionPct: Int,
    val status: String
)

data class LessonPlanRow(
    val id: Int,
    val className: String,
    val subjectName: String,
    val title: String,
    val lessonDate: String,
    val objectives: String,
    val status: String
)

data class StudyMaterialRow(
    val id: Int,
    val title: String,
    val subjectName: String,
    val className: String,
    val materialType: String,
    val fileUrl: String
)

data class SalarySlipRow(
    val id: Int,
    val monthLabel: String,
    val basicSalary: Double,
    val allowances: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double,
    val status: String,
    val paidDate: String = "",
    val paymentMode: String = "Bank Transfer"
)

data class LeaveRow(
    val id: Int,
    val leaveType: String,
    val fromDate: String,
    val toDate: String,
    val status: String,
    val reason: String,
    val reviewNotes: String = ""
)

data class ChatGroupRow(
    val id: Int,
    val name: String,
    val lastMessage: String,
    val unreadCount: Int,
    val dpPhotoUrl: String = "",
    val memberCount: Int = 0,
    val groupType: String = "class",
    val allowStudentReply: Boolean = true
)

data class ChatMessageRow(
    val id: Int,
    val senderName: String,
    val senderRole: String,
    val body: String,
    val createdAt: String,
    val isMine: Boolean = false,
    val senderPhotoUrl: String = "",
    val attachmentUrl: String = "",
    val attachmentFilename: String = "",
    val attachmentType: String = "none",
    val canDelete: Boolean = false,
    val isDeleted: Boolean = false,
    val isStaffVerified: Boolean = false
)

data class DirectPeerRow(
    val userId: Int,
    val fullName: String,
    val role: String,
    val photoUrl: String = "",
    val lastMessage: String = "",
    val lastAt: String = ""
)

data class DirectMessageRow(
    val id: Int,
    val senderId: Int,
    val receiverId: Int,
    val senderName: String,
    val body: String,
    val createdAt: String,
    val isMine: Boolean
)
