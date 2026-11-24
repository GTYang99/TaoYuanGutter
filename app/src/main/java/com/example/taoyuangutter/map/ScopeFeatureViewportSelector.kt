package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.GeoFeature

/** Geometry helpers shared by map rendering and result Inspect availability. */
internal object ScopeFeatureGeometry {
    data class Coordinate(val lng: Double, val lat: Double)

    data class Bounds(
        val minLat: Double,
        val maxLat: Double,
        val minLng: Double,
        val maxLng: Double
    ) {
        fun intersects(other: ScopeViewportLoader.VisibleBounds): Boolean =
            maxLat >= other.minLat && minLat <= other.maxLat &&
                maxLng >= other.minLng && minLng <= other.maxLng
    }

    fun isDrawable(feature: GeoFeature): Boolean =
        feature.properties?.spiState in DRAWABLE_STATES && parsedCoordinates(feature) != null

    fun bounds(feature: GeoFeature): Bounds? {
        val coordinates = parsedCoordinates(feature) ?: return null
        return Bounds(
            minLat = coordinates.minOf { it.lat },
            maxLat = coordinates.maxOf { it.lat },
            minLng = coordinates.minOf { it.lng },
            maxLng = coordinates.maxOf { it.lng }
        )
    }

    fun parsedCoordinates(feature: GeoFeature): List<Coordinate>? {
        val raw = feature.geometry?.coordinates ?: return null
        val parsed = raw.mapNotNull(::parseCoordinate)
        if (feature.properties?.isCurve == 1 && raw.size == 3 && parsed.size != 3) return null
        return parsed.takeIf { it.size >= 2 }
    }

    private fun parseCoordinate(pair: List<Any?>?): Coordinate? {
        if (pair == null || pair.size < 2) return null
        val lng = pair[0].asDoubleOrNull() ?: return null
        val lat = pair[1].asDoubleOrNull() ?: return null
        if (!lng.isFinite() || !lat.isFinite()) return null
        return Coordinate(lng = lng, lat = lat)
    }

    private fun Any?.asDoubleOrNull(): Double? = when (this) {
        is Number -> toDouble()
        is String -> trim().replace("\u3000", "").replace(",", "").toDoubleOrNull()
        else -> null
    }

    private val DRAWABLE_STATES = setOf(1, 2, 3, 4)
}

/** Keeps API result rows intact while drawing only geometries near the current map viewport. */
internal object ScopeFeatureViewportSelector {
    fun select(
        features: List<GeoFeature>,
        visibleBounds: ScopeViewportLoader.VisibleBounds?
    ): List<GeoFeature> {
        if (visibleBounds == null) return emptyList()
        return features.filter { feature ->
            ScopeFeatureGeometry.bounds(feature)?.intersects(visibleBounds) == true
        }
    }
}
