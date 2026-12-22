package com.vknxworks.wakectrl.wake

import java.time.LocalDate

/** The activity log as a text file: for keeping, or for showing someone why the screen did or didn't stay on. */
object LogExport {
    fun fileName(day: LocalDate): String = "WakeCtrl-log-$day.txt"

    /**
     * Oldest line first, as it happened, under two header lines with the app's and Android's version (what a
     * bug report needs). Nothing else about the phone is added.
     */
    fun text(lines: List<String>, appVersion: String, androidVersion: String): String = buildString {
        append("WakeCtrl ").append(appVersion).append(" activity log\n")
        append("Android ").append(androidVersion).append(", ").append(lines.size).append(if (lines.size == 1) " line\n" else " lines\n")
        append('\n')
        lines.forEach { append(it.replace('\n', ' ')).append('\n') }
    }
}

/** When the timer's countdown has to be drawn again. */
object CountdownTick {
    /**
     * With [leftMs] on the timer, the wait until the shown seconds change: the next whole second, plus one
     * millisecond so the new second has certainly begun. Never less than 1 ms, never more than 1001.
     */
    fun untilNextSecond(leftMs: Long): Long = (leftMs % 1000).let { if (it <= 0) 1000 else it } + 1
}
