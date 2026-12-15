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
        val fine = checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fine && !coarse) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                101
            )
        } else {
            readLocation()
        }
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
            grantResults.any {
                it == PackageManager.PERMISSION_GRANTED
            }) {
            readLocation()
        }
    }

    private fun readLocation() {
        try {
            val manager = getSystemService(
                Context.LOCATION_SERVICE
            ) as LocationManager

            val providers = manager.getProviders(true)
            var best: Location? = null

            for (provider in providers) {
                val location = manager.getLastKnownLocation(provider)

                if (location != null &&
                    (best == null || location.accuracy < best.accuracy)
                ) {
                    best = location
                }
            }

            if (best != null) {
                clock.setLocation(
                    best.latitude,
                    best.longitude
                )
            }
        } catch (_: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        if (::clock.isInitialized) requestLocation()
    }
}

class JafariyehView(context: Context) : View(context) {

    private val background = Color.rgb(7, 25, 32)
    private val dark = Color.rgb(4, 17, 23)
    private val gold = Color.rgb(218, 180, 105)
    private val cream = Color.rgb(245, 226, 190)
    private val turquoise = Color.rgb(34, 125, 125)
    private val red = Color.rgb(170, 65, 55)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var latitude = 34.08
    private var longitude = 74.83

    private var screen = 0

    private val stars = listOf(
        Pair(101.287, -16.716),
        Pair(279.234, 38.783),
        Pair(213.915, 19.182),
        Pair(79.172, 45.998),
        Pair(78.634, -8.202),
        Pair(88.793, 7.407),
        Pair(297.696, 8.868),
        Pair(201.298, -11.161),
        Pair(310.358, 45.280)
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

        canvas.drawColor(background)

        if (screen == 0) {
            drawQuadrans(canvas, w, h)
        } else {
            drawAstrolabe(canvas, w, h)
        }

        drawNavigation(canvas, w, h)
    }

    // ================================================
    // QUADRANS VI
    // ================================================

    private fun drawQuadrans(
        canvas: Canvas,
        w: Float,
        h: Float
    ) {
        val cx = w / 2f
        val cy = h * 0.42f
        val r = min(w * 0.39f, h * 0.32f)

        drawBackgroundOrnament(canvas, cx, cy, r)

        paint.style = Paint.Style.STROKE
        paint.color = gold
        paint.strokeWidth = 4f
        canvas.drawCircle(cx, cy, r + 12f, paint)

        paint.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r - 8f, paint)

        // Four divisions
        for (i in 0..3) {
            val a = Math.toRadians(i * 90.0 - 90.0)
            val x = cx + cos(a).toFloat() * r
            val y = cy + sin(a).toFloat() * r

            paint.color = gold
            paint.strokeWidth = 2f
            canvas.drawLine(cx, cy, x, y, paint)
        }

        // Persian numerals: ۶ at top, then ۱ to ۵ clockwise
        val numerals = listOf("۶", "۱", "۲", "۳", "۴", "۵")

        paint.style = Paint.Style.FILL
        paint.color = cream
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.15f
        paint.typeface = Typeface.create("serif", Typeface.BOLD)

        for (i in numerals.indices) {
            val a = Math.toRadians(i * 60.0 - 90.0)
            val nr = r * 0.78f
            val x = cx + cos(a).toFloat() * nr
            val y = cy + sin(a).toFloat() * nr

            canvas.drawText(
                numerals[i],
                x,
                y + paint.textSize * 0.35f,
                paint
            )
        }

        // Four day quarters
        val labels = listOf("I", "II", "III", "IV")

        paint.textSize = r * 0.075f
        paint.color = gold

        for (i in 0..3) {
            val a = Math.toRadians(i * 90.0 - 45.0)
            val lr = r * 0.42f
            val x = cx + cos(a).toFloat() * lr
            val y = cy + sin(a).toFloat() * lr

            canvas.drawText(labels[i], x, y, paint)
        }

