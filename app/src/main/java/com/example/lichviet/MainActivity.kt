package com.example.lichviet

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : Activity() {

    private var current: LocalDate = LocalDate.now()
    private var lastToday: LocalDate = current

    private lateinit var ivBg: ImageView
    private lateinit var tvMonthYear: TextView
    private lateinit var tvDay: TextView
    private lateinit var tvQuote: TextView
    private lateinit var tvWeekday: OutlineText
    private lateinit var tvDayCanChi: TextView
    private lateinit var tvMonthCanChi: TextView
    private lateinit var tvYearCanChi: TextView
    private lateinit var tvClock: TextView
    private lateinit var tvLunarDay: TextView
    private lateinit var tvLunarMonth: TextView
    private lateinit var tvHoangDao: TextView

    private var quotes: List<String> = emptyList()
    private var backgrounds: List<String> = emptyList()

    private val handler = Handler(Looper.getMainLooper())
    private val clockFmt = SimpleDateFormat("H:mm:ss", Locale.US)
    private val ticker = object : Runnable {
        override fun run() {
            tvClock.text = clockFmt.format(Date())
            handler.postDelayed(this, 1000)
        }
    }

    private var downX = 0f
    private var downY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ivBg = findViewById(R.id.ivBg)
        tvMonthYear = findViewById(R.id.tvMonthYear)
        tvDay = findViewById(R.id.tvDay)
        tvQuote = findViewById(R.id.tvQuote)
        tvWeekday = findViewById(R.id.tvWeekday)
        tvDayCanChi = findViewById(R.id.tvDayCanChi)
        tvMonthCanChi = findViewById(R.id.tvMonthCanChi)
        tvYearCanChi = findViewById(R.id.tvYearCanChi)
        tvClock = findViewById(R.id.tvClock)
        tvLunarDay = findViewById(R.id.tvLunarDay)
        tvLunarMonth = findViewById(R.id.tvLunarMonth)
        tvHoangDao = findViewById(R.id.tvHoangDao)

        setupDecor()

        quotes = loadQuotes()
        backgrounds = loadBackgroundList()

        findViewById<View>(R.id.btnMonth).setOnClickListener {
            val i = Intent(this, MonthActivity::class.java)
            i.putExtra("epochDay", current.toEpochDay())
            startActivityForResult(i, REQ_MONTH)
        }
        findViewById<View>(R.id.btnConvert).setOnClickListener {
            startActivity(Intent(this, ConvertActivity::class.java))
        }

        // Chạm 1 lần: đổi hình + danh ngôn. Chạm 2 lần: về hôm nay. Vuốt trái/phải: đổi ngày.
        val gd = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                shuffle()
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                current = LocalDate.now()
                render()
                shuffle()
                return true
            }
        })
        val swipeMin = 80 * resources.displayMetrics.density
        findViewById<View>(R.id.root).setOnTouchListener { _, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.x
                    downY = ev.y
                }
                MotionEvent.ACTION_UP -> {
                    val dx = ev.x - downX
                    val dy = ev.y - downY
                    if (abs(dx) > swipeMin && abs(dx) > abs(dy) * 1.5f) {
                        current = current.plusDays(if (dx < 0) 1 else -1)
                        render()
                        shuffle()
                    }
                }
            }
            gd.onTouchEvent(ev)
            true
        }

        render()
        shuffle()
    }

    override fun onResume() {
        super.onResume()
        val today = LocalDate.now()
        if (current == lastToday && today != lastToday) current = today
        lastToday = today
        render()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_MONTH && resultCode == RESULT_OK && data != null) {
            current = LocalDate.ofEpochDay(data.getLongExtra("epochDay", current.toEpochDay()))
            render()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    /** Đọc ảnh hoa văn trong res/drawable-nodpi và co theo bề rộng màn hình (chuẩn 1080px). */
    private fun scaledBitmap(resId: Int): Bitmap? = try {
        val bmp = BitmapFactory.decodeResource(resources, resId)
        val k = resources.displayMetrics.widthPixels / 1080f
        if (bmp == null) null
        else Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * k).toInt().coerceAtLeast(1),
            (bmp.height * k).toInt().coerceAtLeast(1),
            true
        )
    } catch (e: Throwable) {
        null
    }

    /** Nền vàng chim Lạc ở phía dưới + đường diềm phía trên. */
    private fun setupDecor() {
        val pattern = scaledBitmap(R.drawable.pattern_dongson)
        if (pattern != null) {
            val tile = BitmapDrawable(resources, pattern).apply {
                setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            }
            val gold = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFFE9C45C.toInt(), 0xFFC9981F.toInt())
            )
            findViewById<View>(R.id.bgBottom).background = LayerDrawable(arrayOf(gold, tile))
        }
        val band = scaledBitmap(R.drawable.band_top)
        if (band != null) {
            val bandView = findViewById<View>(R.id.bandTop)
            bandView.background = BitmapDrawable(resources, band).apply {
                setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.CLAMP)
            }
            bandView.layoutParams.height = band.height
            (tvMonthYear.layoutParams as LinearLayout.LayoutParams).topMargin = band.height + dp(2)
        }
    }

    private fun render() {
        val d = current
        val l = LunarCalendar.solarToLunar(d)
        tvMonthYear.text = String.format(Locale.US, "%02d/%d", d.monthValue, d.year)
        tvDay.text = d.dayOfMonth.toString()
        tvWeekday.textSizeSp = 40f
        tvWeekday.text = LunarCalendar.weekdayName(d)
        tvWeekday.textColor = when (d.dayOfWeek.value) {
            7 -> Color.parseColor("#FF2B2B")   // Chủ nhật: đỏ
            6 -> Color.parseColor("#22D13A")   // Thứ bảy: xanh lá
            else -> Color.parseColor("#3D7BFF") // Các ngày khác: xanh dương
        }
        tvLunarDay.text = l.day.toString()
        if (l.leap) {
            tvLunarMonth.text = "${l.month} nhuận"
            tvLunarMonth.textSize = 15f
        } else {
            tvLunarMonth.text = l.month.toString()
            tvLunarMonth.textSize = 21f
        }
        tvDayCanChi.text = LunarCalendar.dayCanChi(d)
        tvMonthCanChi.text = LunarCalendar.monthCanChi(l)
        tvYearCanChi.text = LunarCalendar.yearCanChi(l.year)
        tvClock.text = clockFmt.format(Date())

        if (LunarCalendar.isHoangDao(d, l)) {
            val s = SpannableString("★ Ngày Hoàng Đạo ★")
            s.setSpan(ForegroundColorSpan(Color.parseColor("#FFD54A")), 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            s.setSpan(ForegroundColorSpan(Color.parseColor("#FFD54A")), s.length - 1, s.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            tvHoangDao.text = s
        } else {
            tvHoangDao.text = "Ngày Hắc Đạo"
        }
    }

    /** Chọn ngẫu nhiên hình nền + danh ngôn. */
    private fun shuffle() {
        tvQuote.text = if (quotes.isNotEmpty()) quotes[Random.nextInt(quotes.size)] else ""
        var bmp: Bitmap? = null
        if (backgrounds.isNotEmpty()) {
            bmp = loadBitmap(backgrounds[Random.nextInt(backgrounds.size)])
        }
        if (bmp != null) ivBg.setImageBitmap(bmp) else ivBg.setImageDrawable(null)
    }

    private fun loadQuotes(): List<String> = try {
        assets.open("quotes.txt").bufferedReader(Charsets.UTF_8).readLines()
            .map { it.trim().removePrefix("\uFEFF") }
            .filter { it.isNotEmpty() }
    } catch (e: Throwable) {
        emptyList()
    }

    private fun loadBackgroundList(): List<String> = try {
        (assets.list("backgrounds") ?: emptyArray()).filter {
            val n = it.lowercase(Locale.ROOT)
            n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp")
        }
    } catch (e: Throwable) {
        emptyList()
    }

    private fun loadBitmap(name: String): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        assets.open("backgrounds/$name").use { BitmapFactory.decodeStream(it, null, bounds) }
        val dm = resources.displayMetrics
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= dm.widthPixels &&
            bounds.outHeight / (sample * 2) >= dm.heightPixels
        ) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        assets.open("backgrounds/$name").use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Throwable) {
        null
    }

    companion object {
        private const val REQ_MONTH = 1
    }
}
