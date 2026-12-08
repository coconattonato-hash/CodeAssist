package dev.ide.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.ide.ui.backend.IdeBackend
import dev.ide.ui.backend.UiBuildOutput
import dev.ide.ui.components.IconButtonCa
import dev.ide.ui.components.formatSizeShort
import dev.ide.ui.dialog.AlertDialog
import dev.ide.ui.icons.CaIcons
import dev.ide.ui.LocalHostFileActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The finished APK / AAB files of the open project, newest first, each with a Download button (a copy in the
 * public Download folder) and a Share button (the system share sheet).
 */
@Composable
internal fun BuildOutputsDialog(backend: IdeBackend, onDismiss: () -> Unit) {
    var outputs by remember { mutableStateOf<List<UiBuildOutput>?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val host = LocalHostFileActions.current
    LaunchedEffect(Unit) {
        outputs = withContext(Dispatchers.Default) { runCatching { backend.build.buildOutputs() }.getOrDefault(emptyList()) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Build outputs") },
        text = {
            Column {
                val list = outputs
                when {
                    list == null -> Text("Loading…", style = MaterialTheme.typography.bodyMedium)
                    list.isEmpty() -> Text(
                        "No APK or AAB yet. Run the app, or pick Signed APK / Signed AAB from the Run list, then come back here.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                        items(list, key = { it.path }) { o ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(o.fileName, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${o.kind} · ${o.variant} · ${formatSizeShort(o.sizeBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButtonCa(CaIcons.download, "Download", onClick = {
                                    scope.launch {
                                        val saved = withContext(Dispatchers.Default) { runCatching { backend.build.saveOutputToDownloads(o.path) }.getOrNull() }
                                        message = saved?.let { "Saved to $it" } ?: "Could not save to the Download folder."
                                    }
                                })
                                if (host.canShare) {
                                    Spacer(Modifier.width(2.dp))
                                    IconButtonCa(CaIcons.share, "Share", onClick = { host.share(o.path) })
                                }
                            }
                        }
                    }
                }
                message?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
