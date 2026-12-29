package com.educore.teacher

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.educore.core.notifications.NotificationChannels
import com.educore.teacher.ui.TeacherShell
import com.educore.teacher.ui.TeacherViewModel
import com.educore.teacher.ui.screens.TeacherLoginScreen
import com.educore.teacher.ui.theme.GuruTeacherTheme

class MainActivity : ComponentActivity() {
    private val vm: TeacherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationChannels.ensureAll(this)
        setContent {
            val state by vm.uiState.collectAsState()

            LaunchedEffect(state.session.isAuthenticated, state.darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                )
            }

            var lastBackMs by remember { mutableLongStateOf(0L) }
            BackHandler(enabled = true) {
                if (state.session.isAuthenticated && vm.handleBackPress()) {
                    return@BackHandler
                }
                val now = System.currentTimeMillis()
                if (now - lastBackMs < 2000L) {
                    finish()
                } else {
                    lastBackMs = now
                    Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }

            GuruTeacherTheme(darkTheme = state.darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Hardware-accelerated hidden 1dp WebView host for fast GPU WebGL face verification
                        AndroidView(
                            modifier = Modifier.size(1.dp).alpha(0f),
                            factory = { ctx -> vm.acquireFaceHostWebView(ctx) }
                        )

                        if (!state.session.isAuthenticated) {
                            TeacherLoginScreen(
                                defaultServerUrl = state.session.serverUrl,
                                branding = state.branding,
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage,
                                actionMessage = state.actionMessage,
                                otpChallengeIdentifier = state.otpChallengeIdentifier,
                                onLogin = { url, id, pass -> vm.login(url, id, pass) },
                                onSendLoginOtp = { url, id, ch -> vm.sendLoginOtp(url, id, ch) },
                                onVerifyLoginOtp = { url, id, otp -> vm.verifyLoginOtp(url, id, otp) },
                                onForgotOtp = { url, id -> vm.requestForgotOtp(url, id) },
                                onResetPasswordWithOtp = { url, id, otp, p1, p2 ->
                                    vm.resetPasswordWithOtp(url, id, otp, p1, p2)
                                }
                            )
                        } else {
                            TeacherShell(state = state, vm = vm)
                        }
                    }
                }
            }
        }
    }
}
