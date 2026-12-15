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
import java.text.SimpleDateFormat
import kotlin.math.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 35, 39)
        window.navigationBarColor = Color.rgb(10, 35, 39)
        setContentView(JafariyehInstrument(this))
    }
}

class JafariyehInstrument(context: android.content.Context) : View(context) {

    private val background = Color.rgb(10, 35, 39)
    private val gold = Color.rgb(218, 176, 91)
    private val turquoise = Color.rgb(53, 211, 190)
    private val cream = Color.rgb(244, 226, 184)
    private val muted = Color.rgb(135, 163, 151)
    private val red = Color.rgb(190, 83, 69)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun paint(
        color: Int,
        size: Float = 2f,
        style: Paint.Style = Paint.Style.STROKE
    ) {
        p.color = color
        p.strokeWidth = size
        p.style = style
        p.textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(background)

        val w = width.toFloat()
        val h = height.toFloat()

        val cx = w / 2f
        val cy = h * 0.405f
        val r = min(w * 0.465f, h * 0.345f)

        val now = Calendar.getInstance()

        drawTitle(canvas, cx, h)
        drawOuterSeasonRing(canvas, cx, cy, r, now)
        drawDailyQuarterRing(canvas, cx, cy, r, now)
        drawAstrolabeRing(canvas, cx, cy, r)
        drawClock(canvas, cx, cy, r, now)
        drawInformation(canvas, cx, cy, r, now)

        postInvalidateDelayed(1000)
    }

    private fun drawTitle(canvas: Canvas, cx: Float, h: Float) {
        paint(gold, 2f, Paint.Style.FILL)
        p.textSize = 25f
        canvas.drawText("JAFARIYEH", cx, 42f, p)

        paint(cream, 1f, Paint.Style.FILL)
        p.textSize = 11f
        canvas.drawText("QUADRANS VI  •  ASTROLABE", cx, 63f, p)
    }

    // ------------------------------------------------
    // OUTER RING: FOUR SEASONS AND YEAR MARKER
    // ------------------------------------------------

    private fun drawOuterSeasonRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val radius = r * 0.94f

        val seasons = arrayOf(
            "SPRING",
            "SUMMER",
            "AUTUMN",
            "WINTER"
        )

        for (i in 0..3) {
            val start = -90f + i * 90f

            paint(gold, 4f)
            canvas.drawArc(
                RectF(
                    cx - radius, cy - radius,
                    cx + radius, cy + radius
                ),
                start, 90f, false, p
            )

            val angle = Math.toRadians((start + 45f).toDouble())
            val tx = cx + cos(angle).toFloat() * radius * 0.87f
            val ty = cy + sin(angle).toFloat() * radius * 0.87f

            paint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.052f
            canvas.drawText(seasons[i], tx, ty + 4f, p)
        }

        // Moving year marker
        val yearProgress = getYearProgress(now)
        val markerAngle = -PI / 2.0 + yearProgress * 2.0 * PI

        val mx = cx + cos(markerAngle).toFloat() * radius
        val my = cy + sin(markerAngle).toFloat() * radius

        paint(gold, 2f)
        canvas.drawLine(
            cx + cos(markerAngle).toFloat() * radius * 0.78f,
            cy + sin(markerAngle).toFloat() * radius * 0.78f,
            mx, my, p
        )

        paint(gold, 12f, Paint.Style.FILL)
        canvas.drawCircle(mx, my, 7f, p)

