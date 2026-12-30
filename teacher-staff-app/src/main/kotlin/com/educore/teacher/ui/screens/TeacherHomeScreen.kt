package com.educore.teacher.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.TeacherSubRoute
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
    val staffNotices = state.notices.filter {
        it.audience.equals("staff", true) || it.audience.equals("teachers", true) || it.audience.equals("all", true) || it.audience.isBlank()
    }.ifEmpty { state.notices }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GuruTopHeader(
            title = state.session.school.name.ifBlank { state.branding.schoolName.ifBlank { "Gurjar Public School" } },
            subtitle = "Teacher & Faculty Portal",
            unreadAlerts = unreadCount,
            onNotificationsClick = { vm.openSubRoute(TeacherSubRoute.NOTIFICATIONS) }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Compact Teacher Profile + Daily Stats Card
            GuruCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuruInitialsAvatar(
                        name = user.fullName.ifBlank { "Faculty Member" },
                        size = 44.dp,
                        photoUrl = state.dashboard.staffPhotoUrl.ifBlank { user.avatarUrl }
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.fullName.ifBlank { "Faculty Member" },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.roleLabel.ifBlank { dash.primaryClassLabel.ifBlank { "Faculty Member" } },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { vm.staffCheckIn(if (dash.checkInStatus == "present") "out" else "in") }
                    ) {
                        GuruPillBadge(
                            label = if (dash.checkInStatus == "present") "Checked In" else "Check In",
                            fgColor = if (dash.checkInStatus == "present") g.presentFg else g.warningFg,
                            bgColor = if (dash.checkInStatus == "present") g.presentBg else g.warningBg
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = g.cardBorder)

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

            // 2. Non-Scrollable 3-Column Grid (Matches Student App 3-icons-per-row style)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GuruDashboardTile(
                        title = "Attendance",
                        icon = Icons.Outlined.HowToReg,
                        iconTint = GuruPalette.NavyPrimary,
                        onClick = { vm.openSubRoute(TeacherSubRoute.ATTENDANCE) },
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
                    GuruDashboardTile(
                        title = "Exams",
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = GuruPalette.RoyalBlue,
                        onClick = { vm.openSubRoute(TeacherSubRoute.UPCOMING_EXAMS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GuruDashboardTile(
                        title = "Students",
                        icon = Icons.Outlined.Groups,
                        iconTint = Color(0xFF0F766E),
                        onClick = { vm.openSubRoute(TeacherSubRoute.STUDENT_DIRECTORY) },
                        modifier = Modifier.weight(1f)
                    )
                    GuruDashboardTile(
                        title = "Homework",
                        icon = Icons.AutoMirrored.Outlined.Assignment,
                        iconTint = Color(0xFF4338CA),
                        badgeCount = dash.pendingHomeworkReviews,
                        onClick = { vm.openSubRoute(TeacherSubRoute.HOMEWORK) },
                        modifier = Modifier.weight(1f)
                    )
                    GuruDashboardTile(
                        title = "Syllabus",
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        iconTint = Color(0xFFD97706),
                        onClick = { vm.openSubRoute(TeacherSubRoute.SYLLABUS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Staff Notices filling remaining Home space
            GuruCard(modifier = Modifier.weight(1f).fillMaxWidth(), padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Staff Notices", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = { vm.openSubRoute(TeacherSubRoute.NOTIFICATIONS) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Text("View All", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp), color = g.cardBorder)

                if (staffNotices.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("No Staff Notices", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Important faculty circulars and alerts will appear here.",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(staffNotices, key = { it.id }) { n ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = g.mutedTileBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            n.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(n.publishAt, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (n.body.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(n.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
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
