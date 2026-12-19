package com.example.lib

import java.util.Calendar

object FaUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toFaDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                ',' -> sb.append('٬')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toFaNumber(value: Int): String = toFaDigits(value.toString())

    fun toFaNumber(value: Long): String = toFaDigits(value.toString())

    fun formatFaPrice(value: Int): String {
        val raw = value.toString()
        val withSep = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                withSep.append('٬')
            }
            withSep.append(raw[i])
            count++
        }
        return toFaDigits(withSep.reverse().toString())
    }

    fun normalizePersian(text: String): String {
        return text
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('ؤ', 'و')
            .replace('\u200c', ' ')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .trim()
    }

    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val faIdx = persianDigits.indexOf(ch)
            if (faIdx >= 0) {
                sb.append(('0' + faIdx))
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun currentPersianDateString(millis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val monthNames = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
        )
        val monthName = monthNames[(jm - 1).coerceIn(0, 11)]
        return "${toFaNumber(jd)} $monthName ${toFaNumber(jy)}"
    }

    private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun formatDurationTimer(seconds: Int): String {
        val clamped = seconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        val mStr = mins.toString()
        val sStr = secs.toString().padStart(2, '0')
        return toFaDigits("$mStr:$sStr")
    }
}
