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
            feature(spiNum = null, state = 1),
            feature(spiNum = "A", state = 2),
            feature(spiNum = "B", state = null)
        )

        val rows = GutterSearchResultMapper.fromFeatures(features) { it == "A" }

        assertEquals(listOf("A", "B"), rows.map { it.spiNum })
        assertEquals(listOf(1, 2), rows.map { it.sourceIndex })
        assertTrue(rows[0].canInspect)
        assertNull(rows[0].inspectUnavailableReason)
        assertFalse(rows[1].canInspect)
        assertEquals(GutterSearchResultMapper.INSPECT_UNAVAILABLE_REASON, rows[1].inspectUnavailableReason)
        assertEquals("狀態不明", rows[1].stateLabel)
    }

    private fun feature(spiNum: String?, state: Int?): GeoFeature = GeoFeature(
        type = "Feature",
        geometry = GeoGeometry("LineString", emptyList()),
        properties = GeoProperties(spiNum = spiNum, groupId = "7", spiState = state)
    )
}
