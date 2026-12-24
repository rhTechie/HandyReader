package com.wxn.reader.presentation.home

import com.wxn.reader.domain.model.Shelf

data class ShelfTabs(
    val shelves: List<Shelf> = emptyList(),
    val selectedShelf: Shelf? = null,
) {
    val selectedIndex: Int get() = shelves.indexOf(selectedShelf) + 1

    companion object {
        // null 表示尚未迁移旧版位置，0 表示用户选择了“所有书籍”。
        fun restore(shelves: List<Shelf>, id: Long?, legacyIndex: Int = 0): ShelfTabs {
            val selected = if (id == null) {
                shelves.getOrNull(legacyIndex - 1)
            } else {
                shelves.find { it.id == id }
            }
            return ShelfTabs(shelves, selected)
        }
    }
}
