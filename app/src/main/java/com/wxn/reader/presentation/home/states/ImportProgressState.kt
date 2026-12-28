package com.wxn.reader.presentation.home.states

import android.content.Context
import com.wxn.reader.R

sealed class ImportProgressState {
    data object Idle : ImportProgressState()
    data class InProgress(val current: Int, val total: Int) : ImportProgressState()
    data class Error(val message: String) : ImportProgressState()
    data class Completed(val summary: ImportSummary) : ImportProgressState()
}

data class ImportSummary(
    val success: Int = 0,
    val duplicates: Int = 0,
    val failures: Int = 0,
    val unsupported: Int = 0,
    val unavailableDirectories: Int = 0,
    val storageFull: Boolean = false,
    val restored: Int = 0,
) {
    val isEmpty: Boolean get() = this == ImportSummary()

    fun message(context: Context): String {
        if (isEmpty) return context.getString(R.string.library_scan_no_new_books)
        return buildList {
            if (success > 0 || restored == 0) add(context.getString(R.string.library_import_added, success))
            if (restored > 0) add(context.getString(R.string.library_import_restored, restored))
            if (duplicates > 0) add(context.getString(R.string.library_import_duplicates, duplicates))
            if (failures > 0) add(context.getString(R.string.library_import_failed, failures))
            if (unsupported > 0) add(context.getString(R.string.library_import_unsupported, unsupported))
            if (unavailableDirectories > 0) {
                add(context.getString(R.string.library_import_unavailable, unavailableDirectories))
            }
            if (storageFull) add(context.getString(R.string.import_error_no_space))
        }.joinToString("\n")
    }
}
