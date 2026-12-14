package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.LinearGradient
import android.graphics.Shader
import java.util.Calendar
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 22, 43)
        window.navigationBarColor = Color.rgb(8, 22, 43)
        setContentView(JafariyehClock(this))
    }
}

class JafariyehClock(context: Context) : View(context) {

    private val lapis = Color.rgb(12, 35, 75)
    private val deepBlue = Color.rgb(5, 17, 39)
    private val turquoise = Color.rgb(40, 164, 165)
    private val gold = Color.rgb(204, 165, 91)
    private val brightGold = Color.rgb(239, 210, 151)
    private val ivory = Color.rgb(247, 232, 203)
    private val red = Color.rgb(157, 65, 60)
    private val green = Color.rgb(74, 126, 94)

    private fun paint(
        color: Int,
        stroke: Float = 1f,
        style: Paint.Style = Paint.Style.STROKE
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        strokeWidth = stroke
        this.style = style
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun text(
        color: Int,
        size: Float,
        bold: Boolean = false
    ) = paint(color, 1f, Paint.Style.FILL).apply {
        textAlign = Paint.Align.CENTER
        textSize = size
        typeface = Typeface.create(
            "serif",
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
    }

    private fun xy(
        cx: Float,
        cy: Float,
        radius: Float,
        angle: Double
    ): Pair<Float, Float> {
        val a = Math.toRadians(angle)
        return Pair(
            cx + radius * cos(a).toFloat(),
            cy + radius * sin(a).toFloat()
        )
    }

    private fun drawLine(
        c: Canvas,
        cx: Float,
        cy: Float,
        r1: Float,
        r2: Float,
        angle: Double,
        p: Paint
    ) {
        val a = xy(cx, cy, r1, angle)
        val b = xy(cx, cy, r2, angle)
        c.drawLine(a.first, a.second, b.first, b.second, p)
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)

        val cx = width / 2f
        val cy = height / 2f
        val r = min(width, height) * 0.34f

        c.drawColor(deepBlue)

        drawBackground(c, cx, cy, r)
        drawDomeArchitecture(c, cx, cy, r)
        drawOuterFrame(c, cx, cy, r)
        drawSeasonalRing(c, cx, cy, r)
        drawMainDial(c, cx, cy, r)
        drawNumerals(c, cx, cy, r)
        drawDailyQuarters(c, cx, cy, r)
        drawHands(c, cx, cy, r)
        drawCentralMedallion(c, cx, cy, r)
        drawInscription(c, cx, cy, r)

        postInvalidateDelayed(1000L)
    }

    // BACKGROUND

    private fun drawBackground(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(deepBlue, lapis, deepBlue),
            null,
            Shader.TileMode.CLAMP
        )

        c.drawCircle(
            cx, cy, r * 1.38f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.shader = shader
                style = Paint.Style.FILL
            }
        )

