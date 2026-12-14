package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.View
import java.util.Calendar
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(JafariyehClock(this))
    }
}

class JafariyehClock(context: android.content.Context) : View(context) {

    private val navy = Color.rgb(13, 25, 43)
    private val gold = Color.rgb(207, 169, 91)
    private val ivory = Color.rgb(239, 226, 194)
    private val turquoise = Color.rgb(54, 157, 153)
    private val paleGold = Color.rgb(232, 204, 145)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun paint(color: Int, width: Float = 1f): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = width
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    }

    private fun text(
        canvas: Canvas,
        value: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int
    ) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("serif", Typeface.BOLD)
        }
        canvas.drawText(value, x, y, tp)
    }

    private fun point(
        cx: Float,
        cy: Float,
        radius: Float,
        angle: Double
    ): PointF {
        return PointF(
            cx + radius * cos(angle).toFloat(),
            cy + radius * sin(angle).toFloat()
        )
    }

    private fun line(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r1: Float,
        r2: Float,
        angle: Double,
        color: Int,
        width: Float
    ) {
        val a = point(cx, cy, r1, angle)
        val b = point(cx, cy, r2, angle)
        canvas.drawLine(a.x, a.y, b.x, b.y, paint(color, width))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        val cx = w / 2f
        val cy = h / 2f

        val r = min(w, h) * 0.43f

        canvas.drawColor(navy)

        // Background glow
        p.shader = RadialGradient(
            cx, cy, r * 1.8f,
            intArrayOf(
                Color.rgb(37, 53, 69),
                navy,
                Color.BLACK
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, r * 1.8f, p)
        p.shader = null

        // Outer ornamental borders
        canvas.drawCircle(cx, cy, r * 1.16f, paint(gold, 2f))
        canvas.drawCircle(cx, cy, r * 1.12f, paint(turquoise, 1.5f))
        canvas.drawCircle(cx, cy, r * 1.06f, paint(gold, 1f))

        // Annual quadrant ring
val yearRect = RectF(
    cx - r * 1.04f,
    cy - r * 1.04f,
    cx + r * 1.04f,
    cy + r * 1.04f
)

canvas.drawCircle(cx, cy, r * 0.99f, paint(paleGold, 2f))

val seasons = listOf("SPRING", "SUMMER", "AUTUMN", "WINTER")

val seasonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = gold
    textSize = r * 0.045f
    textAlign = Paint.Align.CENTER
}

for (i in seasons.indices) {
    val angle = i * 90f - 45f
    val rad = Math.toRadians(angle.toDouble())

    val tx = cx + (r * 1.04f * kotlin.math.cos(rad)).toFloat()
    val ty = cy + (r * 1.04f * kotlin.math.sin(rad)).toFloat()

    canvas.drawText(seasons[i], tx, ty, seasonPaint)
}
    }
}
