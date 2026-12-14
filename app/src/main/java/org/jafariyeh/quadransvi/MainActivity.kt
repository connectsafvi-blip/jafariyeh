package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(JafariyehClock(this))
    }
}

class JafariyehClock(context: android.content.Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val gold = Color.rgb(211, 174, 103)
    private val paleGold = Color.rgb(242, 220, 169)
    private val turquoise = Color.rgb(65, 194, 183)
    private val background = Color.rgb(8, 19, 36)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        val cx = w / 2f
        val cy = h / 2f - 15f

        val radius = min(w, h) * 0.34f

        canvas.drawColor(background)

        drawBackgroundOrnaments(canvas, cx, cy, radius)
        drawDial(canvas, cx, cy, radius)
        drawNumerals(canvas, cx, cy, radius)
        drawQuarterMarkers(canvas, cx, cy, radius)
        drawHands(canvas, cx, cy, radius)
        drawCentre(canvas, cx, cy, radius)
        drawFooter(canvas, cx, h)

        postInvalidateDelayed(1000)
    }

    private fun drawBackgroundOrnaments(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        paint.color = Color.rgb(43, 66, 83)

        canvas.drawCircle(cx, cy, r * 1.28f, paint)
        canvas.drawCircle(cx, cy, r * 1.34f, paint)

        for (i in 0 until 24) {
            canvas.save()
            canvas.rotate(i * 15f, cx, cy)

            paint.color = gold
            paint.strokeWidth = 1.5f

            val path = Path()
            path.moveTo(cx, cy - r * 1.34f)
            path.quadTo(
                cx + r * 0.035f,
                cy - r * 1.23f,
                cx,
                cy - r * 1.13f
            )
            path.quadTo(
                cx - r * 0.035f,
                cy - r * 1.23f,
                cx,
                cy - r * 1.34f
            )

            canvas.drawPath(path, paint)
            canvas.restore()
        }
    }

    private fun drawDial(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        paint.style = Paint.Style.STROKE
        paint.color = gold
        paint.strokeWidth = 4f

        canvas.drawCircle(cx, cy, r, paint)

        paint.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, r * 0.92f, paint)
        canvas.drawCircle(cx, cy, r * 0.80f, paint)
        canvas.drawCircle(cx, cy, r * 0.59f, paint)

        // Outer astronomical graduations
        for (i in 0 until 120) {
            val angle = Math.toRadians(i * 3.0 - 90.0)

            val outer = r * 0.99f
            val inner = if (i % 5 == 0) r * 0.90f else r * 0.95f

            paint.color = if (i % 5 == 0) gold else Color.rgb(119, 133, 143)
            paint.strokeWidth = if (i % 5 == 0) 2.5f else 1f

            canvas.drawLine(
                cx + (outer * cos(angle)).toFloat(),
                cy + (outer * sin(angle)).toFloat(),
                cx + (inner * cos(angle)).toFloat(),
                cy + (inner * sin(angle)).toFloat(),
                paint
            )
        }

        // Six principal divisions
        for (i in 0 until 6) {
            val angle = Math.toRadians(i * 60.0 - 90.0)

            paint.color = paleGold
            paint.strokeWidth = 3f

            canvas.drawLine(
                cx + (r * 0.80f * cos(angle)).toFloat(),
                cy + (r * 0.80f * sin(angle)).toFloat(),
                cx + (r * 0.92f * cos(angle)).toFloat(),
                cy + (r * 0.92f * sin(angle)).toFloat(),
                paint
            )
        }

        // Inner decorative ring
        paint.color = gold
        paint.strokeWidth = 1f
        canvas.drawCircle(cx, cy, r * 0.48f, paint)
    }

    private fun drawNumerals(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val numbers = listOf("۶", "۱", "۲", "۳", "۴", "۵")

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.16f
        paint.color = paleGold

        for (i in 0 until 6) {
            val angle = Math.toRadians(i * 60.0 - 90.0)

            val x = cx + (r * 0.69f * cos(angle)).toFloat()
            val y = cy + (r * 0.69f * sin(angle)).toFloat()

            canvas.drawText(numbers[i], x, y + r * 0.045f, paint)
        }

        paint.textSize = r * 0.075f
        paint.color = gold

        canvas.drawText("JAFARIYEH", cx, cy - r * 0.22f, paint)

        paint.textSize = r * 0.055f
        paint.color = paleGold

        canvas.drawText("QUADRANS VI", cx, cy + r * 0.29f, paint)
    }

    private fun drawQuarterMarkers(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val labels = listOf("SPRING", "SUMMER", "AUTUMN", "WINTER")

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.055f
        paint.color = turquoise

        for (i in 0 until 4) {
            val angle = Math.toRadians(i * 90.0 - 90.0)

            val x = cx + (r * 1.13f * cos(angle)).toFloat()
            val y = cy + (r * 1.13f * sin(angle)).toFloat()

            canvas.drawText(labels[i], x, y + r * 0.025f, paint)
        }
    }

    private fun drawHands(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val now = Calendar.getInstance()

        // Annual progression
        val yearStart = now.clone() as Calendar
        yearStart.set(Calendar.DAY_OF_YEAR, 1)
        yearStart.set(Calendar.HOUR_OF_DAY, 0)
        yearStart.set(Calendar.MINUTE, 0)
        yearStart.set(Calendar.SECOND, 0)
        yearStart.set(Calendar.MILLISECOND, 0)

        val nextYear = yearStart.clone() as Calendar
        nextYear.add(Calendar.YEAR, 1)

        val yearProgress =
            (now.timeInMillis - yearStart.timeInMillis).toFloat() /
            (nextYear.timeInMillis - yearStart.timeInMillis).toFloat()

        val yearAngle = yearProgress * 360f - 90f

        // Daily progression
        val dayProgress =
            (now.get(Calendar.HOUR_OF_DAY) * 3600f +
             now.get(Calendar.MINUTE) * 60f +
             now.get(Calendar.SECOND) +
             now.get(Calendar.MILLISECOND) / 1000f) / 86400f

        val dayAngle = dayProgress * 360f - 90f

        // Annual golden hand
        drawHand(
            canvas,
            cx,
            cy,
            r * 0.96f,
            yearAngle,
            gold,
            5f
        )

        // Daily turquoise hand
        drawHand(
            canvas,
            cx,
            cy,
            r * 0.53f,
            dayAngle,
            turquoise,
            4f
        )
    }

    private fun drawHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angleDegrees: Float,
        color: Int,
        thickness: Float
    ) {
        val angle = Math.toRadians(angleDegrees.toDouble())

        val x = cx + (length * cos(angle)).toFloat()
        val y = cy + (length * sin(angle)).toFloat()

        paint.color = color
        paint.strokeWidth = thickness
        paint.strokeCap = Paint.Cap.ROUND
        paint.style = Paint.Style.STROKE

        canvas.drawLine(cx, cy, x, y, paint)

        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, thickness * 1.8f, paint)
    }

    private fun drawCentre(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        paint.style = Paint.Style.FILL
        paint.color = background
        canvas.drawCircle(cx, cy, r * 0.085f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = gold
        canvas.drawCircle(cx, cy, r * 0.085f, paint)

        paint.style = Paint.Style.FILL
        paint.color = paleGold
        canvas.drawCircle(cx, cy, r * 0.035f, paint)

        paint.color = turquoise
        canvas.drawCircle(cx, cy, r * 0.012f, paint)
    }

    private fun drawFooter(
        canvas: Canvas,
        cx: Float,
        height: Float
    ) {
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 15f
        paint.color = paleGold

        canvas.drawText(
            "TIME  ·  COSMOS  ·  HARMONY",
            cx,
            height - 48f,
            paint
        )

        paint.textSize = 11f
        paint.color = turquoise

        canvas.drawText(
            "THE ASTRONOMICAL DIAL",
            cx,
            height - 28f,
            paint
        )
    }
}
