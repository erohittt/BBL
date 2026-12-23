package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.AppRoute
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.BrandSubtleText
import com.example.ui.theme.BrandSurfaceCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SbblBrandLogo(
    size: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.2.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(cornerRadius)),
        color = Color.Black,
        shape = RoundedCornerShape(cornerRadius),
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.logo_sbbl),
                contentDescription = "Shree Bake Bihari Library logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
fun SbblDarkHeader(
    title: String,
    subtitle: String,
    bottomPadding: Dp = 48.dp
) {
    val transition = rememberInfiniteTransition(label = "header_glow")
    val glowShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_shift"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF07070A), BrandBlack, Color(0xFF1A1B22)))
            )
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationX = size.width * (-0.09f + 0.18f * glowShift)
                }
                .drawWithCache {
                    val center = Offset(size.width * 0.81f, size.height * 0.20f)
                    val radius = size.width * 0.55f
                    val brush = Brush.radialGradient(
                        colors = listOf(BrandGold.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, center = center, radius = radius)
                    }
                }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SbblBrandLogo(size = 44.dp, cornerRadius = 12.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = BrandSubtleText,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SbblBackHeader(
    title: String,
    onBack: () -> Unit,
    bottomPadding: Dp = 44.dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF07070A), BrandBlack, Color(0xFF1A1B22)))
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.85f, size.height * 0.15f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrandGold.copy(alpha = 0.20f), Color.Transparent),
                    center = center,
                    radius = size.width * 0.45f
                ),
                center = center,
                radius = size.width * 0.45f
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .bounceClickScale(0.90f)
                    .testTag("header_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SbblCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BrandLine,
    containerColor: Color = BrandSurfaceCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactiveMod = if (onClick != null) {
        modifier
            .bounceClickScale(0.97f)
            .clickable { onClick() }
    } else {
        modifier
    }

    Surface(
        modifier = interactiveMod.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun StatusBadge(
    label: String,
    textColor: Color,
    backgroundColor: Color,
    showDot: Boolean = false,
    pulseDot: Boolean = false
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(99.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showDot) {
                if (pulseDot) {
                    PulsingStatusDot(color = textColor, size = 6.dp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(textColor)
                    )
                }
            }
            Text(
                text = label,
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LocationStatusBadge(isActive: Boolean) {
    val bg by animateColorAsState(
        targetValue = if (isActive) StatusGreenSoft else StatusRedSoft,
        animationSpec = tween(300),
        label = "loc_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (isActive) StatusGreen else StatusRed,
        animationSpec = tween(300),
        label = "loc_fg"
    )
    StatusBadge(
        label = if (isActive) "Active" else "Inactive",
        textColor = fg,
        backgroundColor = bg,
        showDot = true,
        pulseDot = isActive
    )
}

@Composable
fun StudentAvatar(
    student: StudentEntity?,
    size: Dp = 42.dp
) {
    val path = student?.photoPath.orEmpty()
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = path) {
        value = if (path.isNotBlank()) {
            withContext(Dispatchers.IO) {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }
        } else null
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(BrandGoldSoft, BrandCanvas))
            )
            .border(1.5.dp, BrandGold.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = student?.name ?: "Student photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = student?.initials ?: "ST",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = BrandGoldDark,
                fontFamily = OutfitFontFamily
            )
        }
    }
}

