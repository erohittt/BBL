package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LibraryDefaults
import com.example.data.StudentEntity
import com.example.ui.components.AmbientGoldBackdrop
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.SbblBrandLogo
import com.example.ui.components.SbblCard
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.StudentAvatar
import com.example.ui.components.bounceClickScale
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.BrandSubtleText
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun sbblTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrandGold,
    unfocusedBorderColor = BrandLine,
    focusedLabelColor = BrandBlack,
    cursorColor = BrandGold,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedTextColor = BrandBlack,
    unfocusedTextColor = BrandBlack
)

@Composable
private fun HaloAnimatedLogo(
    sizeDp: Int = 112,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val transition = rememberInfiniteTransition(label = "logo_halo")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rot"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_breathe"
    )
    val baseMod = Modifier
        .size((sizeDp + 34).dp)
        .let { if (onClick != null) it.bounceClickScale(0.93f).clickable { onClick() } else it }
        .let { if (testTag != null) it.testTag(testTag) else it }

    Box(modifier = baseMod, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = breathe
                    scaleY = breathe
                }
        ) {
            val stroke = 2.dp.toPx()
            drawCircle(
                color = BrandGold.copy(alpha = 0.14f),
                style = Stroke(width = stroke)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, BrandGold.copy(alpha = 0.25f), BrandGold)
                ),
                startAngle = 0f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        SbblBrandLogo(size = sizeDp.dp, cornerRadius = 26.dp)
    }
}

