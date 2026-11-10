package com.example.trackme.presentation.map

import com.example.trackme.domain.model.LocationPoint
import com.google.android.gms.maps.model.LatLng

fun LocationPoint.toLatLng(): LatLng = LatLng(latitude, longitude)
