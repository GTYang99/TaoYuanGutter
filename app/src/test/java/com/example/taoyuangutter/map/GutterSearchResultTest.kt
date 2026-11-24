package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.GeoFeature
import com.example.taoyuangutter.api.GeoGeometry
import com.example.taoyuangutter.api.GeoProperties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GutterSearchResultTest {
    @Test
    fun skipsFeaturesWithoutSpiNumberAndKeepsNondrawableRowsCountable() {
        val features = listOf(
            feature(spiNum = null, state = 1, validGeometry = true),
            feature(spiNum = "A", state = 2, validGeometry = true),
            feature(spiNum = "B", state = null, validGeometry = false)
        )

        val rows = GutterSearchResultMapper.fromFeatures(features)

        assertEquals(listOf("A", "B"), rows.map { it.spiNum })
        assertEquals(listOf(1, 2), rows.map { it.sourceIndex })
        assertTrue(rows[0].canInspect)
        assertNull(rows[0].inspectUnavailableReason)
        assertFalse(rows[1].canInspect)
        assertEquals(GutterSearchResultMapper.INSPECT_UNAVAILABLE_REASON, rows[1].inspectUnavailableReason)
        assertEquals("狀態不明", rows[1].stateLabel)
    }

    @Test
    fun validOffscreenGeometryStaysInspectableWithoutAnExistingMapOverlay() {
        val offscreenFeature = feature(spiNum = "OFFSCREEN", state = 1, validGeometry = true)

        val row = GutterSearchResultMapper.fromFeatures(listOf(offscreenFeature)).single()

        assertTrue(row.canInspect)
        assertNull(row.inspectUnavailableReason)
    }

    @Test
    fun mapsLargeResultSetsWithoutDroppingIdentifiableRows() {
        val features = (0 until 5_000).map { index ->
            feature(spiNum = "TY-$index", state = 1, validGeometry = true)
        }

        val rows = GutterSearchResultMapper.fromFeatures(features)

        assertEquals(features.size, rows.size)
        assertEquals("TY-0", rows.first().spiNum)
        assertEquals("TY-4999", rows.last().spiNum)
    }

    private fun feature(spiNum: String?, state: Int?, validGeometry: Boolean): GeoFeature = GeoFeature(
        type = "Feature",
        geometry = GeoGeometry(
            "LineString",
            if (validGeometry) listOf(listOf(121.0, 24.9), listOf(121.1, 25.0)) else emptyList()
        ),
        properties = GeoProperties(spiNum = spiNum, groupId = "7", spiState = state)
    )
}