@Composable
fun StudentLoginScreen(
    libraryName: String,
    onSignIn: (String, String) -> Unit,
    onOpenAdminLogin: () -> Unit
) {
    var studentId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }

    AmbientGoldBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedEntrance(delayMillis = 40, offsetYDp = 24) {
                    HaloAnimatedLogo(
                        sizeDp = 108,
                        onClick = onOpenAdminLogin,
                        testTag = "student_login_logo"
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                AnimatedEntrance(delayMillis = 120, offsetYDp = 18) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = libraryName,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = BrandGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(99.dp),
                            border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = "STUDENT PORTAL",
                                color = BrandGold,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))

                AnimatedEntrance(delayMillis = 200, offsetYDp = 28) {
                    SbblCard {
                        OutlinedTextField(
                            value = studentId,
                            onValueChange = { studentId = it },
                            label = { Text("Student ID or Mobile") },
                            placeholder = { Text("Example: SBL0001 or 10-digit mobile") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_login_id_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            placeholder = { Text("Enter your password") },
                            singleLine = true,
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPass = !showPass }) {
                                    Icon(
                                        imageVector = if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPass) "Hide password" else "Show password"
                                    )
                                }
                            },
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onSignIn(studentId, password) }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_login_password_input")
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        ShimmerGoldButton(
                            text = "Sign In",
                            onClick = { onSignIn(studentId, password) },
                            testTag = "student_sign_in_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Forgot your password? Ask the admin to reset it.",
                            color = BrandMuted,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                AnimatedEntrance(delayMillis = 300, offsetYDp = 16) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OutlinedButton(
                            onClick = onOpenAdminLogin,
                            border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(99.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .bounceClickScale(0.95f)
                                .testTag("open_admin_login_button")
                        ) {
                            Text(
                                text = "Open Admin Portal",
                                color = BrandGold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap the logo above or button to access Admin Login.",
                            color = Color(0xFF9399A6),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    libraryName: String,
    onSignIn: (String, String) -> Unit,
    onOpenReset: () -> Unit,
    onBackToStudent: () -> Unit
) {
    BackHandler { onBackToStudent() }

    var adminId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }

    AmbientGoldBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedEntrance(delayMillis = 40, offsetYDp = 24) {
                    HaloAnimatedLogo(sizeDp = 108)
                }
                Spacer(modifier = Modifier.height(14.dp))
                AnimatedEntrance(delayMillis = 120, offsetYDp = 18) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = libraryName,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = BrandGold.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(99.dp),
                            border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "ADMIN CONTROL",
                                color = BrandGold,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))

                AnimatedEntrance(delayMillis = 200, offsetYDp = 28) {
                    SbblCard {
                        OutlinedTextField(
                            value = adminId,
                            onValueChange = { adminId = it },
                            label = { Text("Admin ID") },
                            placeholder = { Text("Enter Admin ID") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_login_id_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            placeholder = { Text("Enter password") },
                            singleLine = true,
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPass = !showPass }) {
                                    Icon(
                                        imageVector = if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPass) "Hide password" else "Show password"
                                    )
                                }
                            },
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onSignIn(adminId, password) }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_login_password_input")
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        ShimmerGoldButton(
                            text = "Sign In as Admin",
                            onClick = { onSignIn(adminId, password) },
                            testTag = "admin_sign_in_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenReset,
                            border = BorderStroke(1.dp, BrandLine),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .bounceClickScale(0.96f)
                                .testTag("admin_forgot_button")
                        ) {
                            Text("Forgot ID or Password?", color = BrandBlack)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                AnimatedEntrance(delayMillis = 280, offsetYDp = 16) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .bounceClickScale(0.95f)
                                .clickable {
                                    adminId = LibraryDefaults.DEFAULT_ADMIN_ID
                                    password = LibraryDefaults.DEFAULT_ADMIN_PASS
                                }
                                .testTag("admin_autofill_chip")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ID: ${LibraryDefaults.DEFAULT_ADMIN_ID}",
                                        color = BrandGold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Pass: ${LibraryDefaults.DEFAULT_ADMIN_PASS}",
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap to auto-fill",
                                    color = BrandSubtleText.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onBackToStudent,
                            border = BorderStroke(0.dp, Color.Transparent),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("return_student_login_button")
                        ) {
                            Text("Return to Student Login", color = BrandSubtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminResetScreen(
    onResetPassword: (String, String) -> Unit,
    onResetId: (String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var currentId by rememberSaveable { mutableStateOf("") }
    var newPass by rememberSaveable { mutableStateOf("") }
    var currentPass by rememberSaveable { mutableStateOf("") }
    var newId by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .navigationBarsPadding()
            .imePadding()
    ) {
        SbblBackHeader(title = "Reset Admin Login", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedEntrance(delayMillis = 40) {
                SbblCard {
                    Text("Reset Password", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = currentId,
                        onValueChange = { currentId = it },
                        label = { Text("Current Admin ID") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password (min 8 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ShimmerGoldButton(
                        text = "Reset Password",
                        onClick = { onResetPassword(currentId, newPass) },
                        height = 48.dp
                    )
                }
            }

            AnimatedEntrance(delayMillis = 120) {
                SbblCard {
                    Text("Reset Admin ID", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newId,
                        onValueChange = { newId = it },
                        label = { Text("New Admin ID (min 5 chars)") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onResetId(currentPass, newId) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlack, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .bounceClickScale(0.96f)
                    ) {
                        Text("Reset Admin ID", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun SetStudentPasswordScreen(
    student: StudentEntity,
    onSavePassword: (String, String) -> Unit,
    onCancel: () -> Unit = {}
) {
    BackHandler { onCancel() }

    var newPass by rememberSaveable { mutableStateOf("") }
    var confirmPass by rememberSaveable { mutableStateOf("") }
    var showNewPass by rememberSaveable { mutableStateOf(false) }
    var showConfirmPass by rememberSaveable { mutableStateOf(false) }

    val trimmedNew = newPass.trim()
    val trimmedConfirm = confirmPass.trim()
    val hasMinLengthError = trimmedNew.isNotEmpty() && trimmedNew.length < 8
    val hasMismatchError = trimmedConfirm.isNotEmpty() && trimmedNew != trimmedConfirm

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        AnimatedEntrance(delayMillis = 40) {
            Column {
                Text("Create Your Password", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "This is your first login. Choose a private password (min 8 chars). Avoid extra spaces.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        AnimatedEntrance(delayMillis = 120) {
            SbblCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StudentAvatar(student = student, size = 50.dp)
                    Spacer(modifier = Modifier.padding(start = 12.dp))
                    Column {
                        Text(student.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            student.id,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = BrandMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New Password") },
                    placeholder = { Text("Minimum 8 characters") },
                    singleLine = true,
                    isError = hasMinLengthError,
                    supportingText = if (hasMinLengthError) {
                        { Text("At least 8 characters required") }
                    } else null,
                    visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showNewPass = !showNewPass }) {
                            Icon(
                                imageVector = if (showNewPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showNewPass) "Hide new password" else "Show new password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    colors = sbblTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pass_new_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = { Text("Confirm Password") },
                    placeholder = { Text("Re-enter new password") },
                    singleLine = true,
                    isError = hasMismatchError,
                    supportingText = if (hasMismatchError) {
                        { Text("Passwords do not match") }
                    } else null,
                    visualTransformation = if (showConfirmPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showConfirmPass = !showConfirmPass }) {
                            Icon(
                                imageVector = if (showConfirmPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showConfirmPass) "Hide confirm password" else "Show confirm password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSavePassword(newPass, confirmPass) }),
                    colors = sbblTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pass_confirm_input")
                )
                Spacer(modifier = Modifier.height(16.dp))
                ShimmerGoldButton(
                    text = "Save and Continue",
                    onClick = { onSavePassword(newPass, confirmPass) },
                    testTag = "set_pass_save_button"
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.dp, BrandLine),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("set_pass_cancel_button")
                ) {
                    Text("Back to Login", color = BrandBlack)
                }
            }
        }
    }
}
