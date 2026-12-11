package com.wisepenny.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wisepenny.domain.model.Challenge
import com.wisepenny.domain.model.Goal
import com.wisepenny.domain.model.Profile
import com.wisepenny.domain.repository.ChallengeRepository
import com.wisepenny.domain.repository.ContributionRepository
import com.wisepenny.domain.repository.GoalRepository
import com.wisepenny.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Narrow no-break space (U+202F), the French thousands separator, and a
 * no-break space (U+00A0) before the currency symbol. Plain ASCII spaces are
 * line-break opportunities, so "1 250 €" could wrap mid-figure and read as two
 * separate values.
 */
private const val NARROW_NO_BREAK_SPACE = " "
private const val NO_BREAK_SPACE = " "

class DashboardViewModel(
    goalRepository: GoalRepository,
    private val challengeRepository: ChallengeRepository,
    contributionRepository: ContributionRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    private val thisMonthStart: LocalDate = today().let { LocalDate(it.year, it.month, 1) }
    private val nextMonthStart: LocalDate = thisMonthStart.plus(1, DateTimeUnit.MONTH)
    private val lastMonthStart: LocalDate = thisMonthStart.minus(1, DateTimeUnit.MONTH)

    val uiState: StateFlow<DashboardUiState> = combine(
        goalRepository.observeAll(),
        challengeRepository.observeActiveChallenges(),
        contributionRepository.observeSumBetween(thisMonthStart, nextMonthStart),
        contributionRepository.observeSumBetween(lastMonthStart, thisMonthStart),
        profileRepository.observe(),
    ) { goals, challenges, savedThisMonth, savedLastMonth, profile ->
        buildState(goals, challenges, savedThisMonth, savedLastMonth, profile)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EmptyState,
    )

    private fun buildState(
        goals: List<Goal>,
        challenges: List<Challenge>,
        savedThisMonth: Long,
        savedLastMonth: Long,
        profile: Profile?,
    ): DashboardUiState {
        val delta = if (savedLastMonth > 0) {
            val pct = (savedThisMonth - savedLastMonth) * 100 / savedLastMonth
            "${if (pct >= 0) "+" else ""}$pct% vs mois dernier"
        } else {
            null
        }
        return DashboardUiState(
            greetingName = greetingNameFrom(profile),
            avatarInitials = initialsFrom(profile),
            savedThisMonthLabel = formatEuros(savedThisMonth),
            monthlyDeltaLabel = delta,
            monthlyObjectiveLabel = "Objectif mensuel : ${formatEuros(MONTHLY_OBJECTIVE_CENTS)}",
            monthlyProgress = (savedThisMonth.toFloat() / MONTHLY_OBJECTIVE_CENTS).coerceIn(0f, 1f),
            streakDays = STREAK_DAYS,
            streakTotal = STREAK_TOTAL,
            goals = goals.map { it.toDashboardGoal() },
            activeChallenges = challenges.map { it.toDashboardChallenge() },
            // The proposed "défi du jour" is only offered when nothing is running.
            // Accepting it creates a challenge, which hides the card again.
            showDailyChallenge = challenges.isEmpty(),
        )
    }

    /**
     * Accepts the proposed daily challenge. Creating it makes [showDailyChallenge]
     * false on the next emission, so the proposal card disappears and the challenge
     * shows up under "Défis actifs".
     *
     * [accepting] guards against a double tap: the card only hides once the new
     * challenge re-emits, so without the flag two quick taps would create two
     * identical challenges. It is reset after the create so a failed attempt can
     * be retried.
     */
    private var accepting = false

    fun onAcceptDailyChallenge() {
        if (accepting) return
        accepting = true
        viewModelScope.launch {
            try {
                challengeRepository.create(
                    title = DAILY_CHALLENGE_TITLE,
                    subtitle = DAILY_CHALLENGE_SUBTITLE,
                    dailyAmountCents = DAILY_CHALLENGE_CENTS,
                    totalDays = DAILY_CHALLENGE_DAYS,
                    startDate = today(),
                )
            } finally {
                accepting = false
            }
        }
    }

    private fun Goal.toDashboardGoal(): DashboardGoalItem {
        val ratio = if (targetAmountCents > 0) {
            (savedAmountCents.toFloat() / targetAmountCents).coerceIn(0f, 1f)
        } else {
            0f
        }
        return DashboardGoalItem(
            id = id,
            iconKey = iconKey,
            name = name,
            savedLabel = formatEuros(savedAmountCents),
            targetLabel = formatEuros(targetAmountCents),
            progress = ratio,
            isPriority = isPriority,
        )
    }

    private fun Challenge.toDashboardChallenge(): DashboardChallengeItem {
        val pct = if (totalDays > 0) completedDays * 100 / totalDays else 0
        return DashboardChallengeItem(
            id = id,
            iconKey = iconKeyForChallenge(title),
            title = title,
            dayLabel = "Jour ${completedDays.coerceAtMost(totalDays)} sur $totalDays",
            percentLabel = "$pct%",
        )
    }

    private fun today(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    companion object {
        // Streak values remain fixed placeholders until the global-streak story lands.
        private const val MONTHLY_OBJECTIVE_CENTS = 200_00L
        private const val STREAK_DAYS = 5
        private const val STREAK_TOTAL = 7

        // The proposed daily challenge offered by the dashboard card.
        private const val DAILY_CHALLENGE_TITLE = "Économise le prix d'un café"
        private const val DAILY_CHALLENGE_SUBTITLE = "Mets 3 € de côté chaque jour"
        private const val DAILY_CHALLENGE_CENTS = 300L
        private const val DAILY_CHALLENGE_DAYS = 7

        /** The greeting name from the real profile; blank when it's absent or unset. */
        private fun greetingNameFrom(profile: Profile?): String =
            profile?.firstName?.trim().orEmpty()

        /** Up to two uppercase initials derived from the first name; empty when unset. */
        private fun initialsFrom(profile: Profile?): String =
            profile?.firstName?.trim().orEmpty()
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }

        private val EmptyState = DashboardUiState(
            greetingName = "",
            avatarInitials = "",
            savedThisMonthLabel = "0 €",
            monthlyDeltaLabel = null,
            monthlyObjectiveLabel = "Objectif mensuel : 200 €",
            monthlyProgress = 0f,
            streakDays = STREAK_DAYS,
            streakTotal = STREAK_TOTAL,
            goals = emptyList(),
            activeChallenges = emptyList(),
            // Stays false while loading so the card can't flash before data arrives.
            showDailyChallenge = false,
        )

        private fun iconKeyForChallenge(title: String): String = when {
            title.contains("café", ignoreCase = true) -> "coffee"
            title.contains("achat", ignoreCase = true) -> "shopping"
            else -> "gift"
        }

        private fun formatEuros(cents: Long): String {
            val euros = cents / 100
            val grouped = euros.toString()
                .reversed()
                .chunked(3)
                .joinToString(NARROW_NO_BREAK_SPACE)
                .reversed()
            return "$grouped$NO_BREAK_SPACE€"
        }
    }
}
