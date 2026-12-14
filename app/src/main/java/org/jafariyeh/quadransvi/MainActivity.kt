package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.content.Context
import kotlin.math.*
import java.util.Calendar

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(12, 22, 39)
        window.navigationBarColor = Color.rgb(12, 22, 39)

        setContentView(JafariyehClock(this))
    }
}

class JafariyehClock(context: Context) : View(context) {

    // SAFAVID COLOUR PALETTE

    private val lapis = Color.rgb(13, 35, 76)
    private val deepBlue = Color.rgb(9, 24, 49)
    private val turquoise = Color.rgb(32, 139, 145)
    private val gold = Color.rgb(204, 165, 91)
    private val brightGold = Color.rgb(237, 204, 137)
    private val ivory = Color.rgb(245, 232, 205)
    private val red = Color.rgb(157, 64, 58)
    private val green = Color.rgb(65, 117, 88)

    private val serif = Typeface.create(
        "serif",
        Typeface.NORMAL
    )

    private fun p(
        colour: Int,
        width: Float = 1f,
        style: Paint.Style = Paint.Style.STROKE
    ): Paint {

        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colour
            strokeWidth = width
            this.style = style
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private fun textPaint(
        colour: Int,
        size: Float,
        bold: Boolean = false
    ): Paint {

        return p(colour, 1f, Paint.Style.FILL).apply {
            textSize = size
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                "serif",
                if (bold) Typeface.BOLD else Typeface.NORMAL
            )
        }
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f

        val r = min(width, height) * 0.34f

        canvas.drawColor(deepBlue)

        // MAIN DESIGN SEQUENCE

        drawBackground(canvas, cx, cy, r)

        drawOuterFrame(canvas, cx, cy, r)

        drawSafavidOrnaments(canvas, cx, cy, r)

        drawAnnualQuadrant(canvas, cx, cy, r)

        drawMainDial(canvas, cx, cy, r)

        drawSixfoldGeometry(canvas, cx, cy, r)

        drawNumerals(canvas, cx, cy, r)

        drawDailyQuadrant(canvas, cx, cy, r)

        drawClockHands(canvas, cx, cy, r)

        drawCentralMedallion(canvas, cx, cy, r)

        drawInscription(canvas, cx, cy, r)

        postInvalidateDelayed(1000)
    }

    // 1. BACKGROUND

    private fun drawBackground(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        c.drawCircle(
            cx, cy, r * 1.38f,
            p(lapis, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            cx, cy, r * 1.38f,
            p(gold, 2f)
        )

        c.drawCircle(
            cx, cy, r * 1.34f,
            p(turquoise, 1.5f)
        )

        // Fine radial engraving

        for (i in 0 until 72) {

            val a = Math.toRadians(i * 5.0)

            val r1 = r * 1.29f
            val r2 = r * 1.33f

            c.drawLine(
                cx + r1 * cos(a).toFloat(),
                cy + r1 * sin(a).toFloat(),
                cx + r2 * cos(a).toFloat(),
                cy + r2 * sin(a).toFloat(),
                p(brightGold, 1f)
            )
        }
    }

    // 2. OUTER SAFAVID FRAME

    private fun drawOuterFrame(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        val radii = listOf(
            1.30f, 1.27f, 1.22f,
            1.18f, 1.13f, 1.08f
        )

        for ((i, radius) in radii.withIndex()) {

            val colour =
                if (i % 2 == 0) gold else turquoise

            c.drawCircle(
                cx, cy, r * radius,
                p(colour, if (i == 0) 2.5f else 1.3f)
            )
        }

        // Repeated ornamental dots

        for (i in 0 until 36) {

            val a = Math.toRadians(i * 10.0)

            val x = cx + r * 1.245f * cos(a).toFloat()
            val y = cy + r * 1.245f * sin(a).toFloat()

            c.drawCircle(
                x, y, r * 0.012f,
                p(gold, 1f, Paint.Style.FILL)
            )
        }
    }

    // 3. SAFAVID FLORAL ORNAMENTATION

    private fun drawSafavidOrnaments(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        for (i in 0 until 24) {

            val angle = i * 15f - 90f

            val rad = Math.toRadians(angle.toDouble())

            val x = cx + r * 1.05f * cos(rad).toFloat()
            val y = cy + r * 1.05f * sin(rad).toFloat()

            c.save()

            c.rotate(angle + 90f, x, y)

            // Petal-shaped ornament

            val path = Path()

            path.moveTo(x, y - r * 0.035f)

            path.quadTo(
                x + r * 0.055f,
                y - r * 0.07f,
                x,
                y - r * 0.11f
            )

            path.quadTo(
                x - r * 0.055f,
                y - r * 0.07f,
                x,
                y - r * 0.035f
            )

            path.close()

            c.drawPath(
                path,
                p(gold, 1.2f)
            )

            c.drawCircle(
                x,
                y - r * 0.07f,
                r * 0.009f,
                p(turquoise, 1f, Paint.Style.FILL)
            )

            c.restore()
        }

        // Four larger floral medallions

        for (i in 0 until 4) {

            val angle = Math.toRadians(-45.0 + i * 90.0)

            val x = cx + r * 1.15f * cos(angle).toFloat()
            val y = cy + r * 1.15f * sin(angle).toFloat()

            drawFlower(c, x, y, r * 0.045f)
        }
    }

    private fun drawFlower(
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
                px, py, size * 0.42f,
                p(gold, 1f)
            )
        }

