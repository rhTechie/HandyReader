package com.wxn.reader.presentation.home.components

import android.content.Context
import android.provider.DocumentsContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.wxn.reader.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ScanDirectoriesDialog(
    directories: Set<String>,
    onAddDirectory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val internalStorage = stringResource(R.string.scan_directory_internal_storage)
    val directoryPaths by produceState(directories.sorted(), directories, internalStorage, context) {
        value = withContext(Dispatchers.IO) {
            directories.map { directoryPath(context, it, internalStorage) }.sorted()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.scan_directories)) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text(stringResource(R.string.scan_directories_scope)) }
                if (directoryPaths.isEmpty()) {
                    item { Text(stringResource(R.string.scan_directories_empty)) }
                }
                items(directoryPaths) { path ->
                    Text(path, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(onClick = onAddDirectory) {
                Text(stringResource(R.string.add_scan_directory))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
    )
}

private fun directoryPath(context: Context, value: String, internalStorage: String): String {
    val uri = value.toUri()
    val treeId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
        ?: return uri.lastPathSegment ?: value
    return when (uri.authority) {
        "com.android.externalstorage.documents" -> {
            val relativePath = treeId.substringAfter(':', "")
            val root = when (val volumeId = treeId.substringBefore(':')) {
                "primary" -> internalStorage
                "home" -> "$internalStorage / Documents"
                else -> volumeId
            }
            if (relativePath.isEmpty()) root else "$root / $relativePath"
        }
        else -> {
            if (treeId.startsWith("raw:")) return treeId.removePrefix("raw:")
            runCatching { DocumentFile.fromTreeUri(context, uri)?.name }.getOrNull() ?: treeId
        }
    }
}
