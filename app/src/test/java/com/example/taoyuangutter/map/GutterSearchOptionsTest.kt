package com.example.taoyuangutter.map

import org.junit.Assert.assertEquals
import org.junit.Test

class GutterSearchOptionsTest {
    @Test
    fun optionCodesKeepReviewedSourceOrder() {
        assertEquals(listOf("1", "2", "3", "4"), GutterSearchOptions.states.map { it.code })
        assertEquals(listOf("1", "2", "3", "4"), GutterSearchOptions.types.map { it.code })
        assertEquals(
            listOf("3201", "3202", "3203", "3204", "3205", "3206", "3207", "3208", "3209", "3210", "3211", "3212", "3213"),
            GutterSearchOptions.districts.map { it.code }
        )
        assertEquals(
            listOf(
                "AI", "AJ", "AA", "AB", "AK", "AL", "AW", "AR", "AS", "AQ", "AX", "AH", "AY", "AM", "AT", "AO", "BA",
                "BB", "BC", "AU", "AZ", "AN", "AC", "AV", "AD", "BD", "AP", "BE", "BF", "BG", "AE", "AF", "AG", "ZZ"
            ),
            GutterSearchOptions.urbanPlanningAreas.map { it.code }
        )
        assertEquals(listOf("1", "2", "3"), GutterSearchOptions.materials.map { it.code })
        assertEquals(listOf("0", "1", "2"), GutterSearchOptions.silt.map { it.code })
        assertEquals(listOf("無", "輕度", "嚴重"), GutterSearchOptions.silt.map { it.label })
        assertEquals(listOf("0", "1"), GutterSearchOptions.isBroken.map { it.code })
        assertEquals(listOf("否", "是"), GutterSearchOptions.isBroken.map { it.label })
        assertEquals(listOf("0", "1"), GutterSearchOptions.hanging.map { it.code })
    }

    @Test
    fun selectedSummaryShowsTwoLabelsAndOverflowCount() {
        assertEquals(
            "已完成、待修正 +1",
            GutterSearchOptions.summary(listOf("1", "2", "3"), GutterSearchOptions.states)
        )
    }

    @Test
    fun districtMappingUsesReviewedOrderAndDropsUnknownValues() {
        assertEquals(
            listOf("3202", "3205"),
            GutterSearchOptions.districtCodesForNames(setOf("蘆竹區", "未知區", "中壢區"))
        )
        assertEquals(
            linkedSetOf("中壢區", "蘆竹區"),
            GutterSearchOptions.districtNamesForCodes(listOf("3205", "bad", "3202"))
        )
    }
}
