package com.junkfood.seal.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.theme.DotFontFamily

val BottomBarDestinations =
    listOf(
        Route.HOME to R.string.nav_home,
        Route.QUEUE to R.string.nav_queue,
        Route.DOWNLOADS to R.string.nav_library,
        Route.SETTINGS_PAGE to R.string.settings,
    )

@Composable
fun NSealBottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.background(colors.background)) {
        HorizontalDivider(color = colors.outlineVariant)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(64.dp)) {
            BottomBarDestinations.forEach { (route, label) ->
                val selected = route == currentRoute
                Column(
                    modifier =
                        Modifier.weight(1f)
                            .fillMaxHeight()
                            .selectable(selected = selected, role = Role.Tab) { onSelect(route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier.size(6.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.tertiary else Color.Transparent)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(label).uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DotFontFamily),
                        color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
