package com.educore.teacher.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.data.HomeworkSubmissionRow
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
                                    onClick = { vm.openSubRoute(TeacherSubRoute.ATTENDANCE) },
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
    var selectedScopeKey by remember { mutableStateOf("ALL") }
    var reviewTabIdx by remember { mutableIntStateOf(0) } // 0=Pending Check, 1=Completed, 2=Incomplete
    var reviewingSubmission by remember { mutableStateOf<HomeworkSubmissionRow?>(null) }
    var zoomPhotoUrl by remember { mutableStateOf<String?>(null) }

    val inspectingHw = state.homeworks.firstOrNull { it.id == state.inspectingHomeworkId }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = when {
                showCreateHw -> "Create Homework"
                inspectingHw != null -> inspectingHw.title
                else -> "Homework & Diary"
            },
            subtitle = when {
                showCreateHw -> "Assign classwork or homework with optional unit & photo"
                inspectingHw != null -> "${inspectingHw.className}-${inspectingHw.sectionName} · ${inspectingHw.subjectName}"
                else -> state.dashboard.primaryClassLabel.ifBlank { "Assigned Subjects" }
            },
            showBack = true,
            onBack = {
                when {
                    showCreateHw -> showCreateHw = false
                    inspectingHw != null -> vm.closeInspectHomework()
                    else -> onBack()
                }
            },
            trailingContent = {
                if (inspectingHw == null && !showCreateHw) {
                    TextButton(onClick = { if (tabIdx == 0) showCreateHw = true else showCreateDiary = true }) {
                        Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(if (tabIdx == 0) "Create" else "Diary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        )

        if (showCreateHw) {
            val ctx = LocalContext.current
            val scopes = state.dashboard.assignedSubjects
            val distinctClasses = remember(scopes, state.classes) {
                val fromSubs = scopes.map { it.classId to it.className }.distinctBy { it.first }
                if (fromSubs.isNotEmpty()) fromSubs
                else state.classes.map { it.id to it.name }.distinctBy { it.first }
            }
            var selectedClassId by remember(distinctClasses) { mutableIntStateOf(distinctClasses.firstOrNull()?.first ?: 0) }
            val classSubjects = remember(scopes, selectedClassId) {
                scopes.filter { it.classId == selectedClassId }
            }
            var chosenScopeIdx by remember(selectedClassId, classSubjects) { mutableIntStateOf(0) }
            var showClassSheet by remember { mutableStateOf(false) }
            var showSubjectSheet by remember { mutableStateOf(false) }
            var showUnitSheet by remember { mutableStateOf(false) }
            var selectedUnitName by remember { mutableStateOf("") }
            var title by remember { mutableStateOf("") }
            var desc by remember { mutableStateOf("") }
            var due by remember { mutableStateOf(LocalDate.now().plusDays(2).toString()) }
            var photoUri by remember { mutableStateOf<android.net.Uri?>(null) }
            var pendingCamUri by remember { mutableStateOf<android.net.Uri?>(null) }
            val activeScope = classSubjects.getOrNull(chosenScopeIdx)
            val activeClassName = distinctClasses.firstOrNull { it.first == selectedClassId }?.second ?: "Select Class"

            androidx.compose.runtime.LaunchedEffect(selectedClassId, activeScope?.subjectId) {
                val subId = activeScope?.subjectId ?: 0
                selectedUnitName = ""
                if (selectedClassId > 0 && subId > 0) {
                    vm.loadSubjectUnits(selectedClassId, subId)
                }
            }

            val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
                if (ok && pendingCamUri != null) photoUri = pendingCamUri
            }
            val launchCam: () -> Unit = {
                val dir = java.io.File(ctx.cacheDir, "teacher_hw").apply { mkdirs() }
                val f = java.io.File(dir, "hw_${System.currentTimeMillis()}.jpg")
                val u = androidx.core.content.FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
                pendingCamUri = u
                cameraLauncher.launch(u)
            }
            val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) launchCam()
            }
            val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
                if (u != null) photoUri = u
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Class Selector (All assigned classes directly visible as chips)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("1. Select Class (${distinctClasses.size})", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    if (distinctClasses.size > 3) {
                        TextButton(onClick = { showClassSheet = true }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                            Text("All Classes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (distinctClasses.isEmpty()) {
                    Text("No classes assigned.", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(distinctClasses.size) { idx ->
                            val (cid, cname) = distinctClasses[idx]
                            val sel = cid == selectedClassId
                            Surface(
                                onClick = { selectedClassId = cid },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) g.headerGradientEnd else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (sel) g.headerGradientEnd else g.cardBorder)
                            ) {
                                Text(
                                    text = cname,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Subject Selector (All assigned subjects for selected class directly visible)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("2. Select Subject * (${classSubjects.size})", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    if (classSubjects.size > 3) {
                        TextButton(onClick = { showSubjectSheet = true }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                            Text("All Subjects", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (classSubjects.isEmpty()) {
                    Text("No subjects assigned to $activeClassName.", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(classSubjects.size) { idx ->
                            val sc = classSubjects[idx]
                            val sel = idx == chosenScopeIdx
                            val label = if (sc.sectionName.isNotBlank()) "${sc.subjectName} (${sc.sectionName})" else sc.subjectName
                            Surface(
                                onClick = { chosenScopeIdx = idx },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) g.presentFg else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (sel) g.presentFg else g.cardBorder)
                            ) {
                                Text(
                                    text = label,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Unit / Chapter Selector Card (Optional)
                Surface(
                    onClick = { showUnitSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, g.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = g.warningBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.AssignmentTurnedIn, null, tint = g.warningFg, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("3. Unit / Chapter (Optional)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            Text(
                                when {
                                    state.isLoadingUnits -> "Loading units..."
                                    selectedUnitName.isNotBlank() -> selectedUnitName
                                    state.subjectUnits.isEmpty() -> "No Unit / General"
                                    else -> "Select Unit (${state.subjectUnits.size} available)"
                                },
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.Outlined.ArrowDropDown, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("4. Homework Title *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("5. Instructions / Details") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = due,
                    onValueChange = { due = it },
                    label = { Text("Due Date (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("6. Attach Photo (Optional)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.FilledTonalButton(
                        onClick = {
                            val ok = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.CAMERA) ==
                                android.content.pm.PackageManager.PERMISSION_GRANTED
                            if (ok) launchCam() else camPermLauncher.launch(android.Manifest.permission.CAMERA)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    androidx.compose.material3.FilledTonalButton(
                        onClick = { galleryPicker.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }

                photoUri?.let { uri ->
                    val bmp = remember(uri) {
                        runCatching {
                            ctx.contentResolver.openInputStream(uri)?.use { s ->
                                val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                                android.graphics.BitmapFactory.decodeStream(s, null, opts)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                    Box(modifier = Modifier.size(120.dp)) {
                        Box(
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bmp,
                                    contentDescription = "Homework Photo",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        IconButton(
                            onClick = { photoUri = null },
                            modifier = Modifier.align(Alignment.TopEnd).size(26.dp).background(Color.Black.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
                        ) {
                            Icon(Icons.Outlined.Close, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Surface(tonalElevation = 4.dp, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCreateHw = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1) }
                    Button(
                        onClick = {
                            val bytes = photoUri?.let { u ->
                                runCatching {
                                    val raw = ctx.contentResolver.openInputStream(u)?.use { it.readBytes() } ?: return@runCatching null
                                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                    android.graphics.BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds)
                                    var sample = 1
                                    while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
                                    val b = android.graphics.BitmapFactory.decodeByteArray(raw, 0, raw.size, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }) ?: return@runCatching null
                                    val out = java.io.ByteArrayOutputStream()
                                    b.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, out)
                                    b.recycle()
                                    out.toByteArray()
                                }.getOrNull()
                            }
                            if (activeScope != null) {
                                vm.createHomeworkForScope(
                                    activeScope.classId,
                                    activeScope.sectionId,
                                    activeScope.subjectId,
                                    title,
                                    desc,
                                    due,
                                    selectedUnitName,
                                    bytes,
                                    if (bytes != null) "hw_${System.currentTimeMillis()}.jpg" else null
                                )
                            } else {
                                vm.createHomework(title, desc, due)
                            }
                            showCreateHw = false
                        },
                        enabled = title.isNotBlank() && activeScope != null,
                        modifier = Modifier.weight(1.3f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Publish", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1)
                    }
                }
            }

            if (showClassSheet) {
                @OptIn(ExperimentalMaterial3Api::class)
                ModalBottomSheet(onDismissRequest = { showClassSheet = false }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Class", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        distinctClasses.forEach { (cid, cname) ->
                            val sel = cid == selectedClassId
                            Surface(
                                onClick = { selectedClassId = cid; showClassSheet = false },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) g.infoBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (sel) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(cname, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (sel) Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (showSubjectSheet) {
                @OptIn(ExperimentalMaterial3Api::class)
                ModalBottomSheet(onDismissRequest = { showSubjectSheet = false }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Subject ($activeClassName)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        classSubjects.forEachIndexed { idx, sc ->
                            val sel = idx == chosenScopeIdx
                            val label = if (sc.sectionName.isNotBlank()) "${sc.subjectName} · Sec ${sc.sectionName}" else sc.subjectName
                            Surface(
                                onClick = { chosenScopeIdx = idx; showSubjectSheet = false },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) g.infoBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (sel) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (sel) Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (showUnitSheet) {
                @OptIn(ExperimentalMaterial3Api::class)
                ModalBottomSheet(onDismissRequest = { showUnitSheet = false }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Unit / Chapter", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        val options = listOf("") + state.subjectUnits.map {
                            listOf(it.unitNo, it.unitName).filter { p -> p.isNotBlank() }.joinToString(" · ")
                        }
                        options.forEach { label ->
                            val sel = selectedUnitName == label
                            Surface(
                                onClick = { selectedUnitName = label; showUnitSheet = false },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) g.infoBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (sel) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (label.isBlank()) "No Unit / General" else label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (sel) Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else if (inspectingHw != null) {
            val pendingCheck = state.selectedHwSubmissions.filter { it.status.equals("submitted", true) }
            val completedSubs = state.selectedHwSubmissions.filter { !it.status.equals("submitted", true) }
            val incompleteStudents = state.selectedHwNotSubmitted

            Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuruSegmentedTabs(
                    tabs = listOf(
                        "Pending (${pendingCheck.size})",
                        "Checked (${completedSubs.size})",
                        "Incomplete (${incompleteStudents.size})"
                    ),
                    selectedIndex = reviewTabIdx,
                    onSelect = { reviewTabIdx = it }
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    when (reviewTabIdx) {
                        0 -> {
                            if (pendingCheck.isEmpty()) {
                                item { EmptyStateCard("No Pending Submissions", "All submitted homework has been checked.", Icons.Outlined.CheckCircle) }
                            } else {
                                items(pendingCheck, key = { it.id }) { sub ->
                                    GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            GuruInitialsAvatar(name = sub.studentName, size = 42.dp, photoUrl = sub.studentPhotoUrl)
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text("Roll ${sub.rollNo} · ${sub.studentName}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                Text("Submitted: ${sub.submittedAt}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            GuruPillBadge("${sub.attachments.size.coerceAtLeast(1)} pg", g.infoFg, g.infoBg)
                                        }
                                        if (sub.notes.isNotBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(sub.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Button(
                                            onClick = { reviewingSubmission = sub },
                                            modifier = Modifier.fillMaxWidth().height(38.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                                        ) {
                                            Text("View Homework & Review", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            if (completedSubs.isEmpty()) {
                                item { EmptyStateCard("No Checked Submissions", "Reviewed submissions will appear here.", Icons.Outlined.AssignmentTurnedIn) }
                            } else {
                                items(completedSubs, key = { it.id }) { sub ->
                                    val isRej = sub.status.equals("rejected", true) || sub.status.equals("resubmit", true)
                                    GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            GuruInitialsAvatar(name = sub.studentName, size = 42.dp, photoUrl = sub.studentPhotoUrl)
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text("Roll ${sub.rollNo} · ${sub.studentName}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                if (sub.feedback.isNotBlank()) {
                                                    Text("Remark: ${sub.feedback}", fontSize = 11.5.sp, color = if (isRej) g.absentFg else g.presentFg, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                            GuruPillBadge(
                                                if (isRej) "Rejected" else "Checked",
                                                if (isRej) g.absentFg else g.presentFg,
                                                if (isRej) g.absentBg else g.presentBg
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { reviewingSubmission = sub },
                                            modifier = Modifier.fillMaxWidth().height(36.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("View / Update Review", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            if (incompleteStudents.isEmpty()) {
                                item { EmptyStateCard("Everyone Submitted!", "All active students in this class submitted this homework.", Icons.Outlined.CheckCircle) }
                            } else {
                                items(incompleteStudents, key = { it.studentId }) { stu ->
                                    GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            GuruInitialsAvatar(name = stu.studentName, size = 40.dp, photoUrl = stu.photoUrl)
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text("Roll ${stu.rollNo} · ${stu.studentName}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                Text("ID: ${stu.admissionNo}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            GuruPillBadge("Not Submitted", g.absentFg, g.absentBg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuruSegmentedTabs(tabs = listOf("Homework", "Daily Diary"), selectedIndex = tabIdx, onSelect = { tabIdx = it })

                if (tabIdx == 0) {
                    if (state.dashboard.assignedSubjects.isNotEmpty()) {
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedScopeKey == "ALL",
                                    onClick = { selectedScopeKey = "ALL" },
                                    label = { Text("All Subjects (${state.homeworks.size})", fontSize = 11.5.sp) }
                                )
                            }
                            items(state.dashboard.assignedSubjects.size) { i ->
                                val sc = state.dashboard.assignedSubjects[i]
                                val k = "${sc.classId}:${sc.subjectId}"
                                FilterChip(
                                    selected = selectedScopeKey == k,
                                    onClick = { selectedScopeKey = k },
                                    label = { Text("${sc.className}-${sc.sectionName} · ${sc.subjectName}", fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    val shownHomework = remember(state.homeworks, selectedScopeKey) {
                        if (selectedScopeKey == "ALL") state.homeworks
                        else state.homeworks.filter { "${it.classId}:${it.subjectId}" == selectedScopeKey }
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        if (shownHomework.isEmpty()) {
                            item { EmptyStateCard("No Homework Assigned", "Tap Create New Homework above to assign work to your class.", Icons.Outlined.Assignment) }
                        } else {
                            items(shownHomework, key = { it.id }) { hw ->
                                GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { reviewTabIdx = 0; vm.inspectHomework(hw.id) }) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(hw.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                        GuruPillBadge(
                                            "${hw.pendingReview} pending check",
                                            if (hw.pendingReview > 0) g.warningFg else g.presentFg,
                                            if (hw.pendingReview > 0) g.warningBg else g.presentBg
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text("${hw.className}-${hw.sectionName} · ${hw.subjectName} · Due ${hw.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (hw.description.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(hw.description, fontSize = 12.5.sp)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Submitted: ${hw.totalSubmissions}/${hw.totalStudents.coerceAtLeast(hw.totalSubmissions)} · Checked: ${hw.checkedCount} · Tap to Review →",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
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
    }

    reviewingSubmission?.let { sub ->
        var remark by remember(sub.id) { mutableStateOf(sub.feedback) }
        val quickRemarks = listOf("Very Good!", "Excellent Work!", "Good Effort", "Neat Handwriting", "Please Complete All Questions", "Unclear Photo - Resubmit")
        val photoUrls = if (sub.attachments.isNotEmpty()) sub.attachments else listOfNotNull(sub.attachmentUrl.takeIf { it.isNotBlank() && !it.equals("null", true) })

        AlertDialog(
            onDismissRequest = { reviewingSubmission = null },
            title = { Text("Roll ${sub.rollNo} · ${sub.studentName}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (photoUrls.isNotEmpty()) {
                        Text("Submitted Pages (${photoUrls.size}) — Tap to zoom", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(photoUrls.size) { idx ->
                                val url = photoUrls[idx]
                                val bmp = com.educore.teacher.ui.components.rememberTeacherRemoteBitmap(url)
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { zoomPhotoUrl = url },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        androidx.compose.foundation.Image(
                                            bitmap = bmp,
                                            contentDescription = "Page ${idx + 1}",
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                    }
                                }
                            }
                        }
                    }
                    if (sub.notes.isNotBlank()) {
                        Text("Note: ${sub.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Quick Remarks", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickRemarks.size) { idx ->
                            val qr = quickRemarks[idx]
                            FilterChip(
                                selected = remark == qr,
                                onClick = { remark = qr },
                                label = { Text(qr, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = { Text("Custom Remark / Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                vm.reviewSubmission(sub.id, "rejected", "", remark.ifBlank { "Please re-submit clearly." })
                                reviewingSubmission = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = g.absentFg)
                        ) { Text("Reject", fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                vm.reviewSubmission(sub.id, "checked", "10", remark.ifBlank { "Very Good!" })
                                reviewingSubmission = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                        ) { Text("Approve", fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { reviewingSubmission = null }) { Text("Close") }
            }
        )
    }

    zoomPhotoUrl?.let { url ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { zoomPhotoUrl = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.94f)).clickable { zoomPhotoUrl = null },
                contentAlignment = Alignment.Center
            ) {
                val fullBmp = com.educore.teacher.ui.components.rememberTeacherRemoteBitmap(url)
                if (fullBmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = fullBmp,
                        contentDescription = "Homework Full View",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    )
                } else {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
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
    val ctx = LocalContext.current
    val activeGid = state.activeChatGroupId
    val activePid = state.activeDirectPeerId
    var chatSectionTab by remember { mutableIntStateOf(0) } // 0=Groups, 1=Staff & Direct
    var staffSearch by remember { mutableStateOf("") }
    var zoomPhotoUrl by remember { mutableStateOf<String?>(null) }

    val activeGroup = state.chatGroups.firstOrNull { it.id == activeGid }
    val activePeer = state.directPeers.firstOrNull { it.userId == activePid }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = when {
                activeGroup != null -> activeGroup.name
                activePeer != null -> activePeer.fullName
                else -> "Messages"
            },
            subtitle = when {
                activeGroup != null -> "${activeGroup.memberCount.coerceAtLeast(1)} members · Group Chat"
                activePeer != null -> "${activePeer.role} · Direct Chat"
                else -> "Groups & Staff Messaging"
            },
            showBack = activeGid != null || activePid != null,
            onBack = {
                when {
                    activeGid != null -> vm.closeChatGroup()
                    activePid != null -> vm.closeDirectPeer()
                    else -> onBack()
                }
            },
            trailingContent = {
                if (activeGroup != null && activeGroup.dpPhotoUrl.isNotBlank()) {
                    GuruInitialsAvatar(name = activeGroup.name, size = 34.dp, photoUrl = activeGroup.dpPhotoUrl)
                } else if (activePeer != null && activePeer.photoUrl.isNotBlank()) {
                    GuruInitialsAvatar(name = activePeer.fullName, size = 34.dp, photoUrl = activePeer.photoUrl)
                }
            }
        )

        if (activeGid == null && activePid == null) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuruSegmentedTabs(
                    tabs = listOf("Groups (${state.chatGroups.size})", "Staff & Direct (${state.directPeers.size})"),
                    selectedIndex = chatSectionTab,
                    onSelect = { chatSectionTab = it }
                )

                if (chatSectionTab == 0) {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.chatGroups.isEmpty()) {
                            item { EmptyStateCard("No Chat Groups", "Your assigned class & staff groups appear here.") }
                        } else {
                            items(state.chatGroups, key = { it.id }) { grp ->
                                GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.openChatGroup(grp.id) }) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        GuruInitialsAvatar(name = grp.name, size = 46.dp, photoUrl = grp.dpPhotoUrl)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(grp.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, modifier = Modifier.weight(1f))
                                                if (grp.unreadCount > 0) GuruPillBadge("${grp.unreadCount}", Color.White, g.presentFg)
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                grp.lastMessage.ifBlank { "${grp.memberCount} members • Tap to chat" },
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = staffSearch,
                        onValueChange = { staffSearch = it },
                        placeholder = { Text("Search staff or teacher...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val shownPeers = remember(state.directPeers, staffSearch) {
                        val q = staffSearch.trim()
                        if (q.isBlank()) state.directPeers
                        else state.directPeers.filter { it.fullName.contains(q, true) || it.role.contains(q, true) }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (shownPeers.isEmpty()) {
                            item { EmptyStateCard("No Staff Found", "No staff or direct contacts match your search.") }
                        } else {
                            items(shownPeers, key = { it.userId }) { peer ->
                                GuruCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.openDirectPeer(peer.userId) }) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        GuruInitialsAvatar(name = peer.fullName, size = 44.dp, photoUrl = peer.photoUrl)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(peer.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                                GuruPillBadge(peer.role, g.infoFg, g.infoBg)
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                peer.lastMessage.ifBlank { "Tap to send a direct message" },
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeGid != null) {
            var msgText by remember { mutableStateOf("") }
            var showAttachSheet by remember { mutableStateOf(false) }
            var pendingCamUri by remember { mutableStateOf<android.net.Uri?>(null) }

            val sendPickedUri: (android.net.Uri, Boolean) -> Unit = { uri, isPdf ->
                val rawBytes = runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                if (rawBytes != null && rawBytes.isNotEmpty()) {
                    if (isPdf) {
                        val name = "doc_${System.currentTimeMillis()}.pdf"
                        vm.sendChatMessage(msgText, rawBytes, name, "application/pdf")
                        msgText = ""
                    } else {
                        val compressed = runCatching {
                            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                            var sample = 1
                            while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
                            val b = android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }) ?: return@runCatching rawBytes
                            val out = java.io.ByteArrayOutputStream()
                            b.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, out)
                            b.recycle()
                            out.toByteArray()
                        }.getOrDefault(rawBytes)
                        vm.sendChatMessage(msgText, compressed, "photo_${System.currentTimeMillis()}.jpg", "image/jpeg")
                        msgText = ""
                    }
                }
            }

            val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
                val u = pendingCamUri
                if (ok && u != null) sendPickedUri(u, false)
            }
            val launchCam: () -> Unit = {
                val dir = java.io.File(ctx.cacheDir, "chat_cam").apply { mkdirs() }
                val f = java.io.File(dir, "chat_${System.currentTimeMillis()}.jpg")
                val u = androidx.core.content.FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
                pendingCamUri = u
                camLauncher.launch(u)
            }
            val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) launchCam()
            }
            val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
                if (u != null) sendPickedUri(u, false)
            }
            val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
                if (u != null) {
                    val mime = ctx.contentResolver.getType(u).orEmpty()
                    sendPickedUri(u, mime.contains("pdf", true))
                }
            }

            Column(Modifier.fillMaxSize().padding(10.dp)) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.chatMessages, key = { it.id }) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (m.isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (m.isMine) 14.dp else 4.dp,
                                    bottomEnd = if (m.isMine) 4.dp else 14.dp
                                ),
                                color = if (m.isMine) g.headerGradientEnd.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, g.cardBorder),
                                modifier = Modifier.fillMaxWidth(0.84f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            if (!m.isMine && m.senderPhotoUrl.isNotBlank()) {
                                                GuruInitialsAvatar(name = m.senderName, size = 20.dp, photoUrl = m.senderPhotoUrl)
                                                Spacer(Modifier.width(5.dp))
                                            }
                                            val senderLabel = if (m.isMine) "You" else "${m.senderName} · ${m.senderRole}"
                                            Text(senderLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                        }
                                        if (m.canDelete && !m.isDeleted) {
                                            IconButton(onClick = { vm.deleteChatMessage(m.id) }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Outlined.Close, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }

                                    if (m.isDeleted) {
                                        Text("This message was deleted", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        if (m.attachmentUrl.isNotBlank() && m.attachmentType == "image") {
                                            val imgBmp = com.educore.teacher.ui.components.rememberTeacherRemoteBitmap(m.attachmentUrl)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    .clickable { zoomPhotoUrl = m.attachmentUrl },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (imgBmp != null) {
                                                    androidx.compose.foundation.Image(
                                                        bitmap = imgBmp,
                                                        contentDescription = "Chat Photo",
                                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                                }
                                            }
                                        } else if (m.attachmentUrl.isNotBlank() && (m.attachmentType == "pdf" || m.attachmentType == "video")) {
                                            Surface(
                                                onClick = {
                                                    runCatching {
                                                        val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(m.attachmentUrl))
                                                        ctx.startActivity(i)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = g.infoBg,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, tint = g.infoFg, modifier = Modifier.size(22.dp))
                                                    Spacer(Modifier.width(8.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(m.attachmentFilename.ifBlank { "Document.pdf" }, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = g.infoFg, maxLines = 1)
                                                        Text("Tap to download & open", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                        if (m.body.isNotBlank()) {
                                            Text(m.body, fontSize = 13.5.sp)
                                        }
                                    }
                                    Text(m.createdAt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.End))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showAttachSheet = true },
                        modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Attach Photo or PDF", tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        placeholder = { Text("Type message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { if (msgText.isNotBlank()) { vm.sendChatMessage(msgText); msgText = "" } },
                        modifier = Modifier.size(46.dp).background(g.headerGradientEnd, RoundedCornerShape(23.dp))
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }

            if (showAttachSheet) {
                @OptIn(ExperimentalMaterial3Api::class)
                ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Send Attachment", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.material3.FilledTonalButton(
                                onClick = {
                                    showAttachSheet = false
                                    val ok = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.CAMERA) ==
                                        android.content.pm.PackageManager.PERMISSION_GRANTED
                                    if (ok) launchCam() else camPermLauncher.launch(android.Manifest.permission.CAMERA)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) {
                                Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Camera", fontWeight = FontWeight.Bold)
                            }
                            androidx.compose.material3.FilledTonalButton(
                                onClick = { showAttachSheet = false; photoPicker.launch("image/*") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Photo", fontWeight = FontWeight.Bold)
                            }
                            androidx.compose.material3.FilledTonalButton(
                                onClick = { showAttachSheet = false; pdfPicker.launch(arrayOf("application/pdf")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PDF", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (activePid != null) {
            var dmText by remember { mutableStateOf("") }
            val peerMsgs = remember(state.directMessages, activePid) {
                state.directMessages.filter { it.senderId == activePid || it.receiverId == activePid }
            }
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (peerMsgs.isEmpty()) {
                        item { EmptyStateCard("Start Conversation", "Send a direct message to ${activePeer?.fullName ?: "Staff"}.") }
                    } else {
                        items(peerMsgs, key = { it.id }) { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (m.isMine) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 14.dp,
                                        topEnd = 14.dp,
                                        bottomStart = if (m.isMine) 14.dp else 4.dp,
                                        bottomEnd = if (m.isMine) 4.dp else 14.dp
                                    ),
                                    color = if (m.isMine) g.headerGradientEnd.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, g.cardBorder),
                                    modifier = Modifier.fillMaxWidth(0.82f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(m.body, fontSize = 13.5.sp)
                                        Spacer(Modifier.height(3.dp))
                                        Text(m.createdAt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.End))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = dmText,
                        onValueChange = { dmText = it },
                        placeholder = { Text("Message ${activePeer?.fullName ?: ""}...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { if (dmText.isNotBlank()) { vm.sendDirectMessage(dmText); dmText = "" } },
                        modifier = Modifier.size(46.dp).background(g.headerGradientEnd, RoundedCornerShape(23.dp))
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }

    zoomPhotoUrl?.let { url ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { zoomPhotoUrl = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.94f)).clickable { zoomPhotoUrl = null },
                contentAlignment = Alignment.Center
            ) {
                val fullBmp = com.educore.teacher.ui.components.rememberTeacherRemoteBitmap(url)
                if (fullBmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = fullBmp,
                        contentDescription = "Chat Photo Full",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    )
                } else {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}

@Composable
fun TeacherNotificationsScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    isTab: Boolean = false,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    var subTab by remember { mutableIntStateOf(0) } // 0=Staff Notices, 1=Alerts
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = if (isTab) "Staff Notices & Alerts" else "Notifications & Notices",
            subtitle = "${state.notices.size} notices · ${state.notifications.count { !it.isRead }} unread alerts",
            showBack = !isTab,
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

        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GuruSegmentedTabs(
                tabs = listOf("Staff Notices (${state.notices.size})", "Alerts (${state.notifications.size})"),
                selectedIndex = subTab,
                onSelect = { subTab = it }
            )

            if (subTab == 0) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.notices.isEmpty()) {
                        item { EmptyStateCard("No Staff Notices", "School circulars and staff notices will appear here.") }
                    } else {
                        items(state.notices, key = { it.id }) { n ->
                            GuruCard(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(n.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    GuruPillBadge(n.audience.ifBlank { "Staff" }.uppercase(), g.infoFg, g.infoBg)
                                }
                                if (n.body.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(n.body, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (n.publishAt.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(n.publishAt, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