        c.drawCircle(cx, cy, r * 1.38f, paint(gold, 2.5f))
        c.drawCircle(cx, cy, r * 1.34f, paint(turquoise, 1.5f))
    }

    // SHEIKH LOTFOLLAH DOME-INSPIRED INTERIOR

    private fun drawDomeArchitecture(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        // Dome's concentric tilework

        val rings = listOf(
            0.82f, 0.77f, 0.72f,
            0.67f, 0.62f, 0.57f,
            0.52f, 0.47f, 0.42f
        )

        for (i in rings.indices) {
            c.drawCircle(
                cx, cy, r * rings[i],
                paint(
                    if (i % 2 == 0) gold else turquoise,
                    if (i % 3 == 0) 1.8f else 0.9f
                )
            )
        }

        // Radial dome rays

        for (i in 0 until 48) {
            val angle = -90.0 + i * 7.5

            drawLine(
                c, cx, cy,
                r * 0.25f,
                r * 0.81f,
                angle,
                paint(
                    if (i % 2 == 0) brightGold else turquoise,
                    if (i % 4 == 0) 1.4f else 0.65f
                )
            )
        }

        // Repeating floral petals

        for (i in 0 until 24) {
            val angle = -90.0 + i * 15.0
            val p = xy(cx, cy, r * 0.69f, angle)

            drawPetal(
                c,
                p.first,
                p.second,
                r * 0.075f,
                angle,
                if (i % 2 == 0) turquoise else gold
            )
        }

        // Interlocking star geometry

        for (offset in listOf(0.0, 30.0)) {
            val path = Path()

            for (i in 0 until 6) {
                val a = Math.toRadians(
                    -90.0 + offset + i * 60.0
                )

                val x = cx + r * 0.53f * cos(a).toFloat()
                val y = cy + r * 0.53f * sin(a).toFloat()

                if (i == 0) path.moveTo(x, y)
                else path.lineTo(x, y)
            }

            path.close()
            c.drawPath(path, paint(gold, 1.5f))
        }

        // Small tilework rosettes

        for (i in 0 until 12) {
            val angle = -90.0 + i * 30.0
            val p = xy(cx, cy, r * 0.46f, angle)

            drawRosette(
                c,
                p.first,
                p.second,
                r * 0.035f
            )
        }
    }

    private fun drawPetal(
        c: Canvas,
        x: Float,
        y: Float,
        size: Float,
        angle: Double,
        color: Int
    ) {
        c.save()
        c.rotate(angle.toFloat() + 90f, x, y)

        val path = Path()
        path.moveTo(x, y - size)

        path.quadTo(
            x + size * 0.65f,
            y - size * 0.35f,
            x,
            y + size
        )

        path.quadTo(
            x - size * 0.65f,
            y - size * 0.35f,
            x,
            y - size
        )

        path.close()
        c.drawPath(path, paint(color, 1.2f))

        c.restore()
    }

    private fun drawRosette(
        c: Canvas,
        x: Float,
        y: Float,
        size: Float
    ) {
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val px = x + size * cos(a).toFloat()
            val py = y + size * sin(a).toFloat()

            c.drawCircle(
                px, py, size * 0.38f,
                paint(gold, 1f)
            )
        }

        c.drawCircle(
            x, y, size * 0.25f,
            paint(turquoise, 1f, Paint.Style.FILL)
        )
    }

    // OUTER FRAME

    private fun drawOuterFrame(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val radii = listOf(
            1.30f, 1.27f, 1.23f,
            1.19f, 1.14f, 1.08f
        )

        for (i in radii.indices) {
            c.drawCircle(
                cx, cy, r * radii[i],
                paint(
                    if (i % 2 == 0) gold else turquoise,
                    if (i == 0) 2.5f else 1.2f
                )
            )
        }

        for (i in 0 until 72) {
            val angle = -90.0 + i * 5.0

            drawLine(
                c, cx, cy,
                r * 1.29f,
                r * 1.33f,
                angle,
                paint(brightGold, 0.9f)
            )
        }
    }

    // ASTRONOMICAL SEASONAL YEAR

    private fun seasonalBoundaries(year: Int): List<Calendar> {
        fun date(month: Int, day: Int): Calendar {
            return Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }

        return listOf(
            date(Calendar.MARCH, 20),
            date(Calendar.JUNE, 21),
            date(Calendar.SEPTEMBER, 22),
            date(Calendar.DECEMBER, 21),
            Calendar.getInstance().apply {
                set(Calendar.YEAR, year + 1)
                set(Calendar.MONTH, Calendar.MARCH)
                set(Calendar.DAY_OF_MONTH, 20)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        )
    }

    private fun drawSeasonalRing(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)

        val thisSpring = seasonalBoundaries(year)[0]

        val startYear =
            if (now.timeInMillis >= thisSpring.timeInMillis) year
            else year - 1

        val boundaries = seasonalBoundaries(startYear)

        val nowMillis = now.timeInMillis

        var season = 0
        var progress = 0.0

        for (i in 0 until 4) {
            val start = boundaries[i].timeInMillis
            val end = boundaries[i + 1].timeInMillis

            if (nowMillis >= start && nowMillis < end) {
                season = i
                progress = (nowMillis - start).toDouble() /
                    (end - start).toDouble()
                break
            }
        }

        val seasonNames = listOf(
            "SPRING", "SUMMER", "AUTUMN", "WINTER"
        )

        val seasonColors = listOf(
            green, turquoise, gold, ivory
        )

        // Four astronomical seasonal divisions

        for (i in 0 until 4) {
            val middleAngle = -45.0 + i * 90.0
            val p = xy(cx, cy, r * 1.055f, middleAngle)

            c.drawText(
                seasonNames[i],
                p.first,
                p.second + r * 0.018f,
                text(seasonColors[i], r * 0.045f, true)
            )

            val boundaryAngle = -90.0 + i * 90.0

            drawLine(
                c, cx, cy,
                r * 0.97f,
                r * 1.01f,
                boundaryAngle,
                paint(brightGold, 2f)
            )
        }

        c.drawCircle(
            cx, cy, r * 0.99f,
            paint(brightGold, 2f)
        )

        c.drawCircle(
            cx, cy, r * 0.96f,
            paint(turquoise, 1f)
        )

        // Annual cycle begins at 6 with spring

        val annualProgress = (season + progress) / 4.0
        val angle = -90.0 + annualProgress * 360.0

        val marker = xy(cx, cy, r * 0.99f, angle)

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.028f,
            paint(turquoise, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.044f,
            paint(brightGold, 1.6f)
        )

        // Current season inside the dial

        c.drawText(
            seasonNames[season],
            cx,
            cy + r * 0.32f,
            text(brightGold, r * 0.047f, true)
        )
    }

    // MAIN SIX-HOUR DIAL

    private fun drawMainDial(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        c.drawCircle(
            cx, cy, r * 0.87f,
            paint(deepBlue, 1f, Paint.Style.FILL)
        )

        c.drawCircle(cx, cy, r * 0.87f, paint(gold, 2.5f))
        c.drawCircle(cx, cy, r * 0.83f, paint(turquoise, 1.4f))

        // Minute graduations

        for (i in 0 until 60) {
            val angle = -90.0 + i * 6.0

            drawLine(
                c, cx, cy,
                r * 0.79f,
                if (i % 5 == 0) r * 0.73f else r * 0.765f,
                angle,
                paint(gold, if (i % 5 == 0) 1.8f else 0.7f)
            )
        }
    }

    // NUMERALS: 6, 1, 2, 3, 4, 5

    private fun drawNumerals(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val numerals = listOf(
            "۶", "۱", "۲", "۳", "۴", "۵"
        )

        for (i in numerals.indices) {
            val angle = -90.0 + i * 60.0
            val p = xy(cx, cy, r * 0.65f, angle)

            c.drawText(
                numerals[i],
                p.first,
                p.second + r * 0.045f,
                text(ivory, r * 0.145f, true)
            )
        }
    }

    // FOUR DAILY QUARTERS

    private fun drawDailyQuarters(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val radius = r * 0.53f

        c.drawCircle(
            cx, cy, radius,
            paint(turquoise, 1.4f)
        )

        // Quarter boundaries

        for (i in 0 until 4) {
            val angle = -90.0 + i * 90.0

            drawLine(
                c, cx, cy,
                radius * 0.72f,
                radius,
                angle,
                paint(gold, 1.7f)
            )
        }

        // Quarter I begins at 6 PM

        val labels = listOf(
            "I", "II", "III", "IV"
        )

        for (i in 0 until 4) {
            val angle = -45.0 + i * 90.0
            val p = xy(cx, cy, radius * 0.82f, angle)

            c.drawText(
                labels[i],
                p.first,
                p.second + r * 0.018f,
                text(brightGold, r * 0.055f, true)
            )
        }

        // Current quarter, starting at 18:00

        val cal = Calendar.getInstance()

        val seconds =
            cal.get(Calendar.HOUR_OF_DAY) * 3600.0 +
            cal.get(Calendar.MINUTE) * 60.0 +
            cal.get(Calendar.SECOND)

        val secondsFromSixPM =
            (seconds + 21600.0) % 86400.0

        val quarter = (secondsFromSixPM / 21600.0).toInt() + 1

        c.drawText(
            "QUARTER $quarter",
            cx,
            cy - r * 0.19f,
            text(turquoise, r * 0.045f, true)
        )

        // Moving point for the 24-hour day

        val dailyProgress = secondsFromSixPM / 86400.0
        val angle = -90.0 + dailyProgress * 360.0
        val marker = xy(cx, cy, radius, angle)

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.025f,
            paint(brightGold, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.038f,
            paint(turquoise, 1.5f)
        )
    }

    // CLOCK HANDS

    private fun drawHands(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val cal = Calendar.getInstance()

        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val totalSeconds =
            hour * 3600.0 +
            minute * 60.0 +
            second

        // Main hand: six-hour revolution starting at 6 PM

        val sixHourSeconds =
            (totalSeconds + 21600.0) % 21600.0

        val hourAngle =
            -90.0 + sixHourSeconds / 21600.0 * 360.0

        drawHand(
            c, cx, cy,
            r * 0.48f,
            hourAngle,
            brightGold,
            r * 0.021f
        )

        // Minute hand: one revolution per hour

        val minuteAngle =
            -90.0 + (minute * 60.0 + second) / 3600.0 * 360.0

        drawHand(
            c, cx, cy,
            r * 0.57f,
            minuteAngle,
            ivory,
            r * 0.010f
        )

        // Second hand

        val secondAngle =
            -90.0 + second * 6.0

        drawHand(
            c, cx, cy,
            r * 0.63f,
            secondAngle,
            turquoise,
            r * 0.005f
        )
    }

    private fun drawHand(
        c: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angle: Double,
        color: Int,
        thickness: Float
    ) {
        val end = xy(cx, cy, length, angle)
        val back = xy(cx, cy, length * 0.16f, angle + 180.0)

        c.drawLine(
            back.first,
            back.second,
            end.first,
            end.second,
            paint(color, thickness)
        )

        c.drawCircle(
            end.first,
            end.second,
            thickness * 1.8f,
            paint(color, 1f, Paint.Style.FILL)
        )
    }

    // CENTRAL DOME MEDALLION

    private fun drawCentralMedallion(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        c.drawCircle(
            cx, cy, r * 0.105f,
            paint(gold, 2f, Paint.Style.FILL)
        )

        c.drawCircle(
            cx, cy, r * 0.085f,
            paint(lapis, 1f, Paint.Style.FILL)
        )

        drawRosette(
            c, cx, cy, r * 0.060f
        )

        c.drawCircle(
            cx, cy, r * 0.018f,
            paint(ivory, 1f, Paint.Style.FILL)
        )
    }

    // INSCRIPTION AND DIGITAL TIME

    private fun drawInscription(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val cal = Calendar.getInstance()

        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val time = String.format(
            "%02d:%02d:%02d",
            hour, minute, second
        )

        c.drawText(
            time,
            cx,
            cy + r * 0.19f,
            text(ivory, r * 0.060f, true)
        )

        c.drawText(
            "JAFARIYEH",
            cx,
            cy + r * 0.29f,
            text(brightGold, r * 0.065f, true)
        )

        c.drawText(
            "QUADRANS VI",
            cx,
            cy + r * 0.36f,
            text(turquoise, r * 0.042f)
        )
    }
}
