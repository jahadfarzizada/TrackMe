package com.example.trackme.presentation.detail

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trackme.domain.model.Run
import com.example.trackme.presentation.components.RouteOverlay
import com.example.trackme.presentation.components.RunStatsRow
import com.example.trackme.presentation.map.toLatLng
import com.example.trackme.presentation.util.formatDate
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun RunDetailRoute(
    runId: Long,
    onNavigateBack: () -> Unit,
    viewModel: RunDetailViewModel = hiltViewModel<RunDetailViewModel, RunDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(runId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RunDetailEffect.NavigateBack -> currentOnNavigateBack()
                is RunDetailEffect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    RunDetailScreen(state = state, onIntent = viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunDetailScreen(
    state: RunDetailState,
    onIntent: (RunDetailIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.run?.let { formatDate(it.startedAt) } ?: "Marşrut") },
                navigationIcon = {
                    IconButton(onClick = { onIntent(RunDetailIntent.BackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (state.run != null) {
                        IconButton(onClick = { onIntent(RunDetailIntent.DeleteClicked) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Sil")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                state.run == null -> Text(
                    text = "Marşrut tapılmadı",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> RunDetailContent(run = state.run)
            }
        }
    }
}

@Composable
private fun RunDetailContent(run: Run) {
    val routeLatLngs = remember(run.points) { run.points.map { it.toLatLng() } }
    val cameraState = rememberCameraPositionState()
    var isMapLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isMapLoaded, routeLatLngs) {
        if (isMapLoaded && routeLatLngs.size >= 2) {
            val bounds = LatLngBounds.builder().apply {
                routeLatLngs.forEach { include(it) }
            }.build()
            cameraState.move(CameraUpdateFactory.newLatLngBounds(bounds, 120))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            uiSettings = MapUiSettings(zoomControlsEnabled = false),
            contentPadding = PaddingValues(bottom = 140.dp),
            onMapLoaded = { isMapLoaded = true }
        ) {
            RouteOverlay(points = routeLatLngs, showFinishMarker = true)
        }

        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            RunStatsRow(
                distanceMeters = run.distanceMeters,
                durationMillis = run.durationMillis,
                averageSpeedKmh = run.averageSpeedKmh,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}