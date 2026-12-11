package com.wisepenny.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.wisepenny.presentation.challenge.ChallengeDetailScreen
import com.wisepenny.presentation.challenge.ChallengeViewModel
import com.wisepenny.presentation.dashboard.DashboardScreen
import com.wisepenny.presentation.dashboard.DashboardViewModel
import com.wisepenny.presentation.goal.GoalDetailScreen
import com.wisepenny.presentation.goal.GoalListScreen
import com.wisepenny.presentation.goal.GoalViewModel
import com.wisepenny.presentation.goal.LinkChallengeScreen
import com.wisepenny.presentation.goal.LinkChallengeViewModel
import com.wisepenny.presentation.learning.LearningListScreen
import com.wisepenny.presentation.learning.LearningViewModel
import com.wisepenny.presentation.learning.ModuleReaderScreen
import com.wisepenny.presentation.profile.ProfileScreen
import com.wisepenny.presentation.profile.ProfileViewModel
import com.wisepenny.presentation.theme.Motion
import com.wisepenny.presentation.theme.WisepennyColors
import com.wisepenny.presentation.theme.reduceMotionEnabled
import org.koin.compose.viewmodel.koinViewModel

/**
 * The app's real navigation graph: a 4-tab bottom bar over the tab destinations,
 * with detail screens (goal, challenge) layered full-screen above. Replaces the
 * temporary in-memory router that hosted the screens before Step 6.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBar = TAB_ROUTES.any { route ->
        currentDestination?.hierarchy?.any { it.hasRoute(route::class) } == true
    }

    // Detail screens used to inherit Navigation's default horizontal slide, which
    // ignores "Supprimer les animations" / "Réduire les animations". Both platforms
    // ask for a crossfade in that case, so the push is stated here instead of
    // inherited, and swapped for a fade when the user has asked for less motion.
    val reduceMotion = reduceMotionEnabled()
    val spec = tween<Float>(durationMillis = Motion.baseMillis, easing = Motion.defaultEasing)
    val slideSpec = tween<IntOffset>(durationMillis = Motion.baseMillis, easing = Motion.defaultEasing)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WisepennyColors.BackgroundPrimary),
    ) {
        NavHost(
            navController = navController,
            startDestination = Accueil,
            modifier = Modifier.weight(1f),
            enterTransition = {
                if (reduceMotion) fadeIn(spec)
                else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, slideSpec)
            },
            exitTransition = {
                if (reduceMotion) fadeOut(spec)
                else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, slideSpec)
            },
            popEnterTransition = {
                if (reduceMotion) fadeIn(spec)
                else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, slideSpec)
            },
            popExitTransition = {
                if (reduceMotion) fadeOut(spec)
                else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, slideSpec)
            },
        ) {
            composable<Accueil>(
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
            ) {
                val viewModel = koinViewModel<DashboardViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    state = state,
                    onGoalClick = { navController.navigate(GoalDetailRoute(it)) },
                    onChallengeClick = { navController.navigate(ChallengeDetailRoute(it)) },
                    onAcceptChallenge = viewModel::onAcceptDailyChallenge,
                )
            }

            composable<Apprendre>(
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
            ) {
                val viewModel = koinViewModel<LearningViewModel>()
                val state by viewModel.listState.collectAsStateWithLifecycle()
                LearningListScreen(
                    state = state,
                    onModuleClick = { navController.navigate(ModuleReaderRoute(it)) },
                )
            }

            composable<Objectifs>(
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
            ) {
                val viewModel = koinViewModel<GoalViewModel>()
                val state by viewModel.listState.collectAsStateWithLifecycle()
                GoalListScreen(
                    state = state,
                    onGoalClick = { navController.navigate(GoalDetailRoute(it)) },
                    onAddGoal = { /* TODO: a create-goal form lands in a later step */ },
                )
            }

            composable<Profil>(
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
            ) {
                val viewModel = koinViewModel<ProfileViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                ProfileScreen(
                    state = state,
                    onCurrencyChange = viewModel::onCurrencyChange,
                    onNotificationsToggle = viewModel::onNotificationsToggle,
                    onResetData = viewModel::onResetData,
                )
            }

            composable<GoalDetailRoute> { entry ->
                val goalId = entry.toRoute<GoalDetailRoute>().goalId
                val viewModel = koinViewModel<GoalViewModel>()
                LaunchedEffect(goalId) { viewModel.selectGoal(goalId) }
                val detail by viewModel.detailState.collectAsStateWithLifecycle()
                detail?.let { state ->
                    GoalDetailScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onAddLinkedChallenge = { navController.navigate(LinkChallengeRoute(goalId)) },
                        onAddManual = viewModel::onAddManual,
                        onSetAutoSave = viewModel::onSetAutoSave,
                        onChallengeClick = { navController.navigate(ChallengeDetailRoute(it)) },
                    )
                }
            }

            composable<LinkChallengeRoute> { entry ->
                val goalId = entry.toRoute<LinkChallengeRoute>().goalId
                val viewModel = koinViewModel<LinkChallengeViewModel>()
                LaunchedEffect(goalId) { viewModel.selectGoal(goalId) }
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LinkChallengeScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onLinkChallenge = { challengeId ->
                        viewModel.onLinkChallenge(challengeId)
                        navController.popBackStack()
                    },
                )
            }

            composable<ChallengeDetailRoute> { entry ->
                val challengeId = entry.toRoute<ChallengeDetailRoute>().challengeId
                val viewModel = koinViewModel<ChallengeViewModel>()
                LaunchedEffect(challengeId) { viewModel.selectChallenge(challengeId) }
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                ChallengeDetailScreen(
                    state = state,
                    onValidateDay = viewModel::onValidateDay,
                    onSkipDay = viewModel::onSkipDay,
                    onBack = { navController.popBackStack() },
                )
            }

            composable<ModuleReaderRoute> { entry ->
                val moduleId = entry.toRoute<ModuleReaderRoute>().moduleId
                val viewModel = koinViewModel<LearningViewModel>()
                LaunchedEffect(moduleId) { viewModel.selectModule(moduleId) }
                val state by viewModel.readerState.collectAsStateWithLifecycle()
                state?.let {
                    ModuleReaderScreen(
                        uiState = it,
                        onAdvance = { pageIndex -> viewModel.onAdvance(moduleId, pageIndex) },
                        onClose = { navController.popBackStack() },
                    )
                }
            }
        }

        // On iOS the leading-edge back swipe is always active and would otherwise
        // pop the current tab off the stack (feeling like "swipe to change tab").
        // While a top-level tab is showing, swallow it so tabs are tap-only.
        // Registered after NavHost so it takes priority over Navigation's own back
        // handling. On Android swallowTabBackGesture is false, so this stays off and
        // the system back gesture keeps working as before.
        BackHandler(enabled = swallowTabBackGesture && showBar) {
            // Intentionally do nothing: consume the gesture without navigating.
        }

        if (showBar) {
            WisepennyBottomBar(navController)
        }
    }
}
