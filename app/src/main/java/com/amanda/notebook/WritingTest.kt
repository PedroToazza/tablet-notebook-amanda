package com.amanda.notebook

import android.app.Activity
import android.app.Dialog
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Temporary ink and raw traces belong to the dialog only. No CSV, files or account. */
class WritingTest(private val report: TextView) {
    val counters = WritingTestCounters()
    private val traces = ArrayList<Path>()
    private val active = HashMap<Int, Path>()
    private val band = Paint().apply { color = 0xFFE3EFF5.toInt() }
    private val raw = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = 0xFF479DD2.toInt()
        strokeWidth = 7f * report.resources.displayMetrics.density
    }

    // Observe the original touch before the handle, guard and palm engine can consume it.
    fun record(event: MotionEvent, height: Int) {
        val action = event.actionMasked
        val i = event.actionIndex
        if (action == MotionEvent.ACTION_DOWN) {
            counters.interrupt()
            active.clear()
        }
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            val id = event.getPointerId(i)
            if (counters.start(id, event.getY(i), height)) {
                val path = Path()
                path.moveTo(event.getX(i), event.getY(i))
                path.rLineTo(0.1f, 0f)
                traces.add(path)
                active[id] = path
            }
        }
        for (p in 0 until event.pointerCount) {
            val path = active[event.getPointerId(p)] ?: continue
            for (h in 0 until event.historySize) {
                path.lineTo(event.getHistoricalX(p, h), event.getHistoricalY(p, h))
            }
            path.lineTo(event.getX(p), event.getY(p))
        }
        when (action) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> active.remove(event.getPointerId(i))
            MotionEvent.ACTION_CANCEL -> active.clear()
        }
    }

    fun draw(canvas: Canvas, width: Int, height: Int) {
        canvas.drawRect(0f, WritingTestCounters.TOP * height, width.toFloat(), WritingTestCounters.BOTTOM * height, band)
        for (trace in traces) canvas.drawPath(trace, raw)
    }

    fun reset() {
        active.clear()
        traces.clear()
        counters.reset()
        refresh()
    }

    fun refresh() = with(counters) {
        val missing = count(ContactResult.MISSING)
        val extra = if (missing > 0) report.resources.getString(R.string.test_missing, missing) else ""
        report.text = report.resources.getString(
            R.string.test_summary, starts, count(ContactResult.KEPT), blocked, count(ContactResult.PALM),
            count(ContactResult.WEAK), count(ContactResult.STRAY_TAP), count(ContactResult.CANCELED), extra
        )
    }
}

fun Activity.showWritingTest(rightHanded: Boolean) {
    val dialog = Dialog(this, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen)
    val density = resources.displayMetrics.density
    val inset = (14 * density).toInt()
    fun label(size: Float) = TextView(this).apply {
        textSize = size
        setTextColor(Theme.INK)
        setPadding(inset, inset / 3, inset, inset / 3)
    }
    val report = label(16f)
    val test = WritingTest(report)
    val pad = PadView(this, test).apply { engine.rightHanded = rightHanded }
    val bar = FlowLayout(this).apply { setBackgroundColor(Theme.SAGE) }
    fun button(title: Int, action: Button.() -> Unit) {
        bar.addView(Button(this).apply {
            setText(title)
            isAllCaps = false
            setOnClickListener { action() }
        })
    }
    fun supportTitle() = if (pad.guardEnabled) R.string.test_guard_on else R.string.test_guard_off
    button(R.string.test_back) { dialog.dismiss() }
    button(R.string.test_reset) { pad.resetTest() }
    button(supportTitle()) {
        pad.toggleGuard()
        setText(supportTitle())
        pad.resetTest()
    }
    val instructions = label(15f).apply { setText(R.string.test_instructions) }
    dialog.setContentView(LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Theme.CREAM)
        addView(bar, LinearLayout.LayoutParams(-1, -2))
        addView(instructions)
        addView(report)
        addView(pad, LinearLayout.LayoutParams(-1, 0, 1f))
    })
    test.refresh()
    dialog.show()
}
