package com.educore.teacher.data

import com.educore.core.model.ClassOption
import com.educore.core.model.DeviceSessionInfo
import com.educore.core.model.NoticeItem
import com.educore.core.model.NotificationItem
import com.educore.core.model.SectionOption
import com.educore.core.model.SessionState
import com.educore.core.model.SubjectOption
import com.educore.core.network.ApiClient
import com.educore.core.network.ApiResult
import com.educore.core.security.optArr
import com.educore.core.security.optBoolSafe
import com.educore.core.security.optDbl
import com.educore.core.security.optIntSafe
import com.educore.core.security.optStr
import org.json.JSONArray
import org.json.JSONObject
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

class TeacherRepository(private val api: ApiClient) {

    suspend fun fetchBranding(serverUrl: String): SchoolBrandingInfo {
        val res = api.publicGet(serverUrl, "auth.php?action=branding")
        if (res !is ApiResult.Success) return SchoolBrandingInfo()
        val s = res.data.optJSONObject("school") ?: JSONObject()
        return SchoolBrandingInfo(
            schoolName = s.optStr("name", "School Faculty Portal").ifBlank { "School Faculty Portal" },
            tagline = s.optStr("tagline"),
            phone = s.optStr("phone"),
            email = s.optStr("email"),
            logoUrl = s.optStr("logo_url")
        )
    }

