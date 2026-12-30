package net.h00nghaii.h2calendar.lunar

data class MemorialMergeResult(
    val merged: List<MemorialDay>,
    val addedCount: Int,
    val updatedCount: Int,
    val skippedCount: Int
)
