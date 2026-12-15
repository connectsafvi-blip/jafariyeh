package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import java.util.Calendar
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 31, 35)
        window.navigationBarColor = Color.rgb(9, 31, 35)
        setContentView(JafariyehInstrument(this))
    }
}

class JafariyehInstrument(context: android.content.Context) : View(context) {

    private val bg = Color.rgb(9, 31, 35)
    private val gold = Color.rgb(224, 181, 91)
    private val turquoise = Color.rgb(50, 207, 185)
    private val cream = Color.rgb(246, 231, 195)
    private val muted = Color.rgb(113, 151, 145)
    private val red = Color.rgb(194, 83, 70)
    private val blue = Color.rgb(100, 160, 220)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private val latitude = 34.08
    private val longitude = 74.83

    private fun setPaint(
        color: Int,
        width: Float = 1f,
        style: Paint.Style = Paint.Style.STROKE
    ) {
        p.color = color
        p.strokeWidth = width
        p.style = style
        p.strokeCap = Paint.Cap.ROUND
        p.textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bg)

        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h * 0.36f
        val r = min(w * 0.46f, h * 0.285f)

        val now = Calendar.getInstance()

        drawHeading(canvas, cx)
        drawYearRing(canvas, cx, cy, r, now)
        drawQuarterRing(canvas, cx, cy, r, now)
        drawAstrolabe(canvas, cx, cy, r, now)
        drawSixHourClock(canvas, cx, cy, r, now)
        drawReadout(canvas, cx, cy, r, now)

