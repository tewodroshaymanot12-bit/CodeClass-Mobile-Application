package com.tewodros.codeclass

import java.time.LocalDate

// Ethiopian calendar <-> normal calendar.
// Both go through the "Julian Day Number" (JDN), a plain day counter.
object Eth {
    data class Date(val y: Int, val m: Int, val d: Int)

    private const val UNIX_JDN = 2440588 // JDN of 1970-01-01

    private fun gregToJdn(date: LocalDate): Int = (date.toEpochDay() + UNIX_JDN).toInt()

    private fun jdnToGreg(jdn: Int): LocalDate = LocalDate.ofEpochDay((jdn - UNIX_JDN).toLong())

    private fun ethToJdn(y: Int, m: Int, d: Int): Int =
        1723856 + 365 + 365 * (y - 1) + Math.floorDiv(y, 4) + 30 * m + d - 31

    private fun jdnToEth(jdn: Int): Date {
        val r = (jdn - 1723856) % 1461
        val n = (r % 365) + 365 * (r / 1460)
        return Date(
            y = 4 * ((jdn - 1723856) / 1461) + r / 365 - r / 1460,
            m = n / 30 + 1,
            d = n % 30 + 1
        )
    }

    fun isoToEth(iso: String): Date = jdnToEth(gregToJdn(LocalDate.parse(iso)))

    fun ethToIso(y: Int, m: Int, d: Int): String = jdnToGreg(ethToJdn(y, m, d)).toString()

    fun text(iso: String): String {
        val e = isoToEth(iso)
        return "${ETH_MONTHS[e.m - 1]} ${e.d}, ${e.y}"
    }

    fun today(): Date = isoToEth(LocalDate.now().toString())

    // Pagume has 5 days, or 6 in a leap year (year % 4 == 3)
    fun maxDay(month: Int, year: Int): Int =
        if (month == 13) (if (year % 4 == 3) 6 else 5) else 30
}
