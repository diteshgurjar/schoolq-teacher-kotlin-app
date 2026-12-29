package com.educore.teacher.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.educore.teacher.data.ClassStudentRow
import com.educore.teacher.ui.TeacherSubRoute
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruInitialsAvatar
import com.educore.teacher.ui.components.GuruPillBadge
import com.educore.teacher.ui.components.GuruSegmentedTabs
import com.educore.teacher.ui.components.GuruTopHeader
import com.educore.teacher.ui.theme.LocalGuruColors
import com.educore.ui.components.EmptyStateCard
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAttendanceScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val hasAttendanceRole = state.session.user.role in setOf("principal", "vice_principal", "school_admin", "super_admin") ||
        (state.session.user.role == "teacher" && state.dashboard.attendanceClasses.isNotEmpty())
    if (!hasAttendanceRole) {
        Column(Modifier.fillMaxSize()) {
            GuruTopHeader(title = "Attendance", showBack = true, onBack = onBack)
            Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Class Teacher Only", "Only the assigned Class Teacher can access or mark attendance for a class. Contact Admin to assign you as Class Teacher.", Icons.Outlined.Lock)
            }
        }
        return
    }

    val currentClass = state.classes.firstOrNull { it.id == state.selectedClassId }?.name ?: "Class 10"
    val currentSec = state.sections.firstOrNull { it.id == state.selectedSectionId }?.name ?: "A"
    val currentSub = state.subjects.firstOrNull { it.id == state.selectedSubjectId }?.name ?: "Math"
    val total = state.attendanceStudents.size
    val presentCount = state.attendanceStudents.count { it.status == "present" || it.status == "late" }
    val absentList = state.attendanceStudents.filter { it.status == "absent" }

    var pendingCorrectionStudent by remember { mutableStateOf<ClassStudentRow?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Attendance",
            subtitle = "$currentClass-$currentSec · $currentSub",
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented Tabs matching Screenshot 2
            GuruSegmentedTabs(
                tabs = listOf("Today Attendance", "Previous Attendance"),
                selectedIndex = state.attendanceSubTab,
                onSelect = vm::selectAttendanceSubTab
            )

            // Interactive Class / Section Filter Bar (Strictly scoped to Class Teacher classes for teachers)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (state.session.user.role == "teacher" && state.dashboard.attendanceClasses.isNotEmpty()) {
                    items(state.dashboard.attendanceClasses, key = { "${it.classId}_${it.sectionId}" }) { ac ->
                        FilterChip(
                            selected = state.selectedClassId == ac.classId && state.selectedSectionId == ac.sectionId,
                            onClick = { vm.loadClassStudents(ac.classId, ac.sectionId) },
                            label = { Text("${ac.className}-${ac.sectionName}".trim('-'), fontSize = 12.sp) }
                        )
                    }
                } else {
                    items(state.classes, key = { it.id }) { cls ->
                        FilterChip(
                            selected = state.selectedClassId == cls.id,
                            onClick = {
                                val secId = state.sections.firstOrNull { it.classId == cls.id }?.id ?: state.selectedSectionId
                                vm.loadClassStudents(cls.id, secId)
                            },
                            label = {
                                val secLabel = state.sections.firstOrNull { it.classId == cls.id }?.name.orEmpty()
                                Text(if (secLabel.isNotBlank()) "${cls.name}-$secLabel" else cls.name, fontSize = 12.sp)
                            }
                        )
                    }
                }
            }

            if (state.attendanceSubTab == 0) {
                // TODAY ATTENDANCE VIEW (Matches Screenshot 2)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    // Action Card: Scan Face (Today) + Manual Attendance
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { vm.openSubRoute(TeacherSubRoute.FACE_SCAN_ATTENDANCE) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, g.cardBorder)
                            ) {
                                Icon(Icons.Outlined.Face, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Scan Face (Today)",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { vm.setManualSheetVisible(true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Manual Attendance", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            }
                        }
                    }

                    // Today's Attendance Summary Card
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Today's Attendance:", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "$presentCount/$total Present",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "(${absentList.size} Absent)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (absentList.isEmpty()) g.presentFg else g.absentFg
                                )
                            }
                        }
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Absent Students (Today)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            if (absentList.isNotEmpty()) {
                                Text("Tap row for profile", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    if (absentList.isEmpty()) {
                        item {
                            GuruCard(modifier = Modifier.fillMaxWidth(), containerColor = g.presentBg.copy(alpha = 0.45f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.DoneAll, contentDescription = null, tint = g.presentFg)
                                    Spacer(Modifier.width(8.dp))
                                    Text("All $total students are marked Present today!", fontWeight = FontWeight.SemiBold, color = g.presentFg, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(absentList, key = { it.id }) { st ->
                            GuruCard(
                                modifier = Modifier.fillMaxWidth(),
                                padding = 12.dp,
                                onClick = { vm.openStudentProfile(st) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Roll ${st.rollNo} · ${st.fullName}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Overall Attendance: ${st.attendancePct}%",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        GuruPillBadge("Absent", g.absentFg, g.absentBg)
                                        OutlinedButton(
                                            onClick = { vm.setStudentAttendanceStatus(st.id, "present") },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("Mark P", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Re-Scan / Mark Present Bar (Matches Screenshot 2)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { vm.openSubRoute(TeacherSubRoute.FACE_SCAN_ATTENDANCE) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Face, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Re-Scan / Mark Present", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else {
                // PREVIOUS ATTENDANCE VIEW (Fixed so tab works cleanly!)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val yest = LocalDate.now().minusDays(1).toString()
                    val twoDays = LocalDate.now().minusDays(2).toString()
                    listOf(yest to "Yesterday", twoDays to twoDays).forEach { (dt, lbl) ->
                        FilterChip(
                            selected = state.previousAttendanceDate == dt,
                            onClick = { vm.loadPreviousAttendance(dt) },
                            label = { Text(lbl, fontSize = 11.5.sp) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val prevList = state.previousAttendanceStudents
                    if (prevList.isEmpty()) {
                        item {
                            EmptyStateCard("No Records Found", "No attendance records available for ${state.previousAttendanceDate}.")
                        }
                    } else {
                        items(prevList, key = { it.id }) { st ->
                            GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Roll ${st.rollNo} · ${st.fullName}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Date: ${state.previousAttendanceDate}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    GuruPillBadge(
                                        label = st.status.replaceFirstChar { it.uppercase() },
                                        fgColor = if (st.status == "present") g.presentFg else g.absentFg,
                                        bgColor = if (st.status == "present") g.presentBg else g.absentBg
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    TextButton(
                                        onClick = { pendingCorrectionStudent = st },
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Icon(Icons.Outlined.EditCalendar, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Correct", fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Manual Attendance Fast Roll-by-Roll Roster Sheet
    if (state.showManualAttendanceSheet) {
        var notifyParents by remember { mutableStateOf(true) }
        val filtered = remember(state.attendanceStudents, state.attendanceSearchQuery) {
            val q = state.attendanceSearchQuery.trim()
            if (q.isBlank()) state.attendanceStudents
            else state.attendanceStudents.filter {
                it.fullName.contains(q, ignoreCase = true) || it.rollNo.contains(q, ignoreCase = true)
            }
        }
        ModalBottomSheet(onDismissRequest = { vm.setManualSheetVisible(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Manual Roll Attendance", fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
                        Text("$currentClass-$currentSec · ${state.attendanceDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = vm::markAllStudentsPresent) {
                        Icon(Icons.Outlined.Check, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("All Present", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = state.attendanceSearchQuery,
                    onValueChange = vm::updateAttendanceSearch,
                    placeholder = { Text("Search roll no or name...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { st ->
                        GuruCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    GuruInitialsAvatar(name = st.fullName, size = 34.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("${st.rollNo}. ${st.fullName}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Overall: ${st.attendancePct}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("present" to "P", "absent" to "A", "late" to "L").forEach { (code, tag) ->
                                        FilterChip(
                                            selected = st.status == code,
                                            onClick = { vm.setStudentAttendanceStatus(st.id, code) },
                                            label = { Text(tag, fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Send WhatsApp/Push to Absent Parents", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                    Switch(checked = notifyParents, onCheckedChange = { notifyParents = it })
                }

                Button(
                    onClick = { vm.submitAttendance(notifyParents) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                ) {
                    Text("Save & Submit Attendance (${state.attendanceStudents.size})", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    pendingCorrectionStudent?.let { stu ->
        var reqStatus by remember { mutableStateOf(if (stu.status == "absent") "present" else "absent") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingCorrectionStudent = null },
            title = { Text("Request Attendance Correction", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${stu.fullName} (Roll ${stu.rollNo}) · ${state.previousAttendanceDate}", fontSize = 12.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("present", "absent", "late").forEach { code ->
                            FilterChip(
                                selected = reqStatus == code,
                                onClick = { reqStatus = code },
                                label = { Text(code.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Correction Reason *") },
                        placeholder = { Text("e.g. Attended medical test, mark present") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.requestCorrectionForPreviousDay(stu, reqStatus, reason)
                        pendingCorrectionStudent = null
                    },
                    enabled = reason.isNotBlank()
                ) { Text("Submit Request") }
            },
            dismissButton = {
                TextButton(onClick = { pendingCorrectionStudent = null }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Live CameraX + ML Kit + 128-D WebGL Classroom Face Attendance Scanner.
 */
@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun TeacherFaceScanAttendanceScreen(
    state: TeacherUiState,
    vm: TeacherViewModel,
    onBack: () -> Unit
) {
    val g = LocalGuruColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentClass = state.classes.firstOrNull { it.id == state.selectedClassId }?.name ?: "Class"
    val currentSec = state.sections.firstOrNull { it.id == state.selectedSectionId }?.name ?: ""
    val absentees = state.attendanceStudents.filter { it.status == "absent" }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val hasHardwareCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    val camPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPerm = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) camPermLauncher.launch(Manifest.permission.CAMERA)
    }

    var useFrontCamera by remember { mutableStateOf(false) }
    var faceDetected by remember { mutableStateOf(false) }
    var stableFrames by remember { mutableIntStateOf(0) }
    var scanProgress by remember { mutableFloatStateOf(0f) }
    var submittedForVerify by remember { mutableStateOf(false) }
    var localNotice by remember { mutableStateOf<String?>(null) }

    val frameLock = remember { Any() }
    var latestCapturedBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isDisposed by remember { mutableStateOf(false) }
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = scanProgress,
        animationSpec = tween(durationMillis = 180),
        label = "teacherFaceProgress"
    )
    val detector = remember {
        val opts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .enableTracking()
            .build()
        FaceDetection.getClient(opts)
    }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed = true
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            runCatching { detector.close() }
            runCatching { analyzerExecutor.shutdown() }
            synchronized(frameLock) {
                latestCapturedBitmaps.forEach { it.recycle() }
                latestCapturedBitmaps = emptyList()
            }
        }
    }

    LaunchedEffect(hasCameraPerm, hasHardwareCamera, useFrontCamera) {
        if (!hasCameraPerm || !hasHardwareCamera) return@LaunchedEffect
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            if (isDisposed) return@addListener
            val cameraProvider = runCatching { cameraProviderFuture.get() }.getOrNull() ?: return@addListener
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null && !submittedForVerify && !state.isVerifyingFace && !isDisposed) {
                    val rot = imageProxy.imageInfo.rotationDegrees
                    val input = InputImage.fromMediaImage(mediaImage, rot)
                    detector.process(input)
                        .addOnSuccessListener { faces ->
                            val validFaces = faces.filter { it.boundingBox.width() > 36 && it.boundingBox.height() > 36 }.take(4)
                            if (validFaces.isNotEmpty()) {
                                val crops = runCatching {
                                    val raw = imageProxy.toBitmap()
                                    val upright = rotateTeacherBitmap(raw, rot.toFloat())
                                    validFaces.map { f -> cropTeacherFace(upright, f.boundingBox, maxSide = 224) }
                                }.getOrNull().orEmpty()
                                if (crops.isNotEmpty()) {
                                    synchronized(frameLock) {
                                        if (!isDisposed) {
                                            latestCapturedBitmaps.forEach { it.recycle() }
                                            latestCapturedBitmaps = crops
                                        }
                                    }
                                    mainExecutor.execute {
                                        if (!isDisposed) {
                                            faceDetected = true
                                            localNotice = null
                                            stableFrames = 1
                                            scanProgress = 1f
                                        }
                                    }
                                }
                            } else {
                                mainExecutor.execute {
                                    if (!isDisposed) {
                                        faceDetected = false
                                        stableFrames = 0
                                        scanProgress = 0f
                                    }
                                }
                            }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                } else {
                    imageProxy.close()
                }
            }
            val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            runCatching {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            }
        }, mainExecutor)
    }

    fun triggerCapture() {
        if (submittedForVerify || state.isVerifyingFace) return
        val jpegs = synchronized(frameLock) { latestCapturedBitmaps.mapNotNull { encodeTeacherJpeg(it) }.filter { it.isNotEmpty() } }
        if (jpegs.isEmpty()) {
            localNotice = "Hold camera towards student(s)..."
            return
        }
        vm.clearFaceFeedback()
        localNotice = null
        submittedForVerify = true
        scanProgress = 1f
        vm.verifyMultiFacesAndMarkPresent(jpegs)
    }

    fun resetForNextStudent() {
        vm.clearFaceFeedback()
        localNotice = null
        submittedForVerify = false
        stableFrames = 0
        scanProgress = 0f
    }

    LaunchedEffect(stableFrames, state.isVerifyingFace, submittedForVerify) {
        if (stableFrames >= 1 && !submittedForVerify && !state.isVerifyingFace) {
            triggerCapture()
        }
    }

    // Auto-ready for next student(s) in <1 sec after each match
    LaunchedEffect(submittedForVerify, state.isVerifyingFace, state.faceMatchSuccess, state.faceMatchError) {
        if (submittedForVerify && !state.isVerifyingFace && (!state.faceMatchSuccess.isNullOrBlank() || !state.faceMatchError.isNullOrBlank())) {
            kotlinx.coroutines.delay(650)
            submittedForVerify = false
            stableFrames = 0
            scanProgress = 0f
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = "Face Scan Attendance",
            subtitle = "$currentClass-$currentSec · ${state.faceRoster.size} Enrolled Faces",
            showBack = true,
            onBack = onBack,
            trailingContent = {
                IconButton(onClick = { useFrontCamera = !useFrontCamera; resetForNextStudent() }) {
                    Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GuruCard(modifier = Modifier.fillMaxWidth(), containerColor = g.headerGradientStart) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(color = Color.White.copy(alpha = 0.22f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 12f, cap = StrokeCap.Round))
                                drawArc(
                                    color = when {
                                        !state.faceMatchError.isNullOrBlank() -> Color(0xFFF87171)
                                        !state.faceMatchSuccess.isNullOrBlank() || state.isVerifyingFace -> Color(0xFF4ADE80)
                                        faceDetected -> Color(0xFF38BDF8)
                                        else -> Color(0xFFFBBF24)
                                    },
                                    startAngle = -90f,
                                    sweepAngle = (animatedProgress * 360f).coerceIn(0f, 360f),
                                    useCenter = false,
                                    style = Stroke(width = 12f, cap = StrokeCap.Round)
                                )
                            }
                            Box(
                                modifier = Modifier.size(190.dp).clip(CircleShape).background(Color(0xFF0A192F)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    !hasCameraPerm -> Icon(Icons.Outlined.Face, null, tint = Color.White, modifier = Modifier.size(48.dp))
                                    !hasHardwareCamera -> Icon(Icons.Outlined.NoPhotography, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(48.dp))
                                    else -> AndroidView(modifier = Modifier.fillMaxSize(), factory = { previewView })
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        val statusText = when {
                            !hasCameraPerm -> "Allow camera permission to scan student faces"
                            !state.faceMatchSuccess.isNullOrBlank() -> state.faceMatchSuccess
                            !state.faceMatchError.isNullOrBlank() -> state.faceMatchError
                            !localNotice.isNullOrBlank() -> localNotice!!
                            state.isVerifyingFace -> "Verifying 128-D face match with ERP..."
                            faceDetected -> "Face detected · Scanning (${(animatedProgress * 100).toInt()}%)"
                            else -> "Point camera at student's face in good lighting"
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            if (state.isVerifyingFace) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                            } else if (!state.faceMatchError.isNullOrBlank()) {
                                Icon(Icons.Outlined.ErrorOutline, null, tint = Color(0xFFFECACA), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                            } else if (!state.faceMatchSuccess.isNullOrBlank()) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(statusText, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, textAlign = TextAlign.Center)
                        }

                        Spacer(Modifier.height(10.dp))
                        when {
                            !hasCameraPerm -> Button(onClick = { camPermLauncher.launch(Manifest.permission.CAMERA) }) {
                                Text("Allow Camera Permission", fontWeight = FontWeight.Bold)
                            }
                            !state.faceMatchSuccess.isNullOrBlank() || !state.faceMatchError.isNullOrBlank() -> Button(
                                onClick = { resetForNextStudent() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scan Next Student", fontWeight = FontWeight.Bold)
                            }
                            else -> Button(
                                onClick = { triggerCapture() },
                                enabled = faceDetected && !state.isVerifyingFace && !submittedForVerify,
                                colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                            ) {
                                Text(if (state.isVerifyingFace) "Verifying..." else "Capture & Mark Present", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text("Absent / Unverified Students (${absentees.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            if (absentees.isEmpty()) {
                item {
                    EmptyStateCard("All Verified Present", "Every student in $currentClass-$currentSec is already marked Present.")
                }
            } else {
                items(absentees, key = { it.id }) { st ->
                    GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                GuruInitialsAvatar(name = st.fullName, size = 38.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Roll ${st.rollNo} · ${st.fullName}", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                    Text("Admission ${st.admissionNo}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Button(
                                onClick = { vm.setStudentAttendanceStatus(st.id, "present") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                            ) {
                                Text("Mark Present", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun rotateTeacherBitmap(source: Bitmap, degrees: Float): Bitmap {
    if (degrees == 0f) return source
    val m = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, m, true)
}

private fun cropTeacherFace(source: Bitmap, box: android.graphics.Rect, maxSide: Int = 224): Bitmap {
    val w = source.width
    val h = source.height
    val padX = (box.width() * 0.38f).toInt()
    val padY = (box.height() * 0.38f).toInt()
    val left = (box.left - padX).coerceIn(0, (w - 2).coerceAtLeast(0))
    val top = (box.top - padY).coerceIn(0, (h - 2).coerceAtLeast(0))
    val right = (box.right + padX).coerceIn((left + 2).coerceAtMost(w), w)
    val bottom = (box.bottom + padY).coerceIn((top + 2).coerceAtMost(h), h)
    val cropped = Bitmap.createBitmap(source, left, top, (right - left).coerceAtLeast(1), (bottom - top).coerceAtLeast(1))
    val scale = minOf(maxSide.toFloat() / cropped.width.coerceAtLeast(1), maxSide.toFloat() / cropped.height.coerceAtLeast(1), 1f)
    return if (scale < 1f) {
        Bitmap.createScaledBitmap(cropped, (cropped.width * scale).toInt().coerceAtLeast(1), (cropped.height * scale).toInt().coerceAtLeast(1), true)
    } else cropped
}

private fun encodeTeacherJpeg(bitmap: Bitmap): ByteArray? = runCatching {
    val scale = minOf(260f / bitmap.width.coerceAtLeast(1), 260f / bitmap.height.coerceAtLeast(1), 1f)
    val scaled = if (scale < 1f) {
        Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt().coerceAtLeast(1), (bitmap.height * scale).toInt().coerceAtLeast(1), true)
    } else bitmap
    ByteArrayOutputStream().also { scaled.compress(Bitmap.CompressFormat.JPEG, 84, it) }.toByteArray()
}.getOrNull()
