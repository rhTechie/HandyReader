package com.wxn.reader.presentation.home.states

import com.wxn.reader.util.SharedStorageBookScanner

sealed interface StorageDiscoveryState {
    data object Idle : StorageDiscoveryState
    data object Scanning : StorageDiscoveryState
    data class Results(
        val files: List<SharedStorageBookScanner.Candidate>,
        val scannedRoots: List<String>,
        val unreadableDirectories: Int,
    ) : StorageDiscoveryState
}
