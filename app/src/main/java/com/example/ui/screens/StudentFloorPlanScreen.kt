package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SbblUiState
import com.example.ui.components.LibraryFloorPlanView
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.bounceClickScale
import com.example.ui.components.deskPositionLabel
import com.example.ui.components.zoneForSeat
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft

@Composable
fun StudentFloorPlanScreen(
    state: SbblUiState,
    onConfirmSeat: (Int) -> Unit,
    onReleaseSeat: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val student = state.currentStudent ?: return
    val occupiedMap = remember(state.seatSlots, state.currentStudent) {
        state.studentFloorPlanMap
    }
    var selectedSeat by remember { mutableStateOf<Int?>(null) }
    var showConfirmSwitch by remember { mutableStateOf(false) }
    var showConfirmRelease by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SbblBackHeader(
                title = "80-Seat Floor Plan",
                onBack = onBack,
                bottomPadding = 34.dp
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .offset(y = (-18).dp)
            ) {
                LibraryFloorPlanView(
                    occupiedMap = occupiedMap,
                    currentStudentSeat = student.seat,
                    selectedSeat = selectedSeat,
                    isAdminView = false,
                    onSeatTap = { seatNo ->
                        selectedSeat = if (selectedSeat == seatNo) null else seatNo
                    },
                    bottomPaddingDp = if (selectedSeat != null) 188 else 28,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Floating sticky selection action card at bottom
        AnimatedVisibility(
            visible = selectedSeat != null,
            enter = slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            selectedSeat?.let { seatNo ->
                val occupant = occupiedMap[seatNo]
                val isMine = student.seat == seatNo
                val isFree = occupant == null
                val zone = zoneForSeat(seatNo)
                val sideLabel = deskPositionLabel(seatNo)

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            isMine -> BrandGold
                            isFree -> StatusGreen
                            else -> BrandLine
                        }
                    ),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isMine -> BrandBlack
                                            isFree -> StatusGreenSoft
                                            else -> BrandGoldSoft
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#$seatNo",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = when {
                                        isMine -> BrandGold
                                        isFree -> StatusGreen
                                        else -> BrandGoldDark
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = zone.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandBlack
                                )
                                Text(
                                    text = "$sideLabel · ${zone.amenities}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandMuted
                                )
                            }
                            when {
                                isMine -> StatusBadge("Your Seat", BrandGold, BrandBlack)
                                isFree -> StatusBadge("Available", StatusGreen, StatusGreenSoft, showDot = true)
                                else -> StatusBadge("Occupied", BrandGoldDark, BrandGoldSoft)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        when {
                            isFree -> {
                                val switching = student.seat != null
                                ShimmerGoldButton(
                                    text = if (switching) "Switch to Seat #$seatNo" else "Reserve Seat #$seatNo",
                                    onClick = { showConfirmSwitch = true },
                                    height = 48.dp,
                                    testTag = "confirm_student_seat_button",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (switching) Icons.Rounded.SwapHoriz else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                )
                            }
                            isMine -> {
                                OutlinedButton(
                                    onClick = { showConfirmRelease = true },
                                    border = BorderStroke(1.dp, StatusRed),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .bounceClickScale(0.96f)
                                        .testTag("release_student_seat_button")
                                ) {
                                    Icon(Icons.Rounded.Chair, contentDescription = null, tint = StatusRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Release My Seat (#$seatNo)", color = StatusRed)
                                }
                            }
                            else -> {
                                Surface(
                                    color = StatusRedSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = StatusRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Reserved by another student. Tap any green seat.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StatusRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmSwitch && selectedSeat != null) {
        val targetSeat = selectedSeat!!
        val zone = zoneForSeat(targetSeat)
        val prev = student.seat
        AlertDialog(
            onDismissRequest = { showConfirmSwitch = false },
            containerColor = Color.White,
            title = {
                Text(if (prev != null) "Switch to Seat #$targetSeat?" else "Confirm Seat #$targetSeat?")
            },
            text = {
                Text(
                    if (prev != null) {
                        "Your current Seat #$prev will be freed for other students and you'll move to Seat #$targetSeat (${zone.title})."
                    } else {
                        "Seat #$targetSeat in ${zone.title} (${deskPositionLabel(targetSeat)}) will be reserved under your Student ID (${student.id})."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSwitch = false
                        onConfirmSeat(targetSeat)
                        selectedSeat = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
                ) {
                    Text("Confirm Seat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSwitch = false }) {
                    Text("Cancel", color = BrandBlack)
                }
            }
        )
    }

    if (showConfirmRelease && student.seat != null) {
        val oldSeat = student.seat
        AlertDialog(
            onDismissRequest = { showConfirmRelease = false },
            containerColor = Color.White,
            title = { Text("Release Seat #$oldSeat?", color = StatusRed) },
            text = {
                Text("This desk will become available for other students. You can pick another open seat anytime.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmRelease = false
                        onReleaseSeat()
                        selectedSeat = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White)
                ) {
                    Text("Release Seat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmRelease = false }) {
                    Text("Keep Seat", color = BrandBlack)
                }
            }
        )
    }
}
