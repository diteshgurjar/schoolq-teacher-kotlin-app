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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.TeacherSubRoute
import com.educore.teacher.ui.TeacherTab
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruDashboardTile
import com.educore.teacher.ui.components.GuruInitialsAvatar
import com.educore.teacher.ui.components.GuruPillBadge
import com.educore.teacher.ui.components.GuruTopHeader
import com.educore.teacher.ui.theme.GuruPalette
import com.educore.teacher.ui.theme.LocalGuruColors

@Composable
fun TeacherHomeScreen(state: TeacherUiState, vm: TeacherViewModel) {
    val g = LocalGuruColors.current
    val dash = state.dashboard
    val user = state.session.user
    val unreadCount = state.notifications.count { !it.isRead }
    val activeSlot = dash.todayTimetable.firstOrNull { it.isActiveNow } ?: dash.todayTimetable.firstOrNull()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = state.session.school.name.ifBlank { state.branding.schoolName.ifBlank { "Gurjar Public School" } },
            subtitle = "Teacher & Faculty Portal",
            unreadAlerts = unreadCount,
            onNotificationsClick = { vm.openSubRoute(TeacherSubRoute.NOTIFICATIONS) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Teacher Profile + Daily Stats Card (Matches Screenshot 1 Top Card)
            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuruInitialsAvatar(
                            name = user.fullName.ifBlank { "Faculty Member" },
                            size = 50.dp,
                            photoUrl = state.dashboard.staffPhotoUrl.ifBlank { user.avatarUrl }
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.fullName.ifBlank { "Faculty Member" },
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = user.roleLabel.ifBlank { dash.primaryClassLabel.ifBlank { "Faculty Member" } },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        GuruPillBadge(
                            label = if (dash.checkInStatus == "present") "Checked In" else "Check In",
                            fgColor = if (dash.checkInStatus == "present") g.presentFg else g.warningFg,
                            bgColor = if (dash.checkInStatus == "present") g.presentBg else g.warningBg
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = g.cardBorder)

                    // Today: 3 Classes | Attendance: 94% | Pending Marks: 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeStatPill("Today", "${dash.assignedClassesCount} Classes")
                        VerticalSep()
                        HomeStatPill("Attendance", "${dash.averageAttendancePct}%")
                        VerticalSep()
                        HomeStatPill("Pending Marks", "${dash.pendingMarksCount}")
                    }
                }
            }

            // 2. Core 2x3 Navigation Grid matching GuruTrack Screenshot
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuruDashboardTile(
                            title = "Attendance",
                            icon = Icons.Outlined.HowToReg,
                            iconTint = GuruPalette.NavyPrimary,
                            onClick = { vm.selectTab(TeacherTab.ATTENDANCE) },
                            modifier = Modifier.weight(1f)
                        )
                        GuruDashboardTile(
                            title = "Marks Entry",
                            icon = Icons.Outlined.EditNote,
                            iconTint = GuruPalette.PresentGreen,
                            badgeCount = dash.pendingMarksCount,
                            onClick = { vm.openSubRoute(TeacherSubRoute.MARKS_ENTRY) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuruDashboardTile(
                            title = "Upcoming Exams",
                            icon = Icons.Outlined.CalendarMonth,
                            iconTint = GuruPalette.RoyalBlue,
                            onClick = { vm.openSubRoute(TeacherSubRoute.UPCOMING_EXAMS) },
                            modifier = Modifier.weight(1f)
                        )
                        GuruDashboardTile(
                            title = "Student Directory",
                            icon = Icons.Outlined.Groups,
                            iconTint = Color(0xFF0F766E),
                            onClick = { vm.openSubRoute(TeacherSubRoute.STUDENT_DIRECTORY) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuruDashboardTile(
                            title = "Time Table",
                            icon = Icons.Outlined.Schedule,
                            iconTint = Color(0xFFD97706),
                            onClick = { vm.openSubRoute(TeacherSubRoute.TIMETABLE) },
                            modifier = Modifier.weight(1f)
                        )
                        GuruDashboardTile(
                            title = if (dash.pendingHomeworkReviews > 0) "Homework (${dash.pendingHomeworkReviews})" else "Homework",
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            iconTint = Color(0xFF4338CA),
                            onClick = { vm.openSubRoute(TeacherSubRoute.HOMEWORK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Today's Schedule Card (Matches Screenshot 1 Bottom Card with "Active · Face Scan Required")
            item {
                GuruCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { vm.openSubRoute(TeacherSubRoute.TIMETABLE) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today's Schedule", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = { vm.openSubRoute(TeacherSubRoute.TIMETABLE) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("All Classes", fontSize = 12.sp)
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (activeSlot == null) {
                        Text(
                            "No classes scheduled for today.",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = g.mutedTileBg,
                            border = BorderStroke(1.dp, g.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${activeSlot.className} · ${activeSlot.subjectName}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = activeSlot.timeRange,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GuruPillBadge(
                                        label = if (activeSlot.requiresFaceScan) "Active · Face Scan Required" else "${activeSlot.periodName} · ${activeSlot.room}",
                                        fgColor = if (activeSlot.requiresFaceScan) g.presentFg else g.infoFg,
                                        bgColor = if (activeSlot.requiresFaceScan) g.presentBg else g.infoBg
                                    )
                                    TextButton(
                                        onClick = { vm.selectTab(TeacherTab.ATTENDANCE) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Outlined.Face, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Extra Faculty Tools (Homework, Daily Diary, Syllabus, Leave, Self Check-In) cleanly grouped
            item {
                GuruCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Classroom & Staff Actions", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { vm.openSubRoute(TeacherSubRoute.SALARY) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Salary Slip", fontSize = 11.5.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { vm.openSubRoute(TeacherSubRoute.SYLLABUS) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Syllabus & Plans", fontSize = 11.5.sp, maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.staffCheckIn(if (dash.checkInStatus == "present") "out" else "in") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (dash.checkInStatus == "present") GuruPalette.WarningAmber else g.presentFg
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (dash.checkInStatus == "present") "Check Out (${dash.checkInTime})" else "Staff Check In", fontSize = 11.5.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { vm.openSubRoute(TeacherSubRoute.LEAVE) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Outlined.EventAvailable, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Apply Leave", fontSize = 11.5.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (state.notices.isNotEmpty()) {
                item {
                    Text("Staff Notices", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                }
                items(state.notices.take(2), key = { it.id }) { n ->
                    GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(n.publishAt, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(n.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun VerticalSep() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(LocalGuruColors.current.cardBorder)
    )
}
