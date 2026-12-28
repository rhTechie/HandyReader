package com.wxn.reader.presentation.home.components

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wxn.reader.R
import com.wxn.reader.presentation.home.states.StorageDiscoveryState
import java.util.Date

@Composable
fun StorageDiscoveryDialog(
    state: StorageDiscoveryState,
    onDismiss: () -> Unit,
    onImport: (Set<String>) -> Unit,
) {
    when (state) {
        StorageDiscoveryState.Idle -> Unit
        StorageDiscoveryState.Scanning -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.scan_shared_storage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.library_discovery_scanning))
                    Text(
                        stringResource(R.string.library_discovery_scope),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            },
        )
        is StorageDiscoveryState.Results -> StorageDiscoveryResults(state, onDismiss, onImport)
    }
}

@Composable
private fun StorageDiscoveryResults(
    results: StorageDiscoveryState.Results,
    onDismiss: () -> Unit,
    onImport: (Set<String>) -> Unit,
) {
    val files = results.files
    val listState = rememberLazyListState()
    var selectedPaths by remember(files) { mutableStateOf(emptySet<String>()) }
    val context = LocalContext.current
    val dateFormat = remember(context) { DateFormat.getDateFormat(context) }
    val timeFormat = remember(context) { DateFormat.getTimeFormat(context) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.safeDrawingPadding()) {
                Text(
                    text = stringResource(R.string.scan_shared_storage),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                ) {
                    item {
                        Column(
                            modifier = Modifier.padding(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (results.scannedRoots.isEmpty()) {
                                Text(stringResource(R.string.library_discovery_no_readable_storage))
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(stringResource(R.string.library_discovery_scanned_roots))
                                    results.scannedRoots.forEach { root ->
                                        Text(root, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            if (results.unreadableDirectories > 0) {
                                Text(
                                    stringResource(R.string.library_discovery_unreadable, results.unreadableDirectories),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                stringResource(R.string.library_discovery_filter),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                if (files.isEmpty()) stringResource(R.string.library_discovery_empty)
                                else stringResource(R.string.library_discovery_order, files.size),
                            )
                        }
                    }
                    items(files, key = { it.file.path }) { candidate ->
                        val file = candidate.file
                        val checked = file.path in selectedPaths
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(checked, role = Role.Checkbox) { select ->
                                    selectedPaths = if (select) selectedPaths + file.path
                                    else selectedPaths - file.path
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Column {
                                Text(file.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    file.parent.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (candidate.modifiedAt > 0L) {
                                    val modified = Date(candidate.modifiedAt)
                                    Text(
                                        "${dateFormat.format(modified)} ${timeFormat.format(modified)}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    if (listState.canScrollForward) {
                        Text(
                            stringResource(R.string.library_discovery_scroll_hint),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                        if (files.isNotEmpty()) {
                            Button(
                                enabled = selectedPaths.isNotEmpty(),
                                onClick = { onImport(selectedPaths) },
                            ) {
                                Text(stringResource(R.string.library_discovery_import_selected, selectedPaths.size))
                            }
                        }
                    }
                }
            }
        }
    }
}
