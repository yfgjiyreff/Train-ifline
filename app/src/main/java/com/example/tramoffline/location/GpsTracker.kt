package com.example.tramoffline.location

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper

class GpsTracker(
    context: Context,
    private val onLocation: (Location) -> Unit
) : LocationListener {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var running = false

    fun isGpsEnabled(): Boolean = runCatching {
        manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }.getOrDefault(false)

    @Suppress("MissingPermission")
    fun start() {
        if (running) return
        try {
            manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let(onLocation)
            manager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                2_000L,
                3f,
                this,
                Looper.getMainLooper()
            )
            running = true
        } catch (_: SecurityException) {
            running = false
        } catch (_: IllegalArgumentException) {
            running = false
        }
    }

    fun stop() {
        if (!running) return
        runCatching { manager.removeUpdates(this) }
        running = false
    }

    override fun onLocationChanged(location: Location) = onLocation(location)
    @Deprecated("Deprecated by Android; required by LocationListener on older API levels")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    override fun onProviderEnabled(provider: String) = Unit
    override fun onProviderDisabled(provider: String) = Unit
}
