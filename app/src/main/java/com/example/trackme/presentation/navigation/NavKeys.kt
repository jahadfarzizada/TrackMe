package com.example.trackme.presentation.navigation

import androidx.navigation3.runtime.NavKey

@kotlinx.serialization.Serializable
data object MapKey : NavKey

@kotlinx.serialization.Serializable
data object HistoryKey : NavKey

@kotlinx.serialization.Serializable
data class RunDetailKey(val runId: Long) : NavKey