package com.wxn.reader.presentation.bookReader.components.drawers

import org.junit.Assert.assertEquals
import org.junit.Test

/** 目录自动定位策略单测 */
class ChapterListPositionPolicyTest {

    private fun policy(
        visible: List<Int>,
        current: Int,
        leadingContext: Int = ChapterListPositionPolicy.DEFAULT_LEADING_CONTEXT,
    ): Int = ChapterListPositionPolicy.resolveScrollToIndex(visible, current, leadingContext)

    @Test
    fun `首章与上方不足 leading 时 clamp 到 0`() {
        assertEquals(0, policy(listOf(0, 1, 2, 3, 4), current = 0))
        assertEquals(0, policy(listOf(0, 1, 2, 3, 4), current = 1))
        assertEquals(0, policy(listOf(0, 1, 2, 3, 4), current = 2))
    }

    @Test
    fun `当前章第 3 行与末章`() {
        assertEquals(1, policy(listOf(0, 1, 2, 3, 4), current = 3))
        assertEquals(2, policy(listOf(0, 1, 2, 3, 4), current = 4))
    }

    @Test
    fun `列表下标不等于 chapterIndex 时按索引反查`() {
        // 5 在下标 4，减 2 → 2
        assertEquals(2, policy(listOf(0, 1, 3, 4, 5, 6), current = 5))
    }

    @Test
    fun `当前章被过滤回退前一个可见章`() {
        // 4 被过滤 → 回退 3（下标 3 → 1）
        assertEquals(1, policy(listOf(0, 1, 2, 3, 5, 6, 7, 8), current = 4))
    }

    @Test
    fun `隔章过滤回退数值最近的前置可见章`() {
        // 7 被过滤 → 回退 6（下标 3 → 1）
        assertEquals(1, policy(listOf(0, 2, 4, 6, 8), current = 7))
    }

    @Test
    fun `当前章小于全部可见项回退顶部`() {
        assertEquals(0, policy(listOf(2, 3, 4), current = 0))
        assertEquals(0, policy(listOf(2, 3, 4), current = 1))
    }

    @Test
    fun `current 超尾回退最后可见章`() {
        // 99 越界 → 回退 2（下标 2，减 2 clamp 到 0）
        assertEquals(0, policy(listOf(0, 1, 2), current = 99))
    }

    @Test
    fun `空目录返回负一不滚动`() {
        assertEquals(-1, policy(emptyList(), current = 0))
    }

    @Test
    fun `单章目录定位首项`() {
        assertEquals(0, policy(listOf(0), current = 0))
    }

    @Test
    fun `非法负索引返回负一`() {
        assertEquals(-1, policy(listOf(0, 1, 2), current = -1))
    }

    @Test
    fun `长目录中间章`() {
        val visible = (0..999).toList()
        assertEquals(498, policy(visible, current = 500))
    }

    @Test
    fun `leadingContext 参数与 clamp`() {
        val visible = listOf(0, 1, 2, 3)
        assertEquals(3, policy(visible, current = 3, leadingContext = 0))
        assertEquals(2, policy(visible, current = 3, leadingContext = 1))
        assertEquals(0, policy(visible, current = 3, leadingContext = 5))
        assertEquals(3, policy(visible, current = 3, leadingContext = -1))
    }

    @Test
    fun `乱序列表不依赖有序回退数值最近的前置项`() {
        // 锚定数值最近的 5（位于下标 0），leading=0 → 0
        assertEquals(0, policy(listOf(5, 3, 1, 0, 4, 2), current = 6, leadingContext = 0))
    }
}