        paint(cream, 2f)
        canvas.drawCircle(mx, my, 11f, p)
    }

    private fun getYearProgress(now: Calendar): Double {
        val year = now.get(Calendar.YEAR)

        fun dateMillis(y: Int, month: Int, day: Int): Long {
            val c = Calendar.getInstance()
            c.clear()
            c.set(y, month, day, 0, 0, 0)
            return c.timeInMillis
        }

        val thisSpring = dateMillis(year, Calendar.MARCH, 20)

        val start = if (now.timeInMillis >= thisSpring) {
            thisSpring
        } else {
            dateMillis(year - 1, Calendar.MARCH, 20)
        }

        val endYear = if (now.timeInMillis >= thisSpring) {
            year + 1
        } else {
            year
        }

        val end = dateMillis(endYear, Calendar.MARCH, 20)

        return (
            (now.timeInMillis - start).toDouble() /
            (end - start).toDouble()
        ).coerceIn(0.0, 0.999999)
    }

    // ------------------------------------------------
    // MIDDLE RING: FOUR DAILY QUARTERS AND DAY MARKER
    // ------------------------------------------------

    private fun drawDailyQuarterRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val radius = r * 0.76f

        val quarters = arrayOf("I", "II", "III", "IV")

        for (i in 0..3) {
            val start = -90f + i * 90f

            paint(turquoise, 3f)
            canvas.drawArc(
                RectF(
                    cx - radius, cy - radius,
                    cx + radius, cy + radius
                ),
                start, 90f, false, p
            )

            val angle = Math.toRadians((start + 45f).toDouble())

            val tx = cx + cos(angle).toFloat() * radius * 0.86f
            val ty = cy + sin(angle).toFloat() * radius * 0.86f

            paint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.075f
            canvas.drawText(quarters[i], tx, ty + 5f, p)
        }

        // The day begins at 18:00.
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)
        val second = now.get(Calendar.SECOND)

        val secondsSinceSixPM =
            ((hour - 18 + 24) % 24) * 3600 +
            minute * 60 + second

        val dayProgress = secondsSinceSixPM / 86400.0
        val angle = -PI / 2.0 + dayProgress * 2.0 * PI

        val mx = cx + cos(angle).toFloat() * radius
        val my = cy + sin(angle).toFloat() * radius

        paint(turquoise, 3f)
        canvas.drawLine(
            cx + cos(angle).toFloat() * radius * 0.79f,
            cy + sin(angle).toFloat() * radius * 0.79f,
            mx, my, p
        )

        paint(turquoise, 12f, Paint.Style.FILL)
        canvas.drawCircle(mx, my, 7f, p)

        paint(cream, 2f)
        canvas.drawCircle(mx, my, 11f, p)
    }

    // ------------------------------------------------
    // ASTROLABE RING
    // ------------------------------------------------

    private fun drawAstrolabeRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val radius = r * 0.55f

        paint(gold, 1.8f)
        canvas.drawCircle(cx, cy, radius, p)

        paint(muted, 1f)
        canvas.drawCircle(cx, cy, radius * 0.83f, p)
        canvas.drawCircle(cx, cy, radius * 0.65f, p)

        // Cardinal directions
        val directions = arrayOf("N", "E", "S", "W")

        for (i in 0..3) {
            val angle = Math.toRadians((-90 + i * 90).toDouble())

            val tx = cx + cos(angle).toFloat() * radius * 0.94f
            val ty = cy + sin(angle).toFloat() * radius * 0.94f

            paint(cream, 1f, Paint.Style.FILL)
            p.textSize = r * 0.075f
            canvas.drawText(directions[i], tx, ty + 4f, p)
        }

        // Altitude reference lines
        for (i in 1..4) {
            paint(muted, 0.8f)
            canvas.drawCircle(
                cx, cy,
                radius * i / 5f,
                p
            )
        }

        paint(gold, 1.5f)
        canvas.drawLine(
            cx - radius, cy,
            cx + radius, cy, p
        )
        canvas.drawLine(
            cx, cy - radius,
            cx, cy + radius, p
        )
    }

    // ------------------------------------------------
    // INNER SIX-HOUR CLOCK
    // ------------------------------------------------

    private fun drawClock(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val radius = r * 0.36f

        paint(gold, 2.5f)
        canvas.drawCircle(cx, cy, radius, p)

        paint(cream, 1f)
        canvas.drawCircle(cx, cy, radius * 0.88f, p)

        // Dial divisions
        for (i in 0..59) {
            val angle = Math.toRadians(-90.0 + i * 6.0)

            val outer = radius * 0.96f
            val inner = if (i % 10 == 0) {
                radius * 0.82f
            } else if (i % 5 == 0) {
                radius * 0.88f
            } else {
                radius * 0.92f
            }

            val x1 = cx + cos(angle).toFloat() * inner
            val y1 = cy + sin(angle).toFloat() * inner
            val x2 = cx + cos(angle).toFloat() * outer
            val y2 = cy + sin(angle).toFloat() * outer

            paint(
                if (i % 10 == 0) gold else muted,
                if (i % 10 == 0) 2f else 0.8f
            )
            canvas.drawLine(x1, y1, x2, y2, p)
        }

        // Persian numerals: 6 at top, then 1–5 clockwise
        val numerals = arrayOf("۶", "۱", "۲", "۳", "۴", "۵")

        for (i in 0..5) {
            val angle = Math.toRadians(-90.0 + i * 60.0)

            val tx = cx + cos(angle).toFloat() * radius * 0.68f
            val ty = cy + sin(angle).toFloat() * radius * 0.68f

            paint(cream, 1f, Paint.Style.FILL)
            p.textSize = radius * 0.25f
            canvas.drawText(numerals[i], tx, ty + radius * 0.08f, p)
        }

        // Six-hour hand
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)
        val second = now.get(Calendar.SECOND)

        val fraction =
            (hour % 6 + minute / 60.0 + second / 3600.0) / 6.0

        val angle = -PI / 2.0 + fraction * 2.0 * PI

        val hx = cx + cos(angle).toFloat() * radius * 0.55f
        val hy = cy + sin(angle).toFloat() * radius * 0.55f

        paint(gold, 4f)
        canvas.drawLine(cx, cy, hx, hy, p)

        paint(red, 3f)
        canvas.drawCircle(hx, hy, 4f, p)

        paint(gold, 1f, Paint.Style.FILL)
        canvas.drawCircle(cx, cy, 7f, p)
    }

    // ------------------------------------------------
    // INFORMATION PANEL
    // ------------------------------------------------

    private fun drawInformation(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        now: Calendar
    ) {
        val y = cy + r + 32f

        val date = SimpleDateFormat(
            "EEEE, d MMMM yyyy",
            Locale.ENGLISH
        ).format(now.time)

        val hour = now.get(Calendar.HOUR_OF_DAY)
        val quarter = ((hour + 6) / 6) % 4

        val quarterNames = arrayOf(
            "I  •  EVENING",
            "II  •  NIGHT",
            "III  •  MORNING",
            "IV  •  AFTERNOON"
        )

        val seasonNames = arrayOf(
            "SPRING",
            "SUMMER",
            "AUTUMN",
            "WINTER"
        )

        val seasonIndex = (getYearProgress(now) * 4).toInt()
            .coerceIn(0, 3)

        paint(gold, 1f, Paint.Style.FILL)
        p.textSize = 16f
        canvas.drawText(
            String.format(
                Locale.ENGLISH,
                "%02d:%02d:%02d",
                hour,
                now.get(Calendar.MINUTE),
                now.get(Calendar.SECOND)
            ),
            cx, y, p
        )

        paint(cream, 1f, Paint.Style.FILL)
        p.textSize = 12f
        canvas.drawText(date, cx, y + 27f, p)

        paint(turquoise, 1f, Paint.Style.FILL)
        p.textSize = 12f
        canvas.drawText(
            "DAY: ${quarterNames[quarter]}",
            cx, y + 52f, p
        )

        paint(gold, 1f, Paint.Style.FILL)
        canvas.drawText(
            "YEAR: ${seasonNames[seasonIndex]}",
            cx, y + 75f, p
        )

        paint(muted, 1f, Paint.Style.FILL)
        p.textSize = 10f
        canvas.drawText(
            "ASTROLABE • SKY REFERENCE",
            cx, y + 103f, p
        )
    }
}
