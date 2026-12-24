package com.wxn.reader.presentation.sharedComponents


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.wxn.reader.R
import com.wxn.reader.domain.model.Shelf
import com.wxn.reader.presentation.sharedComponents.dialogs.DeleteShelfDialog
import com.wxn.reader.presentation.sharedComponents.dialogs.RenameShelfDialog
import com.wxn.reader.util.SafeScrollableTabRow

private enum class ShelfAction { Menu, Rename, Delete }

@Composable
fun Shelves(
    shelves: List<Shelf>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onRenameShelf: (Shelf) -> Unit,
    onDeleteShelf: (Shelf) -> Unit,
    onShowAddShelfDialog: () -> Unit
) {
    SafeScrollableTabRow(
        selectedTabIndex = selectedTab,
        totalTabCount = shelves.size + 2,
        edgePadding = 16.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Tab(
            modifier = Modifier.pointerInput(Unit) {
                // Tab 默认会在长按松手时触发点击。仅拦截长按的抬起事件，保留短按和横向滚动。
                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                    if (up.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) {
                        up.consume()
                    }
                }
            },
            text = { ShelfLabel(stringResource(R.string.all_books)) },
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) }
        )
        shelves.forEachIndexed { index, shelf ->
            key(shelf.id) {
                var action by remember { mutableStateOf<ShelfAction?>(null) }
                ShelfTab(
                    name = shelf.name,
                    isSelected = selectedTab == index + 1,
                    onClick = { onTabSelected(index + 1) },
                    expanded = action == ShelfAction.Menu,
                    onAction = { action = it }
                )
                when (action) {
                    ShelfAction.Rename -> RenameShelfDialog(shelf, shelves, { action = null }, onRenameShelf)
                    ShelfAction.Delete -> DeleteShelfDialog(shelf, { action = null }, onDeleteShelf)
                    else -> Unit
                }
            }
        }
        Tab(
            icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = "New Shelf") },
            selected = false,
            onClick = onShowAddShelfDialog
        )
    }
}

@Composable
private fun ShelfLabel(name: String) {
    Text(
        name,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        style = MaterialTheme.typography.titleMedium
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShelfTab(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    expanded: Boolean,
    onAction: (ShelfAction?) -> Unit
) {
    var offset by remember { mutableStateOf(DpOffset.Zero) }
    val layoutDirection = LocalLayoutDirection.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { selected = isSelected }
            .pointerInput(layoutDirection) {
                // 菜单以书架左下角（RTL 为右下角）为原点，只记录位置，不消费滑动事件。
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val x = if (layoutDirection == LayoutDirection.Ltr) down.position.x else size.width - down.position.x
                    offset = DpOffset(x.toDp(), (down.position.y - size.height).toDp())
                }
            }
            .combinedClickable(
                role = Role.Tab,
                onClick = onClick,
                onLongClick = { onAction(ShelfAction.Menu) }
            )
    ) {
        Box(Modifier.padding(horizontal = 16.dp)) { ShelfLabel(name) }
        DropdownMenu(expanded = expanded, onDismissRequest = { onAction(null) }, offset = offset) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.edit_shelf)) },
                onClick = { onAction(ShelfAction.Rename) }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete_shelf), color = MaterialTheme.colorScheme.error) },
                onClick = { onAction(ShelfAction.Delete) }
            )
        }
    }
}