    suspend fun sendLoginOtp(serverUrl: String, identifier: String, channel: String = "whatsapp"): ApiResult<OtpDispatchResult> {
        val p = JSONObject()
            .put("identifier", identifier.trim())
            .put("portal", "staff")
            .put("channel", channel)
        return when (val r = api.publicPost(serverUrl, "auth.php?action=send_login_otp", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(
                OtpDispatchResult(
                    channel = r.data.optStr("channel", channel),
                    maskedTarget = r.data.optStr("masked_target", identifier.trim()),
                    maskedEmail = r.data.optStr("masked_email"),
                    emailFallbackAvailable = r.data.optBoolSafe("email_fallback_available"),
                    cooldownSeconds = r.data.optIntSafe("cooldown", 45),
                    message = r.data.optStr("message", "OTP dispatched.")
                )
            )
        }
    }

    suspend fun verifyLoginOtp(serverUrl: String, identifier: String, otp: String): ApiResult<SessionState> =
        api.verifyLoginOtp(serverUrl, identifier, otp, portal = "staff")

    suspend fun sendForgotOtp(serverUrl: String, identifier: String, channel: String = "auto"): ApiResult<OtpDispatchResult> {
        val p = JSONObject()
            .put("identifier", identifier.trim())
            .put("portal", "staff")
            .put("channel", channel)
        return when (val r = api.publicPost(serverUrl, "auth.php?action=forgot_otp", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(
                OtpDispatchResult(
                    channel = r.data.optStr("channel", channel),
                    maskedTarget = r.data.optStr("masked_target", identifier.trim()),
                    maskedEmail = r.data.optStr("masked_email"),
                    emailFallbackAvailable = r.data.optBoolSafe("email_fallback_available"),
                    cooldownSeconds = r.data.optIntSafe("cooldown", 45),
                    message = r.data.optStr("message", "Verification OTP sent if your account exists.")
                )
            )
        }
    }

    suspend fun verifyResetOtp(serverUrl: String, identifier: String, otp: String): ApiResult<String> {
        val p = JSONObject()
            .put("identifier", identifier.trim())
            .put("portal", "staff")
            .put("otp", otp.trim())
        return when (val r = api.publicPost(serverUrl, "auth.php?action=verify_reset_otp", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "OTP verified."))
        }
    }

    suspend fun resetPasswordWithOtp(
        serverUrl: String,
        identifier: String,
        otp: String,
        newPassword: String,
        confirmPassword: String
    ): ApiResult<String> {
        val p = JSONObject()
            .put("identifier", identifier.trim())
            .put("portal", "staff")
            .put("otp", otp.trim())
            .put("new_password", newPassword)
            .put("confirm_password", confirmPassword)
        return when (val r = api.publicPost(serverUrl, "auth.php?action=reset_with_otp", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Password updated successfully."))
        }
    }

    suspend fun fetchMeta(): Triple<List<ClassOption>, List<SectionOption>, List<SubjectOption>> {
        val boot = api.getJson("common.php?action=bootstrap")
        val classes = mutableListOf<ClassOption>()
        val sections = mutableListOf<SectionOption>()
        val subjects = mutableListOf<SubjectOption>()
        if (boot is ApiResult.Success) {
            val cArr = boot.data.optArr("classes")
            for (i in 0 until cArr.length()) {
                val o = cArr.optJSONObject(i) ?: continue
                classes.add(ClassOption(o.optIntSafe("id"), o.optStr("name"), o.optStr("stream")))
            }
            val secArr = boot.data.optArr("sections")
            for (i in 0 until secArr.length()) {
                val o = secArr.optJSONObject(i) ?: continue
                sections.add(SectionOption(o.optIntSafe("id"), o.optIntSafe("class_id"), o.optStr("name"), o.optStr("class_name")))
            }
            val subArr = boot.data.optArr("subjects")
            for (i in 0 until subArr.length()) {
                val o = subArr.optJSONObject(i) ?: continue
                subjects.add(SubjectOption(o.optIntSafe("id"), o.optStr("name"), o.optStr("code")))
            }
        }
        return Triple(classes, sections, subjects)
    }

    private fun parseTimetableSlot(t: JSONObject, fallbackDay: String, idx: Int): TimetableSlot {
        val timeRange = listOf(t.optStr("start_time"), t.optStr("end_time"))
            .filter { it.isNotBlank() }
            .joinToString(" - ")
            .ifBlank { t.optStr("time_range") }
        val classLabel = listOf(t.optStr("class_name"), t.optStr("section_name"))
            .filter { it.isNotBlank() }
            .joinToString("-")
        return TimetableSlot(
            id = t.optIntSafe("id", idx + 1),
            dayOfWeek = t.optStr("day_of_week", fallbackDay),
            periodName = t.optStr("period_name", "Period ${t.optIntSafe("period_no", idx + 1)}"),
            timeRange = timeRange,
            classId = t.optIntSafe("class_id"),
            sectionId = t.optIntSafe("section_id"),
            subjectId = t.optIntSafe("subject_id"),
            className = classLabel,
            subjectName = t.optStr("subject_name"),
            room = t.optStr("room_no"),
            isActiveNow = t.optBoolSafe("is_active"),
            requiresFaceScan = t.optBoolSafe("requires_face_scan", t.optBoolSafe("is_active")),
            isProxyDuty = t.optBoolSafe("is_proxy_duty")
        )
    }

    suspend fun fetchDashboard(): ApiResult<Pair<TeacherDashboardData, List<LeaveRow>>> =
        when (val res = api.getJson("teacher.php?action=dashboard")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val d = res.data
                val todayDay = d.optStr("today_day", "Monday")
                val todayArr = d.optArr("today_timetable").let { if (it.length() > 0) it else d.optArr("timetable") }
                val todaySlots = List(todayArr.length()) { i ->
                    parseTimetableSlot(todayArr.optJSONObject(i) ?: JSONObject(), todayDay, i)
                }
                val weekArr = d.optArr("full_week_timetable")
                val weekSlots = if (weekArr.length() > 0) {
                    List(weekArr.length()) { i ->
                        parseTimetableSlot(weekArr.optJSONObject(i) ?: JSONObject(), todayDay, i)
                    }
                } else todaySlots

                val assignSubArr = d.optArr("assigned_subjects")
                val assignedSubs = buildList {
                    for (i in 0 until assignSubArr.length()) {
                        val o = assignSubArr.optJSONObject(i) ?: continue
                        add(
                            AssignedSubjectScope(
                                classId = o.optIntSafe("class_id"),
                                sectionId = o.optIntSafe("section_id"),
                                subjectId = o.optIntSafe("subject_id"),
                                className = o.optStr("class_name"),
                                sectionName = o.optStr("section_name"),
                                subjectName = o.optStr("subject_name"),
                                stream = o.optStr("stream")
                            )
                        )
                    }
                }

                val exArr = d.optArr("upcoming_exams")
                val exams = buildList {
                    for (i in 0 until exArr.length()) {
                        val e = exArr.optJSONObject(i) ?: continue
                        add(
                            ExamSummary(
                                id = e.optIntSafe("id"),
                                name = e.optStr("name"),
                                examType = e.optStr("exam_type"),
                                startDate = e.optStr("start_date"),
                                isPublished = e.optBoolSafe("is_published"),
                                timeRange = e.optStr("time_range", "09:00 AM"),
                                className = e.optStr("class_name", "All Assigned Classes"),
                                subjectName = e.optStr("subject_name", "Assigned Subject"),
                                maxMarks = e.optDbl("max_marks", 100.0),
                                isConducted = e.optBoolSafe("is_conducted") || e.optBoolSafe("is_published"),
                                assignedSubjectOnly = assignedSubs.isNotEmpty(),
                                roomNo = e.optStr("room_no", "Exam Hall")
                            )
                        )
                    }
                }
                val leavesArr = d.optArr("recent_leaves")
                val leaves = buildList {
                    for (i in 0 until leavesArr.length()) {
                        val l = leavesArr.optJSONObject(i) ?: continue
                        add(
                            LeaveRow(
                                id = l.optIntSafe("id"),
                                leaveType = l.optStr("leave_type", "Casual Leave"),
                                fromDate = l.optStr("from_date"),
                                toDate = l.optStr("to_date"),
                                status = l.optStr("status", "pending"),
                                reason = l.optStr("reason"),
                                reviewNotes = l.optStr("review_notes")
                            )
                        )
                    }
                }
                val assignedClasses = d.optArr("assigned_classes")
                val attClassesArr = d.optArr("attendance_classes")
                val attendanceClasses = List(attClassesArr.length()) { i ->
                    val ac = attClassesArr.optJSONObject(i) ?: JSONObject()
                    AttendanceClassScope(
                        classId = ac.optIntSafe("class_id"),
                        sectionId = ac.optIntSafe("section_id"),
                        className = ac.optStr("class_name"),
                        sectionName = ac.optStr("section_name")
                    )
                }.filter { it.classId > 0 && it.sectionId > 0 }
                val att = d.optJSONObject("self_attendance") ?: JSONObject()
                val firstAttObj = if (attClassesArr.length() > 0) attClassesArr.optJSONObject(0) else null
                val firstClassObj = firstAttObj ?: (if (assignedClasses.length() > 0) assignedClasses.optJSONObject(0) else null)
                val firstClass = if (firstClassObj != null) {
                    "${firstClassObj.optStr("class_name")}-${firstClassObj.optStr("section_name")}".trim('-')
                } else {
                    assignedSubs.firstOrNull()?.let { "${it.className}-${it.sectionName}".trim('-') }.orEmpty()
                }
                val defCid = firstClassObj?.optIntSafe("class_id") ?: (assignedSubs.firstOrNull()?.classId ?: 0)
                val defSecId = firstClassObj?.optIntSafe("section_id") ?: (assignedSubs.firstOrNull()?.sectionId ?: 0)

                ApiResult.Success(
                    TeacherDashboardData(
                        assignedClassesCount = d.optIntSafe("assigned_classes_count", assignedClasses.length()),
                        attendanceClasses = attendanceClasses,
                        staffPhotoUrl = d.optJSONObject("staff")?.optStr("photo_url").orEmpty(),
                        defaultClassId = defCid,
                        defaultSectionId = defSecId,
                        pendingHomeworkReviews = d.optIntSafe("pending_hw_reviews", d.optIntSafe("pending_homework_reviews")),
                        pendingMarksCount = d.optIntSafe("pending_marks_count"),
                        markedTodayCount = d.optIntSafe("students_marked_today"),
                        averageAttendancePct = d.optIntSafe("avg_attendance_pct"),
                        primaryClassLabel = firstClass,
                        checkInStatus = att.optStr("status", "not_checked_in"),
                        checkInTime = att.optStr("check_in_time", "-"),
                        checkOutTime = att.optStr("check_out_time", "-"),
                        todayTimetable = todaySlots,
                        fullWeekTimetable = weekSlots,
                        assignedSubjects = assignedSubs,
                        upcomingExams = exams
                    ) to leaves
                )
            }
        }

    suspend fun fetchNotices(): List<NoticeItem> {
        val r = api.getJson("common.php?action=notices")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("notices")
        return List(arr.length()) { i ->
            val n = arr.optJSONObject(i) ?: JSONObject()
            NoticeItem(
                id = n.optIntSafe("id"),
                title = n.optStr("title"),
                body = n.optStr("content", n.optStr("body")),
                audience = n.optStr("target_audience"),
                publishAt = n.optStr("publish_at"),
                attachmentUrl = n.optStr("attachment_url")
            )
        }
    }

    suspend fun fetchNotifications(): List<NotificationItem> {
        val r = api.getJson("common.php?action=notifications")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("items").let { if (it.length() > 0) it else r.data.optArr("notifications") }
        return List(arr.length()) { i ->
            val n = arr.optJSONObject(i) ?: JSONObject()
            NotificationItem(
                id = n.optIntSafe("id"),
                title = n.optStr("title"),
                body = n.optStr("body"),
                category = n.optStr("type", "general"),
                isRead = n.optBoolSafe("is_read"),
                createdAt = n.optStr("created_at")
            )
        }
    }

    suspend fun markNotificationRead(notifId: Int = 0, all: Boolean = false) {
        if (all) {
            api.postJson("common.php?action=mark_all_read", JSONObject())
        } else if (notifId > 0) {
            api.postJson("common.php?action=mark_notif_read", JSONObject().put("id", notifId))
        }
    }

    suspend fun fetchClassStudents(classId: Int, sectionId: Int, date: String): ApiResult<List<ClassStudentRow>> =
        when (val res = api.getJson("teacher.php?action=class_students&class_id=$classId&section_id=$sectionId&date=$date")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val arr = res.data.optArr("students")
                ApiResult.Success(List(arr.length()) { i ->
                    val s = arr.optJSONObject(i) ?: JSONObject()
                    ClassStudentRow(
                        id = s.optIntSafe("id"),
                        rollNo = s.optStr("roll_no"),
                        admissionNo = s.optStr("admission_no"),
                        fullName = s.optStr("full_name"),
                        status = s.optStr("today_status", s.optStr("attendance_status", "present")).ifBlank { "present" },
                        attendancePct = s.optDbl("attendance_pct", 100.0),
                        classId = classId,
                        sectionId = sectionId,
                        className = s.optStr("class_name"),
                        sectionName = s.optStr("section_name"),
                        photoUrl = s.optStr("photo_url"),
                        presentDays = s.optIntSafe("present_days"),
                        totalDays = s.optIntSafe("total_days"),
                        guardianName = s.optStr("guardian_name", s.optStr("father_name")),
                        guardianPhone = s.optStr("guardian_phone", s.optStr("parent_phone", s.optStr("phone"))),
                        address = s.optStr("address"),
                        busRouteLabel = s.optStr("bus_route_label"),
                        hasFaceDescriptor = s.optBoolSafe("has_face_descriptor")
                    )
                })
            }
        }

