package org.jafariyeh.quadransvi

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent
import android.os.Handler
import android.os.Looper
import kotlin.math.*
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var clock: JafariyehView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        clock = JafariyehView(this)
        setContentView(clock)

        requestLocation()
        handler.post(object : Runnable {
            override fun run() {
                clock.invalidate()
                handler.postDelayed(this, 1000)
            }
        })
    }

    private fun requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ), 101
            )
            return
        }

        readLocation()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 101 &&
            grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            readLocation()
        }
    }

    private fun readLocation() {
        try {
            val manager =
                getSystemService(Context.LOCATION_SERVICE) as LocationManager

            val providers = manager.getProviders(true)

            var best: Location? = null

            for (provider in providers) {
                val location = manager.getLastKnownLocation(provider)
                if (location != null &&
                    (best == null ||
                     location.accuracy < best.accuracy)) {
                    best = location
                }
            }

            if (best != null) {
                clock.setLocation(best.latitude, best.longitude)
            }
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        if (::clock.isInitialized) requestLocation()
    }
}

class JafariyehView(context: Context) : View(context) {

    private val bg = Color.rgb(8, 27, 34)
    private val deep = Color.rgb(5, 19, 25)
    private val gold = Color.rgb(218, 177, 94)
    private val paleGold = Color.rgb(245, 218, 155)
    private val turquoise = Color.rgb(28, 119, 119)
    private val cream = Color.rgb(239, 226, 194)
    private val red = Color.rgb(174, 74, 61)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2f
        textSize = 24f
    }

    private var latitude = 34.08
    private var longitude = 74.83

    private var screen = 0

    private val calendar = Calendar.getInstance()

    private data class Star(
        val name: String,
        val ra: Double,
        val dec: Double
    )

    private val stars = listOf(
        Star("Sirius", 101.287, -16.716),
        Star("Vega", 279.234, 38.783),
        Star("Arcturus", 213.915, 19.182),
        Star("Capella", 79.172, 45.998),
        Star("Rigel", 78.634, -8.202),
        Star("Betelgeuse", 88.793, 7.407),
        Star("Altair", 297.696, 8.868),
        Star("Spica", 201.298, -11.161),
        Star("Deneb", 310.358, 45.280)
    )

    fun setLocation(lat: Double, lon: Double) {
        latitude = lat
        longitude = lon
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawColor(bg)

        if (screen == 0) {
            drawQuadrans(canvas, w, h)
        } else {
            drawAstrolabe(canvas, w, h)
        }

        drawNavigation(canvas, w, h)
    }

    // ------------------------------------------------
    // QUADRANS VI
    // ------------------------------------------------

    private fun drawQuadrans(canvas: Canvas, w: Float, h: Float) {

        val cx = w / 2f
        val cy = h * 0.43f
        val radius = min(w * 0.39f, h * 0.34f)

        drawBackgroundOrnament(canvas, cx, cy, radius)

        // Outer ornamental rings
        p.style = Paint.Style.STROKE
        p.strokeWidth = 5f
        p.color = gold
        canvas.drawCircle(cx, cy, radius + 13f, p)

        p.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, radius + 5f, p)

        p.color = turquoise
        p.strokeWidth = 3f
        canvas.drawCircle(cx, cy, radius, p)

        p.color = gold
        p.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, radius - 8f, p)

        // Four six-hour quarters
        for (i in 0..3) {
            val angle = Math.toRadians(i * 90.0 - 90.0)
            val x = cx + cos(angle).toFloat() * radius
            val y = cy + sin(angle).toFloat() * radius

            p.color = gold
            p.strokeWidth = 2f
            canvas.drawLine(cx, cy, x, y, p)
        }

        // Persian numerals: ۶, ۱, ۲, ۳, ۴, ۵
        val numerals = listOf("۶", "۱", "۲", "۳", "۴", "۵")

        p.color = cream
        p.textSize = radius * 0.14f
        p.typeface = Typeface.create(
            "serif", Typeface.BOLD
        )
        p.textAlign = Paint.Align.CENTER

        for (i in numerals.indices) {
            val angle = Math.toRadians(i * 60.0 - 90.0)

            val r = radius * 0.79f

            val x = cx + cos(angle).toFloat() * r
            val y = cy + sin(angle).toFloat() * r

            canvas.drawText(
                numerals[i],
                x,
                y + p.textSize * 0.34f,
                p
            )
        }

        // Quarter labels
        val quarters = listOf("I", "II", "III", "IV")

        p.textSize = radius * 0.075f
        p.color = paleGold
        p.typeface = Typeface.DEFAULT_BOLD

        for (i in 0..3) {
            val angle = Math.toRadians(i * 90.0 - 45.0)
            val r = radius * 0.42f

            val x = cx + cos(angle).toFloat() * r
            val y = cy + sin(angle).toFloat() * r

            canvas.drawText(
                quarters[i],
                x,
                y,
                p
            )
        }

        // Current six-hour hand
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)

        val quarter = ((hour + 6) % 24) / 6

        val startHour = (18 + quarter * 6) % 24

        val elapsed =
            ((hour - startHour + 24) % 24) * 3600.0 +
            minute * 60.0 + second

        val fraction = elapsed / 21600.0

        val handAngle =
            Math.toRadians(-90.0 + fraction * 360.0)

        val handLength = radius * 0.69f

        val hx = cx + cos(handAngle).toFloat() * handLength
        val hy = cy + sin(handAngle).toFloat() * handLength

        p.color = paleGold
        p.strokeWidth = 5f
        p.strokeCap = Paint.Cap.ROUND

        canvas.drawLine(cx, cy, hx, hy, p)

        // Decorative counterweight
        p.color = red
        canvas.drawCircle(
            cx - cos(handAngle).toFloat() * radius * 0.15f,
            cy - sin(handAngle).toFloat() * radius * 0.15f,
            5f,
            p
        )

        // Central boss
        p.color = gold
        p.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, 11f, p)

        p.color = deep
        canvas.drawCircle(cx, cy, 5f, p)

        // Information below dial
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val season = when (month) {
            2, 3, 4 -> "SPRING"
            5, 6, 7 -> "SUMMER"
            8, 9, 10 -> "AUTUMN"
            else -> "WINTER"
        }

        val quarterName = listOf(
            "I  ·  18:00 – 00:00",
            "II ·  00:00 – 06:00",
            "III · 06:00 – 12:00",
            "IV · 12:00 – 18:00"
        )[quarter]

        p.textAlign = Paint.Align.CENTER
        p.color = paleGold
        p.textSize = 22f
        p.typeface = Typeface.create("serif", Typeface.BOLD)

        canvas.drawText(
            "JAFARIYEH",
            cx,
            h * 0.825f,
            p
        )

        p.textSize = 15f
        p.color = cream

        canvas.drawText(
            quarterName,
            cx,
            h * 0.86f,
            p
        )

        p.color = gold
        p.textSize = 17f

        canvas.drawText(
            "$season  ·  ${day} ${monthName(month)}",
            cx,
            h * 0.895f,
            p
        )

        p.color = cream
        p.textSize = 13f

        canvas.drawText(
            String.format(
                Locale.getDefault(),
                "%02d:%02d:%02d",
                hour, minute, second
            ),
            cx,
            h * 0.925f,
            p
        )
    }

    private fun monthName(month: Int): String {
        return arrayOf(
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
        )[month]
    }

    // ------------------------------------------------
    // ASTROLABE / LOCAL SKY
    // ------------------------------------------------

    private fun drawAstrolabe(canvas: Canvas, w: Float, h: Float) {

        val cx = w / 2f
        val cy = h * 0.44f
        val radius = min(w * 0.40f, h * 0.34f)

        drawBackgroundOrnament(canvas, cx, cy, radius)

        p.style = Paint.Style.STROKE
        p.color = gold
        p.strokeWidth = 4f
        canvas.drawCircle(cx, cy, radius, p)

        p.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, radius * 0.96f, p)
        canvas.drawCircle(cx, cy, radius * 0.66f, p)
        canvas.drawCircle(cx, cy, radius * 0.33f, p)

        // Altitude circles
        for (alt in listOf(30, 60)) {
            val r = radius * (90 - alt) / 90f
            p.color = turquoise
            p.strokeWidth = 1f
            canvas.drawCircle(cx, cy, r, p)
        }

        // Cardinal directions
        val directions = listOf("N", "E", "S", "W")

        p.color = paleGold
        p.textSize = 19f
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.DEFAULT_BOLD

        for (i in 0..3) {
            val angle = Math.toRadians(i * 90.0)
            val x = cx + sin(angle).toFloat() * (radius +
