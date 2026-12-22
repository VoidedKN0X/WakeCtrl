package com.vknxworks.wakectrl.wake

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LogExportTest {
    @Test
    fun headerThenLinesOldestFirst() {
        val text = LogExport.text(listOf("1 Jan 10:00:00  On (app)", "1 Jan 10:05:00  Off\n(timer)"), "0.16.0", "16")
        assertEquals(
            "WakeCtrl 0.16.0 activity log\nAndroid 16, 2 lines\n\n1 Jan 10:00:00  On (app)\n1 Jan 10:05:00  Off (timer)\n",
            text,
        )
        assertEquals("Android 16, 1 line", LogExport.text(listOf("x"), "1", "16").lines()[1])
    }

    @Test
    fun fileName() = assertEquals("WakeCtrl-log-2026-01-05.txt", LogExport.fileName(LocalDate.of(2026, 1, 5)))
}

class CountdownTickTest {
    @Test
    fun ticksOnTheSecond() {
        assertEquals(501, CountdownTick.untilNextSecond(59_500))
        assertEquals(1001, CountdownTick.untilNextSecond(60_000))
        assertEquals(2, CountdownTick.untilNextSecond(1))
        // After the wait the shown seconds have changed.
        for (left in listOf(59_500L, 60_000L, 1_234L, 999L)) {
            assert((left - CountdownTick.untilNextSecond(left)) / 1000 < left / 1000 || left < 1000) { left }
        }
    }
}
