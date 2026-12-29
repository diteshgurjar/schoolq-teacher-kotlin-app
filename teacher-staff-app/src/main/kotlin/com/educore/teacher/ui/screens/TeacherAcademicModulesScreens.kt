package com.educore.teacher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.data.SalarySlipRow
import com.educore.teacher.ui.TeacherSubRoute
import com.educore.teacher.ui.TeacherTab
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruInitialsAvatar
import com.educore.teacher.ui.components.GuruPillBadge
import com.educore.teacher.ui.components.GuruSegmentedTabs
import com.educore.teacher.ui.components.GuruTopHeader
import com.educore.teacher.ui.theme.LocalGuruColors
import com.educore.ui.components.EmptyStateCard
import com.educore.ui.components.KeyValueRow
import com.educore.ui.screens.DeviceSessionsList
import java.time.LocalDate

@Composable
fun TeacherTimetableScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    var selectedDay by remember { mutableStateOf("Monday") }
    val allSlots = state.dashboard.fullWeekTimetable.ifEmpty { state.dashboard.todayTimetable }
    val daySlots = remember(allSlots, selectedDay) {
        val exact = allSlots.filter { it.dayOfWeek.equals(selectedDay, ignoreCase = true) }
        if (exact.isNotEmpty() || selectedDay != "Monday") exact else state.dashboard.todayTimetable
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Time Table",
            subtitle = state.session.user.fullName,
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(days) { day ->
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(day.take(3), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            if (daySlots.isEmpty()) {
                EmptyStateCard("No Periods on $selectedDay", "Your assigned timetable slots for $selectedDay are free.", Icons.Outlined.Schedule)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(daySlots, key = { "${it.id}-${it.periodName}-${it.timeRange}" }) { slot ->
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${slot.periodName} · ${slot.className}", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                GuruPillBadge(slot.timeRange, g.infoFg, g.infoBg)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${slot.subjectName}${if (slot.room.isNotBlank()) " · ${slot.room}" else ""}",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (slot.requiresFaceScan) {
                                    GuruPillBadge("Active · Face Scan Required", g.presentFg, g.presentBg)
                                }
                                if (slot.isProxyDuty) {
                                    GuruPillBadge("Substitute / Proxy Duty", g.warningFg, g.warningBg)
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(
                                    onClick = { vm.selectTab(TeacherTab.ATTENDANCE) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Outlined.Face, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Attendance", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherSalarySlipScreen(
    state: TeacherUiState,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    var selectedSlip by remember { mutableStateOf<SalarySlipRow?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Salary Slip",
            subtitle = "Self-Scoped Faculty Payroll",
            showBack = true,
            onBack = onBack
        )

        val canViewOwnSalary = state.session.user.role in setOf(
            "teacher", "principal", "vice_principal", "accountant", "librarian", "driver", "school_admin", "super_admin"
        ) || state.session.user.permissions.hasAny("salary.self", "salary.view")
        if (!canViewOwnSalary) {
            Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Salary Slips Restricted", "Salary slip access is not enabled for your account.", Icons.Outlined.Lock)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.salarySlips.isEmpty()) {
                item { EmptyStateCard("No Payslips Available", "Monthly salary slips will appear once payroll is processed.", Icons.AutoMirrored.Outlined.ReceiptLong) }
            } else {
                items(state.salarySlips, key = { it.id }) { slip ->
                    GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { selectedSlip = slip }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(slip.monthLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(slip.paymentMode, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            GuruPillBadge(
                                slip.status.replaceFirstChar { it.uppercase() },
                                if (slip.status.equals("paid", true)) g.presentFg else g.warningFg,
                                if (slip.status.equals("paid", true)) g.presentBg else g.warningBg
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = g.cardBorder)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Basic Pay", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Rs ${slip.basicSalary.toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Column {
                                Text("Allowances", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+Rs ${slip.allowances.toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = g.presentFg)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net Salary", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Rs ${slip.netSalary.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSlip?.let { slip ->
        ModalBottomSheet(onDismissRequest = { selectedSlip = null }) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Payslip · ${slip.monthLabel}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${state.session.user.fullName} (${state.session.user.employeeId})", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(color = g.cardBorder)
                KeyValueRow("Basic Salary", "Rs ${slip.basicSalary.toInt()}")
                KeyValueRow("HRA & Allowances", "Rs ${slip.allowances.toInt()}")
                KeyValueRow("PF & Deductions", "-Rs ${slip.deductions.toInt()}")
                KeyValueRow("Net Credited Pay", "Rs ${slip.netSalary.toInt()}")
                KeyValueRow("Payment Status", slip.status.uppercase())
                if (slip.paidDate.isNotBlank()) KeyValueRow("Paid On", slip.paidDate)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun TeacherHomeworkDiaryScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    var tabIdx by remember { mutableIntStateOf(0) } // 0=Homework, 1=Daily Diary
    var showCreateHw by remember { mutableStateOf(false) }
    var showCreateDiary by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Homework & Diary",
            subtitle = state.dashboard.primaryClassLabel.ifBlank { "Assigned Classes" },
            showBack = true,
            onBack = onBack,
            trailingContent = {
                TextButton(onClick = { if (tabIdx == 0) showCreateHw = true else showCreateDiary = true }) {
                    Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(if (tabIdx == 0) "Assign" else "Diary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        )

        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GuruSegmentedTabs(tabs = listOf("Homework", "Daily Diary"), selectedIndex = tabIdx, onSelect = { tabIdx = it })

            if (tabIdx == 0) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.homeworks, key = { it.id }) { hw ->
                        GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.inspectHomework(hw.id) }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(hw.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                GuruPillBadge(
                                    "${hw.pendingReview} pending",
                                    if (hw.pendingReview > 0) g.warningFg else g.presentFg,
                                    if (hw.pendingReview > 0) g.warningBg else g.presentBg
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text("${hw.className}-${hw.sectionName} · ${hw.subjectName} · Due ${hw.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(hw.description, fontSize = 12.5.sp)
                        }
                    }
                    if (state.inspectingHomeworkId != null && state.selectedHwSubmissions.isNotEmpty()) {
                        item { Text("Student Submissions", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                        items(state.selectedHwSubmissions, key = { it.id }) { sub ->
                            GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                Text("Roll ${sub.rollNo} · ${sub.studentName} (${sub.status})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(sub.notes.ifBlank { sub.submittedAt }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { vm.reviewSubmission(sub.id, "checked", "10", "Well done") }) { Text("Approve (10/10)") }
                                    TextButton(onClick = { vm.reviewSubmission(sub.id, "resubmit", "0", "Please revise") }) { Text("Resubmit", color = g.warningFg) }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.dailyDiary, key = { it.id }) { d ->
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(d.topic, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                GuruPillBadge(d.diaryDate, g.infoFg, g.infoBg)
                            }
                            Text("${d.className} · ${d.subjectName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text("Classwork: ${d.classwork}", fontSize = 12.5.sp)
                            if (d.nextDayPrep.isNotBlank()) Text("Next Prep: ${d.nextDayPrep}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showCreateHw) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var due by remember { mutableStateOf(LocalDate.now().plusDays(2).toString()) }
        AlertDialog(
            onDismissRequest = { showCreateHw = false },
            title = { Text("Assign New Homework", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Instructions") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Due Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { vm.createHomework(title, desc, due); showCreateHw = false }, enabled = title.isNotBlank()) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showCreateHw = false }) { Text("Cancel") } }
        )
    }

    if (showCreateDiary) {
        var topic by remember { mutableStateOf("") }
        var work by remember { mutableStateOf("") }
        var prep by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDiary = false },
            title = { Text("Post Daily Class Diary", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic Taught *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = work, onValueChange = { work = it }, label = { Text("Classwork Summary *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prep, onValueChange = { prep = it }, label = { Text("Next Day Prep") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { vm.postDailyDiary(topic, work, prep); showCreateDiary = false }, enabled = topic.isNotBlank() && work.isNotBlank()) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showCreateDiary = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun TeacherSyllabusLessonsScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    var tabIdx by remember { mutableIntStateOf(initialTab) }
    var showAddLesson by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Syllabus & Lesson Plans",
            showBack = true,
            onBack = onBack,
            trailingContent = {
                if (tabIdx == 1) {
                    TextButton(onClick = { showAddLesson = true }) {
                        Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Plan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        )

        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GuruSegmentedTabs(tabs = listOf("Syllabus Tracker", "Lesson Plans"), selectedIndex = tabIdx, onSelect = { tabIdx = it })

            if (tabIdx == 0) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.syllabusTopics, key = { it.id }) { t ->
                        var sliderVal by remember(t.completionPct) { mutableFloatStateOf(t.completionPct.toFloat()) }
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${t.unitNo}: ${t.chapterName}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                                GuruPillBadge("${sliderVal.toInt()}%", if (sliderVal >= 100f) g.presentFg else g.infoFg, if (sliderVal >= 100f) g.presentBg else g.infoBg)
                            }
                            Text("${t.className} · ${t.subjectName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Slider(value = sliderVal, onValueChange = { sliderVal = it }, valueRange = 0f..100f)
                            Button(onClick = { vm.updateSyllabus(t.id, sliderVal.toInt()) }) { Text("Save Progress") }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.lessonPlans, key = { it.id }) { lp ->
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lp.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                GuruPillBadge(lp.lessonDate, g.infoFg, g.infoBg)
                            }
                            Text("${lp.className} · ${lp.subjectName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(lp.objectives, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    }

    if (showAddLesson) {
        var title by remember { mutableStateOf("") }
        var obj by remember { mutableStateOf("") }
        var dt by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
        AlertDialog(
            onDismissRequest = { showAddLesson = false },
            title = { Text("Add Lesson Plan", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Topic Title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dt, onValueChange = { dt = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = obj, onValueChange = { obj = it }, label = { Text("Learning Objectives") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { vm.saveLessonPlan(title, dt, obj); showAddLesson = false }, enabled = title.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddLesson = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun TeacherLeaveScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    var fromDt by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var toDt by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var leaveType by remember { mutableStateOf("Casual Leave") }
    var reason by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(title = "Staff Leave", subtitle = "Apply & Track Approvals", showBack = true, onBack = onBack)

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Apply Leave Request", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Casual Leave", "Medical Leave", "Duty Leave")) { type ->
                            FilterChip(selected = leaveType == type, onClick = { leaveType = type }, label = { Text(type, fontSize = 11.5.sp) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fromDt, onValueChange = { fromDt = it }, label = { Text("From") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = toDt, onValueChange = { toDt = it }, label = { Text("To") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason *") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { vm.applyLeave(fromDt, toDt, leaveType, reason); reason = "" },
                        enabled = reason.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                    ) { Text("Submit Leave Request", fontWeight = FontWeight.Bold) }
                }
            }

            item { Text("Recent Applications (${state.leaves.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            items(state.leaves, key = { it.id }) { lv ->
                GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(lv.leaveType, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        GuruPillBadge(
                            lv.status.replaceFirstChar { it.uppercase() },
                            if (lv.status == "approved") g.presentFg else if (lv.status == "rejected") g.absentFg else g.warningFg,
                            if (lv.status == "approved") g.presentBg else if (lv.status == "rejected") g.absentBg else g.warningBg
                        )
                    }
                    Text("${lv.fromDate} -> ${lv.toDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (lv.reason.isNotBlank()) Text(lv.reason, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun TeacherChatScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val activeGid = state.activeChatGroupId
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = if (activeGid == null) "Class & Staff Chat" else (state.chatGroups.firstOrNull { it.id == activeGid }?.name ?: "Group Chat"),
            showBack = true,
            onBack = { if (activeGid != null) vm.closeChatGroup() else onBack() }
        )

        if (activeGid == null) {
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.chatGroups.isEmpty()) {
                    item { EmptyStateCard("No Chat Groups", "Class & Faculty groups appear here once configured.") }
                } else {
                    items(state.chatGroups, key = { it.id }) { grp ->
                        GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.openChatGroup(grp.id) }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(grp.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                if (grp.unreadCount > 0) GuruPillBadge("${grp.unreadCount} new", g.infoFg, g.infoBg)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(grp.lastMessage, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            var msgText by remember { mutableStateOf("") }
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.chatMessages, key = { it.id }) { m ->
                        GuruCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 12.dp,
                            containerColor = if (m.isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                val senderLabel = if (m.isMine) "You (${m.senderRole.ifBlank { "Faculty" }})" else "${m.senderName} (${m.senderRole})"
                                Text(senderLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(m.createdAt, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(m.body, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        placeholder = { Text("Type message...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { vm.sendChatMessage(msgText); msgText = "" },
                        modifier = Modifier.size(46.dp).background(g.headerGradientEnd, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherNotificationsScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Notifications & Notices",
            subtitle = "${state.notifications.count { !it.isRead }} unread alerts",
            showBack = true,
            onBack = onBack,
            trailingContent = {
                if (state.notifications.any { !it.isRead }) {
                    TextButton(onClick = vm::markAllNotificationsRead) {
                        Icon(Icons.Outlined.DoneAll, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mark Read", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        )

        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.notifications.isEmpty()) {
                item { EmptyStateCard("All Caught Up", "No unread notifications at the moment.") }
            } else {
                items(state.notifications, key = { it.id }) { n ->
                    GuruCard(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                            GuruPillBadge(if (n.isRead) "Read" else "New", if (n.isRead) MaterialTheme.colorScheme.onSurfaceVariant else g.infoFg, if (n.isRead) g.mutedTileBg else g.infoBg)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(n.body, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(n.createdAt, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherSessionsScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(title = "Active Sessions", showBack = true, onBack = onBack)
        Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            DeviceSessionsList(state.sessions, onRevoke = {}, onLogoutAll = { vm.signOut(true) })
        }
    }
}

@Composable
fun TeacherProfileScreen(
    state: TeacherUiState,
    vm: TeacherViewModel
) {
    val g = LocalGuruColors.current
    val u = state.session.user
    val dash = state.dashboard
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Faculty Profile",
            subtitle = state.session.school.name
        )

        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GuruInitialsAvatar(
                            name = u.fullName.ifBlank { "Faculty Member" },
                            size = 60.dp,
                            photoUrl = state.dashboard.staffPhotoUrl.ifBlank { u.avatarUrl }
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.fullName.ifBlank { "Faculty Member" }, fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                            Text(u.roleLabel.ifBlank { u.designation }, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (u.employeeId.isNotBlank()) {
                                Text("Employee ID: ${u.employeeId}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = g.cardBorder)
                    KeyValueRow("Department", u.department.ifBlank { "Academics" })
                    KeyValueRow("Staff Check-In", "${dash.checkInTime} (${dash.checkInStatus})")
                    if (u.phone.isNotBlank()) KeyValueRow("Mobile", u.phone)
                    if (u.email.isNotBlank()) KeyValueRow("Email", u.email)
                }
            }

            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Dark Theme", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                Text("Switch light or dark workspace appearance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(checked = state.darkTheme, onCheckedChange = { vm.toggleDarkTheme() })
                    }
                }
            }

            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Text("More Modules", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    ProfileMenuRow(Icons.Outlined.Schedule, "Time Table", "Full weekly schedule & proxy duties") { vm.openSubRoute(TeacherSubRoute.TIMETABLE) }
                    ProfileMenuRow(Icons.AutoMirrored.Outlined.MenuBook, "Syllabus & Lesson Plans", "Track unit progress & lesson plans") { vm.openSubRoute(TeacherSubRoute.SYLLABUS) }
                    ProfileMenuRow(Icons.AutoMirrored.Outlined.ReceiptLong, "Salary Slips", "Monthly payroll statements") { vm.openSubRoute(TeacherSubRoute.SALARY) }
                    ProfileMenuRow(Icons.Outlined.EventAvailable, "Leave Applications", "Apply leave & view approvals") { vm.openSubRoute(TeacherSubRoute.LEAVE) }
                    ProfileMenuRow(Icons.Outlined.Forum, "Class & Staff Chat", "Faculty & class messaging") { vm.openSubRoute(TeacherSubRoute.CHAT) }
                    ProfileMenuRow(Icons.Outlined.Devices, "Active Device Sessions", "Manage signed-in tokens") { vm.openSubRoute(TeacherSubRoute.SESSIONS) }
                }
            }

            item {
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = g.absentFg)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showLogoutDialog) {
        val schoolTitle = state.session.school.name.ifBlank { state.branding.schoolName.ifBlank { "School Teacher App" } }
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out?", fontWeight = FontWeight.Bold) },
            text = { Text("Sign out of $schoolTitle on this device?") },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false; vm.signOut(false) }, colors = ButtonDefaults.buttonColors(containerColor = g.absentFg)) {
                    Text("Sign Out")
                }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ProfileMenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
