package com.wisepenny.domain.model

import kotlinx.datetime.LocalDate

data class Challenge(
    val id: Long,
    val title: String,
    val subtitle: String,
    val dailyAmountCents: Long,
    val totalDays: Int,
    val completedDays: Int,
    val startDate: LocalDate,
    val goalId: Long?,
    val lastAnsweredDate: LocalDate?,
) {
    /** The daily question is asked once per day, and never after the last day is done. */
    fun canAnswer(today: LocalDate): Boolean =
        completedDays < totalDays && (lastAnsweredDate == null || lastAnsweredDate < today)
}
