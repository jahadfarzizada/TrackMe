package com.example.trackme.presentation.map

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trackme.core.permission.LocationPermission
import com.example.trackme.core.permission.hasFineLocationPermission
import com.example.trackme.presentation.components.RouteOverlay
import com.example.trackme.presentation.components.TrackingPanel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapRoute(
    onNavigateToHistory: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnNavigateToHistory by rememberUpdatedState(onNavigateToHistory)

    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(40.4093, 49.8671), 13f)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        viewModel.onIntent(MapIntent.PermissionResult(granted))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MapEffect.RequestLocationPermission ->
                    permissionLauncher.launch(LocationPermission.PERMISSIONS)

                is MapEffect.MoveCamera ->
                    cameraState.animate(
                        CameraUpdateFactory.newLatLngZoom(effect.point.toLatLng(), 16f)
                    )

                is MapEffect.ShowWholeRoute -> {
                    val bounds = LatLngBounds.builder().apply {
                        effect.points.forEach { include(it.toLatLng()) }
                    }.build()
                    cameraState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 150))
                }

                is MapEffect.ShowError ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()

                is MapEffect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()

                MapEffect.NavigateToHistory -> currentOnNavigateToHistory()
            }
        }
    }
    val lastPoint = state.pathPoints.lastOrNull()
    LaunchedEffect(lastPoint, state.isTracking) {
        if (state.isTracking && lastPoint != null) {
            cameraState.animate(CameraUpdateFactory.newLatLng(lastPoint.toLatLng()))
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.onIntent(MapIntent.PermissionChecked(context.hasFineLocationPermission()))
        onPauseOrDispose { }
    }

    MapScreen(
        state = state,
        cameraState = cameraState,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun MapScreen(
    state: MapState,
    cameraState: CameraPositionState,
    onIntent: (MapIntent) -> Unit
) {
    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val routeLatLngs = remember(state.pathPoints) {
        state.pathPoints.map { it.toLatLng() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            properties = MapProperties(isMyLocationEnabled = state.hasLocationPermission),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = state.hasLocationPermission,
                zoomControlsEnabled = false
            ),
            contentPadding = PaddingValues(
                top = safeInsets.calculateTopPadding(),
                bottom = safeInsets.calculateBottomPadding() + 180.dp
            ),
        ) {
            RouteOverlay(
                points = routeLatLngs,
                showFinishMarker = state.hasFinishedRoute
            )
        }

        SmallFloatingActionButton(
            onClick = { onIntent(MapIntent.HistoryClicked) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                contentDescription = "Tarixçə"
            )
        }

        if (state.hasLocationPermission) {
            TrackingPanel(
                state = state,
                onStart = { onIntent(MapIntent.StartTracking) },
                onStop = { onIntent(MapIntent.StopTracking) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        } else {
            PermissionCard(
                onRequestPermission = { onIntent(MapIntent.RequestPermissionClicked) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun PermissionCard(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Mövqe icazəsi lazımdır",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Marşrutu izləmək üçün dəqiq mövqe icazəsi verin.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onRequestPermission,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("İcazə ver")
            }
        }
    }
}