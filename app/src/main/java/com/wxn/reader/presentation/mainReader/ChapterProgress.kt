package com.wxn.reader.presentation.mainReader

import com.wxn.base.bean.BookChapter
import kotlin.math.roundToInt

internal fun hasChapterProgress(chapters: List<BookChapter>, totalCount: Long): Boolean {
    if (chapters.isEmpty() || totalCount <= 0L) return false
    var precedingCount = 0L
    for ((index, chapter) in chapters.withIndex()) {
        if (chapter.chapterIndex != index ||
            chapter.chapterProgress != chapterStart(precedingCount, totalCount)
        ) return false
        precedingCount += chapter.wordCount + chapter.picCount
    }
    return precedingCount == totalCount
}

internal fun buildChapterProgress(
    chapters: List<BookChapter>,
    parserCounts: List<Triple<Int, Int, Int>>,
): List<BookChapter>? {
    // Parser chapter orders are one-based. Some formats emit split chapters first.
    val total = parserCounts.lastOrNull()?.takeIf { it.first == -1 } ?: return null
    val counts = parserCounts.dropLast(1).associateBy { it.first }
    val totalCount = counts.values.sumOf { it.second.toLong() + it.third }
    if (totalCount <= 0L || total.second < 0 ||
        (total.second == 0 && counts.values.any { it.second > 0 }) ||
        counts.size != parserCounts.size - 1 ||
        counts.values.any { (order, words, images) ->
            order !in 1..chapters.size || words < 0 || images < 0
        }
    ) return null

    var precedingCount = 0L
    return chapters.map { chapter ->
        val count = counts[chapter.chapterIndex + 1]
        val words = count?.second?.toLong() ?: 0L
        val images = count?.third?.toLong() ?: 0L
        chapter.copy(
            wordCount = words,
            picCount = images,
            count = words + images,
            chapterProgress = chapterStart(precedingCount, totalCount),
        ).also { precedingCount += it.count }
    }
}

private fun chapterStart(precedingCount: Long, totalCount: Long): Float =
    precedingCount.toFloat() / totalCount

internal fun pageProgress(
    chapterStart: Float,
    chapterCount: Long,
    totalCount: Long,
    pageIndex: Int,
    pageCount: Int,
): Double {
    if (totalCount <= 0L || pageCount <= 0) return chapterStart.toDouble()
    val pageFraction = pageIndex.coerceIn(0, pageCount - 1).toDouble() / pageCount
    return (chapterStart + chapterCount.toDouble() / totalCount * pageFraction).coerceIn(0.0, 1.0)
}

internal fun pageAtProgress(
    progress: Double,
    chapterStart: Float,
    chapterCount: Long,
    totalCount: Long,
    pageCount: Int,
): Int {
    if (chapterCount <= 0L || totalCount <= 0L || pageCount <= 0) return 0
    val fraction = (progress - chapterStart) / (chapterCount.toDouble() / totalCount)
    return (fraction * pageCount).roundToInt().coerceIn(0, pageCount - 1)
}
