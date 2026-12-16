package com.wxn.reader.presentation.bookReader.components.drawers

/**
 * 目录列表自动定位策略（纯函数，无 Android/Compose 依赖）。
 * 按当前阅读章索引反查可见行，计算 LazyColumn 的 scrollToItem 目标下标。
 */
object ChapterListPositionPolicy {

    /** 当前章上方保留的上下文行数 */
    const val DEFAULT_LEADING_CONTEXT = 2

    /**
     * 可见目录 → scrollToItem 目标下标。
     * 精确命中则锚定该行；当前章被过滤或越界时回退最近的数值前置可见行；
     * 无前项则回顶部；空列表或非法索引返回 -1（不滚动）。
     *
     * @param visibleChapterIndexes 可见目录项的 chapterIndex 列表
     * @param currentChapterIndex 当前阅读章索引
     * @param leadingContext 当前章上方保留的上下文行数
     * @return scrollToItem 目标下标；-1 表示不滚动
     */
    fun resolveScrollToIndex(
        visibleChapterIndexes: List<Int>,
        currentChapterIndex: Int,
        leadingContext: Int = DEFAULT_LEADING_CONTEXT,
    ): Int {
        if (visibleChapterIndexes.isEmpty() || currentChapterIndex < 0) return -1
        val anchor = visibleChapterIndexes.indexOfFirst { it == currentChapterIndex }
            .takeIf { it >= 0 }
            ?: visibleChapterIndexes.withIndex()
                .filter { it.value < currentChapterIndex }
                .maxByOrNull { it.value }
                ?.index
            ?: 0
        return (anchor - leadingContext.coerceAtLeast(0)).coerceAtLeast(0)
    }
}
