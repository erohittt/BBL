package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentEntity
import com.example.ui.theme.AiBlue
import com.example.ui.theme.AiBlueSoft
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldBorder
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusGreenSoft

enum class SeatZone(
    val label: String,
    val title: String,
    val range: IntRange,
    val amenities: String,
    val icon: ImageVector,
    val accent: Color,
    val accentBg: Color
) {
    ALL(
        label = "All",
        title = "Full Hall",
        range = 1..80,
        amenities = "80 Study Desks · Central Aisle",
        icon = Icons.Rounded.GridView,
        accent = BrandGoldDark,
        accentBg = BrandGoldSoft
    ),
    WINDOW(
        label = "Window",
        title = "Zone A · Window Row",
        range = 1..20,
        amenities = "Natural Light · Power Sockets",
        icon = Icons.Rounded.WbSunny,
        accent = BrandGoldDark,
        accentBg = BrandGoldSoft
    ),
    QUIET(
        label = "Quiet",
        title = "Zone B · Deep Focus Zone",
        range = 21..40,
        amenities = "Pin-Drop Silence · Divider Desks",
        icon = Icons.AutoMirrored.Rounded.VolumeOff,
        accent = BrandBlack,
        accentBg = Color(0xFFECEEF2)
    ),
    AC_BAY(
        label = "AC Bay",
        title = "Zone C · AC Comfort Bay",
        range = 41..60,
        amenities = "Direct AC Cooling · Wide Desks",
        icon = Icons.Rounded.AcUnit,
        accent = AiBlue,
        accentBg = AiBlueSoft
    ),
    BACK_WING(
        label = "Back Wing",
        title = "Zone D · Back Study Wing",
        range = 61..80,
        amenities = "Near Bookshelf · Extra Legroom",
        icon = Icons.Rounded.MenuBook,
        accent = StatusGreen,
        accentBg = StatusGreenSoft
    )
}

fun zoneForSeat(seatNo: Int): SeatZone = when (seatNo) {
    in 1..20 -> SeatZone.WINDOW
    in 21..40 -> SeatZone.QUIET
    in 41..60 -> SeatZone.AC_BAY
    else -> SeatZone.BACK_WING
}

fun deskPositionLabel(seatNo: Int): String {
    val col = (seatNo - 1) % 4
    return when (col) {
        0 -> "Left Wall / Window Side"
        1 -> "Left Wing · Aisle Side"
        2 -> "Right Wing · Aisle Side"
        else -> "Right Wall Side"
    }
}

/**
 * Reusable architectural 80-seat library floor plan with 4 study zones,
 * top reception/entrance bar, central walkway aisle, 2+2 desk pods, and live indicators.
 */