    suspend fun fetchClassFaceRoster(classId: Int, sectionId: Int, sinceHash: String = ""): ApiResult<FaceRosterResponse> =
        when (val res = api.getJson("teacher.php?action=class_face_roster&class_id=$classId&section_id=$sectionId&since_hash=$sinceHash")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val unchanged = res.data.optBoolSafe("unchanged", false)
                val hash = res.data.optStr("roster_hash")
                val arr = res.data.optArr("faces")
                val out = buildList {
                    for (i in 0 until arr.length()) {
                        val f = arr.optJSONObject(i) ?: continue
                        val dArr = f.optJSONArray("descriptor") ?: continue
                        if (dArr.length() == 128) {
                            add(
                                FaceCandidate(
                                    studentId = f.optIntSafe("student_id"),
                                    rollNo = f.optStr("roll_no"),
                                    admissionNo = f.optStr("admission_no"),
                                    fullName = f.optStr("full_name"),
                                    descriptor = List(128) { k -> dArr.optDouble(k, 0.0) }
                                )
                            )
                        }
                    }
                }
                ApiResult.Success(FaceRosterResponse(unchanged = unchanged, rosterHash = hash, faces = out))
            }
        }

    suspend fun submitFaceAttendance(
        classId: Int,
        sectionId: Int,
        date: String,
        descriptor: List<Double>
    ): ApiResult<Pair<Int, String>> {
        val dArr = JSONArray().apply { descriptor.forEach { put(it) } }
        val payload = JSONObject()
            .put("class_id", classId)
            .put("section_id", sectionId)
            .put("date", date)
            .put("descriptor", dArr)
        return when (val r = api.postJson("teacher.php?action=mark_face_attendance", payload)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                val stu = r.data.optJSONObject("student") ?: JSONObject()
                val sid = stu.optIntSafe("student_id")
                val msg = r.data.optStr("message", "${stu.optStr("full_name")} marked Present via Face Scan.")
                ApiResult.Success(sid to msg)
            }
        }
    }

    suspend fun submitAttendance(classId: Int, sectionId: Int, date: String, rows: List<ClassStudentRow>, notifyAbsent: Boolean): ApiResult<String> {
        val arr = JSONArray()
        rows.forEach { r ->
            arr.put(JSONObject().put("student_id", r.id).put("status", r.status))
        }
        val payload = JSONObject()
            .put("class_id", classId)
            .put("section_id", sectionId)
            .put("date", date)
            .put("notify_absent", notifyAbsent)
            .put("records", arr)
        return when (val res = api.postJson("teacher.php?action=mark_attendance", payload)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(res.data.optStr("message", "Saved attendance for ${res.data.optIntSafe("marked_count")} students."))
        }
    }

    suspend fun requestAttendanceCorrection(studentId: Int, date: String, requestedStatus: String, reason: String): ApiResult<String> {
        val p = JSONObject()
            .put("student_id", studentId)
            .put("attendance_date", date)
            .put("requested_status", requestedStatus)
            .put("reason", reason)
        return when (val r = api.postJson("teacher.php?action=request_attendance_correction", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Correction submitted for Principal/Admin approval."))
        }
    }

    suspend fun fetchHomework(): ApiResult<List<HomeworkItem>> =
        when (val res = api.getJson("teacher.php?action=homework")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val arr = res.data.optArr("homework")
                ApiResult.Success(List(arr.length()) { i ->
                    val h = arr.optJSONObject(i) ?: JSONObject()
                    HomeworkItem(
                        id = h.optIntSafe("id"),
                        classId = h.optIntSafe("class_id"),
                        sectionId = h.optIntSafe("section_id"),
                        subjectId = h.optIntSafe("subject_id"),
                        className = h.optStr("class_name"),
                        sectionName = h.optStr("section_name"),
                        subjectName = h.optStr("subject_name"),
                        title = h.optStr("title"),
                        description = h.optStr("description"),
                        dueDate = h.optStr("due_date"),
                        totalSubmissions = h.optIntSafe("total_submissions"),
                        pendingReview = h.optIntSafe("pending_review"),
                        totalStudents = h.optIntSafe("total_students"),
                        checkedCount = h.optIntSafe("checked_count"),
                        unitName = h.optStr("unit_name")
                    )
                })
            }
        }

    suspend fun fetchSubjectUnits(classId: Int, subjectId: Int): List<SubjectUnitOption> {
        if (classId <= 0 || subjectId <= 0) return emptyList()
        val res = api.getJson("teacher.php?action=subject_units&class_id=$classId&subject_id=$subjectId")
        if (res !is ApiResult.Success) return emptyList()
        val arr = res.data.optArr("units")
        return List(arr.length()) { i ->
            val u = arr.optJSONObject(i) ?: JSONObject()
            SubjectUnitOption(
                id = u.optIntSafe("id"),
                unitNo = u.optStr("unit_no"),
                unitName = u.optStr("unit_name")
            )
        }.filter { it.unitName.isNotBlank() }
    }

    suspend fun createHomework(
        classId: Int,
        sectionId: Int,
        subjectId: Int,
        title: String,
        desc: String,
        dueDate: String,
        unitName: String = "",
        attachmentBytes: ByteArray? = null,
        attachmentName: String? = null
    ): ApiResult<Unit> {
        if (attachmentBytes != null && attachmentBytes.isNotEmpty()) {
            val fields = buildMap {
                put("class_id", classId.toString())
                put("section_id", sectionId.toString())
                put("subject_id", subjectId.toString())
                put("title", title)
                put("description", desc)
                put("due_date", dueDate)
                if (unitName.isNotBlank()) put("unit_name", unitName)
            }
            return when (val res = api.postMultipart("teacher.php?action=create_homework", fields, "attachment", attachmentName ?: "hw_photo.jpg", attachmentBytes, "image/jpeg")) {
                is ApiResult.Failure -> res
                is ApiResult.Success -> ApiResult.Success(Unit)
            }
        }
        val p = JSONObject()
            .put("class_id", classId)
            .put("section_id", sectionId)
            .put("subject_id", subjectId)
            .put("title", title)
            .put("description", desc)
            .put("due_date", dueDate)
        if (unitName.isNotBlank()) p.put("unit_name", unitName)
        return when (val res = api.postJson("teacher.php?action=create_homework", p)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchHomeworkSubmissions(hwId: Int): ApiResult<Pair<List<HomeworkSubmissionRow>, List<NotSubmittedStudentRow>>> =
        when (val res = api.getJson("teacher.php?action=homework_submissions&homework_id=$hwId")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val arr = res.data.optArr("submissions")
                val subs = List(arr.length()) { i ->
                    val s = arr.optJSONObject(i) ?: JSONObject()
                    val attArr = s.optJSONArray("attachments")
                    val atts = if (attArr != null) {
                        List(attArr.length()) { k -> attArr.optString(k, "") }
                            .filter { it.isNotBlank() && !it.equals("null", true) }
                    } else emptyList()
                    HomeworkSubmissionRow(
                        id = s.optIntSafe("id"),
                        studentName = s.optStr("student_name"),
                        rollNo = s.optStr("roll_no"),
                        submittedAt = s.optStr("submitted_at"),
                        notes = s.optStr("submission_text", s.optStr("notes")),
                        status = s.optStr("status"),
                        marks = s.optStr("marks"),
                        feedback = s.optStr("feedback"),
                        attachmentUrl = s.optStr("attachment_url"),
                        studentPhotoUrl = s.optStr("student_photo_url"),
                        attachments = atts
                    )
                }
                val nsArr = res.data.optArr("not_submitted")
                val notSubs = List(nsArr.length()) { i ->
                    val ns = nsArr.optJSONObject(i) ?: JSONObject()
                    NotSubmittedStudentRow(
                        studentId = ns.optIntSafe("student_id"),
                        studentName = ns.optStr("student_name"),
                        rollNo = ns.optStr("roll_no"),
                        admissionNo = ns.optStr("admission_no"),
                        photoUrl = ns.optStr("photo_url")
                    )
                }
                ApiResult.Success(subs to notSubs)
            }
        }

    suspend fun reviewSubmission(subId: Int, status: String, marks: String, feedback: String): ApiResult<Unit> {
        val p = JSONObject()
            .put("sub_id", subId)
            .put("status", status)
            .put("marks", marks)
            .put("feedback", feedback)
        return when (val res = api.postJson("teacher.php?action=review_homework", p)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchDiaryList(): List<DailyDiaryRow> {
        val res = api.getJson("teacher.php?action=diary_list")
        if (res !is ApiResult.Success) return emptyList()
        val arr = res.data.optArr("diary")
        return List(arr.length()) { i ->
            val d = arr.optJSONObject(i) ?: JSONObject()
            val cls = listOf(d.optStr("class_name"), d.optStr("section_name")).filter { it.isNotBlank() }.joinToString("-")
            DailyDiaryRow(
                id = d.optIntSafe("id"),
                className = cls.ifBlank { "Class" },
                subjectName = d.optStr("subject_name", "General"),
                diaryDate = d.optStr("diary_date"),
                topic = d.optStr("topic"),
                classwork = d.optStr("classwork"),
                nextDayPrep = d.optStr("next_day_prep")
            )
        }
    }

    suspend fun postDiary(classId: Int, sectionId: Int, subjectId: Int?, date: String, topic: String, classwork: String, nextDayPrep: String): ApiResult<Unit> {
        val p = JSONObject()
            .put("class_id", classId)
            .put("section_id", sectionId)
            .put("diary_date", date)
            .put("topic", topic)
            .put("classwork", classwork)
        if (subjectId != null && subjectId > 0) p.put("subject_id", subjectId)
        if (nextDayPrep.isNotBlank()) p.put("next_day_prep", nextDayPrep)
        return when (val res = api.postJson("teacher.php?action=post_diary", p)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun postBehaviour(studentId: Int, category: String, points: Int, title: String, remark: String): ApiResult<Unit> {
        val p = JSONObject()
            .put("student_id", studentId)
            .put("category", category)
            .put("points", points)
            .put("title", title)
            .put("remark", remark)
        return when (val res = api.postJson("teacher.php?action=post_behaviour", p)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchExamsAndSchedules(): Pair<List<ExamSummary>, List<ExamScheduleRow>> {
        val res = api.getJson("teacher.php?action=exam_marks")
        if (res !is ApiResult.Success) return emptyList<ExamSummary>() to emptyList()
        val arr = res.data.optArr("exams")
        val exams = List(arr.length()) { i ->
            val e = arr.optJSONObject(i) ?: JSONObject()
            ExamSummary(
                id = e.optIntSafe("id"),
                name = e.optStr("name"),
                examType = e.optStr("exam_type"),
                startDate = e.optStr("start_date"),
                isPublished = e.optBoolSafe("is_published"),
                timeRange = e.optStr("time_range", "09:00 AM"),
                className = e.optStr("class_name", "Assigned Classes"),
                subjectName = e.optStr("subject_name", "Assigned Subject"),
                maxMarks = e.optDbl("max_marks", 100.0),
                isConducted = e.optBoolSafe("is_conducted") || e.optBoolSafe("is_published"),
                roomNo = e.optStr("room_no", "Exam Hall")
            )
        }
        val scArr = res.data.optArr("schedules")
        val schedules = List(scArr.length()) { i ->
            val sc = scArr.optJSONObject(i) ?: JSONObject()
            ExamScheduleRow(
                id = sc.optIntSafe("id"),
                examId = sc.optIntSafe("exam_id"),
                examName = sc.optStr("exam_name"),
                classId = sc.optIntSafe("class_id"),
                sectionId = sc.optIntSafe("section_id"),
                subjectId = sc.optIntSafe("subject_id"),
                className = sc.optStr("class_name"),
                sectionName = sc.optStr("section_name"),
                subjectName = sc.optStr("subject_name"),
                examDate = sc.optStr("exam_date"),
                timeRange = sc.optStr("time_range", "09:00 AM"),
                shiftName = sc.optStr("shift_name", "1st Shift"),
                roomNo = sc.optStr("room_no"),
                maxMarks = sc.optDbl("max_marks", 100.0),
                status = sc.optStr("status", "upcoming"),
                totalStudents = sc.optIntSafe("total_students"),
                enteredCount = sc.optIntSafe("entered_count"),
                pendingCount = sc.optIntSafe("pending_count"),
                approvalStatus = sc.optStr("approval_status", "pending"),
                isCompleted = sc.optBoolSafe("is_completed"),
                canEnterMarks = sc.optBoolSafe("can_enter_marks", sc.optBoolSafe("is_completed"))
            )
        }
        return exams to schedules
    }

    suspend fun createTest(
        name: String,
        examType: String,
        startDate: String,
        classId: Int,
        subjectId: Int,
        maxMarks: Int = 50
    ): ApiResult<Unit> {
        val p = JSONObject()
            .put("name", name)
            .put("exam_type", examType)
            .put("start_date", startDate)
            .put("class_id", classId)
            .put("subject_id", subjectId)
            .put("max_marks", maxMarks)
        return when (val r = api.postJson("teacher.php?action=create_test", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchExamMarks(examId: Int, classId: Int, subjectId: Int): ApiResult<Pair<List<MarkEntryRow>, Boolean>> =
        when (val res = api.getJson("teacher.php?action=exam_marks&exam_id=$examId&class_id=$classId&subject_id=$subjectId")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val arr = res.data.optArr("marks")
                val locked = res.data.optBoolSafe("is_locked")
                val rows = List(arr.length()) { i ->
                    val m = arr.optJSONObject(i) ?: JSONObject()
                    MarkEntryRow(
                        studentId = m.optIntSafe("student_id"),
                        rollNo = m.optStr("roll_no"),
                        fullName = m.optStr("full_name"),
                        maxMarks = m.optDbl("max_marks", 100.0),
                        obtainedMarks = m.optStr("obtained_marks").let { raw ->
                            if (raw == "null" || (raw == "0.00" && (m.optBoolSafe("is_absent") || m.optBoolSafe("is_exempted")))) ""
                            else raw.removeSuffix(".00").removeSuffix(".0")
                        },
                        isAbsent = m.optBoolSafe("is_absent"),
                        isExempted = m.optBoolSafe("is_exempted"),
                        grade = m.optStr("grade"),
                        remarks = m.optStr("remarks"),
                        isDraft = m.optBoolSafe("is_draft"),
                        approvalStatus = m.optStr("approval_status", "draft")
                    )
                }
                ApiResult.Success(rows to locked)
            }
        }

    suspend fun saveMarks(examId: Int, classId: Int, subjectId: Int, rows: List<MarkEntryRow>, saveMode: String): ApiResult<String> {
        val arr = JSONArray()
        rows.forEach { m ->
            arr.put(
                JSONObject()
                    .put("student_id", m.studentId)
                    .put("max_marks", m.maxMarks)
                    .put("obtained_marks", if (m.isAbsent || m.isExempted) 0.0 else (m.obtainedMarks.toDoubleOrNull() ?: 0.0))
                    .put("is_absent", m.isAbsent)
                    .put("is_exempted", m.isExempted)
                    .put("remarks", m.remarks)
            )
        }
        val p = JSONObject()
            .put("exam_id", examId)
            .put("class_id", classId)
            .put("subject_id", subjectId)
            .put("save_mode", saveMode)
            .put("marks", arr)
        return when (val r = api.postJson("teacher.php?action=save_marks", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Marks saved."))
        }
    }

    suspend fun staffCheckIn(mode: String): ApiResult<String> =
        when (val r = api.postJson("teacher.php?action=staff_checkin", JSONObject().put("mode", mode))) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Attendance updated"))
        }

    suspend fun fetchSyllabus(classId: Int): List<SyllabusTopicRow> {
        val qs = if (classId > 0) "&class_id=$classId" else ""
        val r = api.getJson("teacher.php?action=syllabus_list$qs")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("topics")
        return List(arr.length()) { i ->
            val t = arr.optJSONObject(i) ?: JSONObject()
            SyllabusTopicRow(
                id = t.optIntSafe("id"),
                className = t.optStr("class_name"),
                subjectName = t.optStr("subject_name"),
                unitNo = t.optStr("unit_no"),
                chapterName = t.optStr("chapter_name"),
                completionPct = t.optIntSafe("completion_pct"),
                status = t.optStr("status")
            )
        }
    }

    suspend fun updateSyllabusPct(topicId: Int, pct: Int): ApiResult<Unit> =
        when (val r = api.postJson("teacher.php?action=update_syllabus", JSONObject().put("topic_id", topicId).put("completion_pct", pct))) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }

    suspend fun fetchLessonPlans(): List<LessonPlanRow> {
        val r = api.getJson("teacher.php?action=lesson_plans")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("lesson_plans")
        return List(arr.length()) { i ->
            val lp = arr.optJSONObject(i) ?: JSONObject()
            LessonPlanRow(
                id = lp.optIntSafe("id"),
                className = lp.optStr("class_name"),
                subjectName = lp.optStr("subject_name"),
                title = lp.optStr("title"),
                lessonDate = lp.optStr("lesson_date"),
                objectives = lp.optStr("objectives"),
                status = lp.optStr("status", "planned")
            )
        }
    }

    suspend fun saveLessonPlan(classId: Int, subjectId: Int, title: String, date: String, objectives: String): ApiResult<Unit> {
        val p = JSONObject()
            .put("class_id", classId)
            .put("subject_id", subjectId)
            .put("title", title)
            .put("lesson_date", date)
            .put("objectives", objectives)
        return when (val r = api.postJson("teacher.php?action=save_lesson_plan", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun applyLeave(fromDate: String, toDate: String, type: String, reason: String): ApiResult<Unit> {
        val p = JSONObject().put("from_date", fromDate).put("to_date", toDate).put("leave_type", type).put("reason", reason)
        return when (val r = api.postJson("teacher.php?action=apply_leave", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchSalarySlips(): List<SalarySlipRow> {
        val r = api.getJson("teacher.php?action=salary_slips")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("slips").let { if (it.length() > 0) it else r.data.optArr("salary_slips") }
        return List(arr.length()) { i ->
            val s = arr.optJSONObject(i) ?: JSONObject()
            val mNum = s.optIntSafe("salary_month", s.optIntSafe("month"))
            val yr = s.optIntSafe("salary_year", s.optIntSafe("year"))
            val monthText = if (mNum in 1..12) {
                "${Month.of(mNum).getDisplayName(TextStyle.FULL, Locale.ENGLISH)} $yr"
            } else {
                listOf(s.optStr("month"), s.optStr("year")).filter { it.isNotBlank() }.joinToString("/")
            }
            val net = s.optDbl("net_salary")
            val basic = s.optDbl("basic_salary")
            val allow = s.optDbl("allowances") + s.optDbl("hra") + s.optDbl("bonus")
            val ded = s.optDbl("deductions", s.optDbl("pf_deduction"))
            SalarySlipRow(
                id = s.optIntSafe("id"),
                monthLabel = monthText.ifBlank { "Payroll #${s.optStr("slip_no", s.optIntSafe("id").toString())}" },
                basicSalary = basic,
                allowances = allow,
                deductions = ded,
                netSalary = net,
                status = s.optStr("status", "paid"),
                paidDate = s.optStr("payment_date", s.optStr("paid_date", s.optStr("created_at"))),
                paymentMode = s.optStr("payment_mode", "Bank Transfer")
            )
        }
    }

    suspend fun fetchStudentDirectory(query: String = "", classId: Int = 0): ApiResult<List<ClassStudentRow>> {
        val encQ = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        val qs = "q=$encQ" + if (classId > 0) "&class_id=$classId" else ""
        return when (val r = api.getJson("teacher.php?action=student_search&$qs")) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                val arr = r.data.optArr("students")
                ApiResult.Success(List(arr.length()) { i ->
                    val s = arr.optJSONObject(i) ?: JSONObject()
                    ClassStudentRow(
                        id = s.optIntSafe("id"),
                        rollNo = s.optStr("roll_no"),
                        admissionNo = s.optStr("admission_no"),
                        fullName = s.optStr("full_name"),
                        attendancePct = s.optDbl("attendance_pct", 100.0),
                        classId = s.optIntSafe("class_id"),
                        sectionId = s.optIntSafe("section_id"),
                        className = s.optStr("class_name"),
                        sectionName = s.optStr("section_name"),
                        photoUrl = s.optStr("photo_url"),
                        presentDays = s.optIntSafe("present_days"),
                        totalDays = s.optIntSafe("total_days"),
                        guardianName = s.optStr("father_name"),
                        guardianPhone = s.optStr("parent_phone", s.optStr("phone")),
                        address = s.optStr("address")
                    )
                })
            }
        }
    }

    suspend fun fetchStudentProfile(studentId: Int): ApiResult<ClassStudentRow> =
        when (val r = api.getJson("teacher.php?action=student_profile&student_id=$studentId")) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                val s = r.data.optJSONObject("student") ?: JSONObject()
                val attArr = r.data.optArr("recent_attendance")
                val attLogs = List(attArr.length()) { i ->
                    val a = attArr.optJSONObject(i) ?: JSONObject()
                    StudentAttendanceHistoryItem(a.optStr("date"), a.optStr("status"), a.optStr("remarks"))
                }
                val marksArr = r.data.optArr("marks_history")
                val marksLogs = List(marksArr.length()) { i ->
                    val m = marksArr.optJSONObject(i) ?: JSONObject()
                    StudentExamMarkRecord(
                        examName = m.optStr("exam_name"),
                        subjectName = m.optStr("subject_name"),
                        obtained = m.optDbl("obtained").toInt(),
                        maxMarks = m.optDbl("max_marks", 100.0).toInt(),
                        grade = m.optStr("grade").ifBlank { if (m.optBoolSafe("is_absent")) "AB" else "-" },
                        examDate = m.optStr("exam_date")
                    )
                }
                val firstMark = marksLogs.firstOrNull()
                ApiResult.Success(
                    ClassStudentRow(
                        id = s.optIntSafe("id"),
                        rollNo = s.optStr("roll_no"),
                        admissionNo = s.optStr("admission_no"),
                        fullName = s.optStr("full_name"),
                        attendancePct = s.optDbl("attendance_pct", 100.0),
                        classId = s.optIntSafe("class_id"),
                        sectionId = s.optIntSafe("section_id"),
                        className = s.optStr("class_name"),
                        sectionName = s.optStr("section_name"),
                        photoUrl = s.optStr("photo_url"),
                        presentDays = s.optIntSafe("present_days"),
                        totalDays = s.optIntSafe("total_days"),
                        recentSubjectName = firstMark?.subjectName?.let { "Recent $it" } ?: "Recent Score",
                        recentSubjectScore = firstMark?.let { "${it.obtained}/${it.maxMarks}" } ?: "No Scores",
                        guardianName = s.optStr("father_name").ifBlank { s.optStr("guardian_name", s.optStr("mother_name")) },
                        guardianRelation = if (s.optStr("father_name").isNotBlank()) "Father" else if (s.optStr("mother_name").isNotBlank()) "Mother" else "Guardian",
                        guardianPhone = s.optStr("parent_phone", s.optStr("phone")),
                        address = s.optStr("address"),
                        busRouteLabel = s.optStr("bus_route_label"),
                        marksHistory = marksLogs,
                        recentAttendance = attLogs
                    )
                )
            }
        }

    suspend fun fetchChatGroups(): List<ChatGroupRow> {
        val r = api.getJson("chat.php?action=groups")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("groups")
        return List(arr.length()) { i ->
            val g = arr.optJSONObject(i) ?: JSONObject()
            ChatGroupRow(
                id = g.optIntSafe("id"),
                name = g.optStr("name"),
                lastMessage = g.optStr("last_preview", g.optStr("last_message")),
                unreadCount = g.optIntSafe("unread_count"),
                dpPhotoUrl = g.optStr("dp_photo_url"),
                memberCount = g.optIntSafe("member_count"),
                groupType = g.optStr("group_type", "class"),
                allowStudentReply = g.optIntSafe("allow_student_reply", 1) == 1
            )
        }
    }

    suspend fun fetchGroupMessages(groupId: Int): List<ChatMessageRow> {
        val r = api.getJson("chat.php?action=messages&group_id=$groupId")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("messages")
        return List(arr.length()) { i ->
            val m = arr.optJSONObject(i) ?: JSONObject()
            ChatMessageRow(
                id = m.optIntSafe("id"),
                senderName = m.optStr("sender_name"),
                senderRole = m.optStr("sender_role_label", m.optStr("sender_role")),
                body = m.optStr("message_text", m.optStr("body")),
                createdAt = m.optStr("created_at"),
                isMine = m.optBoolSafe("is_mine"),
                senderPhotoUrl = m.optStr("sender_photo_url"),
                attachmentUrl = m.optStr("attachment_url"),
                attachmentFilename = m.optStr("attachment_filename"),
                attachmentType = m.optStr("attachment_type", "none"),
                canDelete = m.optBoolSafe("can_delete"),
                isDeleted = m.optBoolSafe("is_deleted"),
                isStaffVerified = m.optBoolSafe("is_staff_verified")
            )
        }
    }

    suspend fun sendGroupMessage(
        groupId: Int,
        body: String,
        fileBytes: ByteArray? = null,
        fileName: String? = null,
        mimeType: String? = null
    ): ApiResult<Unit> {
        val res = if (fileBytes != null && fileBytes.isNotEmpty()) {
            api.postMultipart(
                "chat.php?action=send",
                mapOf("group_id" to groupId.toString(), "message_text" to body),
                "attachment",
                fileName ?: "attachment.jpg",
                fileBytes,
                mimeType ?: "image/jpeg"
            )
        } else {
            api.postJson("chat.php?action=send", JSONObject().put("group_id", groupId).put("message_text", body))
        }
        return when (res) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun deleteGroupMessage(groupId: Int, msgId: Int): ApiResult<Unit> {
        return when (val r = api.postJson("chat.php?action=delete", JSONObject().put("group_id", groupId).put("msg_id", msgId))) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchDirectMessages(currentUserId: Int, baseServerUrl: String): Pair<List<DirectPeerRow>, List<DirectMessageRow>> {
        val r = api.getJson("common.php?action=messages")
        if (r !is ApiResult.Success) return emptyList<DirectPeerRow>() to emptyList()
        val msgArr = r.data.optArr("messages")
        val msgs = List(msgArr.length()) { i ->
            val m = msgArr.optJSONObject(i) ?: JSONObject()
            val sid = m.optIntSafe("sender_id")
            DirectMessageRow(
                id = m.optIntSafe("id"),
                senderId = sid,
                receiverId = m.optIntSafe("receiver_id"),
                senderName = m.optStr("sender_name"),
                body = m.optStr("body"),
                createdAt = m.optStr("created_at"),
                isMine = sid == currentUserId
            )
        }.reversed()

        val recArr = r.data.optArr("recipients")
        val peers = List(recArr.length()) { i ->
            val p = recArr.optJSONObject(i) ?: JSONObject()
            val uid = p.optIntSafe("id")
            val rawPhoto = p.optStr("staff_photo").ifBlank { p.optStr("avatar") }
            val photoUrl = when {
                rawPhoto.startsWith("http", ignoreCase = true) -> rawPhoto
                rawPhoto.isNotBlank() && !rawPhoto.equals("null", true) -> "${baseServerUrl.trimEnd('/')}/${rawPhoto.trimStart('/')}"
                else -> ""
            }
            val lastMsg = msgs.lastOrNull { it.senderId == uid || it.receiverId == uid }
            DirectPeerRow(
                userId = uid,
                fullName = p.optStr("full_name"),
                role = p.optStr("role").replace('_', ' ').replaceFirstChar { it.uppercase() },
                photoUrl = photoUrl,
                lastMessage = lastMsg?.body.orEmpty(),
                lastAt = lastMsg?.createdAt.orEmpty()
            )
        }.sortedByDescending { it.lastAt }
        return peers to msgs
    }

    suspend fun sendDirectMessage(receiverId: Int, body: String): ApiResult<Unit> {
        val p = JSONObject().put("receiver_id", receiverId).put("subject", "Direct Message").put("body", body)
        return when (val r = api.postJson("common.php?action=send_message", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun fetchSessions(): List<DeviceSessionInfo> {
        val r = api.getJson("auth.php?action=sessions")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("sessions")
        return List(arr.length()) { i ->
            val s = arr.optJSONObject(i) ?: JSONObject()
            DeviceSessionInfo(s.optIntSafe("id"), s.optStr("app_client"), s.optStr("device_name"), s.optStr("device_platform"), s.optStr("ip_address"), s.optStr("last_used_at"), s.optStr("expires_at"))
        }
    }

    suspend fun logout(allDevices: Boolean) {
        api.postJson("auth.php?action=${if (allDevices) "logout_all" else "logout"}")
    }

    companion object {
        fun computeGradeLabel(obtained: Double, maxMarks: Double, isAbsent: Boolean): String {
            if (isAbsent) return "AB"
            val pct = if (maxMarks > 0.0) (obtained / maxMarks) * 100.0 else 0.0
            return when {
                pct >= 90.0 -> "A+"
                pct >= 80.0 -> "A"
                pct >= 70.0 -> "B+"
                pct >= 60.0 -> "B"
                pct >= 50.0 -> "C"
                pct >= 35.0 -> "D"
                else -> "E"
            }
        }
    }
}
