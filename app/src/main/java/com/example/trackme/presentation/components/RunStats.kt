package com.example.trackme.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.trackme.presentation.util.formatDistance
import com.example.trackme.presentation.util.formatDuration
import com.example.trackme.presentation.util.formatSpeed

@Composable
fun RunStatsRow(
    distanceMeters: Double,
    durationMillis: Long,
    averageSpeedKmh: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(label = "Məsafə", value = formatDistance(distanceMeters))
        StatItem(label = "Vaxt", value = formatDuration(durationMillis))
        StatItem(label = "Orta sürət", value = formatSpeed(averageSpeedKmh))
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}