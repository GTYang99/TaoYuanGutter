package com.example.taoyuangutter.api

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScopeSearchFiltersTest {
    @Test
    fun serializesOnlySelectedValuesWithZeroBasedIndexes() {
        val filters = ScopeSearchFilters(
            spiNum = "  TY-001  ",
            xyNum = "",
            spiStates = listOf("2", "4"),
            spiTypes = listOf("1"),
            townCodes = listOf("3201", "3202"),
            urbanPlanningCodes = listOf("AI"),
            materialTypes = listOf("3", "1"),
            isSilt = "0",
            brokenLevels = listOf("0", "2"),
            isHanging = "1"
        )

        assertEquals(
            linkedMapOf(
                "filters[SPI_NUM]" to "TY-001",
                "filters[SPI_STATE][0]" to "2",
                "filters[SPI_STATE][1]" to "4",
                "filters[SPI_TYP][0]" to "1",
                "filters[town_code][0]" to "3201",
                "filters[town_code][1]" to "3202",
                "filters[urban_planning_code][0]" to "AI",
                "filters[MAT_TYP][0]" to "3",
                "filters[MAT_TYP][1]" to "1",
                "filters[IS_SILT][0]" to "0",
                "filters[IS_BROKEN][0]" to "0",
                "filters[IS_BROKEN][1]" to "2",
                "filters[IS_HANGING][0]" to "1"
            ),
            filters.toQueryMap()
        )
        assertFalse(filters.toQueryMap().containsKey("filters[XY_NUM]"))
    }

    @Test
    fun dateBoundsConvertTaiwanDatesToUtcAndIncludeTheWholeEndDay() {
        val filters = ScopeSearchFilters(
            startDate = LocalDate.of(2026, 11, 24),
            endDate = LocalDate.of(2026, 11, 25)
        )

        assertEquals("2026-11-23T16:00:00Z", filters.toQueryMap()["date[start_date]"])
        assertEquals("2026-11-25T15:59:59Z", filters.toQueryMap()["date[end_date]"])
    }

    @Test
    fun acceptsEitherDateEndpointAlone() {
        val startOnly = ScopeSearchFilters(startDate = LocalDate.of(2026, 1, 2)).toQueryMap()
        val endOnly = ScopeSearchFilters(endDate = LocalDate.of(2026, 1, 2)).toQueryMap()

        assertEquals(setOf("date[start_date]"), startOnly.keys)
        assertEquals(setOf("date[end_date]"), endOnly.keys)
    }

    @Test
    fun reversedDatesNormalizeInTheUiModelAndQuery() {
        val filters = ScopeSearchFilters(
            startDate = LocalDate.of(2026, 5, 18),
            endDate = LocalDate.of(2026, 5, 12)
        ).normalized()

        assertEquals(LocalDate.of(2026, 5, 12), filters.startDate)
        assertEquals(LocalDate.of(2026, 5, 18), filters.endDate)
        assertTrue(filters.hasAnyFilters())
    }

    @Test
    fun emptySelectionsAreOmitted() {
        assertTrue(ScopeSearchFilters.EMPTY.toQueryMap().isEmpty())
        assertFalse(ScopeSearchFilters.EMPTY.hasAnyFilters())
    }
}