        postInvalidateDelayed(250)
    }

    // ------------------------------------------------
    // HEADING
    // ------------------------------------------------

    private fun drawHeading(canvas: Canvas, cx: Float) {
        setPaint(gold, 1f, Paint.Style.FILL)
        p.textSize = 23f
        canvas.drawText("JAFARIYEH", cx, 34f, p)

        setPaint(cream, 1f, Paint.Style.FILL)
        p.textSize = 10f
        canvas.drawText(
            "QUADRANS VI  •  CELESTIAL ASTROLABE",
            cx, 53f, p
        )
    }

    // ------------------------------------------------
    // YEAR / SEASON RING
    // Approximate solar-year boundaries
    // ------------------------------------------------

    private fun springStart(year: Int): Long {
        val c = Calendar.getInstance()
        c.clear()
        c.set(year, Calendar.MARCH, 20, 0, 0, 0)
        return c.timeInMillis
    }

    private fun yearProgress(now: Calendar): Double {
        val y = now.get(Calendar.YEAR)
        val currentSpring = springStart(y)

        val start = if (now.timeInMillis >= currentSpring) {
            currentSpring
        } else {
            springStart(y - 1)
        }

        val end = if (now.timeInMillis >= currentSpring) {
            springStart(y + 1)
        } else {
            currentSpring
        }

        return ((now.timeInMillis - start).toDouble() /
                (end - start).toDouble()).coerceIn(0.0, 0.999999)
    }

    private fun drawYearRing(
        c: Canvas, cx: Float, cy: Float,
        r: Float, now: Calendar
    ) {
        val radius = r * 0.97f

        val names = arrayOf(
            "SPRING", "SUMMER", "AUTUMN", "WINTER"
        )

        for (i in 0..3) {
            val start = -90f + i * 90f

            setPaint(gold, 3f)
            c.drawArc(
                RectF(cx-radius, cy-radius, cx+radius, cy+radius),
                start, 90f, false, p
            )

            val a = Math.toRadians((start + 45f).toDouble())
            val x = cx + cos(a).toFloat() * radius * 0.84f
            val y = cy + sin(a).toFloat() * radius * 0.84f

            setPaint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.047f
            c.drawText(names[i], x, y + 4f, p)
        }

        // Gold marker: position in the solar year
        val angle = -PI / 2 + yearProgress(now) * 2 * PI
        val x = cx + cos(angle).toFloat() * radius
        val y = cy + sin(angle).toFloat() * radius

        setPaint(gold, 2f)
        c.drawLine(
            cx + cos(angle).toFloat() * radius * 0.77f,
            cy + sin(angle).toFloat() * radius * 0.77f,
            x, y, p
        )

        setPaint(gold, 1f, Paint.Style.FILL)
        c.drawCircle(x, y, 7f, p)
        setPaint(cream, 1f)
        c.drawCircle(x, y, 10f, p)
    }

    // ------------------------------------------------
    // DAILY QUARTER RING
    // ------------------------------------------------

    private fun quarterNumber(hour: Int): Int {
        return ((hour + 6) / 6) % 4
    }

    private fun dayProgress(now: Calendar): Double {
        val h = now.get(Calendar.HOUR_OF_DAY)
        val m = now.get(Calendar.MINUTE)
        val s = now.get(Calendar.SECOND)

        val elapsed = ((h - 18 + 24) % 24) * 3600 +
                m * 60 + s

        return elapsed / 86400.0
    }

    private fun drawQuarterRing(
        c: Canvas, cx: Float, cy: Float,
        r: Float, now: Calendar
    ) {
        val radius = r * 0.76f
        val names = arrayOf("I", "II", "III", "IV")

        for (i in 0..3) {
            val start = -90f + i * 90f

            setPaint(turquoise, 2.5f)
            c.drawArc(
                RectF(cx-radius, cy-radius, cx+radius, cy+radius),
                start, 90f, false, p
            )

            val a = Math.toRadians((start + 45f).toDouble())
            val x = cx + cos(a).toFloat() * radius * 0.85f
            val y = cy + sin(a).toFloat() * radius * 0.85f

            setPaint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.07f
            c.drawText(names[i], x, y + 4f, p)
        }

        // Turquoise marker: position in the 24-hour day
        val angle = -PI / 2 + dayProgress(now) * 2 * PI
        val x = cx + cos(angle).toFloat() * radius
        val y = cy + sin(angle).toFloat() * radius

        setPaint(turquoise, 2f)
        c.drawLine(
            cx + cos(angle).toFloat() * radius * 0.78f,
            cy + sin(angle).toFloat() * radius * 0.78f,
            x, y, p
        )

        setPaint(turquoise, 1f, Paint.Style.FILL)
        c.drawCircle(x, y, 7f, p)
        setPaint(cream, 1f)
        c.drawCircle(x, y, 10f, p)
    }

    // ------------------------------------------------
    // ASTRONOMICAL CALCULATIONS
    // Approximate solar and lunar positions
    // ------------------------------------------------

    private data class SkyPosition(
        val altitude: Double,
        val azimuth: Double
    )

    private fun julianDay(cal: Calendar): Double {
        return cal.timeInMillis / 86400000.0 + 2440587.5
    }

    private fun solarPosition(
        jd: Double
    ): Pair<Double, Double> {

        val t = (jd - 2451545.0) / 36525.0

        val l0 = (280.46646 + t *
                (36000.76983 + t * 0.0003032)) % 360.0

        val m = Math.toRadians(
            357.52911 + t *
                    (35999.05029 - 0.0001537 * t)
        )

        val c = (1.914602 - t *
                (0.004817 + 0.000014 * t)) * sin(m) +
                (0.019993 - 0.000101 * t) * sin(2 * m) +
                0.000289 * sin(3 * m)

        val trueLongitude = l0 + c

        val omega = 125.04 - 1934.136 * t
        val apparentLongitude = trueLongitude -
                0.00569 - 0.00478 *
                sin(Math.toRadians(omega))

        val obliquity = 23.439291 -
                0.0130042 * t +
                0.00256 * cos(Math.toRadians(omega))

        val lambda = Math.toRadians(apparentLongitude)
        val eps = Math.toRadians(obliquity)

        val ra = atan2(
            cos(eps) * sin(lambda),
            cos(lambda)
        )

        val dec = asin(sin(eps) * sin(lambda))

        return Pair(ra, dec)
    }

    private fun lunarPosition(
        jd: Double
    ): Pair<Double, Double> {

        val d = jd - 2451543.5

        val node = Math.toRadians(
            (125.1228 - 0.0529538083 * d + 360.0) % 360.0
        )

        val inclination = Math.toRadians(5.1454)

        val peri = Math.toRadians(
            (318.0634 + 0.1643573223 * d + 360.0) % 360.0
        )

        val eccentricity = 0.0549

        val meanAnomaly = Math.toRadians(
            (115.3654 + 13.0649929509 * d + 360.0 * 1000) % 360.0
        )

        val eccentricAnomaly = meanAnomaly +
                eccentricity * sin(meanAnomaly) *
                (1 + eccentricity * cos(meanAnomaly))

        val xv = cos(eccentricAnomaly) - eccentricity
        val yv = sqrt(1 - eccentricity * eccentricity) *
                sin(eccentricAnomaly)

        val trueAnomaly = atan2(yv, xv)
        val radius = sqrt(xv * xv + yv * yv)

        val xh = radius * (
                cos(node) * cos(trueAnomaly + peri) -
                sin(node) * sin(trueAnomaly + peri) * cos(inclination)
                )

        val yh = radius * (
                sin(node) * cos(trueAnomaly + peri) +
                cos(node) * sin(trueAnomaly + peri) * cos(inclination)
                )

        val zh = radius *
                sin(trueAnomaly + peri) * sin(inclination)

        val eclipticLongitude = atan2(yh, xh)
        val eclipticLatitude = atan2(
            zh, sqrt(xh * xh + yh * yh)
        )

        val obliquity = Math.toRadians(23.4393)

        val xe = cos(eclipticLongitude) *
                cos(eclipticLatitude)

        val ye = sin(eclipticLongitude) *
                cos(eclipticLatitude) * cos(obliquity) -
                sin(eclipticLatitude) * sin(obliquity)

        val ze = sin(eclipticLongitude) *
                cos(eclipticLatitude) * sin(obliquity) +
                sin(eclipticLatitude) * cos(obliquity)

        val ra = atan2(ye, xe)
        val dec = atan2(ze, sqrt(xe * xe + ye * ye))

        return Pair(ra, dec)
    }

    private fun horizontal(
        jd: Double,
        ra: Double,
        dec: Double
    ): SkyPosition {

        val d = jd - 2451545.0
        val gmst = (
                280.46061837 + 360.98564736629 * d
                ) % 360.0

        val lst = Math.toRadians(
            (gmst + longitude + 360.0) % 360.0
        )

        val hourAngle = lst - ra
        val lat = Math.toRadians(latitude)

        val altitude = asin(
            sin(lat) * sin(dec) +
                    cos(lat) * cos(dec) * cos(hourAngle)
        )

        val azimuth = atan2(
            -sin(hourAngle) * cos(dec),
            sin(dec) * cos(lat) -
                    cos(dec) * sin(lat) * cos(hourAngle)
        )

        return SkyPosition(
            Math.toDegrees(altitude),
            (Math.toDegrees(azimuth) + 360.0) % 360.0
        )
    }

    // ------------------------------------------------
    // ASTROLABE: STEREOGRAPHIC SKY PROJECTION
    // North at top, East to right.
    // ------------------------------------------------

    private fun drawAstrolabe(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val radius = r * 0.57f

        // Horizon circle
        setPaint(gold, 1.5f)
        c.drawCircle(cx, cy, radius, p)

        // Altitude circles
        for (alt in intArrayOf(15, 30, 45, 60, 75)) {
            val projected = radius *
                    tan(Math.toRadians((90 - alt) / 2.0)) /
                    tan(Math.toRadians(45.0))

            setPaint(muted, 0.8f)
            c.drawCircle(cx, cy, projected.toFloat(), p)
        }

        // Cardinal directions
        val directions = arrayOf("N", "E", "S", "W")

        for (i in 0..3) {
            val a = Math.toRadians(i * 90.0 - 90.0)
            val x = cx + cos(a).toFloat() * radius
            val y = cy + sin(a).toFloat() * radius

            setPaint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.065f
            c.drawText(directions[i], x, y + 4f, p)
        }

        val jd = julianDay(now)

        val sun = solarPosition(jd)
        val moon = lunarPosition(jd)

        val sunHorizontal = horizontal(jd, sun.first, sun.second)
        val moonHorizontal = horizontal(jd, moon.first, moon.second)

        drawCelestialPoint(
            c, cx, cy, radius,
            sunHorizontal, gold, "S"
        )

        drawCelestialPoint(
            c, cx, cy, radius,
            moonHorizontal, blue, "M"
        )

        // Astrolabe centre
        setPaint(gold, 1f, Paint.Style.FILL)
        c.drawCircle(cx, cy, 3f, p)
    }

    private fun drawCelestialPoint(
        c: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        position: SkyPosition,
        color: Int,
        label: String
    ) {
        // Only plot objects above the horizon.
        if (position.altitude < 0.0) return

        val zenithDistance =
            90.0 - position.altitude

        val projected = radius *
                tan(Math.toRadians(zenithDistance / 2.0)) /
                tan(Math.toRadians(45.0))

        val a = Math.toRadians(position.azimuth - 90.0)

        val x = cx + sin(Math.toRadians(position.azimuth)).toFloat() *
                projected.toFloat()

        val y = cy - cos(Math.toRadians(position.azimuth)).toFloat() *
                projected.toFloat()

        setPaint(color, 1f, Paint.Style.FILL)
        c.drawCircle(x, y, 6f, p)

        setPaint(cream, 1f, Paint.Style.FILL)
        p.textSize = 11f
        c.drawText(label, x + 12f, y - 8f, p)
    }

    // ------------------------------------------------
    // SIX-HOUR CLOCK
    // Hour, minute and second hands
    // ------------------------------------------------

    private fun drawSixHourClock(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val radius = r * 0.34f

        setPaint(gold, 2f)
        c.drawCircle(cx, cy, radius, p)

        val numerals = arrayOf("۶", "۱", "۲", "۳", "۴", "۵")

        for (i in 0..5) {
            val a = Math.toRadians(-90.0 + i * 60.0)

            val x = cx + cos(a).toFloat() * radius * 0.70f
            val y = cy + sin(a).toFloat() * radius * 0.70f

            setPaint(cream, 1f, Paint.Style.FILL)
            p.textSize = radius * 0.25f
            c.drawText(numerals[i], x, y + radius * 0.08f, p)
        }

        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)
        val second = now.get(Calendar.SECOND)
        val millis = now.get(Calendar.MILLISECOND)

        // Each quarter starts at 18:00, 00:00, 06:00 or 12:00.
        val quarter = quarterNumber(hour)
        val quarterStart = (18 + quarter * 6) % 24

        val elapsed =
                ((hour - quarterStart + 24) % 24) * 3600.0 +
                minute * 60.0 + second + millis / 1000.0

        // Six-hour hand: one full revolution per six hours.
        val hourFraction = elapsed / 21600.0

        // Minute hand: one full revolution per hour.
        val minuteFraction = (minute * 60.0 + second +
                millis / 1000.0) / 3600.0

        // Second hand: one full revolution per minute.
        val secondFraction = (second + millis / 1000.0) / 60.0

        drawHand(
            c, cx, cy, radius * 0.52f,
            hourFraction, gold, 4f
        )

        drawHand(
            c, cx, cy, radius * 0.73f,
            minuteFraction, turquoise, 2.5f
        )

        drawHand(
            c, cx, cy, radius * 0.86f,
            secondFraction, red, 1.3f
        )

        setPaint(gold, 1f, Paint.Style.FILL)
        c.drawCircle(cx, cy, 6f, p)
    }

    private fun drawHand(
        c: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        fraction: Double,
        color: Int,
        thickness: Float
    ) {
        val angle = -PI / 2.0 + fraction * 2.0 * PI

        val x = cx + cos(angle).toFloat() * length
        val y = cy + sin(angle).toFloat() * length

        setPaint(color, thickness)
        c.drawLine(cx, cy, x, y, p)
    }

    // ------------------------------------------------
    // PERSIAN DATE AND COMPLETE TIME READOUT
    // ------------------------------------------------

    private data class PersianDate(
        val year: Int,
        val month: Int,
        val day: Int,
        val season: String,
        val monthName: String
    )

    private fun persianDate(now: Calendar): PersianDate {
        val y = now.get(Calendar.YEAR)

        val start = Calendar.getInstance()
        start.clear()
        start.set(y, Calendar.MARCH, 20, 0, 0, 0)

        val startYear = if (now.timeInMillis >= start.timeInMillis) {
            y
        } else {
            y - 1
        }

        val firstDay = Calendar.getInstance()
        firstDay.clear()
        firstDay.set(startYear, Calendar.MARCH, 20, 0, 0, 0)

        val nextSpring = Calendar.getInstance()
        nextSpring.clear()
        nextSpring.set(startYear + 1, Calendar.MARCH, 20, 0, 0, 0)

        val dayOfYear = (
                (now.timeInMillis - firstDay.timeInMillis) /
                        86400000L
                ).toInt() + 1

        val maxDay = (
                (nextSpring.timeInMillis - firstDay.timeInMillis) /
                        86400000L
                ).toInt()

        val dayIndex = dayOfYear.coerceIn(1, maxDay)

        val month = if (dayIndex <= 186) {
            (dayIndex - 1) / 31 + 1
        } else {
            7 + (dayIndex - 187) / 30
        }

        val day = if (month <= 6) {
            (dayIndex - 1) % 31 + 1
        } else {
            (dayIndex - 187) % 30 + 1
        }

        val names = arrayOf(
            "Farvardin", "Ordibehesht", "Khordad",
            "Tir", "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar",
            "Dey", "Bahman", "Esfand"
        )

        val season = when (month) {
            in 1..3 -> "Spring"
            in 4..6 -> "Summer"
            in 7..9 -> "Autumn"
            else -> "Winter"
        }

        return PersianDate(
            startYear - 621,
            month,
            day,
            season,
            names[month - 1]
        )
    }

    private fun drawReadout(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    now: Calendar
) {
    val d = persianDate(now)

    val hour = now.get(Calendar.HOUR_OF_DAY)
    val minute = now.get(Calendar.MINUTE)
    val second = now.get(Calendar.SECOND)

    val quarter = quarterNumber(hour)
    val quarterNames = arrayOf("I", "II", "III", "IV")

val quarter = ((hour + 5) / 6) % 4
val hourInQuarter = ((hour + 5) % 6) + 1

val quarterNames = arrayOf("I", "II", "III", "IV")

    val y = cy + r * 1.13f

    // Quarter time
    setPaint(gold, 1f, Paint.Style.FILL)
    p.typeface = android.graphics.Typeface.create(
        android.graphics.Typeface.DEFAULT,
        android.graphics.Typeface.BOLD
    )
    p.textSize = 21f

    c.drawText(
        String.format(
            Locale.ENGLISH,
            "%s : %02d : %02d : %02d",
            quarterNames[quarter],
            hourInQuarter,
            minute,
            second
        ),
        cx, y, p
    )

    setPaint(cream, 1f, Paint.Style.FILL)
    p.textSize = 13f
    c.drawText(
        "QUARTER : HOUR : MINUTE : SECOND",
        cx, y + 22f, p
    )

    // Persian date
    setPaint(gold, 1f, Paint.Style.FILL)
    p.textSize = 17f
    c.drawText(
        "${d.year} : ${d.season} : ${d.monthName} : ${d.day}",
        cx, y + 55f, p
    )

    setPaint(cream, 1f, Paint.Style.FILL)
    p.textSize = 13f
    c.drawText(
        "YEAR : SEASON : MONTH : DAY",
        cx, y + 76f, p
    )

    // Quarter
    setPaint(turquoise, 1f, Paint.Style.FILL)
    p.textSize = 17f
    c.drawText(
        "QUARTER : ${quarterNames[quarter]}",
        cx, y + 105f, p
    )

    // Astrolabe information
    setPaint(cream, 1f, Paint.Style.FILL)
    p.textSize = 14f
    c.drawText(
        "SUN  •  MOON  •  LOCAL SKY",
        cx, y + 132f, p
    )

    setPaint(muted, 1f, Paint.Style.FILL)
    p.textSize = 12f
    c.drawText(
        "SRINAGAR  34.08° N  74.83° E",
        cx, y + 155f, p
    )
}
   private fun drawAllBoundaries(canvas: Canvas) {

    val cx = width / 2f
    val cy = height / 2f
    val radius = minOf(width, height) / 2f

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = radius * 0.018f
    }

    // Four daily quarter boundaries
    val quarterColours = intArrayOf(
        Color.rgb(190, 55, 65),   // Midnight
        Color.rgb(35, 145, 190),  // 6 AM
        Color.rgb(220, 160, 45),  // Noon
        Color.rgb(35, 155, 115)   // 6 PM
    )

    // Four seasonal boundaries
    val seasonColours = intArrayOf(
        Color.rgb(40, 155, 105),  // Spring
        Color.rgb(225, 175, 55),  // Summer
        Color.rgb(180, 95, 55),   // Autumn
        Color.rgb(65, 115, 190)   // Winter
    )

    // Draw radial divisions
    for (i in 0 until 4) {
        val angle = Math.toRadians(-90.0 + i * 90.0)

        val dx = kotlin.math.cos(angle).toFloat()
        val dy = kotlin.math.sin(angle).toFloat()

        // Quarter ring boundaries
        paint.strokeWidth = radius * 0.018f
        paint.color = quarterColours[i]

        canvas.drawLine(
            cx + dx * radius * 0.56f,
            cy + dy * radius * 0.56f,
            cx + dx * radius * 0.72f,
            cy + dy * radius * 0.72f,
            paint
        )

        // Season ring boundaries
        paint.strokeWidth = radius * 0.022f
        paint.color = seasonColours[i]

        canvas.drawLine(
            cx + dx * radius * 0.83f,
            cy + dy * radius * 0.83f,
            cx + dx * radius * 0.98f,
            cy + dy * radius * 0.98f,
            paint
        )
    } 
}
