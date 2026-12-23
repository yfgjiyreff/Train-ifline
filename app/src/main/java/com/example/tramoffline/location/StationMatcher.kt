package com.example.tramoffline.location

import android.location.Location
import com.example.tramoffline.data.StationDatabase
import com.example.tramoffline.data.TramLine
import com.example.tramoffline.data.TramStation
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Direction can be inferred from GPS course while moving, or chosen manually by the rider. */
enum class DirectionMode { AUTO, TO_END, TO_START }

data class StationMatch(
    val station: TramStation,
    val line: TramLine,
    val distanceMeters: Double,
    val accuracyMeters: Float,
    val nextStation: TramStation?,
    val directionLabel: String?,
    val destinationName: String
)

object StationMatcher {
    /**
     * This matcher deliberately uses only stations with published coordinates.
     * It does not invent positions for the remaining stops.
     */
    fun match(
        location: Location,
        lineFilter: String?,
        directionMode: DirectionMode,
        maxDistanceMeters: Double = 550.0
    ): StationMatch? {
        if (location.accuracy > 100f) return null

        val candidates = StationDatabase.geoLocatedStations
            .filter { lineFilter == null || it.line == lineFilter }
        val nearest = candidates.minByOrNull {
            distanceMeters(location.latitude, location.longitude, it.latitude!!, it.longitude!!)
        } ?: return null

        val distance = distanceMeters(
            location.latitude, location.longitude,
            nearest.latitude!!, nearest.longitude!!
        )
        if (distance > maxDistanceMeters) return null

        val line = StationDatabase.line(nearest.line) ?: return null
        val movementDirection = when (directionMode) {
            DirectionMode.TO_END -> 1
            DirectionMode.TO_START -> -1
            DirectionMode.AUTO -> inferDirection(location, line, nearest)
        }
        val next = movementDirection?.let { direction ->
            line.stations.getOrNull(nearest.order + direction)
        }
        val destination = if (movementDirection == -1) line.startName else line.endName
        val directionText = when (movementDirection) {
            1 -> "نحو ${line.endName}"
            -1 -> "نحو ${line.startName}"
            else -> null
        }
        return StationMatch(
            station = nearest,
            line = line,
            distanceMeters = distance,
            accuracyMeters = location.accuracy,
            nextStation = next,
            directionLabel = directionText,
            destinationName = destination
        )
    }

    private fun inferDirection(location: Location, line: TramLine, station: TramStation): Int? {
        if (!location.hasBearing() || location.speed < 1.8f) return null
        val before = line.stations.asSequence()
            .filter { it.order < station.order && it.hasCoordinates }
            .maxByOrNull { it.order }
        val after = line.stations.asSequence()
            .filter { it.order > station.order && it.hasCoordinates }
            .minByOrNull { it.order }
        val toBefore = before?.let { bearing(station.latitude!!, station.longitude!!, it.latitude!!, it.longitude!!) }
        val toAfter = after?.let { bearing(station.latitude!!, station.longitude!!, it.latitude!!, it.longitude!!) }
        if (toBefore == null && toAfter == null) return null
        if (toBefore == null) return 1
        if (toAfter == null) return -1
        return if (angleDifference(location.bearing, toAfter) <= angleDifference(location.bearing, toBefore)) 1 else -1
    }

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * earthRadius * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun bearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val p1 = Math.toRadians(lat1)
        val p2 = Math.toRadians(lat2)
        val deltaLon = Math.toRadians(lon2 - lon1)
        val y = sin(deltaLon) * cos(p2)
        val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(deltaLon)
        return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
    }

    private fun angleDifference(a: Float, b: Float): Float {
        val delta = abs((a - b) % 360f)
        return if (delta > 180f) 360f - delta else delta
    }
}
