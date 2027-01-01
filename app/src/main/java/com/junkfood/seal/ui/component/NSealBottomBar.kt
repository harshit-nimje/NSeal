package com.junkfood.seal.ui.component

import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material3.Icon
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.border
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateDpAsState
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.Route

val BottomBarDestinations =
    listOf(
        Route.HOME to R.string.nav_home,
        Route.QUEUE to R.string.nav_queue,
        Route.DOWNLOADS to R.string.nav_library,
        Route.SETTINGS_PAGE to R.string.settings,
    )

/** Bottom space scrolling pages must leave so the floating dock never covers content. */
val LocalDockPadding = compositionLocalOf { 0.dp }

private val Item = 56.dp

/** Floating capsule. Blurs [backdrop] behind itself on Android 12+, near-opaque below. */
@Composable
fun NSealBottomBar(
    currentRoute: String?,
    backdrop: GraphicsLayer,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val blurred = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val index = BottomBarDestinations.indexOfFirst { it.first == currentRoute }.coerceAtLeast(0)
    val pill by animateDpAsState(Item * index, spring(dampingRatio = 0.8f), label = "pill")

    Box(
        modifier
            .onGloballyPositioned { position = it.positionInParent() }
            .clip(CircleShape)
            .drawBehind {
                if (canBlur) {
                    blurred.renderEffect = BlurEffect(24.dp.toPx(), 24.dp.toPx(), TileMode.Clamp)
                    blurred.record {
                        translate(-position.x, -position.y) { drawLayer(backdrop) }
                    }
                    drawLayer(blurred)
                }
                drawRect(colors.surfaceContainerHigh.copy(alpha = if (canBlur) 0.65f else 0.96f))
            }
            .border(1.dp, colors.onSurface.copy(alpha = 0.18f), CircleShape)
            .padding(6.dp)
    ) {
        Box(Modifier.offset(x = pill).size(Item).clip(CircleShape).background(colors.onSurface))
        Row {
            BottomBarDestinations.forEach { (route, label) ->
                val selected = route == currentRoute
                val icon =
                    when (route) {
                        Route.HOME -> Icons.Outlined.Home
                        Route.QUEUE -> Icons.Outlined.Download
                        Route.DOWNLOADS -> Icons.Outlined.Subscriptions
                        else -> Icons.Outlined.Settings
                    }
                Box(
                    Modifier.size(Item)
                        .clip(CircleShape)
                        .selectable(selected = selected, role = Role.Tab) { onSelect(route) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        stringResource(label),
                        tint = if (selected) colors.surface else colors.onSurface,
                    )
                }
            }
        }
    }
}
