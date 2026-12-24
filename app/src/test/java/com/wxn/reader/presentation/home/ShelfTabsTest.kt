package com.wxn.reader.presentation.home

import com.wxn.reader.domain.model.Shelf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShelfTabsTest {
    private val reading = Shelf(id = 42, name = "在读")
    private val other = Shelf(id = 7, name = "待读")
    private val shelves = listOf(other, reading)

    @Test
    fun legacyIndexIncludesAllBooksTab() {
        assertEquals(reading, ShelfTabs.restore(shelves, null, legacyIndex = 2).selectedShelf)
        assertNull(ShelfTabs.restore(shelves, null, legacyIndex = 0).selectedShelf)
        assertNull(ShelfTabs.restore(shelves, null, legacyIndex = 3).selectedShelf)
    }

    @Test
    fun savedIdSurvivesRenamingAndReordering() {
        val renamed = reading.copy(name = "阅读中")
        val tabs = ShelfTabs.restore(listOf(renamed, other), reading.id, legacyIndex = 2)
        assertEquals(renamed, tabs.selectedShelf)
        assertEquals(1, tabs.selectedIndex)
    }

    @Test
    fun deletedShelfDoesNotSelectAnotherShelfAtTheOldIndex() {
        val tabs = ShelfTabs.restore(listOf(other), reading.id, legacyIndex = 1)
        assertNull(tabs.selectedShelf)
        assertEquals(0, tabs.selectedIndex)
    }

    @Test
    fun explicitAllBooksTakesPrecedenceOverLegacyIndex() {
        assertEquals(0, ShelfTabs.restore(shelves, 0L, legacyIndex = 1).selectedIndex)
    }
}
