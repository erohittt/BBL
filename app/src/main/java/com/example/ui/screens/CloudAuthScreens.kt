package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.FsStudentInvite
import com.example.ui.components.AmbientGoldBackdrop
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.SbblBrandLogo
import com.example.ui.components.SbblCard
import com.example.ui.components.SbblDarkHeader
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.bounceClickScale
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.BrandSubtleText
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.StatusRedText

@Composable
private fun CloudHaloLogo(sizeDp: Int = 112) {
    val transition = rememberInfiniteTransition(label = "cloud_logo_halo")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_halo_rot"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud_halo_breathe"
    )

    Box(
        modifier = Modifier.size((sizeDp + 36).dp),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = breathe
                    scaleY = breathe
                }
                .drawWithCache {
                    val stroke = 2.dp.toPx()
                    val trackColor = BrandGold.copy(alpha = 0.14f)
                    val trackStroke = Stroke(width = stroke)
                    val arcStroke = Stroke(width = stroke * 1.4f, cap = StrokeCap.Round)
                    val arcBrush = Brush.sweepGradient(
                        colors = listOf(Color.Transparent, BrandGold.copy(alpha = 0.25f), BrandGold)
                    )
                    onDrawBehind {
                        drawCircle(color = trackColor, style = trackStroke)
                        drawArc(
                            brush = arcBrush,
                            startAngle = 0f,
                            sweepAngle = 140f,
                            useCenter = false,
                            style = arcStroke
                        )
                    }
                }
        )
        SbblBrandLogo(size = sizeDp.dp, cornerRadius = 26.dp)
    }
}

@Composable
fun CloudAuthScreen(
    libraryName: String,
    isLoading: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit
) {
    AmbientGoldBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedEntrance(delayMillis = 40) {
                CloudHaloLogo(sizeDp = 108)
            }
            Spacer(modifier = Modifier.height(22.dp))
            AnimatedEntrance(delayMillis = 120) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StatusBadge(
                        label = "Real-Time Cloud Sync",
                        textColor = BrandGold,
                        backgroundColor = BrandGold.copy(alpha = 0.16f),
                        showDot = true,
                        pulseDot = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = libraryName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Seats, fee approvals, GPS attendance, and notices stay live across Admin and all 80 student phones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandSubtleText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 320.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            AnimatedEntrance(delayMillis = 200) {
                Surface(
                    color = Color(0xFF1B1C24),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                color = StatusRedSoft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = StatusRedText,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onSignInClick,
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandGold,
                                contentColor = BrandBlack
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .bounceClickScale(0.97f)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = BrandBlack,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Connecting...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Google Sign-In",
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Sign in with Google",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = StatusGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Powered by Google Sign-In & Firebase Cloud",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandSubtleText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedEntrance(delayMillis = 280) {
                Text(
                    text = "Students: tap Sign in with Google to pick your seat & track attendance.\nAdmin access: $BOOTSTRAPPED_ADMIN_EMAIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandSubtleText.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 320.dp)
                )
            }
        }
    }
}

@Composable
fun CloudResolvingScreen(libraryName: String) {
    AmbientGoldBackdrop(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                SbblBrandLogo(size = 84.dp, cornerRadius = 22.dp)
                CircularProgressIndicator(color = BrandGold, strokeWidth = 3.dp)
                Text(
                    text = "Syncing $libraryName...",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StudentOnboardingScreen(
    email: String,
    defaultName: String,
    invite: FsStudentInvite?,
    isBusy: Boolean,
    errorMessage: String?,
    onSubmit: (
        name: String,
        phone: String,
        exam: String,
        guardian: String,
        guardianPhone: String,
        address: String,
        dob: String,
        aadhaar: String
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var name by rememberSaveable(invite?.id, defaultName) {
        mutableStateOf(invite?.name?.ifBlank { null } ?: defaultName)
    }
    var phone by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.phone.orEmpty())
    }
    var exam by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.exam.orEmpty())
    }
    var guardian by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.guardian.orEmpty())
    }
    var guardianPhone by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.guardianPhone.orEmpty())
    }
    var address by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.address.orEmpty())
    }
    var dob by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.dob.orEmpty())
    }
    var aadhaar by rememberSaveable(invite?.id) {
        mutableStateOf(invite?.aadhaar.orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblDarkHeader(
            title = "Complete Your Profile",
            subtitle = email.ifBlank { "Google Account Verified" }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (invite != null) {
                AnimatedEntrance(delayMillis = 30) {
                    Surface(
                        color = StatusGreenSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StatusGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Pre-registered by Admin (${invite.studentId})",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusGreen
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = buildString {
                                    append("Your details are pre-filled.")
                                    val seatNo = invite.seat?.toInt()
                                    if (seatNo != null && seatNo in 1..80) {
                                        append(" Seat #$seatNo will be reserved automatically.")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandBlack
                            )
                        }
                    }
                }
            } else {
                AnimatedEntrance(delayMillis = 30) {
                    Surface(
                        color = BrandGoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "One-time setup! After saving, you can pick your seat from the live 80-seat floor plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandGoldDark,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = StatusRedSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = StatusRedText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AnimatedEntrance(delayMillis = 90) {
                SbblCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                            label = { Text("Mobile Number * (10 digits)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_phone_input")
                        )
                        OutlinedTextField(
                            value = exam,
                            onValueChange = { exam = it },
                            label = { Text("Exam Preparing For") },
                            placeholder = { Text("SSC CGL, UPSC, NEET, JEE...") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = { Text("Date of Birth (DD/MM/YYYY)") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guardian,
                            onValueChange = { guardian = it },
                            label = { Text("Guardian Name") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guardianPhone,
                            onValueChange = { guardianPhone = it.filter(Char::isDigit).take(10) },
                            label = { Text("Guardian Phone") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = aadhaar,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit).take(12)
                                aadhaar = digits.chunked(4).joinToString(" ")
                            },
                            label = { Text("Aadhaar Number (optional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address") },
                            maxLines = 2,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        ShimmerGoldButton(
                            text = if (isBusy) "Saving Profile..." else "Save & Enter Library",
                            enabled = !isBusy,
                            onClick = {
                                onSubmit(name, phone, exam, guardian, guardianPhone, address, dob, aadhaar)
                            },
                            testTag = "onboarding_submit_button"
                        )
                    }
                }
            }

            TextButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_sign_out_button")
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, tint = StatusRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Use a Different Google Account", color = StatusRed)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
