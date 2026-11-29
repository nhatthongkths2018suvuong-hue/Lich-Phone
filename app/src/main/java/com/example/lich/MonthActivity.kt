package com.example.lich

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class MonthActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = intent.getIntExtra("d", 1)
        val m = intent.getIntExtra("m", 1)
        val y = intent.getIntExtra("y", 2000)

        val v = MonthView(this)
        v.setSelected(d, m, y)
        v.setMonth(y, m)
        v.onPick = { dd, mm, yy ->
            setResult(RESULT_OK, Intent().putExtra("d", dd).putExtra("m", mm).putExtra("y", yy))
            finish()
        }
        v.onBack = { finish() }
        setContentView(v)
    }
}
