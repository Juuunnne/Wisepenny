package com.wisepenny.presentation.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wisepenny.domain.model.Challenge
import com.wisepenny.domain.repository.ChallengeRepository
import com.wisepenny.presentation.goal.goalEmoji
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class ChallengeViewModel(
    private val repository: ChallengeRepository,
) : ViewModel() {

    private val selectedId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val selectedChallenge: StateFlow<Challenge?> = selectedId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeById(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val uiState: StateFlow<ChallengeUiState> = selectedChallenge
        .map { challenge -> challenge?.toUiState() ?: EmptyState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EmptyState,
        )

    fun selectChallenge(id: Long) {
        selectedId.value = id
    }

    fun onValidateDay() {
        val challenge = selectedChallenge.value ?: return
        viewModelScope.launch {
            repository.completeToday(challenge.id, today())
        }
    }

    fun onSkipDay() {
        // Skipping has no penalty; only the date is saved, so the question
        // doesn't come back until tomorrow.
        val challenge = selectedChallenge.value ?: return
        viewModelScope.launch {
            repository.skipToday(challenge.id, today())
        }
    }

    private fun today(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    private fun Challenge.toUiState(): ChallengeUiState {
        val euros = dailyAmountCents / 100
        return ChallengeUiState(
            title = title,
            subtitle = subtitle,
            totalSavings = "${completedDays * euros} €",
            xpGained = "+${completedDays * 5} XP",
            completedDays = completedDays,
            currentDay = (completedDays + 1).coerceAtMost(totalDays),
            totalDays = totalDays,
            todayEmoji = goalEmoji(iconKeyForChallenge(title)),
            todayQuestion = "As-tu respecté ton défi aujourd'hui ?",
            todayActionLabel = "Oui, $euros € épargnés",
            hasAnsweredToday = !canAnswer(today()),
            history = DayLabels.take(completedDays).map { HistoryDay(it, "+$euros €") },
        )
    }

    companion object {
        private val DayLabels = listOf(
            "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche",
        )

        private val EmptyState = ChallengeUiState(
            title = "Aucun défi en cours",
            subtitle = "",
            totalSavings = "0 €",
            xpGained = "0 XP",
            completedDays = 0,
            currentDay = 0,
            totalDays = 1,
            todayEmoji = "🎁",
            todayQuestion = "",
            todayActionLabel = "",
            hasAnsweredToday = true,
            history = emptyList(),
        )

        private fun iconKeyForChallenge(title: String): String = when {
            title.contains("café", ignoreCase = true) -> "coffee"
            title.contains("achat", ignoreCase = true) -> "shopping"
            else -> "gift"
        }
    }
}
