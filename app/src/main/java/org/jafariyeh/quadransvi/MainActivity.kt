package org.jafariyeh.quadransvi

import android.graphics.Path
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
    private fun dayProgress(now: Calendar): Double {
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)
        val second = now.get(Calendar.SECOND)
        val millis = now.get(Calendar.MILLISECOND)

        val elapsed =
            hour * 3600000.0 +
            minute * 60000.0 +
            second * 1000.0 +
            millis

        return elapsed / 86400000.0
    }
    private fun drawYearRing(
    c: Canvas, cx: Float, cy: Float,
    r: Float, now: Calendar
) {
    val radius = r * 0.97f

    val names = arrayOf("SPRING", "SUMMER", "AUTUMN", "WINTER")

    val colours = intArrayOf(
        Color.rgb(45, 170, 105),   // Spring: green
        Color.rgb(235, 185, 55),   // Summer: yellow
        Color.rgb(195, 105, 65),   // Autumn: copper
        Color.rgb(75, 135, 205)    // Winter: blue
    )

    for (i in 0..3) {
        val start = -90f + i * 90f

        setPaint(colours[i], 7f)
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

    val angle = -PI / 2 + yearProgress(now) * 2 * PI
    val x = cx + cos(angle).toFloat() * radius
    val y = cy + sin(angle).toFloat() * radius

    setPaint(gold, 3f)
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

    private fun drawQuarterRing(
    c: Canvas, cx: Float, cy: Float,
    r: Float, now: Calendar
) {
    val radius = r * 0.76f

    val names = arrayOf("I", "II", "III", "IV")

    val colours = intArrayOf(
        Color.rgb(210, 65, 75),    // I: crimson
        Color.rgb(45, 155, 220),   // II: blue
        Color.rgb(235, 165, 45),   // III: amber
        Color.rgb(45, 185, 145)    // IV: turquoise-green
    )

    for (i in 0..3) {
        val start = -90f + i * 90f

        setPaint(colours[i], 7f)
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

    val angle = -PI / 2.0 + dayProgress(now).toDouble() * 2.0 * PI
    val x = cx + cos(angle).toFloat() * radius
    val y = cy + sin(angle).toFloat() * radius

    setPaint(turquoise, 3f)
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
// JAFARIYEH PLANISPHERIC ASTROLABE
// Latitude-specific stereographic projection
// Fixed tympan + rotating celestial rete
// ------------------------------------------------

private data class AstrolabeStar(
    val name: String,
    val ra: Double,       // Right ascension in hours
    val dec: Double,      // Declination in degrees
    val magnitude: Float
)

private val astrolabeStars = listOf(

    AstrolabeStar("POLARIS", 2.5303, 89.264, 1.98f),
    AstrolabeStar("VEGA", 18.6156, 38.784, 0.03f),
    AstrolabeStar("SIRIUS", 6.7525, -16.716, -1.46f),
    AstrolabeStar("ARCTURUS", 14.261, 19.182, -0.05f),
    AstrolabeStar("CAPELLA", 5.2782, 45.998, 0.08f),
    AstrolabeStar("RIGEL", 5.2423, -8.202, 0.13f),
    AstrolabeStar("BETELGEUSE", 5.9195, 7.407, 0.42f),
    AstrolabeStar("ALDEBARAN", 4.5987, 16.509, 0.85f),
    AstrolabeStar("SPICA", 13.4199, -11.161, 0.97f),
    AstrolabeStar("ANTARES", 16.4901, -26.432, 1.06f),
    AstrolabeStar("DENEB", 20.6905, 45.280, 1.25f),
    AstrolabeStar("ALTAIR", 19.8464, 8.868, 0.77f)
)

private fun localSiderealTime(jd: Double): Double {

    val d = jd - 2451545.0

    val gmst = (
        280.46061837 +
        360.98564736629 * d
    ) % 360.0

    return Math.toRadians(
        (gmst + longitude + 360.0) % 360.0
    )
}

// Equatorial stereographic projection.
// Hour angle is measured from the local meridian.

private fun projectEquatorial(
    hourAngle: Double,
    declination: Double,
    cx: Float,
    cy: Float,
    radius: Float
): Pair<Float, Float> {

    val dec = Math.toRadians(declination)

    val denominator = 1.0 + sin(dec)

    if (denominator < 0.0001) {
        return Pair(cx, cy)
    }

    val scale = tan(
        Math.toRadians(45.0)
    )

    val rho = tan(
        (PI / 2.0 - dec) / 2.0
    ) / scale

    val x = cx +
        radius * rho.toFloat() * sin(hourAngle).toFloat()

    val y = cy -
        radius * rho.toFloat() * cos(hourAngle).toFloat()

    return Pair(x, y)
}

// Convert local altitude and azimuth
// into declination and hour angle.

private fun horizontalToEquatorial(
    altitude: Double,
    azimuth: Double
): Pair<Double, Double> {

    val lat = Math.toRadians(latitude)
    val alt = Math.toRadians(altitude)
    val az = Math.toRadians(azimuth)

    val dec = asin(
        sin(lat) * sin(alt) +
        cos(lat) * cos(alt) * cos(az)
    )

    val hourAngle = atan2(
        -sin(az) * cos(alt),
        sin(alt) * cos(lat) -
        cos(alt) * sin(lat) * cos(az)
    )

    return Pair(hourAngle, Math.toDegrees(dec))
}

// Draw a projected curve by joining calculated points.

private fun drawAstrolabeCurve(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    altitude: Double,
    color: Int,
    thickness: Float
) {

    setPaint(color, thickness)

    var previous: Pair<Float, Float>? = null

    for (az in 0..360 step 3) {

        val eq = horizontalToEquatorial(
            altitude,
            az.toDouble()
        )

        val point = projectEquatorial(
            eq.first,
            eq.second,
            cx, cy, radius
        )

        val old = previous

        if (old != null) {

            c.drawLine(
                old.first,
                old.second,
                point.first,
                point.second,
                p
            )
        }

        previous = point
    }
}

// Draw azimuth lines on the fixed plate.

private fun drawAzimuthLine(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    azimuth: Double
) {

    setPaint(muted, 0.7f)

    var previous: Pair<Float, Float>? = null

    for (alt in 0..89 step 2) {

        val eq = horizontalToEquatorial(
            alt.toDouble(),
            azimuth
        )

        val point = projectEquatorial(
            eq.first,
            eq.second,
            cx, cy, radius
        )

        val old = previous

        if (old != null) {

            c.drawLine(
                old.first,
                old.second,
                point.first,
                point.second,
                p
            )
        }

        previous = point
    }
}

// Draw the rotating ecliptic on the rete.

private fun drawEcliptic(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    sidereal: Double
) {

    val obliquity = Math.toRadians(23.4393)

    setPaint(gold, 2f)

    var previous: Pair<Float, Float>? = null

    for (degree in 0..360 step 2) {

        val lambda = Math.toRadians(
            degree.toDouble()
        )

        val ra = atan2(
            cos(obliquity) * sin(lambda),
            cos(lambda)
        )

        val dec = asin(
            sin(obliquity) * sin(lambda)
        )

        val hourAngle = sidereal - ra

        val point = projectEquatorial(
            hourAngle,
            Math.toDegrees(dec),
            cx, cy, radius
        )

        val old = previous

        if (old != null) {

            c.drawLine(
                old.first,
                old.second,
                point.first,
                point.second,
                p
            )
        }

        previous = point
    }
}

// Draw the rotating rete's star pointers.

private fun drawReteStars(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    sidereal: Double
) {

    for (star in astrolabeStars) {

        val ra = Math.toRadians(
            star.ra * 15.0
        )

        val dec = star.dec

        val hourAngle = sidereal - ra

        val point = projectEquatorial(
            hourAngle,
            dec,
            cx, cy, radius
        )

        val x = point.first
        val y = point.second

        // Keep points inside the astrolabe plate.

        val dx = x - cx
        val dy = y - cy

        if (dx * dx + dy * dy > radius * radius * 1.05f) {
            continue
        }

        val size = when {
            star.magnitude < 0.5f -> 4.5f
            star.magnitude < 1.0f -> 3.5f
            else -> 2.5f
        }

        setPaint(cream, 1f, Paint.Style.FILL)

        c.drawCircle(
            x, y, size, p
        )

        // Fine pointer

        setPaint(gold, 0.8f)

        c.drawLine(
            cx, cy,
            x, y, p
        )
    }
}

// Plot a live celestial object on the rete.

private fun drawAstrolabeObject(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    ra: Double,
    dec: Double,
    sidereal: Double,
    color: Int,
    label: String
) {

    val hourAngle = sidereal - ra

    val point = projectEquatorial(
        hourAngle,
        dec,
        cx, cy, radius
    )

    val x = point.first
    val y = point.second

    val dx = x - cx
    val dy = y - cy

    if (dx * dx + dy * dy > radius * radius) {
        return
    }

    setPaint(color, 2f, Paint.Style.FILL)

    c.drawCircle(
        x, y, 5.5f, p
    )

    setPaint(cream, 1f, Paint.Style.FILL)

    p.textSize = 10f

    c.drawText(
        label,
        x + 10f,
        y - 8f,
        p
    )
}

// ------------------------------------------------
// MAIN ASTROLABE DRAWING
// ------------------------------------------------

private fun drawAstrolabe(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    now: Calendar
) {

    val radius = r * 0.57f

    // Outer mater

    setPaint(gold, 2f)

    c.drawCircle(
        cx, cy, radius, p
    )

    // Inner plate boundary

    setPaint(gold, 1f)

    c.drawCircle(
        cx, cy, radius * 0.96f, p
    )

    // Latitude-specific altitude circles

    val altitudes = intArrayOf(
        0, 15, 30, 45, 60, 75
    )

    for (alt in altitudes) {

        drawAstrolabeCurve(
            c,
            cx, cy,
            radius,
            alt.toDouble(),
            if (alt == 0) gold else muted,
            if (alt == 0) 1.8f else 0.8f
        )
    }

    // Azimuth lines every 30 degrees

    for (az in 0 until 360 step 30) {

        drawAzimuthLine(
            c,
            cx, cy,
            radius,
            az.toDouble()
        )
    }

    // Cardinal directions

    val directions = arrayOf(
        "N", "E", "S", "W"
    )

    for (i in 0..3) {

        val angle = Math.toRadians(
            i * 90.0
        )

        val x = cx +
            cos(angle).toFloat() * radius * 0.91f

        val y = cy +
            sin(angle).toFloat() * radius * 0.91f

        setPaint(cream, 1f, Paint.Style.FILL)

        p.textSize = 11f

        c.drawText(
            directions[i],
            x, y + 4f, p
        )
    }

    // Current astronomical time

    val jd = julianDay(now)

    val sidereal = localSiderealTime(jd)

    // Rotating celestial rete

    drawEcliptic(
        c,
        cx, cy,
        radius * 0.94f,
        sidereal
    )

    drawReteStars(
        c,
        cx, cy,
        radius * 0.94f,
        sidereal
    )

    // Sun

    val sun = solarPosition(jd)

    drawAstrolabeObject(
        c,
        cx, cy,
        radius * 0.94f,
        sun.first,
        Math.toDegrees(sun.second),
        sidereal,
        gold,
        "SUN"
    )

    // Moon

    val moon = lunarPosition(jd)

    drawAstrolabeObject(
        c,
        cx, cy,
        radius * 0.94f,
        moon.first,
        Math.toDegrees(moon.second),
        sidereal,
        blue,
        "MOON"
    )

    // Central axis

    setPaint(gold, 2f)

    c.drawCircle(
        cx, cy, 7f, p
    )

    setPaint(cream, 1f, Paint.Style.FILL)

    c.drawCircle(
        cx, cy, 3f, p
    )

    // Latitude inscription

    setPaint(gold, 1f, Paint.Style.FILL)

    p.textSize = 9f

    c.drawText(
        "TYMPAN 34.08° N",
        cx,
        cy + radius * 0.43f,
        p
    )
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

        // Six-hour dial begins at 18:00 (6 PM).
        val elapsed =
            (((hour - 18 + 24) % 6).toDouble() * 3600.0) +
            (minute.toDouble() * 60.0) +
            second.toDouble() +
            (millis.toDouble() / 1000.0)

        // One complete revolution every six hours.
        val hourFraction = elapsed / 21600.0

        // One complete revolution every hour.
        val minuteFraction =
            (minute.toDouble() * 60.0 +
             second.toDouble() +
             millis.toDouble() / 1000.0) / 3600.0

        // One complete revolution every minute.
        val secondFraction =
            (second.toDouble() +
             millis.toDouble() / 1000.0) / 60.0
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
}
