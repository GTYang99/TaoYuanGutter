package com.example.taoyuangutter.map

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class GutterSearchDateLabelFormatterTest {
    @Test
    fun formatsTheSelectedCivilDateAsStableGregorianYearMonthDay() {
        assertEquals(
            "2026/11/24",
            GutterSearchDateLabelFormatter.format(LocalDate.of(2026, 11, 24))
        )
    }
}