@Composable
fun LibraryFloorPlanView(
    occupiedMap: Map<Int, StudentEntity>,
    currentStudentSeat: Int?,
    selectedSeat: Int?,
    isAdminView: Boolean,
    onSeatTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bottomPaddingDp: Int = 24
) {
    var activeZone by rememberSaveable { mutableStateOf(SeatZone.ALL) }
    var freeOnly by rememberSaveable { mutableStateOf(false) }

    val zonesToDisplay = if (activeZone == SeatZone.ALL) {
        listOf(SeatZone.WINDOW, SeatZone.QUIET, SeatZone.AC_BAY, SeatZone.BACK_WING)
    } else {
        listOf(activeZone)
    }

    val freeCount = (1..80).count { !occupiedMap.containsKey(it) }
    val occupiedCount = occupiedMap.size

    Column(modifier = modifier) {
        // Legend strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendChip(color = StatusGreenSoft, borderColor = StatusGreenBorder, dotColor = StatusGreen, label = "Free ($freeCount)")
            LegendChip(color = BrandGoldSoft, borderColor = BrandGoldBorder, dotColor = BrandGoldDark, label = "Taken ($occupiedCount)")
            if (!isAdminView && currentStudentSeat != null) {
                LegendChip(color = BrandBlack, borderColor = BrandGold, dotColor = BrandGold, label = "Yours (#$currentStudentSeat)")
            } else if (isAdminView) {
                LegendChip(color = Color.White, borderColor = StatusGreenBorder, dotColor = StatusGreen, label = "Inside", pulse = true)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Zone Filter Chips + Free Only toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeatZone.entries.forEach { zone ->
                val selected = activeZone == zone
                val bg by animateColorAsState(
                    targetValue = if (selected) BrandBlack else Color.White,
                    animationSpec = tween(200),
                    label = "zone_chip_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) BrandGold else BrandBlack,
                    animationSpec = tween(200),
                    label = "zone_chip_fg"
                )
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, if (selected) BrandBlack else BrandLine),
                    shadowElevation = if (selected) 3.dp else 0.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .bounceClickScale(0.94f)
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { activeZone = zone }
                        .testTag("floor_zone_${zone.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = zone.icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = zone.label,
                            color = fg,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            // Free Only toggle
            val freeBg by animateColorAsState(
                targetValue = if (freeOnly) StatusGreen else Color.White,
                animationSpec = tween(200),
                label = "free_only_bg"
            )
            val freeFg by animateColorAsState(
                targetValue = if (freeOnly) Color.White else StatusGreen,
                animationSpec = tween(200),
                label = "free_only_fg"
            )
            Surface(
                color = freeBg,
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, if (freeOnly) StatusGreen else StatusGreenBorder),
                modifier = Modifier
                    .height(48.dp)
                    .bounceClickScale(0.94f)
                    .clip(RoundedCornerShape(99.dp))
                    .clickable { freeOnly = !freeOnly }
                    .testTag("floor_free_only_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (freeOnly) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = freeFg, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        text = "Free Only",
                        color = freeFg,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable Architectural Floor Hall
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPaddingDp.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Landmark: Entrance & Reception
            item(key = "landmark_entrance") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0A0A0D), BrandBlack, Color(0xFF1E2028))))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.DoorFront, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MAIN ENTRANCE  ·  RECEPTION & QR DESK",
                            color = BrandGold,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Column wing labels above desks
            item(key = "wing_labels") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "LEFT WING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = BrandMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "WALKWAY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = BrandGoldDark,
                        modifier = Modifier.width(64.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        "RIGHT WING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = BrandMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Zones with architectural 2 + AISLE + 2 study desk pods
            zonesToDisplay.forEach { zone ->
                item(key = "zone_${zone.name}") {
                    val zoneFree = zone.range.count { !occupiedMap.containsKey(it) }
                    val rows = zone.range.toList().chunked(4)

                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, BrandLine),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Zone Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BrandCanvas)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(zone.accentBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = zone.icon,
                                        contentDescription = null,
                                        tint = zone.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = zone.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrandBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = zone.amenities,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                StatusBadge(
                                    label = "$zoneFree free",
                                    textColor = if (zoneFree > 0) StatusGreen else BrandMuted,
                                    backgroundColor = if (zoneFree > 0) StatusGreenSoft else BrandLine
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 5 rows of desks inside this zone
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rows.forEachIndexed { rowIdx, rowSeats ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left pod (2 desks)
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowSeats.take(2).forEach { seatNo ->
                                                val occupant = occupiedMap[seatNo]
                                                val isMine = currentStudentSeat != null && seatNo == currentStudentSeat
                                                val isTakenByOther = occupant != null && !isMine
                                                FloorPlanDeskTile(
                                                    seatNo = seatNo,
                                                    isSelected = selectedSeat == seatNo,
                                                    isMine = isMine,
                                                    isOccupiedByOther = isTakenByOther,
                                                    isInsideNow = isAdminView && occupant?.isLocationActive == true,
                                                    dimmed = freeOnly && (isTakenByOther || isMine),
                                                    onClick = { onSeatTap(seatNo) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }

                                        // Central dotted golden walkway aisle
                                        Box(
                                            modifier = Modifier
                                                .width(34.dp)
                                                .height(50.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(48.dp)
                                            ) {
                                                drawLine(
                                                    color = BrandGold.copy(alpha = 0.45f),
                                                    start = Offset(size.width / 2f, 0f),
                                                    end = Offset(size.width / 2f, size.height),
                                                    strokeWidth = 2.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                                )
                                            }
                                            Text(
                                                text = "R${((zone.range.first - 1) / 4) + rowIdx + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = BrandMuted,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White)
                                                    .padding(horizontal = 2.dp, vertical = 1.dp)
                                            )
                                        }

                                        // Right pod (2 desks)
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowSeats.drop(2).forEach { seatNo ->
                                                val occupant = occupiedMap[seatNo]
                                                val isMine = currentStudentSeat != null && seatNo == currentStudentSeat
                                                val isTakenByOther = occupant != null && !isMine
                                                FloorPlanDeskTile(
                                                    seatNo = seatNo,
                                                    isSelected = selectedSeat == seatNo,
                                                    isMine = isMine,
                                                    isOccupiedByOther = isTakenByOther,
                                                    isInsideNow = isAdminView && occupant?.isLocationActive == true,
                                                    dimmed = freeOnly && (isTakenByOther || isMine),
                                                    onClick = { onSeatTap(seatNo) },
                                                    modifier = Modifier.weight(1f)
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

            // Bottom Landmark: Water Cooler & Exit
            item(key = "landmark_exit") {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrandLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = AiBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "WATER COOLER",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                                color = BrandMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(BrandLine)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "BOOKSHELF & RACK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                                color = BrandMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    borderColor: Color,
    dotColor: Color,
    label: String,
    pulse: Boolean = false
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, BrandLine)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (pulse) {
                PulsingStatusDot(color = dotColor, size = 5.dp)
            } else {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                        .border(1.dp, borderColor, RoundedCornerShape(3.dp))
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = BrandBlack
            )
        }
    }
}

/**
 * Top-down architectural study desk tile with backrest bar, 48.dp+ touch target,
 * and smooth spring scale/color state animations.
 */
@Composable
private fun FloorPlanDeskTile(
    seatNo: Int,
    isSelected: Boolean,
    isMine: Boolean,
    isOccupiedByOther: Boolean,
    isInsideNow: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBg = when {
        isSelected -> BrandGold
        isMine -> BrandBlack
        isOccupiedByOther -> BrandGoldSoft
        else -> StatusGreenSoft
    }
    val targetBorder = when {
        isSelected -> BrandBlack
        isMine -> BrandGold
        isOccupiedByOther -> BrandGoldBorder
        else -> StatusGreenBorder
    }
    val targetText = when {
        isSelected -> BrandBlack
        isMine -> BrandGold
        isOccupiedByOther -> BrandGoldDark
        else -> StatusGreen
    }
    val deskBarColor = when {
        isSelected -> BrandBlack.copy(alpha = 0.72f)
        isMine -> BrandGold
        isOccupiedByOther -> BrandGoldDark.copy(alpha = 0.42f)
        else -> StatusGreen.copy(alpha = 0.65f)
    }

    val bg by animateColorAsState(targetBg, tween(220), label = "desk_bg")
    val borderColor by animateColorAsState(targetBorder, tween(220), label = "desk_border")
    val textColor by animateColorAsState(targetText, tween(220), label = "desk_text")
    val alphaAnim by animateFloatAsState(if (dimmed) 0.28f else 1f, tween(220), label = "desk_alpha")
    val selectScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "desk_scale"
    )

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = selectScale
                scaleY = selectScale
            }
            .alpha(alphaAnim)
            .bounceClickScale(0.91f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(if (isSelected || isMine) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("seat_cell_$seatNo"),
        contentAlignment = Alignment.Center
    ) {
        // Architectural desk edge/backrest bar at top
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(8.dp)
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            drawRoundRect(
                color = deskBarColor,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = seatNo.toString(),
                    color = textColor,
                    fontFamily = OutfitFontFamily,
                    fontWeight = if (isSelected || isMine) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                if (isOccupiedByOther && !isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Occupied",
                        tint = textColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            if (isMine && !isSelected) {
                Text(
                    text = "YOU",
                    color = BrandGold,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    lineHeight = 9.sp
                )
            }
        }

        // Live green pulsing dot for Admin view if occupant is inside library
        if (isInsideNow) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
            ) {
                PulsingStatusDot(color = StatusGreen, size = 4.dp)
            }
        }
    }
}
