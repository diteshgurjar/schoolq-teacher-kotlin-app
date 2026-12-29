package com.educore.core.model

enum class AppClientId(val wireValue: String, val displayLabel: String) {
    ADMIN_APP("admin_app", "School Admin App"),
    TEACHER_APP("teacher_app", "Teacher & Staff App"),
    DRIVER_APP("driver_app", "Bus Driver App")
}

object AdminPolicy {
    const val IS_ACADEMIC_READ_ONLY = true
    const val WRITABLE_MODULE = "expenses"
    val READ_ONLY_MODULES = setOf(
        "students", "teachers", "staff", "attendance", "marks", "exams", "academics", "transport", "fees"
    )
}

data class PermissionSet(
    val permissions: Set<String> = emptySet(),
    val role: String = ""
) {
    fun has(key: String): Boolean {
        if (role == "super_admin") return true
        return permissions.contains(key) || permissions.contains("*")
    }

    fun hasAny(vararg keys: String): Boolean = keys.any { has(it) }
}

data class SchoolTenantInfo(
    val id: Int = 1,
    val name: String = "EduCore School",
    val tagline: String = "",
    val phone: String = "",
    val email: String = "",
    val logoUrl: String = ""
)

data class AcademicSessionInfo(
    val id: Int = 1,
    val name: String = "2025-26",
    val startDate: String = "",
    val endDate: String = "",
    val isActive: Boolean = true
)

data class UserProfile(
    val id: Int = 0,
    val schoolId: Int = 1,
    val username: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    val roleLabel: String = "",
    val avatarUrl: String = "",
    val isStaff: Boolean = true,
    val staffId: Int = 0,
    val employeeId: String = "",
    val designation: String = "",
    val department: String = "",
    val permissions: PermissionSet = PermissionSet()
)

data class SessionState(
    val isAuthenticated: Boolean = false,
    val isDemoMode: Boolean = false,
    val serverUrl: String = "",
    val user: UserProfile = UserProfile(),
    val school: SchoolTenantInfo = SchoolTenantInfo(),
    val activeSession: AcademicSessionInfo = AcademicSessionInfo(),
    val aiConfigured: Boolean = false,
    val fcmConfigured: Boolean = false
)

data class DeviceSessionInfo(
    val id: Int,
    val appClient: String,
    val deviceName: String,
    val devicePlatform: String,
    val ipAddress: String,
    val lastUsedAt: String,
    val expiresAt: String
)

data class ClassOption(val id: Int, val name: String, val stream: String = "")
data class SectionOption(val id: Int, val classId: Int, val name: String, val className: String = "")
data class SubjectOption(val id: Int, val name: String, val code: String = "")

data class NoticeItem(
    val id: Int,
    val title: String,
    val body: String,
    val audience: String,
    val publishAt: String,
    val attachmentUrl: String = ""
)

data class EventItem(
    val id: Int,
    val title: String,
    val description: String,
    val eventType: String,
    val eventDate: String,
    val venue: String = ""
)

data class NotificationItem(
    val id: Int,
    val title: String,
    val body: String,
    val category: String,
    val isRead: Boolean,
    val createdAt: String
)
