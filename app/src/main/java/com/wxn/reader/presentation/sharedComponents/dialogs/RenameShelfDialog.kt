package com.wxn.reader.presentation.sharedComponents.dialogs

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.wxn.reader.R
import com.wxn.reader.domain.model.Shelf

@Composable
fun RenameShelfDialog(
    shelf: Shelf,
    shelves: List<Shelf>,
    onDismiss: () -> Unit,
    onConfirm: (Shelf) -> Unit
) {
    val context = LocalContext.current
    var name by remember(shelf.id) { mutableStateOf(shelf.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_shelf)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.shelf_name)) }
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val error = when {
                    name.isBlank() -> R.string.shelf_name_is_required
                    shelves.any { it.id != shelf.id && it.name.equals(name, ignoreCase = true) } ->
                        R.string.shelf_name_already_exists
                    else -> null
                }
                if (error != null) {
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                } else {
                    onConfirm(shelf.copy(name = name))
                    onDismiss()
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
