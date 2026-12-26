package com.amanda.notebook

import android.content.Context
import android.view.ViewGroup

/** Toolbar that wraps into more rows, so every button stays visible in portrait and landscape. */
class FlowLayout(context: Context) : ViewGroup(context) {
    private fun place(width: Int, apply: Boolean): Int {
        var x = 0; var y = 0; var row = 0
        for (i in 0 until childCount) {
            val v = getChildAt(i)
            if (x > 0 && x + v.measuredWidth > width) { x = 0; y += row; row = 0 }
            if (apply) v.layout(x, y, x + v.measuredWidth, y + v.measuredHeight)
            x += v.measuredWidth; row = maxOf(row, v.measuredHeight)
        }
        return y + row
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        measureChildren(free, free)
        val width = MeasureSpec.getSize(widthSpec)
        setMeasuredDimension(width, place(width, false))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) { place(r - l, true) }
}
