package com.educore.teacher.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruInitialsAvatar
import com.educore.teacher.ui.components.GuruPillBadge
import com.educore.teacher.ui.components.GuruTopHeader
import com.educore.teacher.ui.theme.LocalGuruColors
import com.educore.ui.components.EmptyStateCard

@Composable
fun TeacherStudentDirectoryScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val sourceList = state.directoryStudents.ifEmpty { state.attendanceStudents }
    val filtered = remember(sourceList, state.directorySearchQuery, state.directoryClassFilter) {
        val q = state.directorySearchQuery.trim()
        sourceList.filter { s ->
            val classOk = state.directoryClassFilter == 0 || s.classId == state.directoryClassFilter
            val queryOk = q.isBlank() ||
                s.fullName.contains(q, ignoreCase = true) ||
                s.rollNo.contains(q, ignoreCase = true) ||
                s.admissionNo.contains(q, ignoreCase = true)
            classOk && queryOk
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Student Directory",
            subtitle = "${filtered.size} active students",
            showBack = true,
            onBack = onBack,
            bottomContent = {
                HeaderSearchField(
                    query = state.directorySearchQuery,
                    onQueryChange = vm::updateDirectorySearch,
                    placeholder = "Search by Name, Roll No, or ID..."
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = state.directoryClassFilter == 0,
                        onClick = { vm.setDirectoryClassFilter(0) },
                        label = { Text("All Classes", fontSize = 12.sp) }
                    )
                }
                items(state.classes, key = { it.id }) { cls ->
                    FilterChip(
                        selected = state.directoryClassFilter == cls.id,
                        onClick = { vm.setDirectoryClassFilter(cls.id) },
                        label = { Text(cls.name, fontSize = 12.sp) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard("No Students Found", "Try clearing your search or selecting another class.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 14.dp)
                ) {
                    items(filtered, key = { it.id }) { st ->
                        GuruCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 12.dp,
                            onClick = { vm.openStudentProfile(st) }
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                GuruInitialsAvatar(name = st.fullName, size = 44.dp, photoUrl = st.photoUrl)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "${st.className}-${st.sectionName} · Roll ${st.rollNo} · ${st.admissionNo}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                GuruPillBadge(
                                    label = "${st.attendancePct.toInt()}%",
                                    fgColor = if (st.attendancePct >= 75) g.presentFg else g.absentFg,
                                    bgColor = if (st.attendancePct >= 75) g.presentBg else g.absentBg
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Student Profile & Search Screen (Matches Screenshot 5: Embedded Search, Circular Photo,
 * Overview | Attendance | Marks | Guardian sub-tabs, and Call Guardian + Behaviour Note actions).
 */
@Composable
fun TeacherStudentProfileScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val ctx = LocalContext.current
    val student = state.inspectedStudent ?: state.directoryStudents.firstOrNull() ?: state.attendanceStudents.firstOrNull()
    var quickSearch by remember { mutableStateOf("") }
    var showCallConfirm by remember { mutableStateOf(false) }
    var showBehaviourDialog by remember { mutableStateOf(false) }

    val matchingQuick = remember(quickSearch, state.directoryStudents, state.attendanceStudents) {
        val q = quickSearch.trim()
        if (q.isBlank()) emptyList()
        else (state.directoryStudents.ifEmpty { state.attendanceStudents }).filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.rollNo.contains(q, ignoreCase = true) ||
                it.admissionNo.contains(q, ignoreCase = true)
        }.take(5)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Student Profile",
            showBack = true,
            onBack = onBack,
            bottomContent = {
                HeaderSearchField(
                    query = quickSearch,
                    onQueryChange = { quickSearch = it },
                    placeholder = "Search by Name, Roll No, or ID..."
                )
            }
        )

        if (matchingQuick.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, g.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    matchingQuick.forEach { hit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    quickSearch = ""
                                    vm.openStudentProfile(hit)
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuruInitialsAvatar(name = hit.fullName, size = 32.dp, photoUrl = hit.photoUrl)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hit.fullName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${hit.className}-${hit.sectionName} · Roll ${hit.rollNo} · ${hit.admissionNo}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Outlined.ChevronRight, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        if (student == null) {
            Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Select a Student", "Search above or pick any student from the Directory.")
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Centered Photo + Name + Class/Roll/ID + 4 Underline Tabs (Matches Screenshot 5)
            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GuruInitialsAvatar(name = student.fullName, size = 76.dp, photoUrl = student.photoUrl)
                        Spacer(Modifier.height(10.dp))
                        Text(student.fullName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${student.className}-${student.sectionName} · Roll ${student.rollNo} · ID: ${student.admissionNo}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))

                        // 4 Sub-tabs: Overview | Attendance | Marks | Guardian
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("Overview", "Attendance", "Marks", "Guardian").forEachIndexed { idx, label ->
                                val active = state.inspectedStudentSubTab == idx
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clickable { vm.selectStudentProfileTab(idx) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(2.5.dp)
                                            .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (state.inspectedStudentSubTab) {
                0 -> {
                    // OVERVIEW TAB (Matches Screenshot 5 Cards)
                    item {
                        GuruCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { vm.selectStudentProfileTab(1) }
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Attendance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(2.dp))
                                    Text("${student.attendancePct.toInt()}%", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        GuruCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { vm.selectStudentProfileTab(2) }
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(student.recentSubjectName.ifBlank { "Recent Score" }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(2.dp))
                                    Text(student.recentSubjectScore.ifBlank { "-" }, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("Guardian", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(2.dp))
                                    Text(student.guardianName.ifBlank { "Parent / Guardian" }, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("(${student.guardianRelation})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { if (student.guardianPhone.isNotBlank()) showCallConfirm = true },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(g.presentBg, CircleShape)
                                ) {
                                    Icon(Icons.Outlined.Call, contentDescription = "Call Guardian", tint = g.presentFg)
                                }
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { showBehaviourDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.StarOutline, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Appreciation / Behaviour Note", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                1 -> {
                    // ATTENDANCE TAB
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Session Attendance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${student.attendancePct.toInt()}% (${student.presentDays}/${student.totalDays} days)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                                GuruPillBadge(
                                    if (student.attendancePct >= 75) "Regular" else "Low Attendance",
                                    if (student.attendancePct >= 75) g.presentFg else g.absentFg,
                                    if (student.attendancePct >= 75) g.presentBg else g.absentBg
                                )
                            }
                        }
                    }
                    if (student.recentAttendance.isEmpty()) {
                        item { EmptyStateCard("No Attendance History", "Daily logs will populate once classes are recorded.") }
                    } else {
                        items(student.recentAttendance) { log ->
                            GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(log.date, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                        if (log.remarks.isNotBlank()) {
                                            Text(log.remarks, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    GuruPillBadge(
                                        log.status.replaceFirstChar { it.uppercase() },
                                        if (log.status == "present") g.presentFg else g.absentFg,
                                        if (log.status == "present") g.presentBg else g.absentBg
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // MARKS TAB
                    if (student.marksHistory.isEmpty()) {
                        item { EmptyStateCard("No Exam Scores Yet", "Published exam & unit test scores will appear here.") }
                    } else {
                        items(student.marksHistory) { rec ->
                            GuruCard(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(rec.examName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${rec.subjectName} · ${rec.examDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${rec.obtained}/${rec.maxMarks}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                        GuruPillBadge("Grade ${rec.grade}", g.presentFg, g.presentBg)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // GUARDIAN TAB
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${student.guardianName.ifBlank { "Parent / Guardian" }} (${student.guardianRelation})", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                            Spacer(Modifier.height(6.dp))
                            if (student.guardianPhone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Call, null, modifier = Modifier.size(16.dp), tint = g.presentFg)
                                    Spacer(Modifier.width(6.dp))
                                    Text(student.guardianPhone, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            if (student.address.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.LocationOn, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(6.dp))
                                    Text(student.address, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            if (student.busRouteLabel.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.DirectionsBus, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(student.busRouteLabel, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (student.guardianPhone.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { showCallConfirm = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                                ) {
                                    Icon(Icons.Outlined.Call, null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Call Guardian Now", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCallConfirm && student != null && student.guardianPhone.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { showCallConfirm = false },
            title = { Text("Call Parent / Guardian", fontWeight = FontWeight.Bold) },
            text = { Text("Dial ${student.guardianName} (${student.guardianRelation}) at ${student.guardianPhone}?") },
            confirmButton = {
                Button(onClick = {
                    showCallConfirm = false
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${student.guardianPhone}"))) }
                }) { Text("Call") }
            },
            dismissButton = { TextButton(onClick = { showCallConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showBehaviourDialog && student != null) {
        var title by remember { mutableStateOf("") }
        var remark by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("appreciation") }
        AlertDialog(
            onDismissRequest = { showBehaviourDialog = false },
            title = { Text("Log Behaviour / Appreciation", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("appreciation", "punctuality", "discipline").forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.replaceFirstChar { it.uppercase() }, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = remark, onValueChange = { remark = it }, label = { Text("Remark") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.postStudentBehaviour(student.id, cat, title, remark)
                    showBehaviourDialog = false
                }, enabled = title.isNotBlank()) { Text("Save Note") }
            },
            dismissButton = { TextButton(onClick = { showBehaviourDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HeaderSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(placeholder, fontSize = 13.sp, color = Color(0xFF94A3B8))
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF0F172A)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = Color(0xFF64748B),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}
