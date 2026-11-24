package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.GeoFeature
import com.example.taoyuangutter.api.GeoGeometry
import com.example.taoyuangutter.api.GeoProperties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScopeFeatureViewportSelectorTest {
    private val viewport = ScopeViewportLoader.VisibleBounds(
        minLat = 24.95,
        maxLat = 25.05,
        minLng = 120.95,
        maxLng = 121.05
    )

    @Test
    fun selectsFeaturesWhoseBoundsIntersectViewportEvenWhenAllVerticesAreOutside() {
        val crossing = feature("CROSSING", listOf(listOf(120.9, 25.0), listOf(121.1, 25.0)))
        val outside = feature("OUTSIDE", listOf(listOf(121.1, 25.1), listOf(121.2, 25.2)))

        val selected = ScopeFeatureViewportSelector.select(listOf(crossing, outside), viewport)

        assertEquals(listOf("CROSSING"), selected.map { it.properties?.spiNum })
    }

    @Test
    fun returnsNoMapFeaturesWhenViewportIsUnavailable() {
        assertTrue(ScopeFeatureViewportSelector.select(listOf(feature("A", listOf(listOf(121.0, 25.0), listOf(121.1, 25.1)))), null).isEmpty())
    }

    private fun feature(spiNum: String, coordinates: List<List<Any?>>): GeoFeature = GeoFeature(
        type = "Feature",
        geometry = GeoGeometry("LineString", coordinates),
        properties = GeoProperties(spiNum = spiNum, groupId = "7", spiState = 1)
    )
}
