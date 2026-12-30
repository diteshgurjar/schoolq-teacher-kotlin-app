package com.educore.teacher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.screens.TeacherAttendanceScreen
import com.educore.teacher.ui.screens.TeacherChatScreen
import com.educore.teacher.ui.screens.TeacherFaceScanAttendanceScreen
import com.educore.teacher.ui.screens.TeacherHomeScreen
import com.educore.teacher.ui.screens.TeacherHomeworkDiaryScreen
import com.educore.teacher.ui.screens.TeacherLeaveScreen
import com.educore.teacher.ui.screens.TeacherMarksEntryScreen
import com.educore.teacher.ui.screens.TeacherNotificationsScreen
import com.educore.teacher.ui.screens.TeacherProfileScreen
import com.educore.teacher.ui.screens.TeacherSalarySlipScreen
import com.educore.teacher.ui.screens.TeacherSessionsScreen
import com.educore.teacher.ui.screens.TeacherStudentDirectoryScreen
import com.educore.teacher.ui.screens.TeacherStudentProfileScreen
import com.educore.teacher.ui.screens.TeacherSyllabusLessonsScreen
import com.educore.teacher.ui.screens.TeacherTimetableScreen
import com.educore.teacher.ui.screens.TeacherUpcomingExamsScreen
import com.educore.teacher.ui.theme.LocalGuruColors

/**
 * Root shell coordinating the 4 primary GuruTrack bottom tabs (Home, Attendance, Exams, Profile)
 * and all dedicated full-screen sub-routes cleanly without state loss.
 */
@Composable
fun TeacherShell(state: TeacherUiState, vm: TeacherViewModel) {
    val g = LocalGuruColors.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (state.subRoute != TeacherSubRoute.FACE_SCAN_ATTENDANCE) {
                val unreadChat = state.chatGroups.sumOf { it.unreadCount }
                val unreadNotifs = state.notifications.count { !it.isRead }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(0.8.dp, g.cardBorder),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navItems = listOf(
                            Triple(TeacherTab.HOME, Pair(Icons.Filled.Home, Icons.Outlined.Home), 0),
                            Triple(TeacherTab.MESSAGES, Pair(Icons.Filled.Forum, Icons.Outlined.Forum), unreadChat),
                            Triple(TeacherTab.NOTICES, Pair(Icons.Filled.Campaign, Icons.Outlined.Campaign), unreadNotifs),
                            Triple(TeacherTab.PROFILE, Pair(Icons.Filled.Person, Icons.Outlined.Person), 0)
                        )
                        navItems.forEach { (tab, icons, badge) ->
                            val selected = state.activeTab == tab && state.subRoute == TeacherSubRoute.NONE
                            val fg = if (selected) g.headerGradientEnd else MaterialTheme.colorScheme.onSurfaceVariant
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { vm.selectTab(tab) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) g.headerGradientEnd.copy(alpha = 0.12f) else Color.Transparent)
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = tab.label,
                                        tint = fg,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    if (badge > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(g.absentFg)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (state.subRoute) {
                TeacherSubRoute.ATTENDANCE -> TeacherAttendanceScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.MARKS_ENTRY -> TeacherMarksEntryScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.UPCOMING_EXAMS -> TeacherUpcomingExamsScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.STUDENT_DIRECTORY -> TeacherStudentDirectoryScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.STUDENT_PROFILE -> TeacherStudentProfileScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.TIMETABLE -> TeacherTimetableScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.SALARY -> TeacherSalarySlipScreen(state) { vm.handleBackPress() }
                TeacherSubRoute.HOMEWORK -> TeacherHomeworkDiaryScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.SYLLABUS -> TeacherSyllabusLessonsScreen(state, vm, initialTab = 0) { vm.handleBackPress() }
                TeacherSubRoute.LESSONS -> TeacherSyllabusLessonsScreen(state, vm, initialTab = 1) { vm.handleBackPress() }
                TeacherSubRoute.LEAVE -> TeacherLeaveScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.CHAT -> TeacherChatScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.NOTIFICATIONS -> TeacherNotificationsScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.SESSIONS -> TeacherSessionsScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.FACE_SCAN_ATTENDANCE -> TeacherFaceScanAttendanceScreen(state, vm) { vm.handleBackPress() }
                TeacherSubRoute.NONE -> {
                    when (state.activeTab) {
                        TeacherTab.HOME -> TeacherHomeScreen(state, vm)
                        TeacherTab.MESSAGES -> TeacherChatScreen(state, vm) { vm.selectTab(TeacherTab.HOME) }
                        TeacherTab.NOTICES -> TeacherNotificationsScreen(state, vm, isTab = true) { vm.selectTab(TeacherTab.HOME) }
                        TeacherTab.PROFILE -> TeacherProfileScreen(state, vm)
                    }
                }
            }

            // Floating Feedback Banner (Success / Error toast strip at bottom of active viewport)
            val bannerMsg = state.errorMessage ?: state.actionMessage
            if (!bannerMsg.isNullOrBlank()) {
                val isErr = state.errorMessage != null
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isErr) g.absentBg else g.presentBg,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bannerMsg,
                            color = if (isErr) g.absentFg else g.presentFg,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = vm::clearBanner) {
                            Text("OK", color = if (isErr) g.absentFg else g.presentFg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
