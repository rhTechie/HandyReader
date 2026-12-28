package com.wxn.reader.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File

object SharedStorageBookScanner {
    data class Volume(val root: File, val id: String)
    data class Candidate(val file: File, val modifiedAt: Long)
    data class ScanResult(
        val candidates: List<Candidate>,
        val scannedRoots: List<String>,
        val unreadableDirectories: Int,
    )

    fun hasPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }

    @Suppress("DEPRECATION")
    fun volumes(context: Context): List<Volume> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            mountedVolumes(context)
        } else {
            // The framework exposes removable roots through StorageVolume.directory on API 30+.
            val primary = Environment.getExternalStorageDirectory().canonicalFile
            val suffix = "/Android/data/${context.packageName}/files"
            listOf(Volume(primary, "primary")) + context.getExternalFilesDirs(null)
                .filterNotNull()
                .mapNotNull { file ->
                    val path = file.absolutePath
                    if (!path.endsWith(suffix)) return@mapNotNull null
                    val root = File(path.removeSuffix(suffix)).canonicalFile
                    if (root == primary) null else Volume(root, root.name)
                }
                .distinctBy { it.root }
        }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun mountedVolumes(context: Context): List<Volume> =
        context.getSystemService(StorageManager::class.java).storageVolumes.mapNotNull { volume ->
            if (volume.state != Environment.MEDIA_MOUNTED &&
                volume.state != Environment.MEDIA_MOUNTED_READ_ONLY
            ) return@mapNotNull null
            val root = volume.directory?.canonicalFile ?: return@mapNotNull null
            val id = if (volume.isPrimary) "primary" else volume.uuid ?: return@mapNotNull null
            Volume(root, id)
        }.distinctBy { it.root }

    fun documentId(uri: Uri, volumes: List<Volume>): String? {
        val documentId = if (uri.scheme == "content") {
            runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
        } else null
        val path = when {
            uri.authority == "com.android.externalstorage.documents" -> return documentId
            uri.authority == "com.android.providers.downloads.documents" ->
                documentId?.takeIf { it.startsWith("raw:") }?.removePrefix("raw:")
            uri.scheme == "file" -> uri.path
            else -> null
        } ?: return null
        val volume = volumes.firstOrNull { path.startsWith(it.root.path + "/") } ?: return null
        return "${volume.id}:${path.removePrefix(volume.root.path + "/")}"
    }

    suspend fun findBooks(volumes: List<Volume>): ScanResult {
        val coroutine = currentCoroutineContext()
        val candidates = mutableListOf<Candidate>()
        val scannedRoots = mutableListOf<String>()
        var unreadableDirectories = 0
        for ((root) in volumes) {
            val pending = ArrayDeque<File>()
            pending.add(root)
            val excludedPaths = skippedPaths.mapTo(mutableSetOf()) { File(root, it) }
            while (pending.isNotEmpty()) {
                coroutine.ensureActive()
                val directory = pending.removeLast()
                val children = try {
                    directory.listFiles()
                } catch (_: SecurityException) {
                    null
                }
                if (children == null) {
                    unreadableDirectories++
                    continue
                }
                if (directory == root) scannedRoots.add(root.path)
                for (file in children) {
                    coroutine.ensureActive()
                    if (file.name.startsWith('.')) continue
                    if (file.isDirectory) {
                        if (file in excludedPaths || file.name.lowercase() in skippedDirectoryNames) continue
                        // Skip aliases and symbolic links to keep traversal within this volume.
                        if (runCatching { file.canonicalFile == file }.getOrDefault(false)) {
                            pending.add(file)
                        }
                    } else if (file.extension.lowercase().trim() in discoveryExtensions && file.isFile && file.canRead()) {
                        candidates.add(Candidate(file, file.lastModified()))
                    }
                }
            }
        }
        return ScanResult(candidates, scannedRoots, unreadableDirectories)
    }

    private val discoveryExtensions = setOf("txt", "epub")
    private val skippedDirectoryNames = setOf("cache", "caches", "log", "logs", "file_locks")
    private val skippedPaths = setOf("Android/data", "Android/obb", "tencent/Midas/Runtime")
}
