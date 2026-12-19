package dev.ide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxSize
import dev.ide.ui.backend.FileActions
import dev.ide.ui.ext.ToolWindowAnchor
import dev.ide.ui.ext.ToolWindowContribution
import dev.ide.ui.ext.UiContributionScope
import dev.ide.ui.ext.UiPlugin
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.ide.ui.LocalHostFileActions
import dev.ide.ui.backend.IdeBackend
import dev.ide.ui.backend.UiBuildOutput
import dev.ide.ui.components.IconButtonCa
import dev.ide.ui.components.formatSizeShort
import dev.ide.ui.generated.resources.Res
import dev.ide.ui.generated.resources.build_outputs_download
import dev.ide.ui.generated.resources.build_outputs_empty
import dev.ide.ui.generated.resources.build_outputs_loading
import dev.ide.ui.generated.resources.build_outputs_save_failed
import dev.ide.ui.generated.resources.build_outputs_saved
import dev.ide.ui.generated.resources.build_outputs_share
import dev.ide.ui.generated.resources.build_outputs_subtitle
import dev.ide.ui.generated.resources.build_outputs_title
import dev.ide.ui.icons.CaIcons
import dev.ide.ui.theme.CaShapes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

/** The id of the Build outputs tool window (docked right on a wide layout; a bottom sheet on a phone). */
const val BUILD_OUTPUTS_TOOL_WINDOW = "ide.build.outputs"

/** Registers the Build outputs tool window: right side, after the AI chat and notifications, like they are. */
object BuildOutputsUiPlugin : UiPlugin {
    override val id: String = "ide-build-outputs"

    override fun contributeUi(scope: UiContributionScope) {
        scope.toolWindow(
            ToolWindowContribution(
                id = BUILD_OUTPUTS_TOOL_WINDOW,
                title = "Build outputs",
                iconId = "outputs",
                anchor = ToolWindowAnchor.RIGHT,
                order = 3000,
                content = { ctx -> BuildOutputsContent(ctx.backend, ctx.fileActions, Modifier.fillMaxSize(), showTitle = true) },
            ),
        )
    }
}

/** The same list as a bottom sheet, in the style of the app's other sheets (the phone's way to open it). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BuildOutputsDialog(backend: IdeBackend, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = CaShapes.Sheet,
        containerColor = c.surfaceContainer,
    ) {
        BuildOutputsContent(backend, LocalHostFileActions.current, Modifier.fillMaxWidth().padding(bottom = 20.dp), showTitle = true)
    }
}

/**
 * The finished APK / AAB files of the open project, newest first. Each row has a Download button (a copy in
 * the public Download folder) and a Share button (the system share sheet).
 */
@Composable
internal fun BuildOutputsContent(backend: IdeBackend, host: FileActions, modifier: Modifier = Modifier, showTitle: Boolean) {
    var outputs by remember { mutableStateOf<List<UiBuildOutput>?>(null) }
    var message by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    val scope = rememberCoroutineScope()
    val c = MaterialTheme.colorScheme
    val savedFmt = stringResource(Res.string.build_outputs_saved, "%s")
    val failed = stringResource(Res.string.build_outputs_save_failed)
    // Re-read whenever a build finishes, so a panel left open shows the new file without reopening it.
    val buildState by backend.build.buildState.collectAsState()
    LaunchedEffect(buildState.status) {
        if (buildState.status != dev.ide.ui.backend.RunStatus.Running) {
            outputs = withContext(Dispatchers.Default) { runCatching { backend.build.buildOutputs() }.getOrDefault(emptyList()) }
        }
    }
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)) {
        if (showTitle) {
            Text(stringResource(Res.string.build_outputs_title), style = MaterialTheme.typography.titleLarge, color = c.onSurface)
            Text(
                stringResource(Res.string.build_outputs_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(16.dp))
        }
        val list = outputs
        when {
            list == null -> Text(stringResource(Res.string.build_outputs_loading), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            list.isEmpty() -> Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surfaceContainerLow).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(CaIcons.download, null, Modifier.size(22.dp), tint = c.onSurfaceVariant)
                Text(stringResource(Res.string.build_outputs_empty), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            else -> LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.path }) { o ->
                    val isAab = o.kind == "AAB"
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surfaceContainerLow)
                            .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
                                .background(if (isAab) c.tertiaryContainer else c.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                o.kind,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isAab) c.onTertiaryContainer else c.onPrimaryContainer,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(o.fileName, style = MaterialTheme.typography.titleSmall, color = c.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${o.variant} · ${formatSizeShort(o.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant,
                                modifier = Modifier.padding(top = 1.dp),
                            )
                        }
                        RoundAction(CaIcons.download, stringResource(Res.string.build_outputs_download), primary = true) {
                            scope.launch {
                                val saved = withContext(Dispatchers.Default) { runCatching { backend.build.saveOutputToDownloads(o.path) }.getOrNull() }
                                message = if (saved != null) true to savedFmt.replace("%s", saved) else false to failed
                            }
                        }
                        if (host.canShare) {
                            RoundAction(CaIcons.share, stringResource(Res.string.build_outputs_share), primary = false) { host.share(o.path) }
                        }
                    }
                }
            }
        }
        message?.let { (ok, text) ->
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (ok) c.primaryContainer else c.errorContainer).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(if (ok) CaIcons.check else CaIcons.close, null, Modifier.size(18.dp), tint = if (ok) c.onPrimaryContainer else c.onErrorContainer)
                Text(text, style = MaterialTheme.typography.bodySmall, color = if (ok) c.onPrimaryContainer else c.onErrorContainer)
            }
        }
    }
}

/** A round tonal action button: filled with the accent for the main action, neutral for the rest. */
@Composable
private fun RoundAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, primary: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.clip(CircleShape).background(if (primary) c.primary else c.secondaryContainer)) {
        IconButtonCa(
            icon, label, onClick, iconSize = 20, boxSize = 42,
            tint = if (primary) c.onPrimary else c.onSecondaryContainer,
        )
    }
}
