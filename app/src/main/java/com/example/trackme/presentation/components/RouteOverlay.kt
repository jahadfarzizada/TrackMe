package com.example.trackme.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberUpdatedMarkerState

@Composable
@GoogleMapComposable
fun RouteOverlay(
    points: List<LatLng>,
    showFinishMarker: Boolean,
    color: Color = MaterialTheme.colorScheme.primary
) {
    if (points.size >= 2) {
        Polyline(
            points = points,
            color = color,
            width = 14f,
            jointType = JointType.ROUND,
            startCap = RoundCap(),
            endCap = RoundCap()
        )
    }

    points.firstOrNull()?.let { start ->
        Marker(
            state = rememberUpdatedMarkerState(position = start),
            title = "Start",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
        )
    }

    if (showFinishMarker && points.size >= 2) {
        Marker(
            state = rememberUpdatedMarkerState(position = points.last()),
            title = "Finish",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
        )
    }
}