@Composable
fun StatCard(
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    valueColor: Color = BrandBlack,
    suffix: String? = null,
    animatedNumber: Int? = null,
    numberPrefix: String = "",
    accentColor: Color = BrandGold
) {
    Surface(
        modifier = modifier,
        color = BrandSurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BrandLine),
        shadowElevation = 4.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0.25f)))
                    )
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    if (animatedNumber != null) {
                        AnimatedCounterText(
                            targetValue = animatedNumber,
                            prefix = numberPrefix,
                            color = valueColor,
                            fontSize = 24.sp
                        )
                    } else {
                        Text(
                            text = value,
                            color = valueColor,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            maxLines = 1
                        )
                    }
                    if (suffix != null) {
                        Text(
                            text = suffix,
                            color = BrandMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 2.dp, bottom = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = caption,
                    color = BrandMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, monospace: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = BrandMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (monospace) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily
            ),
            color = BrandBlack,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String
) {
    val transition = rememberInfiniteTransition(label = "empty_bob")
    val iconOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )
    SbblCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = (iconOffset + 3f).dp)
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(BrandGoldSoft, BrandGold.copy(alpha = 0.25f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandGoldDark,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BrandBlack
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = BrandMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SimpleMarkdownText(
    markdown: String,
    color: Color = BrandBlack
) {
    val lines = markdown.replace("\r\n", "\n").split("\n")
    val annotated = buildAnnotatedString {
        lines.forEachIndexed { idx, rawLine ->
            val line = when {
                rawLine.trimStart().startsWith("- ") -> "• " + rawLine.trimStart().drop(2)
                rawLine.trimStart().startsWith("* ") -> "• " + rawLine.trimStart().drop(2)
                else -> rawLine
            }
            var i = 0
            while (i < line.length) {
                if (i + 1 < line.length && line[i] == '*' && line[i + 1] == '*') {
                    val end = line.indexOf("**", startIndex = i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(line.substring(i + 2, end))
                        }
                        i = end + 2
                        continue
                    }
                }
                if (line[i] == '`') {
                    val end = line.indexOf('`', startIndex = i + 1)
                    if (end != -1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                background = Color(0xFFEEF0F5),
                                fontSize = 12.sp
                            )
                        ) {
                            append(line.substring(i + 1, end))
                        }
                        i = end + 1
                        continue
                    }
                }
                append(line[i])
                i++
            }
            if (idx < lines.lastIndex) append("\n")
        }
    }
    Text(
        text = annotated,
        color = color,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp)
    )
}

fun formatTimeShort(millis: Long?): String {
    if (millis == null) return "Not checked yet"
    return runCatching {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(millis))
    }.getOrDefault("Just now")
}

fun formatDateShort(millis: Long): String {
    return runCatching {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }.getOrDefault("")
}

data class BottomTabItem(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

val studentBottomTabs = listOf(
    BottomTabItem(AppRoute.STUDENT_HOME, "Home", Icons.Rounded.Home, "tab_student_home"),
    BottomTabItem(AppRoute.STUDENT_ATTENDANCE, "Attend", Icons.Rounded.FactCheck, "tab_student_attendance"),
    BottomTabItem(AppRoute.STUDENT_FEES, "Fees", Icons.Rounded.CurrencyRupee, "tab_student_fees"),
    BottomTabItem(AppRoute.STUDENT_MENTOR, "AI Mentor", Icons.Rounded.AutoAwesome, "tab_student_mentor"),
    BottomTabItem(AppRoute.STUDENT_PROFILE, "Profile", Icons.Rounded.AccountCircle, "tab_student_profile")
)

val adminBottomTabs = listOf(
    BottomTabItem(AppRoute.ADMIN_DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, "tab_admin_dashboard"),
    BottomTabItem(AppRoute.ADMIN_STUDENTS, "Students", Icons.Rounded.Group, "tab_admin_students"),
    BottomTabItem(AppRoute.ADMIN_ATTENDANCE, "Register", Icons.Rounded.QrCodeScanner, "tab_admin_attendance"),
    BottomTabItem(AppRoute.ADMIN_PAYMENTS, "Fees", Icons.Rounded.CurrencyRupee, "tab_admin_payments"),
    BottomTabItem(AppRoute.ADMIN_SETTINGS, "More", Icons.Rounded.MoreHoriz, "tab_admin_more")
)

@Composable
fun SbblBottomBar(
    items: List<BottomTabItem>,
    currentRoute: AppRoute,
    onSelect: (AppRoute) -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, BrandLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val selected = item.route == currentRoute
                val pillWidth by animateDpAsState(
                    targetValue = if (selected) 52.dp else 0.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "tab_pill_w"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "tab_icon_scale"
                )
                val iconColor by animateColorAsState(
                    targetValue = if (selected) BrandBlack else BrandMuted,
                    animationSpec = tween(220),
                    label = "tab_icon_color"
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) BrandGold else Color.Transparent,
                    animationSpec = tween(240),
                    label = "tab_pill_color"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .bounceClickScale(0.92f)
                        .clickable { onSelect(item.route) }
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(pillWidth.coerceAtLeast(24.dp))
                            .height(28.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(pillColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconColor,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(iconScale)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (selected) BrandBlack else BrandMuted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
