package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandSubtleText
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

/**
 * Staggered entrance animation (fade + gentle upward spring glide) for sections and cards.
 */
@Composable
fun AnimatedEntrance(
    delayMillis: Int = 0,
    offsetYDp: Int = 22,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { (offsetYDp * 2).coerceAtLeast(16) }
            )
    ) {
        content()
    }
}

/**
 * Subtle tactile press-scale spring feedback on touch.
 */
fun Modifier.bounceClickScale(pressedScale: Float = 0.96f): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/**
 * Animated ambient dark obsidian backdrop with softly drifting golden glow orbs.
 */
@Composable
fun AmbientGoldBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "ambient_bg")
    val driftX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_x"
    )
    val driftY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_y"
    )

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(Color(0xFF070709), BrandBlack, Color(0xFF161820)))
            )
            .clip(RoundedCornerShape(0.dp))
    ) {
        // Cached GPU-translated glow orbs — zero per-frame Brush/shader allocations.
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * (-0.18f + 0.25f * driftX)
                    translationY = size.height * (-0.28f + 0.08f * driftY)
                }
                .drawWithCache {
                    val radius = size.width * 0.72f
                    val center = Offset(size.width * 0.38f, size.height * 0.42f)
                    val brush = Brush.radialGradient(
                        colors = listOf(BrandGold.copy(alpha = 0.20f), Color.Transparent),
                        center = center,
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, center = center, radius = radius)
                    }
                }
        )
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * (0.18f - 0.18f * driftX)
                    translationY = size.height * (0.16f - 0.12f * driftY)
                }
                .drawWithCache {
                    val radius = size.width * 0.65f
                    val center = Offset(size.width * 0.67f, size.height * 0.52f)
                    val brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1F4FD8).copy(alpha = 0.14f), Color.Transparent),
                        center = center,
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, center = center, radius = radius)
                    }
                }
        )
        content()
    }
}

/**
 * Animated breathing dot for live GPS Active/Inactive presence indicators.
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    size: Dp = 7.dp
) {
    val transition = rememberInfiniteTransition(label = "status_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = Modifier.size(size * 2),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulse)
                .alpha(haloAlpha)
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Smooth rolling integer counter for KPI stat cards.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    prefix: String = "",
    suffix: String = "",
    color: Color = BrandBlack,
    fontSize: TextUnit = 23.sp
) {
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "kpi_counter"
    )
    Text(
        text = "$prefix$animated$suffix",
        color = color,
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize,
        maxLines = 1
    )
}

/**
 * Primary Royal Gold button with a subtle continuous diagonal shimmer sheen.
 */
@Composable
fun ShimmerGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    testTag: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "gold_shimmer")
    val shimmerProgress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, delayMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = tagMod
            .fillMaxWidth()
            .height(height)
            .bounceClickScale(0.97f)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandGold,
                contentColor = BrandBlack,
                disabledContainerColor = BrandGold.copy(alpha = 0.45f),
                disabledContentColor = BrandBlack.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
        if (enabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val bandWidth = size.width * 0.28f
                val startX = shimmerProgress * size.width
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, size.height)
                    )
                )
            }
        }
    }
}

/**
 * Three-dot bouncing AI thinking animation shown while Gemini starts streaming.
 */
@Composable
fun AiThinkingDots(color: Color = BrandGold) {
    val transition = rememberInfiniteTransition(label = "ai_dots")
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        repeat(3) { index ->
            val offset by transition.animateFloat(
                initialValue = 0f,
                targetValue = -6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480, delayMillis = index * 120, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer { translationY = offset }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * Animated cinematic splash screen shown on app launch.
 */
@Composable
fun SbblSplashScreen(
    libraryName: String,
    onFinished: () -> Unit
) {
    var startAnim by remember { mutableStateOf(false) }
    val logoScale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.55f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "splash_logo_alpha"
    )
    val progress by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val ringTransition = rememberInfiniteTransition(label = "splash_ring")
    val ringRotation by ringTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rot"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        delay(2050L)
        onFinished()
    }

    AmbientGoldBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onFinished() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(176.dp),
                contentAlignment = Alignment.Center
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = ringRotation }
                        .drawWithCache {
                            val strokeWidth = 2.5.dp.toPx()
                            val trackColor = BrandGold.copy(alpha = 0.16f)
                            val trackStroke = Stroke(width = strokeWidth)
                            val arcStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            val arcBrush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    BrandGold.copy(alpha = 0.35f),
                                    BrandGold
                                )
                            )
                            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            onDrawBehind {
                                drawCircle(color = trackColor, style = trackStroke)
                                drawArc(
                                    brush = arcBrush,
                                    startAngle = 0f,
                                    sweepAngle = 210f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = arcStroke
                                )
                            }
                        }
                )
                SbblBrandLogo(
                    size = 122.dp,
                    cornerRadius = 28.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedEntrance(delayMillis = 280, offsetYDp = 18) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = libraryName,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = BrandGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.32f))
                    ) {
                        Text(
                            text = "SMART STUDY SANCTUARY",
                            color = BrandGold,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Sleek golden loading bar
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            scaleX = progress
                        }
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(listOf(BrandGold.copy(alpha = 0.55f), BrandGold))
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap anywhere to continue",
                color = BrandSubtleText.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
