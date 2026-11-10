package com.example.trackme.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.trackme.presentation.detail.RunDetailRoute
import com.example.trackme.presentation.history.HistoryRoute
import com.example.trackme.presentation.map.MapRoute

@Composable
fun TrackMeNavDisplay() {
    val backStack = rememberNavBackStack(MapKey)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<MapKey> {
                MapRoute(
                    onNavigateToHistory = { backStack.add(HistoryKey) }
                )
            }

            entry<HistoryKey> {
                HistoryRoute(
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateToDetail = { runId -> backStack.add(RunDetailKey(runId)) }
                )
            }

            entry<RunDetailKey> { key ->
                RunDetailRoute(
                    runId = key.runId,
                    onNavigateBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}