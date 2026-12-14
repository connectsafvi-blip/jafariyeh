package org.jafariyeh.quadransvi

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(JafariyehClock(this))
    }
}

class JafariyehClock : View {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    constructor(context: android.content.Context) : super(context)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2
        val cy = h / 2
        val radius = minOf(w, h) * 0.38f

        canvas.drawColor(Color.rgb(8, 20, 38))

        paint.color = Color.rgb(205, 169, 95)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        canvas.drawCircle(cx, cy, radius, paint)

        paint.strokeWidth = 2f
        canvas.drawCircle(cx, cy, radius * 0.83f, paint)

        val numbers = listOf("۶", "۱", "۲", "۳", "۴", "۵")

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = radius * 0.17f
        paint.color = Color.rgb(240, 215, 160)

        for (i in 0..5) {
            val angle = Math.toRadians(i * 60.0 - 90.0)
            val x = cx + (radius * 0.68f * kotlin.math.cos(angle)).toFloat()
            val y = cy + (radius * 0.68f * kotlin.math.sin(angle)).toFloat()
            canvas.drawText(numbers[i], x, y + 12f, paint)
        }

        paint.textSize = radius * 0.13f
        paint.color = Color.WHITE
        canvas.drawText("JAFARIYEH", cx, cy - radius * 0.30f, paint)

        paint.textSize = radius * 0.09f
        paint.color = Color.rgb(205, 169, 95)
        canvas.drawText("QUADRANS VI", cx, cy + radius * 0.42f, paint)

        val dayProgress = (
            System.currentTimeMillis() % 86_400_000L
        ).toFloat() / 86_400_000L

        val angle = Math.toRadians(dayProgress * 360.0 - 90.0)

        paint.color = Color.rgb(35, 190, 180)
        paint.style = Paint.Style.FILL

        canvas.drawCircle(
            cx + (radius * 0.90f * kotlin.math.cos(angle)).toFloat(),
            cy + (radius * 0.90f * kotlin.math.sin(angle)).toFloat(),
            9f,
            paint
        )
// Annual progression marker
val now = java.util.Calendar.getInstance()

val yearStart = now.clone() as java.util.Calendar
yearStart.set(java.util.Calendar.DAY_OF_YEAR, 1)
yearStart.set(java.util.Calendar.HOUR_OF_DAY, 0)
yearStart.set(java.util.Calendar.MINUTE, 0)
yearStart.set(java.util.Calendar.SECOND, 0)
yearStart.set(java.util.Calendar.MILLISECOND, 0)

val nextYear = yearStart.clone() as java.util.Calendar
nextYear.add(java.util.Calendar.YEAR, 1)

val yearProgress =
    (now.timeInMillis - yearStart.timeInMillis).toFloat() /
    (nextYear.timeInMillis - yearStart.timeInMillis)

val yearAngle = Math.toRadians(yearProgress * 360.0 - 90.0)

paint.color = Color.rgb(220, 165, 65)

canvas.drawCircle(
    cx + (radius * 1.08f * kotlin.math.cos(yearAngle)).toFloat(),
    cy + (radius * 1.08f * kotlin.math.sin(yearAngle)).toFloat(),
    10f,
    paint
)
        paint.color = Color.rgb(205, 169, 95)
        canvas.drawCircle(cx, cy, 7f, paint)

        paint.textSize = 18f
        paint.color = Color.WHITE
        canvas.drawText(
            "Time · Cosmos · Harmony",
            cx,
            h - 55f,
            paint
        )
    }
}
