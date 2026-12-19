package com.zikz.bluvlauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient

/**
 * Ring logo used by the floating menu button (in game and in the control editor).
 * When the menu is opened the ring turns 60° (the hexagon is symmetric, so it reads as a "click")
 * and takes the accent color.
 */
@Composable
fun BluvRingIcon(
    opened: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val rotation by animateFloatAsState(
        targetValue = if (opened) 60f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "ringRotation"
    )
    Icon(
        modifier = modifier
            .size(size)
            .rotate(rotation),
        painter = painterResource(R.drawable.ic_bluv_ring),
        contentDescription = null,
        tint = if (opened) LocalAccentGradient.current.start else LocalContentColor.current
    )
}