        // Time and quarter
        val now = Calendar.getInstance()

        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)
        val second = now.get(Calendar.SECOND)

        val quarter = ((hour + 6) % 24) / 6
        val startHour = (18 + quarter * 6) % 24

        val elapsed =
            ((hour - startHour + 24) % 24) * 3600.0 +
            minute * 60.0 + second

        val fraction = elapsed / 21600.0
        val handAngle = Math.toRadians(-90.0 + fraction * 360.0)

        val hx = cx + cos(handAngle).toFloat() * r * 0.68f
        val hy = cy + sin(handAngle).toFloat() * r * 0.68f

        paint.color = cream
        paint.strokeWidth = 5f
        canvas.drawLine(cx, cy, hx, hy, paint)

        paint.style = Paint.Style.FILL
        paint.color = red
        canvas.drawCircle(cx, cy, 10f, paint)

        paint.color = gold
        canvas.drawCircle(cx, cy, 4f, paint)

        // Season
        val month = now.get(Calendar.MONTH)
        val day = now.get(Calendar.DAY_OF_MONTH)

        val season = when (month) {
            2, 3, 4 -> "SPRING"
            5, 6, 7 -> "SUMMER"
            8, 9, 10 -> "AUTUMN"
            else -> "WINTER"
        }

        val quarterText = listOf(
            "I  |  18:00 - 00:00",
            "II |  00:00 - 06:00",
            "III | 06:00 - 12:00",
            "IV |  12:00 - 18:00"
        )[quarter]

        paint.textAlign = Paint.Align.CENTER
        paint.color = cream
        paint.textSize = 22f
        paint.typeface = Typeface.create("serif", Typeface.BOLD)

        canvas.drawText("JAFARIYEH", cx, h * 0.80f, paint)

        paint.textSize = 15f
        paint.color = gold
        canvas.drawText(quarterText, cx, h * 0.845f, paint)

        paint.textSize = 16f
        paint.color = cream
        canvas.drawText(
            "$season  |  $day ${monthName(month)}",
            cx,
            h * 0.885f,
            paint
        )

        paint.textSize = 14f
        val time = String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            hour, minute, second
        )

        canvas.drawText(time, cx, h * 0.92f, paint)
    }

    private fun monthName(month: Int): String {
        val names = arrayOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )
        return names[month]
    }

    // ================================================
    // ASTROLABE SCREEN
    // ================================================

    private fun drawAstrolabe(
        canvas: Canvas,
        w: Float,
        h: Float
    ) {
        val cx = w / 2f
        val cy = h * 0.42f
        val r = min(w * 0.39f, h * 0.32f)

        drawBackgroundOrnament(canvas, cx, cy, r)

        paint.style = Paint.Style.STROKE
        paint.color = gold
        paint.strokeWidth = 3f

        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r * 0.66f, paint)
        canvas.drawCircle(cx, cy, r * 0.33f, paint)

        paint.color = turquoise
        paint.strokeWidth = 1f
        canvas.drawCircle(cx, cy, r * 0.83f, paint)

        // Altitude circles
        canvas.drawCircle(cx, cy, r * 0.5f, paint)

        // Compass directions
        val directions = listOf("N", "E", "S", "W")

        paint.style = Paint.Style.FILL
        paint.color = cream
        paint.textSize = 19f
        paint.textAlign = Paint.Align.CENTER

        for (i in 0..3) {
            val a = Math.toRadians(i * 90.0)
            val x = cx + sin(a).toFloat() * (r + 19f)
            val y = cy - cos(a).toFloat() * (r + 19f)

            canvas.drawText(directions[i], x, y + 6f, paint)
        }

        // Sun
        val sun = solarCoordinates()
        val lst = localSiderealTime()

        val sunPos = horizontalCoordinates(
            sun.first,
            sun.second,
            lst
        )

        drawCelestialObject(
            canvas, cx, cy, r,
            sunPos.first, sunPos.second,
            gold, 9f, "SUN"
        )

        // Stars
        for (star in stars) {
            val pos = horizontalCoordinates(
                star.first,
                star.second,
                lst
            )

            drawCelestialObject(
                canvas, cx, cy, r,
                pos.first, pos.second,
                cream, 4f, ""
            )
        }

        // Schematic Moon position
        val moonPos = horizontalCoordinates(
            (sun.first + 45.0) % 360.0,
            sun.second + 5.0,
            lst
        )

        drawCelestialObject(
            canvas, cx, cy, r,
            moonPos.first, moonPos.second,
            turquoise, 7f, "MOON*"
        )

        paint.textAlign = Paint.Align.CENTER
        paint.color = cream
        paint.textSize = 20f
        paint.typeface = Typeface.create("serif", Typeface.BOLD)

        canvas.drawText(
            "FALAK  |  UNIVERSAL SKY",
            cx,
            h * 0.80f,
            paint
        )

        paint.textSize = 14f
        paint.color = gold

        canvas.drawText(
            String.format(
                Locale.US,
                "LAT %.2f°   LON %.2f°",
                latitude,
                longitude
            ),
            cx,
            h * 0.845f,
            paint
        )

        paint.color = cream
        paint.textSize = 13f

        canvas.drawText(
            "NORTH  EAST  SOUTH  WEST",
            cx,
            h * 0.885f,
            paint
        )

        paint.textSize = 11f

        canvas.drawText(
            "Approximate celestial projection | Moon schematic",
            cx,
            h * 0.92f,
            paint
        )
    }

    private fun drawCelestialObject(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        altitude: Double,
        azimuth: Double,
        color: Int,
        size: Float,
        label: String
    ) {
        if (altitude < 0.0) return

        val distance = r * (90.0 - altitude) / 90.0
        val a = Math.toRadians(azimuth)

        val x = cx + sin(a).toFloat() * distance.toFloat()
        val y = cy - cos(a).toFloat() * distance.toFloat()

        paint.style = Paint.Style.FILL
        paint.color = color

        canvas.drawCircle(x, y, size, paint)

        if (label.isNotEmpty()) {
            paint.color = cream
            paint.textSize = 11f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(label, x + 10f, y - 7f, paint)
        }
    }

    // ================================================
    // ASTRONOMICAL CALCULATIONS
    // ================================================

    private fun solarCoordinates(): Pair<Double, Double> {
        val jd =
            System.currentTimeMillis() / 86400000.0 +
            2440587.5

        val n = jd - 2451545.0

        val meanLongitude =
            (280.460 + 0.9856474 * n) % 360.0

        val meanAnomaly = Math.toRadians(
            (357.528 + 0.9856003 * n) % 360.0
        )

        val longitude =
            meanLongitude +
            1.915 * sin(meanAnomaly) +
            0.020 * sin(2.0 * meanAnomaly)

        val obliquity = Math.toRadians(23.439)
        val lambda = Math.toRadians(longitude)

        val ra = atan2(
            cos(obliquity) * sin(lambda),
            cos(lambda)
        )

        val dec = asin(
            sin(obliquity) * sin(lambda)
        )

        return Pair(
            (Math.toDegrees(ra) + 360.0) % 360.0,
            Math.toDegrees(dec)
        )
    }

    private fun localSiderealTime(): Double {
        val jd =
            System.currentTimeMillis() / 86400000.0 +
            2440587.5

        val t = (jd - 2451545.0) / 36525.0

        val gmst =
            280.46061837 +
            360.98564736629 * (jd - 2451545.0) +
            0.000387933 * t * t -
            t * t * t / 38710000.0

        return (gmst + longitude + 360.0) % 360.0
    }

    private fun horizontalCoordinates(
        ra: Double,
        dec: Double,
        lst: Double
    ): Pair<Double, Double> {
        val lat = Math.toRadians(latitude)
        val declination = Math.toRadians(dec)

        val hourAngle = Math.toRadians(
            ((lst - ra + 540.0) % 360.0) - 180.0
        )

        val sinAltitude =
            sin(lat) * sin(declination) +
            cos(lat) * cos(declination) * cos(hourAngle)

        val altitude = asin(
            sinAltitude.coerceIn(-1.0, 1.0)
        )

        val azimuth = atan2(
            sin(hourAngle),
            cos(hourAngle) * sin(lat) -
            tan(declination) * cos(lat)
        ) + PI

        return Pair(
            Math.toDegrees(altitude),
            (Math.toDegrees(azimuth) + 360.0) % 360.0
        )
    }

    // ================================================
    // ORNAMENTAL BACKGROUND
    // ================================================

    private fun drawBackgroundOrnament(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        paint.style = Paint.Style.FILL
        paint.color = dark
        canvas.drawCircle(cx, cy, r + 28f, paint)

        paint.style = Paint.Style.STROKE
        paint.color = turquoise
        paint.strokeWidth = 2f
        canvas.drawCircle(cx, cy, r + 24f, paint)

        paint.color = gold
        paint.strokeWidth = 1f

        for (i in 0 until 8) {
            val a1 = Math.toRadians(i * 45.0)
            val a2 = Math.toRadians((i + 1) * 45.0)

            val x1 = cx + cos(a1).toFloat() * (r + 17f)
            val y1 = cy + sin(a1).toFloat() * (r + 17f)

            val x2 = cx + cos(a2).toFloat() * (r + 17f)
            val y2 = cy + sin(a2).toFloat() * (r + 17f)

            canvas.drawLine(x1, y1, x2, y2, paint)
        }

        paint.style = Paint.Style.FILL
    }

    // ================================================
    // NAVIGATION
    // ================================================

    private fun drawNavigation(
        canvas: Canvas,
        w: Float,
        h: Float
    ) {
        paint.style = Paint.Style.FILL
        paint.color = dark

        canvas.drawRect(
            0f,
            h - 75f,
            w,
            h,
            paint
        )

        val y1 = h - 60f
        val y2 = h - 25f

        paint.color = if (screen == 0) gold else turquoise

        canvas.drawRoundRect(
            w * 0.12f,
            y1,
            w * 0.46f,
            y2,
            10f,
            10f,
            paint
        )

        paint.color = if (screen == 1) gold else turquoise

        canvas.drawRoundRect(
            w * 0.54f,
            y1,
            w * 0.88f,
            y2,
            10f,
            10f,
            paint
        )

        paint.color = cream
        paint.textSize = 13f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT_BOLD

        canvas.drawText(
            "QUADRANS VI",
            w * 0.29f,
            h - 37f,
            paint
        )

        canvas.drawText(
            "ASTROLABE",
            w * 0.71f,
            h - 37f,
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            if (event.y > height - 80f) {
                screen = if (event.x < width / 2f) 0 else 1
                invalidate()
                return true
            }
        }
        return true
    }
}
