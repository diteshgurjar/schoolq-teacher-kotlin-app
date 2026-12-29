package com.educore.teacher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.data.ForgotPasswordUiState
import com.educore.teacher.data.LoginMode
import com.educore.teacher.ui.TeacherUiState
import com.educore.teacher.ui.TeacherViewModel
import com.educore.ui.theme.EduColors

@Composable
fun TeacherLoginScreen(
    uiState: TeacherUiState,
    vm: TeacherViewModel
) {
    var identifier by remember(uiState.rememberedIdentifier) {
        mutableStateOf(uiState.rememberedIdentifier)
    }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var showSupportDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val passwordFocus = remember { FocusRequester() }

    val navy = EduColors.DriverNavy
    val royalBlue = EduColors.DriverRoyalBlue
    val waGreen = EduColors.WhatsAppGreen

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEFF5FF),
                        Color(0xFFF8FAFE),
                        Color.White
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFDBEAFE).copy(alpha = 0.45f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.08f, size.height * 0.05f)
            )
            drawCircle(
                color = Color(0xFFE0ECFF).copy(alpha = 0.35f),
                radius = size.width * 0.25f,
                center = Offset(size.width * 0.94f, size.height * 0.14f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.loginMode == LoginMode.PASSWORD || uiState.otpLogin.step == 2) {
                    IconButton(
                        onClick = {
                            if (uiState.otpLogin.step == 2) vm.backToOtpPhoneStep()
                            else vm.setLoginMode(LoginMode.WHATSAPP_OTP)
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = navy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.size(38.dp))
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFFDCE6F7))
                ) {
                    Text(
                        text = "Teacher Portal",
                        color = royalBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, Color(0xFFBFDBFE))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.School,
                            contentDescription = "School Logo",
                            tint = navy,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = uiState.branding.schoolName.ifBlank { "Vidya Bharati Public School" },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.width(24.dp),
                        thickness = 1.5.dp,
                        color = royalBlue.copy(alpha = 0.65f)
                    )
                    Text(
                        text = uiState.branding.tagline.ifBlank { "Faculty Portal" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = royalBlue,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.width(24.dp),
                        thickness = 1.5.dp,
                        color = royalBlue.copy(alpha = 0.65f)
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (uiState.loginMode == LoginMode.WHATSAPP_OTP) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Login with ",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = navy
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "WhatsApp OTP",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = waGreen
                            )
                            Box(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(2.5.dp)
                                    .background(waGreen, RoundedCornerShape(99.dp))
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5ECF6))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val activeError = uiState.otpLogin.error ?: uiState.errorMessage
                            if (!activeError.isNullOrBlank()) {
                                TeacherLoginBanner(text = activeError, isError = true)
                                Spacer(Modifier.height(10.dp))
                            } else if (!uiState.otpLogin.info.isNullOrBlank() || !uiState.actionMessage.isNullOrBlank()) {
                                TeacherLoginBanner(
                                    text = uiState.otpLogin.info ?: uiState.actionMessage.orEmpty(),
                                    isError = false
                                )
                                Spacer(Modifier.height(10.dp))
                            }

                            if (uiState.otpLogin.step == 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFD5DFEE)),
                                        modifier = Modifier.height(54.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("IN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEA580C))
                                            Spacer(Modifier.width(5.dp))
                                            Text("+91", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = navy)
                                        }
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    OutlinedTextField(
                                        value = uiState.otpLogin.identifier,
                                        onValueChange = { vm.updateOtpMobile(it) },
                                        modifier = Modifier.weight(1f),
                                        placeholder = {
                                            Text("Enter WhatsApp number", fontSize = 13.5.sp, color = Color(0xFF94A3B8))
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                focusManager.clearFocus()
                                                vm.sendWhatsAppLoginOtp("whatsapp")
                                            }
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = waGreen,
                                            unfocusedBorderColor = Color(0xFFD5DFEE),
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White
                                        )
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFECFDF5)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Outlined.VerifiedUser,
                                            contentDescription = null,
                                            tint = waGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Make sure your number is linked with school record",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF065F46),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        vm.sendWhatsAppLoginOtp("whatsapp")
                                    },
                                    enabled = !uiState.otpLogin.isSending,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = waGreen)
                                ) {
                                    if (uiState.otpLogin.isSending) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.Whatsapp, contentDescription = null, modifier = Modifier.size(19.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Send OTP on WhatsApp", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                                    }
                                }

                                if (uiState.otpLogin.emailFallbackAvailable) {
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { vm.sendWhatsAppLoginOtp("email") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (uiState.otpLogin.maskedEmail.isNotBlank()) {
                                                "Send OTP on Email (${uiState.otpLogin.maskedEmail})"
                                            } else "Try Registered Email OTP",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Enter 6-digit OTP sent to ${uiState.otpLogin.maskedTarget.ifBlank { uiState.otpLogin.identifier }}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = navy
                                )
                                Spacer(Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("6-Digit OTP") },
                                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = waGreen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.NumberPassword,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            vm.verifyWhatsAppLoginOtp(otpInput)
                                        }
                                    )
                                )

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { vm.backToOtpPhoneStep() }) {
                                        Text("Change Number", fontSize = 12.sp)
                                    }
                                    TextButton(
                                        onClick = { vm.sendWhatsAppLoginOtp(uiState.otpLogin.channel) },
                                        enabled = uiState.otpLogin.cooldownSeconds == 0 && !uiState.otpLogin.isSending
                                    ) {
                                        Text(
                                            text = if (uiState.otpLogin.cooldownSeconds > 0) {
                                                "Resend in ${uiState.otpLogin.cooldownSeconds}s"
                                            } else "Resend OTP",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (uiState.otpLogin.cooldownSeconds == 0) royalBlue else Color(0xFF94A3B8)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        vm.verifyWhatsAppLoginOtp(otpInput)
                                    },
                                    enabled = !uiState.otpLogin.isVerifying,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = waGreen)
                                ) {
                                    if (uiState.otpLogin.isVerifying) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("Verify & Open Dashboard", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    TeacherOrDividerRow()

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { vm.setLoginMode(LoginMode.PASSWORD) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFD5DFEE)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = navy)
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = royalBlue, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Login with ID & Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Color(0xFF64748B))
                    }
                } else {
                    Text("Welcome Back!", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = navy)
                    Text(
                        text = "Sign in to manage classes, attendance & marks",
                        fontSize = 12.5.sp,
                        color = royalBlue,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5ECF6))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (!uiState.errorMessage.isNullOrBlank()) {
                                TeacherLoginBanner(text = uiState.errorMessage, isError = true)
                                Spacer(Modifier.height(8.dp))
                            } else if (!uiState.actionMessage.isNullOrBlank()) {
                                TeacherLoginBanner(text = uiState.actionMessage, isError = false)
                                Spacer(Modifier.height(8.dp))
                            }

                            OutlinedTextField(
                                value = identifier,
                                onValueChange = { identifier = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Teacher ID / Mobile / Email", fontSize = 13.5.sp) },
                                leadingIcon = {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFEFF6FF),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Badge, contentDescription = null, tint = royalBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { passwordFocus.requestFocus() }
                                )
                            )

                            Spacer(Modifier.height(10.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(passwordFocus),
                                placeholder = { Text("Password", fontSize = 13.5.sp) },
                                leadingIcon = {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFEFF6FF),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = royalBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = Color(0xFF64748B)
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        vm.login(identifier, password)
                                    }
                                )
                            )

                            Spacer(Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { vm.setRememberMe(!uiState.rememberMe) }
                                ) {
                                    Checkbox(
                                        checked = uiState.rememberMe,
                                        onCheckedChange = { vm.setRememberMe(it) },
                                        colors = CheckboxDefaults.colors(checkedColor = royalBlue)
                                    )
                                    Text("Remember Me", fontSize = 12.5.sp, color = navy, fontWeight = FontWeight.Medium)
                                }

                                Text(
                                    text = "Forgot Password?",
                                    fontSize = 12.5.sp,
                                    color = royalBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clickable { vm.openForgotPassword(identifier) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp)
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    vm.login(identifier, password)
                                },
                                enabled = !uiState.isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = royalBlue)
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Login", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    TeacherOrDividerRow()
                    Spacer(Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.setLoginMode(LoginMode.WHATSAPP_OTP) },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFDCE6F7))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Whatsapp, contentDescription = null, tint = waGreen, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Login with WhatsApp OTP", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = navy)
                                Text("Get instant verification code on WhatsApp", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Color(0xFF64748B))
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showSupportDialog = true }
                ) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Need help? ", fontSize = 12.sp, color = Color(0xFF64748B))
                    Text("Support", fontSize = 12.sp, color = royalBlue, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = royalBlue, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Secure Teacher Login · Encrypted Session",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }

    if (uiState.forgotPassword.isOpen) {
        TeacherForgotPasswordDialog(
            state = uiState.forgotPassword,
            onDismiss = { vm.closeForgotPassword() },
            onSendOtp = { id, channel -> vm.sendForgotOtp(id, channel) },
            onVerifyOtp = { otp -> vm.verifyForgotOtpStep(otp) },
            onSubmitPassword = { p1, p2 -> vm.submitNewPasswordFromReset(p1, p2) }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("Faculty Login Support", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "If your WhatsApp mobile number is not linked or you cannot access your Teacher ID, please contact the School Administration Office.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (uiState.branding.phone.isNotBlank()) {
                        Text(
                            "School Helpline: ${uiState.branding.phone}",
                            fontWeight = FontWeight.SemiBold,
                            color = royalBlue
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun TeacherOrDividerRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFDCE3EE))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                "OR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFDCE3EE))
    }
}

@Composable
private fun TeacherLoginBanner(text: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (isError) Color(0xFFFEF2F2) else Color(0xFFECFDF5),
        border = BorderStroke(1.dp, if (isError) Color(0xFFFECACA) else Color(0xFFA7F3D0))
    ) {
        Text(
            text = text,
            color = if (isError) Color(0xFFB91C1C) else Color(0xFF047857),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun TeacherForgotPasswordDialog(
    state: ForgotPasswordUiState,
    onDismiss: () -> Unit,
    onSendOtp: (String, String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onSubmitPassword: (String, String) -> Unit
) {
    var idInput by remember(state.identifier) { mutableStateOf(state.identifier) }
    var otpInput by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var showPwd by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (state.step) {
                    1 -> "Reset Teacher Password"
                    2 -> "Verify Security OTP"
                    3 -> "Create New Password"
                    else -> "Password Updated"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!state.error.isNullOrBlank()) {
                    TeacherLoginBanner(state.error, isError = true)
                } else if (!state.info.isNullOrBlank()) {
                    TeacherLoginBanner(state.info, isError = false)
                }

                when (state.step) {
                    1 -> {
                        Text(
                            "Enter your registered WhatsApp mobile number, Email, or Teacher ID.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = idInput,
                            onValueChange = { idInput = it },
                            label = { Text("Mobile / Email / Teacher ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    2 -> {
                        Text(
                            "Enter the 6-digit OTP sent to ${state.maskedTarget.ifBlank { state.identifier }}.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("6-Digit OTP") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (state.emailFallbackAvailable && state.channel != "email") {
                                TextButton(onClick = { onSendOtp(state.identifier, "email") }) {
                                    Text("Use Email OTP", fontSize = 12.sp)
                                }
                            }
                            TextButton(
                                onClick = { onSendOtp(state.identifier, state.channel) },
                                enabled = state.cooldownSeconds == 0 && !state.isBusy
                            ) {
                                Text(
                                    if (state.cooldownSeconds > 0) "Resend (${state.cooldownSeconds}s)" else "Resend OTP",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    3 -> {
                        OutlinedTextField(
                            value = newPwd,
                            onValueChange = { newPwd = it },
                            label = { Text("New Password (min 6 chars)") },
                            visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPwd = !showPwd }) {
                                    Icon(if (showPwd) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPwd,
                            onValueChange = { confirmPwd = it },
                            label = { Text("Confirm New Password") },
                            visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    4 -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = EduColors.Success)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Your password has been reset successfully. Please sign in with your new password.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (state.step) {
                        1 -> onSendOtp(idInput, "auto")
                        2 -> onVerifyOtp(otpInput)
                        3 -> onSubmitPassword(newPwd, confirmPwd)
                        else -> onDismiss()
                    }
                },
                enabled = !state.isBusy
            ) {
                Text(
                    when (state.step) {
                        1 -> "Send OTP"
                        2 -> "Verify OTP"
                        3 -> "Reset Password"
                        else -> "Back to Login"
                    }
                )
            }
        },
        dismissButton = {
            if (state.step < 4) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
