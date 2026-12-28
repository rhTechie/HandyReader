package com.wxn.reader.util

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

object DocumentUtil {

    suspend fun getFilesFromDirectory(context: Context, uri: Uri): List<DocumentFile> {
        val directory = requireNotNull(DocumentFile.fromTreeUri(context, uri))
        if (!directory.canRead()) throw SecurityException("Cannot read scan directory: $uri")
        val pending = ArrayDeque<DocumentFile>()
        val visited = mutableSetOf<Uri>()
        val coroutine = currentCoroutineContext()
        pending.add(directory)
        return buildList {
            while (pending.isNotEmpty()) {
                coroutine.ensureActive()
                val folder = pending.removeLast()
                if (!visited.add(folder.uri)) continue
                for (file in folder.listFiles()) {
                    coroutine.ensureActive()
                    if (file.isDirectory) {
                        pending.add(file)
                    } else if (file.isFile) {
                        add(file)
                    }
                }
            }
        }
    }
}
