package com.wxn.reader.presentation.mainReader

import com.wxn.base.bean.BookChapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterProgressTest {
    private val chapters = List(4) { index ->
        BookChapter(bookId = 1L, chapterIndex = index, chapterName = "Chapter ${index + 1}")
    }

    @Test
    fun `old book total does not validate freshly rebuilt chapter rows`() {
        val rebuilt = chapters.map { it.copy(wordCount = 100L, count = 100L) }
        assertFalse(hasChapterProgress(rebuilt, 400L))
        assertFalse(hasChapterProgress(rebuilt, 0L))
    }

    @Test
    fun `count results use chapter order and include images`() {
        val counts = listOf(
            Triple(3, 200, 0), Triple(1, 100, 0), Triple(4, 75, 25),
            Triple(2, 0, 100), Triple(-1, 375, 0),
        )
        val rebuilt = requireNotNull(buildChapterProgress(chapters, counts))

        assertEquals(listOf(0f, 0.2f, 0.4f, 0.8f), rebuilt.map { it.chapterProgress })
        assertTrue(hasChapterProgress(rebuilt, 500L))
    }

    @Test
    fun `empty chapters carry the preceding progress and empty books have no estimate`() {
        val counts = listOf(Triple(1, 100, 0), Triple(3, 100, 0), Triple(-1, 200, 0))
        val rebuilt = requireNotNull(buildChapterProgress(chapters, counts))

        assertEquals(listOf(0f, 0.5f, 0.5f, 1f), rebuilt.map { it.chapterProgress })
        assertNull(buildChapterProgress(chapters, listOf(Triple(-1, 0, 0))))
        assertNull(buildChapterProgress(chapters, listOf(Triple(1, 100, 0), Triple(-1, 0, 0))))
    }

    @Test
    fun `middle chapter starts at its book offset and pages stay within the chapter`() {
        val progress = (0..3).map { pageProgress(0.25f, 200L, 800L, it, 4) }
        assertEquals(listOf(0.25, 0.3125, 0.375, 0.4375), progress)
        assertTrue(progress.last() < pageProgress(0.5f, 400L, 800L, 0, 4))
        assertEquals(progress[1], pageProgress(0.25f, 200L, 800L, 1, 4), 0.0)
        progress.forEachIndexed { index, value ->
            assertEquals(index, pageAtProgress(value, 0.25f, 200L, 800L, 4))
        }
        assertEquals(3, pageAtProgress(1.0, 0.5f, 400L, 800L, 4))
    }
}
