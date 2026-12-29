package com.educore.teacher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.data.SchoolBrandingInfo
import com.educore.teacher.ui.components.GuruCard
import com.educore.teacher.ui.components.GuruSegmentedTabs
import com.educore.teacher.ui.theme.LocalGuruColors

@Composable
fun TeacherLoginScreen(
    defaultServerUrl: String,
    branding: SchoolBrandingInfo,
    isLoading: Boolean,
    errorMessage: String?,
    actionMessage: String?,
    otpChallengeIdentifier: String?,
    onLogin: (serverUrl: String, identifier: String, password: String) -> Unit,
    onSendLoginOtp: (serverUrl: String, identifier: String, channel: String) -> Unit,
    onVerifyLoginOtp: (serverUrl: String, identifier: String, otp: String) -> Unit,
    onForgotOtp: (serverUrl: String, identifier: String) -> Unit,
    onResetPasswordWithOtp: (serverUrl: String, identifier: String, otp: String, newPwd: String, confirmPwd: String) -> Unit
) {
    val g = LocalGuruColors.current
    val focusManager = LocalFocusManager.current

    var authMode by remember { mutableIntStateOf(0) } // 0 = ID & Password, 1 = WhatsApp OTP
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val schoolHeading = branding.schoolName.ifBlank { "Gurjar Public School" }
    val schoolSub = branding.tagline.ifBlank { "Faculty & Teacher ERP Portal" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(g.headerGradientStart, g.headerGradientEnd, MaterialTheme.colorScheme.background),
                    endY = 760f
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(72.dp),
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.School,
                        contentDescription = schoolHeading,
                        tint = g.headerGradientStart,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = schoolHeading,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$schoolSub · Teacher App",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            GuruCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                Text(
                    text = "Faculty Sign In",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Use your School Employee ID, Email, or WhatsApp Mobile",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                GuruSegmentedTabs(
                    tabs = listOf("ID & Password", "WhatsApp OTP"),
                    selectedIndex = authMode,
                    onSelect = { authMode = it }
                )
                Spacer(Modifier.height(12.dp))

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = g.absentBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, g.absentFg.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = g.absentFg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (!actionMessage.isNullOrBlank()) {
                    Surface(
                        color = g.presentBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = actionMessage,
                            color = g.presentFg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (authMode == 0) {
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it },
                        label = { Text("Employee ID, Email or Mobile") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                if (identifier.isNotBlank() && password.isNotBlank() && !isLoading) {
                                    onLogin(defaultServerUrl, identifier, password)
                                }
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                            Text("Remember me", fontSize = 12.5.sp)
                        }
                        TextButton(onClick = { showForgotDialog = true }) {
                            Text("Forgot Password?", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = { onLogin(defaultServerUrl, identifier, password) },
                        enabled = !isLoading && identifier.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = g.headerGradientEnd)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Sign In to Dashboard", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it },
                        label = { Text("Registered Mobile or Employee ID") },
                        leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    if (!otpChallengeIdentifier.isNullOrBlank()) {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { clean -> otpCode = clean.filter { it.isDigit() }.take(8) },
                            label = { Text("Enter 6-Digit OTP") },
                            leadingIcon = { Icon(Icons.Outlined.Sms, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onVerifyLoginOtp(defaultServerUrl, identifier, otpCode) },
                            enabled = !isLoading && identifier.isNotBlank() && otpCode.length >= 4,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Verify OTP & Sign In", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onSendLoginOtp(defaultServerUrl, identifier, "whatsapp") },
                            enabled = !isLoading && identifier.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Resend WhatsApp OTP", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    } else {
                        Button(
                            onClick = { onSendLoginOtp(defaultServerUrl, identifier, "whatsapp") },
                            enabled = !isLoading && identifier.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = g.presentFg)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Send Login OTP on WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onSendLoginOtp(defaultServerUrl, identifier, "email") },
                            enabled = !isLoading && identifier.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Send OTP via Registered Email", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Secure Faculty Access · $schoolHeading",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showForgotDialog) {
        var resetId by remember { mutableStateOf(identifier) }
        var step2 by remember { mutableStateOf(false) }
        var resetOtp by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Faculty Password", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (!step2) "Enter your registered Employee ID, Mobile, or Email to receive a verification OTP."
                        else "Enter the OTP and set a new password (min 6 characters).",
                        fontSize = 12.5.sp
                    )
                    OutlinedTextField(
                        value = resetId,
                        onValueChange = { resetId = it },
                        label = { Text("Registered ID / Mobile / Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (step2) {
                        OutlinedTextField(
                            value = resetOtp,
                            onValueChange = { c -> resetOtp = c.filter { it.isDigit() }.take(8) },
                            label = { Text("OTP Code") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPwd,
                            onValueChange = { newPwd = it },
                            label = { Text("New Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPwd,
                            onValueChange = { confirmPwd = it },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (!step2) {
                    Button(
                        onClick = {
                            onForgotOtp(defaultServerUrl, resetId)
                            step2 = true
                        },
                        enabled = resetId.isNotBlank()
                    ) { Text("Send OTP") }
                } else {
                    Button(
                        onClick = {
                            onResetPasswordWithOtp(defaultServerUrl, resetId, resetOtp, newPwd, confirmPwd)
                            showForgotDialog = false
                        },
                        enabled = resetId.isNotBlank() && resetOtp.length >= 4 && newPwd.length >= 6 && newPwd == confirmPwd
                    ) { Text("Update Password") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Cancel") }
            }
        )
    }
}
