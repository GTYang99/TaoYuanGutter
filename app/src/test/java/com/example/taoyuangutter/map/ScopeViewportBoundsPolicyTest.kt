package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.ScopeSearchFilters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScopeViewportBoundsPolicyTest {
    private val visibleBounds = ScopeViewportLoader.VisibleBounds(
        minLat = 24.9,
        maxLat = 25.1,
        minLng = 120.9,
        maxLng = 121.2
    )

    @Test
    fun activeFiltersOmitVisibleBounds() {
        val filters = ScopeSearchFilters(
            spiNum = "TY-001",
            townCodes = listOf("3201")
        )

        assertNull(ScopeViewportLoader.boundsForQuery(filters, visibleBounds))
        assertNull(ScopeViewportLoader.boundsForQuery(filters, null))
    }

    @Test
    fun unfilteredViewportQueryRetainsVisibleBounds() {
        assertEquals(
            visibleBounds,
            ScopeViewportLoader.boundsForQuery(ScopeSearchFilters.EMPTY, visibleBounds)
        )
        assertNull(ScopeViewportLoader.boundsForQuery(ScopeSearchFilters.EMPTY, null))
    }
}
