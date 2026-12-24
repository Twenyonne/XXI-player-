package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

sealed class PullRefreshState {
    data object Idle : PullRefreshState()
    data object Refreshing : PullRefreshState()
    data class Completed(
        val addedCount: Int,
        val removedCount: Int,
        val succeeded: Boolean
    ) : PullRefreshState()
}

private enum class IndicatorVisualPhase {
    PULL_IDLE,
    PULL_ARMED,
    REFRESHING,
    DONE_ADDED,
    DONE_UP_TO_DATE,
    DONE_ERROR
}

@Composable
fun LiquidPullToRefreshBox(
    refreshState: PullRefreshState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val haptics = LocalAppHaptics.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()

    val triggerRawPx = with(density) { 126.dp.toPx() }
    val maxVisualPullPx = with(density) { 88.dp.toPx() }
    val holdPullPx = with(density) { 62.dp.toPx() }

    val visualOffset = remember { Animatable(0f) }
    var rawPullPx by remember { mutableFloatStateOf(0f) }
    var armedHapticFired by remember { mutableStateOf(false) }

    val latestEnabled by rememberUpdatedState(enabled)
    val latestRefreshState by rememberUpdatedState(refreshState)
    val latestOnRefresh by rememberUpdatedState(onRefresh)

    fun rubberBandOffset(raw: Float): Float {
        if (raw <= 0f) return 0f
        return maxVisualPullPx * (1f - exp(-raw / (triggerRawPx * 0.95f)))
    }

    LaunchedEffect(refreshState) {
        when (refreshState) {
            is PullRefreshState.Refreshing -> {
                rawPullPx = 0f
                visualOffset.animateTo(
                    targetValue = holdPullPx,
                    animationSpec = if (reduceMotion) {
                        tween(160, easing = FastOutSlowInEasing)
                    } else {
                        spring(dampingRatio = 0.78f, stiffness = 360f)
                    }
                )
            }
            is PullRefreshState.Completed -> {
                rawPullPx = 0f
                visualOffset.animateTo(
                    targetValue = holdPullPx,
                    animationSpec = tween(140, easing = FastOutSlowInEasing)
                )
            }
            is PullRefreshState.Idle -> {
                if (rawPullPx <= 0f && visualOffset.value > 0f) {
                    armedHapticFired = false
                    visualOffset.animateTo(
                        targetValue = 0f,
                        animationSpec = if (reduceMotion) {
                            tween(180, easing = FastOutSlowInEasing)
                        } else {
                            spring(dampingRatio = 0.86f, stiffness = 340f)
                        }
                    )
                }
            }
        }
    }

    val nestedScrollConnection = remember(triggerRawPx, maxVisualPullPx, holdPullPx, reduceMotion) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!latestEnabled || source != NestedScrollSource.UserInput) return Offset.Zero
                if (latestRefreshState !is PullRefreshState.Idle) return Offset.Zero
                if (rawPullPx > 0f && available.y < 0f) {
                    val consumedY = available.y.coerceAtLeast(-rawPullPx)
                    rawPullPx = (rawPullPx + consumedY).coerceAtLeast(0f)
                    if (rawPullPx < triggerRawPx * 0.82f) {
                        armedHapticFired = false
                    }
                    val target = rubberBandOffset(rawPullPx)
                    scope.launch { visualOffset.snapTo(target) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!latestEnabled || source != NestedScrollSource.UserInput) return Offset.Zero
                if (latestRefreshState !is PullRefreshState.Idle) return Offset.Zero
                if (available.y > 0f) {
                    rawPullPx = (rawPullPx + available.y).coerceAtMost(triggerRawPx * 2.4f)
                    if (rawPullPx >= triggerRawPx && !armedHapticFired) {
                        armedHapticFired = true
                        haptics.tick()
                    }
                    val target = rubberBandOffset(rawPullPx)
                    scope.launch { visualOffset.snapTo(target) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!latestEnabled || latestRefreshState !is PullRefreshState.Idle) {
                    return Velocity.Zero
                }
                if (rawPullPx <= 0f) return Velocity.Zero

                val shouldTrigger = rawPullPx >= triggerRawPx
                rawPullPx = 0f
                armedHapticFired = false

                if (shouldTrigger) {
                    haptics.tap()
                    latestOnRefresh()
                    visualOffset.animateTo(
                        targetValue = holdPullPx,
                        animationSpec = if (reduceMotion) {
                            tween(150, easing = FastOutSlowInEasing)
                        } else {
                            spring(dampingRatio = 0.78f, stiffness = 360f)
                        }
                    )
                } else {
                    visualOffset.animateTo(
                        targetValue = 0f,
                        animationSpec = if (reduceMotion) {
                            tween(160, easing = FastOutSlowInEasing)
                        } else {
                            spring(dampingRatio = 0.86f, stiffness = 380f)
                        }
                    )
                }
                return Velocity(0f, available.y)
            }
        }
    }

    val pullProgress = (rawPullPx / triggerRawPx).coerceIn(0f, 1.3f)
    val visualFraction = (visualOffset.value / holdPullPx).coerceIn(0f, 1.35f)
    val showCapsule = visualOffset.value > 2f || refreshState !is PullRefreshState.Idle

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        // Content shifts smoothly downward as the user pulls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = if (reduceMotion) {
                        visualOffset.value * 0.45f
                    } else {
                        visualOffset.value
                    }
                },
            content = content
        )

        if (showCapsule) {
            LiquidRefreshCapsule(
                refreshState = refreshState,
                pullProgress = pullProgress,
                visualFraction = visualFraction,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .graphicsLayer {
                        val reveal = visualFraction.coerceIn(0f, 1f)
                        alpha = ((reveal - 0.08f) / 0.62f).coerceIn(0f, 1f)
                        val s = if (reduceMotion) 1f else 0.84f + 0.16f * reveal
                        scaleX = s
                        scaleY = s
                        translationY = (-14.dp.toPx() * (1f - reveal))
                    }
                    .testTag("pull_to_refresh_capsule")
            )
        }
    }
}

