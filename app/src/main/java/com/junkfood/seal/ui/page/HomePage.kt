package com.junkfood.seal.ui.page

import com.junkfood.seal.util.LinkType
import com.junkfood.seal.util.LinkResolver
import androidx.compose.foundation.layout.padding
import com.junkfood.seal.ui.component.LocalDockPadding
import com.junkfood.seal.util.makeToast
import com.junkfood.seal.util.FileUtil
import com.junkfood.seal.util.DatabaseUtil
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.junkfood.seal.R
import com.junkfood.seal.download.DownloaderV2
import com.junkfood.seal.download.Task
import com.junkfood.seal.ui.component.dotMatrix
import com.junkfood.seal.util.findURLsFromString
import org.koin.compose.koinInject

@Composable
fun HomePage(
    onAnalyse: (String) -> Unit,
    onOpenQueue: () -> Unit,
    onMenuOpen: () -> Unit,
    downloader: DownloaderV2 = koinInject(),
) {
    val colors = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    var input by rememberSaveable { mutableStateOf("") }
    val url = findURLsFromString(input, true).firstOrNull()
    val type = url?.let(LinkResolver::classify)
    val usable = type != null && type != LinkType.Protected
    val active =
        downloader.getTaskStateMap().values.count {
            it.downloadState is Task.DownloadState.Running ||
                it.downloadState is Task.DownloadState.FetchingInfo
        }
    val context = LocalContext.current
    val history by
        remember { DatabaseUtil.getDownloadHistoryFlow() }.collectAsState(initial = emptyList())
    val analyse = { if (usable) url?.let(onAnalyse) }

    Box(
        Modifier.fillMaxSize()
            .background(colors.background)
            .dotMatrix(active = active > 0)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier.widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .padding(bottom = LocalDockPadding.current)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("NSEAL", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f))
                IconButton(onClick = onMenuOpen) {
                    Icon(Icons.Outlined.Menu, stringResource(R.string.show_navigation_drawer))
                }
            }
            Spacer(Modifier.height(72.dp))
            Text(stringResource(R.string.home_title), style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.home_subtitle), color = colors.onSurfaceVariant)
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.home_hint)) },
                singleLine = true,
                isError = input.isNotBlank() && url == null,
                supportingText = {
                    if (type != null) Text(type.label)
                    else if (input.isNotBlank()) Text(stringResource(R.string.home_invalid))
                },
                trailingIcon = {
                    if (input.isEmpty()) {
                        IconButton(onClick = { input = clipboard.getText()?.text.orEmpty() }) {
                            Icon(Icons.Outlined.ContentPaste, stringResource(R.string.paste))
                        }
                    } else {
                        IconButton(onClick = { input = "" }) {
                            Icon(Icons.Outlined.Close, stringResource(R.string.clear))
                        }
                    }
                },
                keyboardOptions =
                    KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { analyse() }),
            )
            Button(
                onClick = { analyse() },
                enabled = usable,
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(stringResource(R.string.home_analyse), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(16.dp))
            Text("VIDEO / AUDIO / FILES", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(48.dp))
            HorizontalDivider(color = colors.outlineVariant)
            TextButton(onClick = onOpenQueue, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_queue_summary, active))
            }
            history.takeLast(3).reversed().forEach { item ->
                Text(
                    item.videoTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier.fillMaxWidth()
                            .clickable {
                                FileUtil.openFile(path = item.videoPath) {
                                    context.makeToast(R.string.file_unavailable)
                                }
                            }
                            .padding(vertical = 14.dp),
                )
                HorizontalDivider(color = colors.outlineVariant)
            }
        }
    }
}
