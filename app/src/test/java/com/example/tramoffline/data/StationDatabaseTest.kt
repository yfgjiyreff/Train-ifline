package com.example.tramoffline.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StationDatabaseTest {
    @Test
    fun includesAllPublishedTramStopsAcrossFourLines() {
        assertEquals(36, StationDatabase.line("T1")?.stations?.size)
        assertEquals(33, StationDatabase.line("T2")?.stations?.size)
        assertEquals(20, StationDatabase.line("T3")?.stations?.size)
        assertEquals(19, StationDatabase.line("T4")?.stations?.size)
        assertEquals(108, StationDatabase.allStations.size)
    }

    @Test
    fun coordinatesAreValidAndNeverPartiallyPresent() {
        StationDatabase.allStations.forEach { station ->
            assertEquals(station.latitude != null, station.longitude != null)
            station.latitude?.let { assertTrue(it in -90.0..90.0) }
            station.longitude?.let { assertTrue(it in -180.0..180.0) }
        }
        assertEquals(43, StationDatabase.geoLocatedStations.size)
    }
}
