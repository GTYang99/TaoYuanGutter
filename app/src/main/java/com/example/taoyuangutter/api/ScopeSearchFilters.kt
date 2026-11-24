package com.example.taoyuangutter.api

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The user-selected filters for `/api/v1/map/scopeSearch`.
 *
 * Multi-select values are kept in display order so their indexed query parameters
 * remain deterministic. Dates are calendar dates in Taiwan local time.
 */
data class ScopeSearchFilters(
    val spiNum: String = "",
    val xyNum: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val spiStates: List<String> = emptyList(),
    val spiTypes: List<String> = emptyList(),
    val townCodes: List<String> = emptyList(),
    val urbanPlanningCodes: List<String> = emptyList(),
    val materialTypes: List<String> = emptyList(),
    val isSilt: String? = null,
    val brokenLevels: List<String> = emptyList(),
    val isHanging: String? = null
) {
    fun normalized(): ScopeSearchFilters = if (
        startDate != null && endDate != null && startDate.isAfter(endDate)
    ) {
        copy(startDate = endDate, endDate = startDate)
    } else {
        this
    }

    fun hasAnyFilters(): Boolean = toQueryMap().isNotEmpty()

    fun toQueryMap(): Map<String, String> {
        val normalized = normalized()
        val query = linkedMapOf<String, String>()
        normalized.spiNum.trim().takeIf(String::isNotEmpty)?.let {
            query["filters[SPI_NUM]"] = it
        }
        normalized.xyNum.trim().takeIf(String::isNotEmpty)?.let {
            query["filters[XY_NUM]"] = it
        }
        normalized.startDate?.let {
            query["date[start_date]"] = taiwanStartOfDayUtc(it)
        }
        normalized.endDate?.let {
            query["date[end_date]"] = taiwanEndOfDayUtc(it)
        }
        appendIndexed(query, "SPI_STATE", normalized.spiStates)
        appendIndexed(query, "SPI_TYP", normalized.spiTypes)
        appendIndexed(query, "town_code", normalized.townCodes)
        appendIndexed(query, "urban_planning_code", normalized.urbanPlanningCodes)
        appendIndexed(query, "MAT_TYP", normalized.materialTypes)
        normalized.isSilt?.let { query["filters[IS_SILT][0]"] = it }
        appendIndexed(query, "IS_BROKEN", normalized.brokenLevels)
        normalized.isHanging?.let { query["filters[IS_HANGING][0]"] = it }
        return query
    }

    companion object {
        private val TAIWAN_ZONE = ZoneId.of("Asia/Taipei")
        private val UTC_FORMATTER = DateTimeFormatter.ISO_INSTANT

        val EMPTY = ScopeSearchFilters()

        private fun appendIndexed(
            query: MutableMap<String, String>,
            key: String,
            values: List<String>
        ) {
            values.asSequence()
                .map(String::trim)
                .filter(String::isNotEmpty)
                .distinct()
                .forEachIndexed { index, value ->
                    query["filters[$key][$index]"] = value
                }
        }

        private fun taiwanStartOfDayUtc(date: LocalDate): String =
            UTC_FORMATTER.format(date.atStartOfDay(TAIWAN_ZONE).toInstant())

        private fun taiwanEndOfDayUtc(date: LocalDate): String =
            UTC_FORMATTER.format(
                date.plusDays(1).atStartOfDay(TAIWAN_ZONE).minusSeconds(1).toInstant()
            )
    }
}
