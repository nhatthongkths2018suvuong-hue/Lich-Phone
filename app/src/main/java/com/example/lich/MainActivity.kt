package com.example.lich

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import java.util.Calendar

class MainActivity : Activity() {

    private lateinit var dayView: DayView
    private var y = 2000
    private var m = 1
    private var d = 1
    private var followToday = true

    private fun today(): IntArray {
        val c = Calendar.getInstance()
        return intArrayOf(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR))
    }

    private fun show(day: Int, month: Int, year: Int) {
        d = day; m = month; y = year
        val t = today()
        followToday = (t[0] == d && t[1] == m && t[2] == y)
        dayView.setDate(d, m, y)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dayView = DayView(this)
        setContentView(dayView)

        val t = today()
        show(t[0], t[1], t[2])

        dayView.onMonth = {
            startActivityForResult(
                Intent(this, MonthActivity::class.java).putExtra("d", d).putExtra("m", m).putExtra("y", y), 1
            )
        }
        dayView.onConvert = {
            startActivityForResult(
                Intent(this, ConvertActivity::class.java).putExtra("d", d).putExtra("m", m).putExtra("y", y), 2
            )
        }
        dayView.onSwipe = { delta ->
            val r = Lunar.jdToDate(Lunar.jdFromDate(d, m, y) + delta)
            show(r[0], r[1], r[2])
        }
        dayView.onToday = {
            val n = today()
            show(n[0], n[1], n[2])
        }
    }

    override fun onResume() {
        super.onResume()
        // Nếu đang xem "hôm nay" và đã qua nửa đêm thì tự cập nhật
        if (followToday) {
            val t = today()
            if (t[0] != d || t[1] != m || t[2] != y) show(t[0], t[1], t[2])
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            show(data.getIntExtra("d", d), data.getIntExtra("m", m), data.getIntExtra("y", y))
        }
    }
}