        c.drawCircle(
            x, y, size * 0.30f,
            p(turquoise, 1f, Paint.Style.FILL)
        )
    }

    // 4. ANNUAL QUADRANT

    private fun drawAnnualQuadrant(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        val radius = r * 0.99f

        c.drawCircle(
            cx, cy, radius,
            p(brightGold, 2f)
        )

        c.drawCircle(
            cx, cy, r * 0.96f,
            p(turquoise, 1f)
        )

        // Four seasons

        val seasons = listOf(
            "SPRING",
            "SUMMER",
            "AUTUMN",
            "WINTER"
        )

        val colours = listOf(
            green, turquoise, gold, ivory
        )

        for (i in 0 until 4) {

            val angle = -90.0 + i * 90.0

            val a = Math.toRadians(angle)

            val x = cx + r * 1.055f * cos(a).toFloat()
            val y = cy + r * 1.055f * sin(a).toFloat()

            c.drawText(
                seasons[i],
                x,
                y + r * 0.018f,
                textPaint(colours[i], r * 0.045f, true)
            )

            // Seasonal division

            val boundary = Math.toRadians(-45.0 + i * 90.0)

            val x1 = cx + r * 0.97f * cos(boundary).toFloat()
            val y1 = cy + r * 0.97f * sin(boundary).toFloat()

            val x2 = cx + r * 1.01f * cos(boundary).toFloat()
            val y2 = cy + r * 1.01f * sin(boundary).toFloat()

            c.drawLine(
                x1, y1, x2, y2,
                p(gold, 2f)
            )
        }

        // Annual moving indicator

        val cal = Calendar.getInstance()

        val day = cal.get(Calendar.DAY_OF_YEAR)

        val totalDays = cal.getActualMaximum(
            Calendar.DAY_OF_YEAR
        )

        val progress = day.toFloat() / totalDays

        val angle = Math.toRadians(
            -90.0 + progress * 360.0
        )

        val x = cx + radius * cos(angle).toFloat()
        val y = cy + radius * sin(angle).toFloat()

        c.drawCircle(
            x, y, r * 0.032f,
            p(brightGold, 2f, Paint.Style.FILL)
        )

        c.drawCircle(
            x, y, r * 0.047f,
            p(gold, 2f)
        )
    }

    // 5. MAIN DIAL

    private fun drawMainDial(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        c.drawCircle(
            cx, cy, r * 0.87f,
            p(deepBlue, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            cx, cy, r * 0.87f,
            p(gold, 2.5f)
        )

        c.drawCircle(
            cx, cy, r * 0.83f,
            p(turquoise, 1.5f)
        )

        c.drawCircle(
            cx, cy, r * 0.76f,
            p(gold, 1f)
        )

        // Fine decorative ticks

        for (i in 0 until 60) {

            val angle = Math.toRadians(
                -90.0 + i * 6.0
            )

            val outer = r * 0.80f

            val inner =
                if (i % 5 == 0) r * 0.74f
                else r * 0.775f

            c.drawLine(
                cx + outer * cos(angle).toFloat(),
                cy + outer * sin(angle).toFloat(),
                cx + inner * cos(angle).toFloat(),
                cy + inner * sin(angle).toFloat(),
                p(gold, if (i % 5 == 0) 2f else 0.8f)
            )
        }
    }

    // 6. SIXFOLD SAFAVID GEOMETRY

    private fun drawSixfoldGeometry(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        // Hexagonal framework

        val path = Path()

        for (i in 0 until 6) {

            val angle = Math.toRadians(
                -90.0 + i * 60.0
            )

            val x = cx + r * 0.49f * cos(angle).toFloat()
            val y = cy + r * 0.49f * sin(angle).toFloat()

            if (i == 0) path.moveTo(x, y)
            else path.lineTo(x, y)
        }

        path.close()

        c.drawPath(
            path,
            p(gold, 1.7f)
        )

        // Interlocking sixfold geometry

        for (offset in listOf(0.0, 30.0)) {

            val star = Path()

            for (i in 0 until 6) {

                val angle = Math.toRadians(
                    -90.0 + i * 60.0 + offset
                )

                val x = cx + r * 0.43f * cos(angle).toFloat()
                val y = cy + r * 0.43f * sin(angle).toFloat()

                if (i == 0) star.moveTo(x, y)
                else star.lineTo(x, y)
            }

            star.close()

            c.drawPath(
                star,
                p(turquoise, 1.2f)
            )
        }

        // Radial medallion lines

        for (i in 0 until 12) {

            val angle = Math.toRadians(i * 30.0)

            c.drawLine(
                cx + r * 0.16f * cos(angle).toFloat(),
                cy + r * 0.16f * sin(angle).toFloat(),
                cx + r * 0.39f * cos(angle).toFloat(),
                cy + r * 0.39f * sin(angle).toFloat(),
                p(gold, 0.8f)
            )
        }
    }

    // 7. PERSIAN NUMERALS

    private fun drawNumerals(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        // Six at top, descending clockwise

        val numerals = listOf(
            "۶", "۵", "۴", "۳", "۲", "۱"
        )

        val radius = r * 0.65f

        for (i in numerals.indices) {

            val angle = Math.toRadians(
                -90.0 + i * 60.0
            )

            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()

            c.drawText(
                numerals[i],
                x,
                y + r * 0.045f,
                textPaint(ivory, r * 0.145f, true)
            )

            c.drawCircle(
                cx + r * 0.75f * cos(angle).toFloat(),
                cy + r * 0.75f * sin(angle).toFloat(),
                r * 0.009f,
                p(gold, 1f, Paint.Style.FILL)
            )
        }
    }

    // 8. DAILY QUADRANT

    private fun drawDailyQuadrant(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        val radius = r * 0.53f

        c.drawCircle(
            cx, cy, radius,
            p(turquoise, 1.2f)
        )

        // Four quarters

        for (i in 0 until 4) {

            val angle = Math.toRadians(
                -45.0 + i * 90.0
            )

            val x1 = cx + radius * 0.91f * cos(angle).toFloat()
            val y1 = cy + radius * 0.91f * sin(angle).toFloat()

            val x2 = cx + radius * cos(angle).toFloat()
            val y2 = cy + radius * sin(angle).toFloat()

            c.drawLine(
                x1, y1, x2, y2,
                p(gold, 1.5f)
            )
        }

        val labels = listOf(
            "I", "II", "III", "IV"
        )

        for (i in 0 until 4) {

            val angle = Math.toRadians(
                -90.0 + i * 90.0
            )

            val x = cx + radius * 0.86f * cos(angle).toFloat()
            val y = cy + radius * 0.86f * sin(angle).toFloat()

            c.drawText(
                labels[i],
                x,
                y + r * 0.018f,
                textPaint(gold, r * 0.055f, true)
            )
        }

        // Daily moving indicator

        val cal = Calendar.getInstance()

        val seconds =
            cal.get(Calendar.HOUR_OF_DAY) * 3600.0 +
            cal.get(Calendar.MINUTE) * 60.0 +
            cal.get(Calendar.SECOND)

        val progress = seconds / 86400.0

        val angle = Math.toRadians(
            -90.0 + progress * 360.0
        )

        val x = cx + radius * cos(angle).toFloat()
        val y = cy + radius * sin(angle).toFloat()

        c.drawCircle(
            x, y, r * 0.022f,
            p(brightGold, 1f, Paint.Style.FILL)
        )

        c.drawCircle(
            x, y, r * 0.033f,
            p(turquoise, 1.5f)
        )
    }

    // 9. CLOCK HANDS

    private fun drawClockHands(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        val cal = Calendar.getInstance()

        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val hourAngle =
            (hour % 12) * 30f +
            minute * 0.5f - 90f

        val minuteAngle =
            minute * 6f +
            second * 0.1f - 90f

        val secondAngle =
            second * 6f - 90f

        drawHand(
            c, cx, cy,
            r * 0.35f,
            hourAngle,
            brightGold,
            r * 0.026f
        )

        drawHand(
            c, cx, cy,
            r * 0.48f,
            minuteAngle,
            ivory,
            r * 0.014f
        )

        drawHand(
            c, cx, cy,
            r * 0.58f,
            secondAngle,
            turquoise,
            r * 0.006f
        )
    }

    private fun drawHand(
        c: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angle: Float,
        colour: Int,
        thickness: Float
    ) {

        val rad = Math.toRadians(angle.toDouble())

        val x = cx + length * cos(rad).toFloat()
        val y = cy + length * sin(rad).toFloat()

        c.drawLine(
            cx, cy, x, y,
            p(colour, thickness)
        )

        c.drawCircle(
            x, y, thickness * 1.7f,
            p(colour, 1f, Paint.Style.FILL)
        )
    }

    // 10. CENTRAL SAFAVID MEDALLION

    private fun drawCentralMedallion(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        c.drawCircle(
            cx, cy, r * 0.095f,
            p(gold, 2f, Paint.Style.FILL)
        )

        c.drawCircle(
            cx, cy, r * 0.075f,
            p(lapis, 1f, Paint.Style.FILL)
        )

        drawFlower(
            c, cx, cy, r * 0.055f
        )

        c.drawCircle(
            cx, cy, r * 0.018f,
            p(ivory, 1f, Paint.Style.FILL)
        )
    }

    // 11. INSCRIPTION

    private fun drawInscription(
        c: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {

        c.drawText(
            "JAFARIYEH",
            cx,
            cy + r * 0.25f,
            textPaint(brightGold, r * 0.070f, true)
        )

        c.drawText(
            "QUADRANS VI",
            cx,
            cy + r * 0.34f,
            textPaint(ivory, r * 0.045f)
        )
    }
}