@Composable
private fun LiquidRefreshCapsule(
    refreshState: PullRefreshState,
    pullProgress: Float,
    visualFraction: Float,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val s = LocalStrings.current

    val phase = when (refreshState) {
        is PullRefreshState.Refreshing -> IndicatorVisualPhase.REFRESHING
        is PullRefreshState.Completed -> when {
            !refreshState.succeeded -> IndicatorVisualPhase.DONE_ERROR
            refreshState.addedCount > 0 -> IndicatorVisualPhase.DONE_ADDED
            else -> IndicatorVisualPhase.DONE_UP_TO_DATE
        }
        is PullRefreshState.Idle -> if (pullProgress >= 1f) {
            IndicatorVisualPhase.PULL_ARMED
        } else {
            IndicatorVisualPhase.PULL_IDLE
        }
    }

    val label = when (refreshState) {
        is PullRefreshState.Refreshing -> s.pullToRefreshScanning
        is PullRefreshState.Completed -> when {
            !refreshState.succeeded -> s.pullToRefreshError
            refreshState.addedCount > 0 -> s.pullToRefreshAdded(refreshState.addedCount)
            refreshState.removedCount > 0 -> s.pullToRefreshRemoved(refreshState.removedCount)
            else -> s.pullToRefreshUpToDate
        }
        is PullRefreshState.Idle -> if (pullProgress >= 1f) {
            s.pullToRefreshRelease
        } else {
            s.pullToRefreshIdle
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_refresh_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_wave_phase"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow_pulse"
    )

    val accentStart = colors.accentIndigo
    val accentEnd = colors.accentSkyText

    val borderBrush = when (phase) {
        IndicatorVisualPhase.REFRESHING -> Brush.horizontalGradient(
            colors = listOf(
                accentStart.copy(alpha = if (reduceMotion) 0.55f else 0.4f + 0.45f * glowPulse),
                accentEnd.copy(alpha = if (reduceMotion) 0.7f else 0.55f + 0.4f * (1f - glowPulse)),
                accentStart.copy(alpha = if (reduceMotion) 0.55f else 0.4f + 0.45f * glowPulse)
            )
        )
        IndicatorVisualPhase.PULL_ARMED -> Brush.horizontalGradient(
            colors = listOf(accentStart.copy(alpha = 0.78f), accentEnd.copy(alpha = 0.85f))
        )
        IndicatorVisualPhase.DONE_ADDED -> Brush.horizontalGradient(
            colors = listOf(colors.accentEmerald.copy(alpha = 0.78f), accentEnd.copy(alpha = 0.72f))
        )
        IndicatorVisualPhase.DONE_ERROR -> Brush.horizontalGradient(
            colors = listOf(colors.accentRose.copy(alpha = 0.72f), colors.accentRoseText.copy(alpha = 0.62f))
        )
        else -> Brush.horizontalGradient(
            colors = listOf(colors.glassBorderStrong, colors.glassBorder)
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .shadow(
                elevation = if (phase == IndicatorVisualPhase.REFRESHING || phase == IndicatorVisualPhase.PULL_ARMED) 14.dp else 8.dp,
                shape = CircleShape,
                ambientColor = accentStart.copy(alpha = 0.25f),
                spotColor = accentEnd.copy(alpha = 0.22f)
            )
            .clip(CircleShape)
            .liquidGlass(
                shape = CircleShape,
                elevated = true,
                selected = phase == IndicatorVisualPhase.PULL_ARMED || phase == IndicatorVisualPhase.REFRESHING
            )
            .border(width = 1.dp, brush = borderBrush, shape = CircleShape)
            .padding(horizontal = 15.dp, vertical = 9.dp)
    ) {
        AnimatedContent(
            targetState = phase,
            transitionSpec = {
                (fadeIn(tween(170)) + scaleIn(initialScale = 0.72f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(targetScale = 0.72f))
            },
            label = "refresh_icon_morph"
        ) { targetPhase ->
            when (targetPhase) {
                IndicatorVisualPhase.DONE_ADDED, IndicatorVisualPhase.DONE_UP_TO_DATE -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (targetPhase == IndicatorVisualPhase.DONE_ADDED) {
                            colors.accentEmerald
                        } else {
                            colors.textStrong
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
                IndicatorVisualPhase.DONE_ERROR -> {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = colors.accentRoseText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                else -> {
                    val activeBars = targetPhase == IndicatorVisualPhase.REFRESHING ||
                        targetPhase == IndicatorVisualPhase.PULL_ARMED
                    val barColorStart = if (activeBars) accentStart else colors.textMuted
                    val barColorEnd = if (activeBars) accentEnd else colors.textStrong
                    val archWeights = floatArrayOf(0.42f, 0.76f, 1.0f, 0.76f, 0.42f)

                    Canvas(
                        modifier = Modifier
                            .width(20.dp)
                            .height(16.dp)
                    ) {
                        val count = 5
                        val barWidth = size.width * 0.125f
                        val gap = (size.width - barWidth * count) / (count - 1)
                        val maxH = size.height
                        val minH = maxH * 0.22f
                        val brush = Brush.verticalGradient(listOf(barColorEnd, barColorStart))

                        for (i in 0 until count) {
                            val ratio = when {
                                targetPhase == IndicatorVisualPhase.REFRESHING && !reduceMotion -> {
                                    val sWave = (sin(wavePhase + i * 0.88f) + 1f) * 0.5f
                                    0.28f + 0.72f * sWave
                                }
                                targetPhase == IndicatorVisualPhase.REFRESHING -> {
                                    0.35f + 0.45f * archWeights[i]
                                }
                                else -> {
                                    val p = visualFraction.coerceIn(0f, 1.1f)
                                    (0.18f + 0.82f * p * archWeights[i]).coerceIn(0.18f, 1f)
                                }
                            }
                            val h = (minH + (maxH - minH) * ratio).coerceAtMost(maxH)
                            val x = i * (barWidth + gap)
                            val y = (maxH - h) * 0.5f
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = label,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(130)) togetherWith fadeOut(tween(100))
                } else {
                    (fadeIn(tween(160)) + slideInVertically { it / 3 }) togetherWith
                        (fadeOut(tween(110)) + slideOutVertically { -it / 3 })
                }
            },
            label = "refresh_label_morph"
        ) { text ->
            Text(
                text = text,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
