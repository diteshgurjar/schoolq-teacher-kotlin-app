package com.educore.teacher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.TeacherSubRoute
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruPillBadge
import com.educore.teacher.ui.components.GuruTopHeader
import com.educore.teacher.ui.theme.LocalGuruColors
import com.educore.ui.components.EmptyStateCard
import java.time.LocalDate

/**
 * Exam Marks Entry Screen (Matches Screenshot 3 + Adds Absent AB chip, validation, stats & Confirm Publish).
 */
@Composable
fun TeacherMarksEntryScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    if (!state.session.user.permissions.hasAny("exams.marks", "exams.create", "exams.manage", "exams.view")) {
        Column(Modifier.fillMaxSize()) {
            GuruTopHeader(title = "Exam Marks Entry", showBack = true, onBack = onBack)
            Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Exam Module Restricted", "Your staff role cannot access exam marks.", Icons.Outlined.Lock)
            }
        }
        return
    }

    val activeSchedule = state.examSchedules.firstOrNull { it.id == state.selectedMarksScheduleId }
    var showPublishConfirm by remember { mutableStateOf(false) }

    // Step 1: Show Assigned Subject Exams / Tests (Date + Name + Admin Completion Gate)
    if (activeSchedule == null) {
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            GuruTopHeader(
                title = "Exam Marks Entry",
                subtitle = "Assigned Subjects Only · Select Completed Exam",
                showBack = true,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.examSchedules.isEmpty()) {
                    item {
                        EmptyStateCard(
                            "No Assigned Exams Found",
                            "Exams for your assigned subjects will appear here once published by Admin.",
                            Icons.Outlined.CalendarToday
                        )
                    }
                } else {
                    items(state.examSchedules, key = { it.id }) { sc ->
                        val secTag = if (sc.sectionName.isNotBlank()) "-${sc.sectionName}" else ""
                        val canFill = sc.canEnterMarks || sc.isCompleted || sc.approvalStatus == "approved"
                        val isSubmitted = sc.approvalStatus == "submitted" || sc.approvalStatus == "approved"
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(sc.examName, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                GuruPillBadge(
                                    label = when {
                                        sc.approvalStatus == "approved" -> "Approved"
                                        isSubmitted -> "Submitted (${sc.enteredCount}/${sc.totalStudents})"
                                        canFill -> "Completed · Open"
                                        else -> "Pending Exam"
                                    },
                                    fgColor = if (canFill) g.presentFg else g.warningFg,
                                    bgColor = if (canFill) g.presentBg else g.warningBg
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${sc.className}$secTag · ${sc.subjectName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Date: ${sc.examDate} · ${sc.timeRange} · Max ${sc.maxMarks.toInt()}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            if (canFill) {
                                Button(
                                    onClick = { vm.loadScheduleForMarks(sc) },
                                    modifier = Modifier.fillMaxWidth().height(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                                ) {
                                    Text(
                                        text = when {
                                            sc.approvalStatus == "approved" -> "View Marks"
                                            isSubmitted -> "Edit / Update Marks"
                                            else -> "Fill Marks"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = g.infoBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.Schedule, null, tint = g.infoFg, modifier = Modifier.size(16.dp))
                                        Text(
                                            "Marks entry opens after Admin marks this subject exam Completed.",
                                            fontSize = 11.5.sp,
                                            color = g.infoFg,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Step 2: Marks Sheet for Selected Completed Exam + Assigned Subject
    val secTag = if (activeSchedule.sectionName.isNotBlank()) "-${activeSchedule.sectionName}" else ""
    val currentClassLabel = "${activeSchedule.className}$secTag"
    val currentSub = activeSchedule.subjectName

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = activeSchedule.examName,
            subtitle = "$currentClassLabel · $currentSub · ${activeSchedule.examDate}",
            showBack = true,
            onBack = vm::clearSelectedMarksSchedule,
            trailingContent = {
                TextButton(onClick = vm::clearSelectedMarksSchedule) {
                    Text("Change", color = androidx.compose.ui.graphics.Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Subject Marks Table Card
            GuruCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                val totalStu = state.marksRows.size
                val enteredStu = state.marksRows.count { it.isAbsent || it.isExempted || it.obtainedMarks.isNotBlank() }
                val pendingStu = (totalStu - enteredStu).coerceAtLeast(0)
                val filteredMarks = remember(state.marksRows, state.marksSearchQuery) {
                    val q = state.marksSearchQuery.trim()
                    if (q.isBlank()) state.marksRows
                    else state.marksRows.filter {
                        it.fullName.contains(q, ignoreCase = true) || it.rollNo.contains(q, ignoreCase = true)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$currentSub (Max ${activeSchedule.maxMarks.toInt()})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    GuruPillBadge(
                        if (state.marksLocked) "Approved · Locked" else "$enteredStu/$totalStu Entered ($pendingStu Pending)",
                        if (state.marksLocked) g.presentFg else g.warningFg,
                        if (state.marksLocked) g.presentBg else g.warningBg
                    )
                }

                OutlinedTextField(
                    value = state.marksSearchQuery,
                    onValueChange = vm::updateMarksSearch,
                    placeholder = { Text("Search student name or roll no...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )

                // Table Column Headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Roll", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
                    Text("Student", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("AB", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp), textAlign = TextAlign.Center)
                    Text("Marks", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(72.dp), textAlign = TextAlign.Center)
                }
                HorizontalDivider(color = g.cardBorder)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    items(filteredMarks, key = { it.studentId }) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m.rollNo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.fullName, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("Max ${m.maxMarks.toInt()} · Grade ${m.grade}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilterChip(
                                selected = m.isAbsent,
                                enabled = !state.marksLocked,
                                onClick = { vm.toggleMarkAbsent(m.studentId) },
                                label = { Text("AB", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            OutlinedTextField(
                                value = when {
                                    m.isAbsent -> "AB"
                                    m.isExempted -> "EX"
                                    else -> m.obtainedMarks
                                },
                                onValueChange = { vm.updateMarkValue(m.studentId, it) },
                                enabled = !m.isAbsent && !m.isExempted && !state.marksLocked,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                                modifier = Modifier.width(72.dp)
                            )
                        }
                        HorizontalDivider(color = g.cardBorder.copy(alpha = 0.5f))
                    }
                }
            }

            // Bottom Save Draft & Submit to Portal Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = vm::saveMarksDraftLocally,
                    enabled = !state.marksLocked && state.marksRows.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (state.hasUnsavedMarks) "Save Draft *" else "Save Draft", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { showPublishConfirm = true },
                    enabled = !state.marksLocked && state.marksRows.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                ) {
                    Text(if (state.marksLocked) "Approved & Locked" else "Submit to Portal", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPublishConfirm) {
        val enteredCount = state.marksRows.count { it.isAbsent || it.obtainedMarks.isNotBlank() }
        AlertDialog(
            onDismissRequest = { showPublishConfirm = false },
            title = { Text("Submit Marks to Portal?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Submitting $enteredCount/${state.marksRows.size} scores for $currentClassLabel ($currentSub) sends marks to Admin for result publishing.")
            },
            confirmButton = {
                Button(onClick = {
                    showPublishConfirm = false
                    vm.saveExamMarks()
                }) { Text("Submit to Portal") }
            },
            dismissButton = {
                TextButton(onClick = { showPublishConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Upcoming Exams Screen (Matches Screenshot 4 + Interactive Filter + Date-Sheet Modal + Quick Enter Marks).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherUpcomingExamsScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val currentClass = state.classes.firstOrNull { it.id == state.selectedClassId }?.name ?: "Class 10"
    val currentSec = state.sections.firstOrNull { it.id == state.selectedSectionId }?.name ?: "A"
    val currentSub = state.subjects.firstOrNull { it.id == state.selectedSubjectId }?.name ?: "Mathematics"
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Upcoming, 2=Conducted
    var showScheduleModal by remember { mutableStateOf(false) }

    val filteredSchedules = remember(state.examSchedules, filterMode) {
        when (filterMode) {
            1 -> state.examSchedules.filter { it.status == "upcoming" }
            2 -> state.examSchedules.filter { it.status == "today" }
            3 -> state.examSchedules.filter { it.status == "completed" }
            4 -> state.examSchedules.filter { it.pendingCount > 0 || it.enteredCount == 0 }
            5 -> state.examSchedules.filter { it.enteredCount > 0 && it.pendingCount == 0 }
            else -> state.examSchedules
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Examinations",
            subtitle = "$currentClass-$currentSec · Assigned Subjects",
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Assigned Examinations", fontSize = 15.sp, fontWeight = FontWeight.Bold)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val chips = listOf(
                    "All (${state.examSchedules.size})",
                    "Upcoming",
                    "Today's",
                    "Completed",
                    "Marks Pending",
                    "Marks Submitted"
                )
                items(chips.size) { idx ->
                    FilterChip(selected = filterMode == idx, onClick = { filterMode = idx }, label = { Text(chips[idx], fontSize = 11.5.sp) })
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredSchedules.isEmpty()) {
                    item {
                        EmptyStateCard("No Scheduled Papers", "No examination schedules match this filter for your assigned subjects.")
                    }
                } else {
                    items(filteredSchedules, key = { it.id }) { sc ->
                        val secTag = if (sc.sectionName.isNotBlank()) "-${sc.sectionName}" else ""
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(sc.examName, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                GuruPillBadge(
                                    sc.status.replaceFirstChar { it.uppercase() },
                                    when (sc.status) {
                                        "completed" -> g.presentFg
                                        "today" -> g.warningFg
                                        else -> g.infoFg
                                    },
                                    when (sc.status) {
                                        "completed" -> g.presentBg
                                        "today" -> g.warningBg
                                        else -> g.infoBg
                                    }
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${sc.className}$secTag · ${sc.subjectName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Date: ${sc.examDate} · ${sc.timeRange} · ${sc.shiftName}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                GuruPillBadge(
                                    label = "Max ${sc.maxMarks.toInt()} · ${sc.enteredCount}/${sc.totalStudents} Marks",
                                    fgColor = if (sc.approvalStatus == "approved") g.presentFg else g.warningFg,
                                    bgColor = if (sc.approvalStatus == "approved") g.presentBg else g.warningBg
                                )
                                if (sc.canEnterMarks || sc.isCompleted || sc.approvalStatus == "approved") {
                                    TextButton(
                                        onClick = { vm.loadScheduleForMarks(sc) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (sc.approvalStatus == "approved") "View Marks" else "Enter Marks", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    GuruPillBadge("Awaiting Admin Completion", g.infoFg, g.infoBg)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { showScheduleModal = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("View Exam Schedule", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showScheduleModal) {
        ModalBottomSheet(onDismissRequest = { showScheduleModal = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Complete Exam Date Sheet", fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
                if (state.examSchedules.isNotEmpty()) {
                    state.examSchedules.forEach { sc ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = g.mutedTileBg,
                            border = BorderStroke(1.dp, g.cardBorder)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${sc.examName} · ${sc.subjectName}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Schedule, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text("${sc.examDate} · ${sc.timeRange} · ${sc.roomNo.ifBlank { "Exam Hall" }}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Max Marks: ${sc.maxMarks.toInt()} · Class: ${sc.className}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    state.exams.forEach { ex ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = g.mutedTileBg,
                            border = BorderStroke(1.dp, g.cardBorder)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(ex.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Schedule, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text("${ex.startDate} · ${ex.timeRange} · ${ex.roomNo}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Max Marks: ${ex.maxMarks.toInt()} · Class: ${ex.className}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
