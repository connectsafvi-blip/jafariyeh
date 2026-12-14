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
        window.statusBarColor = Color.rgb(5, 17, 39)
        window.navigationBarColor = Color.rgb(5, 17, 39)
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

        c.drawCircle(cx, cy, r * 1.38f, paint(gold, 2.2f))
        c.drawCircle(cx, cy, r * 1.34f, paint(turquoise, 1f))
    }

    // SAFAVID DOME-INSPIRED TILEWORK
    // Restrained architectural ornament, not a photograph.

    private fun drawDomeArchitecture(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        // Inner dome outline

        c.drawCircle(
            cx, cy, r * 0.82f,
            paint(gold, 1.4f)
        )

        c.drawCircle(
            cx, cy, r * 0.78f,
            paint(turquoise, 0.8f)
        )

        // Eight-pointed Safavid star

        val outer = r * 0.43f
        val inner = r * 0.20f
        val path = Path()

        for (i in 0 until 16) {
            val radius =
                if (i % 2 == 0) outer else inner

            val angle = Math.toRadians(
                -90.0 + i * 22.5
            )

            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()

            if (i == 0) path.moveTo(x, y)
            else path.lineTo(x, y)
        }

        path.close()
        c.drawPath(path, paint(gold, 1.2f))

        // Turquoise central rosette

        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val x = cx + r * 0.17f * cos(angle).toFloat()
            val y = cy + r * 0.17f * sin(angle).toFloat()

            c.drawCircle(
                x, y, r * 0.035f,
                paint(turquoise, 1f)
            )
        }

        c.drawCircle(
            cx, cy, r * 0.075f,
            paint(gold, 1.3f)
        )
    }

    // OUTER FRAME: REDUCED MARKINGS

    private fun drawOuterFrame(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        c.drawCircle(
            cx, cy, r * 1.30f,
            paint(gold, 2f)
        )

        c.drawCircle(
            cx, cy, r * 1.24f,
            paint(turquoise, 1f)
        )

        c.drawCircle(
            cx, cy, r * 1.15f,
            paint(gold, 0.8f)
        )

        // Only 24 delicate outer divisions

        for (i in 0 until 24) {
            val angle = -90.0 + i * 15.0

            drawLine(
                c, cx, cy,
                r * 1.27f,
                if (i % 3 == 0) r * 1.33f else r * 1.30f,
                angle,
                paint(brightGold, 0.8f)
            )
        }
    }

    // ASTRONOMICAL SEASONS
    // Approximate equinox and solstice dates for now.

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
            date(Calendar.MARCH, 20).apply {
                add(Calendar.YEAR, 1)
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

        val spring = seasonalBoundaries(year)[0]

        val startYear =
            if (now.timeInMillis >= spring.timeInMillis)
                year
            else year - 1

        val boundaries = seasonalBoundaries(startYear)

        var season = 0
        var progress = 0.0

        for (i in 0 until 4) {
            val start = boundaries[i].timeInMillis
            val end = boundaries[i + 1].timeInMillis

            if (now.timeInMillis >= start &&
                now.timeInMillis < end) {

                season = i

                progress =
                    (now.timeInMillis - start).toDouble() /
                    (end - start).toDouble()

                break
            }
        }

        val names = listOf(
            "SPRING",
            "SUMMER",
            "AUTUMN",
            "WINTER"
        )

        val colors = listOf(
            green,
            turquoise,
            gold,
            ivory
        )

        // Four equal seasonal sectors

        for (i in 0 until 4) {

            val angle = -45.0 + i * 90.0
            val p = xy(cx, cy, r * 1.075f, angle)

            c.drawText(
                names[i],
                p.first,
                p.second + r * 0.015f,
                text(colors[i], r * 0.043f, true)
            )

            drawLine(
                c, cx, cy,
                r * 0.96f,
                r * 1.01f,
                -90.0 + i * 90.0,
                paint(brightGold, 1.5f)
            )
        }

        c.drawCircle(
            cx, cy, r * 0.99f,
            paint(brightGold, 1.5f)
        )

        // Annual indicator

        val annualProgress = (season + progress) / 4.0
        val angle = -90.0 + annualProgress * 360.0

        val marker = xy(cx, cy, r * 0.99f, angle)

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.025f,
            paint(turquoise, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            marker.first,
            marker.second,
            r * 0.042f,
            paint(brightGold, 1.4f)
        )
    }

    // SIX-HOUR DIAL

    private fun drawMainDial(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        c.drawCircle(
            cx, cy, r * 0.87f,
            paint(gold, 2f)
        )

        c.drawCircle(
            cx, cy, r * 0.83f,
            paint(turquoise, 1f)
        )

        // Reduced to 24 subtle minute divisions

        for (i in 0 until 24) {
            val angle = -90.0 + i * 15.0

            drawLine(
                c, cx, cy,
                r * 0.79f,
                if (i % 4 == 0) r * 0.73f else r * 0.765f,
                angle,
                paint(
                    if (i % 4 == 0) brightGold else gold,
                    if (i % 4 == 0) 1.3f else 0.6f
                )
            )
        }
    }

    // NUMERALS: ۶، ۱، ۲، ۳، ۴، ۵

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
    // Two Kashmiri Pahars in each six-hour quarter.

    private fun drawDailyQuarters(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val radius = r * 0.52f

        c.drawCircle(
            cx, cy, radius,
            paint(turquoise, 1.2f)
        )

        // Four six-hour divisions

        for (i in 0 until 4) {
            drawLine(
                c, cx, cy,
                radius * 0.72f,
                radius,
                -90.0 + i * 90.0,
                paint(gold, 1.5f)
            )
        }

        // Eight three-hour Pahar divisions

        for (i in 0 until 8) {
            val angle = -90.0 + i * 45.0

            drawLine(
                c, cx, cy,
                radius * 0.91f,
                radius,
                angle,
                paint(turquoise, 0.8f)
            )
        }

        val cal = Calendar.getInstance()

        val seconds =
            cal.get(Calendar.HOUR_OF_DAY) * 3600.0 +
            cal.get(Calendar.MINUTE) * 60.0 +
            cal.get(Calendar.SECOND)

        // Day begins at 6 PM

        val secondsFromSixPM =
            (seconds + 21600.0) % 86400.0

        val quarter =
            (secondsFromSixPM / 21600.0).toInt() + 1

        val pahar =
            (secondsFromSixPM / 10800.0).toInt() + 1

        // Daily moving indicator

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
            paint(turquoise, 1.3f)
        )

        // Current quarter and Pahar

        c.drawText(
            "QUARTER $quarter",
            cx,
            cy - r * 0.18f,
            text(brightGold, r * 0.047f, true)
        )

        c.drawText(
            "PAHAR $pahar / 8",
            cx,
            cy - r * 0.105f,
            text(turquoise, r * 0.041f, true)
        )
    }

    // MAIN CLOCK HANDS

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

        // One revolution = six hours
        // The cycle starts at 6 PM.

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
            -90.0 +
            (minute * 60.0 + second) / 3600.0 * 360.0

        drawHand(
            c, cx, cy,
            r * 0.57f,
            minuteAngle,
            ivory,
            r * 0.010f
        )

        // Second hand

        val secondAngle = -90.0 + second * 6.0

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

    // CENTRAL MEDALLION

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

        c.drawCircle(
            cx, cy, r * 0.045f,
            paint(turquoise, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            cx, cy, r * 0.018f,
            paint(ivory, 1f, Paint.Style.FILL)
        )
    }

    // DIGITAL TIME AND INSCRIPTION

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
