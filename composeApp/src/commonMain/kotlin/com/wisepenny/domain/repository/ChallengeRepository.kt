package com.wisepenny.domain.repository

import com.wisepenny.domain.model.Challenge
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface ChallengeRepository {

    fun observeById(id: Long): Flow<Challenge?>

    fun observeByGoal(goalId: Long): Flow<List<Challenge>>

    fun observeActiveChallenges(): Flow<List<Challenge>>

    fun observeUnlinked(): Flow<List<Challenge>>

    suspend fun create(
        title: String,
        subtitle: String,
        dailyAmountCents: Long,
        totalDays: Int,
        startDate: LocalDate,
        goalId: Long? = null,
    )

    /** Counts [today] as a success. No-op if the challenge was already answered that day or is finished. */
    suspend fun completeToday(challengeId: Long, today: LocalDate)

    /** Records a "not today" answer: no progress, but the question isn't asked again that day. */
    suspend fun skipToday(challengeId: Long, today: LocalDate)

    suspend fun linkToGoal(challengeId: Long, goalId: Long)

    suspend fun clear()
}
