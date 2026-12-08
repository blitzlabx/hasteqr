package com.blitzlabx.hatseqr.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blitzlabx.hatseqr.ui.theme.EmeraldNeon
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianNavBg
import com.blitzlabx.hatseqr.ui.theme.TextMuted
import com.blitzlabx.hatseqr.ui.theme.TextOnEmerald
import com.blitzlabx.hatseqr.ui.theme.TextPrimary
import com.example.R

enum class MainTab {
    SCAN, HISTORY, SETTINGS
}

@Composable
fun HasteEmblemMark(
    modifier: Modifier = Modifier,
    size: Dp = 74.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = w * 0.088f
        val arm = w * 0.23f
        val radius = w * 0.14f
        val halfStroke = strokePx / 2f

        val bracketStroke = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val corners = Path().apply {
            moveTo(halfStroke, halfStroke + arm)
            lineTo(halfStroke, halfStroke + radius)
            arcTo(
                rect = Rect(halfStroke, halfStroke, halfStroke + radius * 2, halfStroke + radius * 2),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(halfStroke + arm, halfStroke)

            moveTo(w - halfStroke - arm, halfStroke)
            lineTo(w - halfStroke - radius, halfStroke)
            arcTo(
                rect = Rect(w - halfStroke - radius * 2, halfStroke, w - halfStroke, halfStroke + radius * 2),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(w - halfStroke, halfStroke + arm)

            moveTo(w - halfStroke, h - halfStroke - arm)
            lineTo(w - halfStroke, h - halfStroke - radius)
            arcTo(
                rect = Rect(w - halfStroke - radius * 2, h - halfStroke - radius * 2, w - halfStroke, h - halfStroke),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(w - halfStroke - arm, h - halfStroke)

            moveTo(halfStroke + arm, h - halfStroke)
            lineTo(halfStroke + radius, h - halfStroke)
            arcTo(
                rect = Rect(halfStroke, h - halfStroke - radius * 2, halfStroke + radius * 2, h - halfStroke),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(halfStroke, h - halfStroke - arm)
        }
        drawPath(path = corners, color = Color.White, style = bracketStroke)

        val cellSize = w * 0.14f
        val cellRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
        val innerMin = w * 0.22f
        val innerMax = w - innerMin - cellSize
        val centerPos = (w - cellSize) / 2f

        val positions = listOf(
            Offset(innerMin, innerMin),
            Offset(innerMax, innerMin),
            Offset(centerPos, centerPos),
            Offset(innerMin, innerMax),
            Offset(innerMax, innerMax)
        )
        positions.forEach { topLeft ->
            drawRoundRect(
                color = EmeraldNeon,
                topLeft = topLeft,
                size = Size(cellSize, cellSize),
                cornerRadius = cellRadius
            )
        }
    }
}

@Composable
fun LightningBoltMark(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.58f, h * 0.05f)
            lineTo(w * 0.16f, h * 0.54f)
            lineTo(w * 0.48f, h * 0.54f)
            lineTo(w * 0.36f, h * 0.95f)
            lineTo(w * 0.84f, h * 0.44f)
            lineTo(w * 0.52f, h * 0.44f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun ScannerViewfinderFrame(
    isScanning: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_beam")
    val scanLineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 4.5.dp.toPx()
        val glowStrokePx = 14.dp.toPx()
        val arm = w * 0.18f
        val cornerR = 22.dp.toPx()
        val inset = strokePx / 2f

        val brackets = Path().apply {
            moveTo(inset, inset + arm)
            lineTo(inset, inset + cornerR)
            arcTo(
                Rect(inset, inset, inset + cornerR * 2, inset + cornerR * 2),
                180f, 90f, false
            )
            lineTo(inset + arm, inset)

            moveTo(w - inset - arm, inset)
            lineTo(w - inset - cornerR, inset)
            arcTo(
                Rect(w - inset - cornerR * 2, inset, w - inset, inset + cornerR * 2),
                270f, 90f, false
            )
            lineTo(w - inset, inset + arm)

            moveTo(w - inset, h - inset - arm)
            lineTo(w - inset, h - inset - cornerR)
            arcTo(
                Rect(w - inset - cornerR * 2, h - inset - cornerR * 2, w - inset, h - inset),
                0f, 90f, false
            )
            lineTo(w - inset - arm, h - inset)

            moveTo(inset + arm, h - inset)
            lineTo(inset + cornerR, h - inset)
            arcTo(
                Rect(inset, h - inset - cornerR * 2, inset + cornerR * 2, h - inset),
                90f, 90f, false
            )
            lineTo(inset, h - inset - arm)
        }

        drawPath(
            path = brackets,
            color = EmeraldNeon.copy(alpha = 0.22f),
            style = Stroke(width = glowStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = brackets,
            color = EmeraldNeon,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        if (isScanning) {
            val lineY = h * scanLineFraction
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        EmeraldNeon.copy(alpha = 0.7f),
                        EmeraldNeon,
                        EmeraldNeon.copy(alpha = 0.7f),
                        Color.Transparent
                    )
                ),
                start = Offset(w * 0.08f, lineY),
                end = Offset(w * 0.92f, lineY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun SuccessCelebrationBadge(
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.55f) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    LaunchedEffect(Unit) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier.size(164.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val s = scale.value

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EmeraldNeon.copy(alpha = 0.24f),
                    EmeraldNeon.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.5f
            ),
            radius = size.minDimension * 0.5f,
            center = Offset(cx, cy)
        )

        drawCircle(
            color = EmeraldNeon.copy(alpha = 0.10f),
            radius = 52.dp.toPx() * s,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = EmeraldNeon.copy(alpha = 0.18f),
            radius = 42.dp.toPx() * s,
            center = Offset(cx, cy)
        )
        val coreRadius = 33.dp.toPx() * s
        drawCircle(
            color = EmeraldNeon,
            radius = coreRadius,
            center = Offset(cx, cy)
        )

        val checkPath = Path().apply {
            moveTo(cx - 12.dp.toPx() * s, cy + 1.dp.toPx() * s)
            lineTo(cx - 3.dp.toPx() * s, cy + 10.dp.toPx() * s)
            lineTo(cx + 13.dp.toPx() * s, cy - 8.dp.toPx() * s)
        }
        drawPath(
            path = checkPath,
            color = TextOnEmerald,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val b = burstProgress.value
        val ticks = listOf(
            Pair(Offset(cx - 48.dp.toPx(), cy - 42.dp.toPx()), Offset(cx - 58.dp.toPx(), cy - 52.dp.toPx())),
            Pair(Offset(cx + 46.dp.toPx(), cy - 43.dp.toPx()), Offset(cx + 56.dp.toPx(), cy - 54.dp.toPx())),
            Pair(Offset(cx + 54.dp.toPx(), cy - 16.dp.toPx()), Offset(cx + 66.dp.toPx(), cy - 22.dp.toPx())),
            Pair(Offset(cx - 56.dp.toPx(), cy - 20.dp.toPx()), Offset(cx - 66.dp.toPx(), cy - 25.dp.toPx()))
        )
        ticks.forEach { (start, end) ->
            val animEnd = Offset(
                x = start.x + (end.x - start.x) * b,
                y = start.y + (end.y - start.y) * b
            )
            drawLine(
                color = EmeraldNeon.copy(alpha = b),
                start = start,
                end = animEnd,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun HasteBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ObsidianNavBg.copy(alpha = 0.95f))
                .border(1.dp, ObsidianCardBorder, RoundedCornerShape(24.dp)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTabItem(
                label = stringResource(R.string.nav_scan),
                selected = currentTab == MainTab.SCAN,
                testTag = "nav_tab_scan",
                onClick = { onSelectTab(MainTab.SCAN) },
                icon = { tint ->
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = stringResource(R.string.nav_scan),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_history),
                selected = currentTab == MainTab.HISTORY,
                testTag = "nav_tab_history",
                onClick = { onSelectTab(MainTab.HISTORY) },
                icon = { tint ->
                    Icon(
                        imageVector = if (currentTab == MainTab.HISTORY) Icons.Rounded.History else Icons.Outlined.History,
                        contentDescription = stringResource(R.string.nav_history),
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_settings),
                selected = currentTab == MainTab.SETTINGS,
                testTag = "nav_tab_settings",
                onClick = { onSelectTab(MainTab.SETTINGS) },
                icon = { tint ->
                    Icon(
                        imageVector = if (currentTab == MainTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) EmeraldNeon else TextMuted,
        animationSpec = tween(220),
        label = "nav_color"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = EmeraldNeon),
                role = Role.Tab,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                EmeraldNeon.copy(alpha = 0.22f),
                                EmeraldNeon.copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            radius = 120f
                        )
                    )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon(contentColor)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HasteNavigationRail(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.border(1.dp, ObsidianCardBorder),
        containerColor = ObsidianNavBg,
        contentColor = TextPrimary
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        HasteEmblemMark(size = 36.dp)
        Spacer(modifier = Modifier.height(28.dp))
        val itemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = EmeraldNeon,
            selectedTextColor = EmeraldNeon,
            indicatorColor = EmeraldNeon.copy(alpha = 0.16f),
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted
        )
        NavigationRailItem(
            selected = currentTab == MainTab.SCAN,
            onClick = { onSelectTab(MainTab.SCAN) },
            icon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = stringResource(R.string.nav_scan)) },
            label = { Text(stringResource(R.string.nav_scan)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_scan")
        )
        Spacer(modifier = Modifier.height(8.dp))
        NavigationRailItem(
            selected = currentTab == MainTab.HISTORY,
            onClick = { onSelectTab(MainTab.HISTORY) },
            icon = { Icon(Icons.Rounded.History, contentDescription = stringResource(R.string.nav_history)) },
            label = { Text(stringResource(R.string.nav_history)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_history")
        )
        Spacer(modifier = Modifier.height(8.dp))
        NavigationRailItem(
            selected = currentTab == MainTab.SETTINGS,
            onClick = { onSelectTab(MainTab.SETTINGS) },
            icon = { Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.nav_settings)) },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_settings")
        )
    }
}
