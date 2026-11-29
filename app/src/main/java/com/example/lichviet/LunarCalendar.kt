package com.example.lichviet

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class Lunar(val day: Int, val month: Int, val year: Int, val leap: Boolean)

/**
 * Âm lịch Việt Nam (múi giờ UTC+7), thuật toán của Hồ Ngọc Đức.
 */
object LunarCalendar {
    private const val TZ = 7.0

    private val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI = arrayOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    private fun int(x: Double): Int = floor(x).toInt()

    fun jdFromDate(date: LocalDate): Int = (date.toEpochDay() + 2440588L).toInt()

    fun dateFromJd(jd: Int): LocalDate = LocalDate.ofEpochDay(jd - 2440588L)

    private fun newMoon(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 -= 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 -= 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 -= 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 += 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltat = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltat
        return int(jdNew + 0.5 + TZ / 24)
    }

    private fun sunLongitude(jdn: Int): Int {
        val t = (jdn - 2451545.5 - TZ / 24) / 36525
        val t2 = t * t
        val dr = PI / 180
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * int(l / (PI * 2))
        return int(l / PI * 6)
    }

    private fun lunarMonth11(yy: Int): Int {
        val off = jdFromDate(LocalDate.of(yy, 12, 31)) - 2415021
        val k = int(off / 29.530588853)
        var nm = newMoon(k)
        if (sunLongitude(nm) >= 9) nm = newMoon(k - 1)
        return nm
    }

    private fun leapMonthOffset(a11: Int): Int {
        val k = int((a11 - 2415021.076998695) / 29.530588853 + 0.5)
        var last: Int
        var i = 1
        var arc = sunLongitude(newMoon(k + i))
        do {
            last = arc
            i++
            arc = sunLongitude(newMoon(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun solarToLunar(date: LocalDate): Lunar {
        val dayNumber = jdFromDate(date)
        val yy = date.year
        val k = int((dayNumber - 2415021.076998695) / 29.530588853)
        var monthStart = newMoon(k + 1)
        if (monthStart > dayNumber) monthStart = newMoon(k)
        var a11 = lunarMonth11(yy)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = lunarMonth11(yy - 1)
        } else {
            lunarYear = yy + 1
            b11 = lunarMonth11(yy + 1)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = (monthStart - a11) / 29
        var leap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapDiff = leapMonthOffset(a11)
            if (diff >= leapDiff) {
                lunarMonth = diff + 10
                if (diff == leapDiff) leap = true
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1
        return Lunar(lunarDay, lunarMonth, lunarYear, leap)
    }

    /** Trả về null nếu ngày âm lịch không tồn tại. */
    fun lunarToSolar(day: Int, month: Int, year: Int, leap: Boolean): LocalDate? {
        if (day !in 1..30 || month !in 1..12) return null
        val a11: Int
        val b11: Int
        if (month < 11) {
            a11 = lunarMonth11(year - 1)
            b11 = lunarMonth11(year)
        } else {
            a11 = lunarMonth11(year)
            b11 = lunarMonth11(year + 1)
        }
        val k = int(0.5 + (a11 - 2415021.076998695) / 29.530588853)
        var off = month - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = leapMonthOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (leap && month != leapMonth) return null
            if (leap || off >= leapOff) off++
        } else if (leap) {
            return null
        }
        val monthStart = newMoon(k + off)
        val result = dateFromJd(monthStart + day - 1)
        // Kiểm tra lại (ví dụ tháng thiếu không có ngày 30)
        val back = solarToLunar(result)
        return if (back.day == day && back.month == month && back.year == year && back.leap == leap) result else null
    }

    fun dayCanChi(date: LocalDate): String {
        val jd = jdFromDate(date)
        return CAN[(jd + 9) % 10] + " " + CHI[(jd + 1) % 12]
    }

    fun monthCanChi(l: Lunar): String =
        CAN[(l.year * 12 + l.month + 3) % 10] + " " + CHI[(l.month + 1) % 12]

    fun yearCanChi(lunarYear: Int): String =
        CAN[(lunarYear + 6) % 10] + " " + CHI[(lunarYear + 8) % 12]

    /** Ngày Hoàng Đạo theo tháng âm lịch và chi của ngày. */
    fun isHoangDao(date: LocalDate, l: Lunar): Boolean {
        val dayChi = (jdFromDate(date) + 1) % 12
        val start = ((l.month - 1) % 6) * 2
        val off = (dayChi - start + 12) % 12
        return off == 0 || off == 1 || off == 4 || off == 5 || off == 7 || off == 10
    }

    fun weekdayName(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ Nhật"
    }
}
