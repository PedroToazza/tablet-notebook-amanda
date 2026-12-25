package com.amanda.notebook

import android.content.Context
import android.graphics.*
import android.os.Build
import android.util.AtomicFile
import android.view.MotionEvent
import android.view.View
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.hypot

object Theme {
    val CREAM = Color.parseColor("#F7F4EE")
    val SAGE = Color.parseColor("#6F8F7F")
    val INK = Color.parseColor("#2F3E46")
    val BLUE = Color.parseColor("#3D5A80")
    val WINE = Color.parseColor("#8C4A55")
}

enum class Tool { PEN, MARKER, ERASER }

class Stroke(val color: Int, val width: Float, val points: ArrayList<PointF> = ArrayList()) {
    val path = Path()
    fun add(x: Float, y: Float) {
        val last = points.lastOrNull()
        if (last == null) { path.moveTo(x, y); path.lineTo(x + 0.1f, y) }
        else path.quadTo(last.x, last.y, (last.x + x) / 2, (last.y + y) / 2)
        points.add(PointF(x, y))
    }
}

private class Op(val added: List<Stroke>, val removed: List<Stroke>)

class PadView(context: Context) : View(context) {
    val engine = PalmRejectionEngine()
    val log = ArrayDeque<String>()
    var tool = Tool.PEN
    var color = Theme.INK
    var penWidth = 4f
    var diagnostics = false
    var guard = 0f // fraction of the page, from the bottom, ignored for the resting hand
    private val ignored = HashSet<Int>()

    private val strokes = ArrayList<Stroke>()
    private val drawing = HashMap<Int, Stroke>()
    private val erasing = HashMap<Int, HashSet<Stroke>>()
    private val undoStack = ArrayList<Op>()
    private val redoStack = ArrayList<Op>()
    private val file = AtomicFile(File(context.filesDir, "pagina.txt"))
    private val io = Executors.newSingleThreadExecutor()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Theme.INK; textSize = 22f }

    init { load() }

    private fun run(op: Op) { strokes.removeAll(op.removed.toSet()); strokes.addAll(op.added) }
    private fun commit(op: Op) { run(op); undoStack.add(op); redoStack.clear(); save() }
    fun undo() {
        val op = undoStack.removeLastOrNull() ?: return
        run(Op(op.removed, op.added)); redoStack.add(op); save(); invalidate()
    }
    fun redo() {
        val op = redoStack.removeLastOrNull() ?: return
        run(op); undoStack.add(op); save(); invalidate()
    }
    fun clear() { if (strokes.isNotEmpty()) commit(Op(emptyList(), strokes.toList())); invalidate() }

    private fun save() {
        val data = strokes.joinToString("\n") { s ->
            "${s.color};${s.width};" + s.points.joinToString(" ") { "${it.x},${it.y}" }
        }
        io.execute {
            val out = runCatching { file.startWrite() }.getOrNull() ?: return@execute
            runCatching { out.write(data.toByteArray()); file.finishWrite(out) }.onFailure { file.failWrite(out) }
        }
    }

    private fun load() {
        runCatching {
            String(file.readFully()).lineSequence().filter { it.isNotBlank() }.forEach { line ->
                val (c, w, pts) = line.split(";")
                val s = Stroke(c.toInt(), w.toFloat())
                pts.split(" ").forEach { val (x, y) = it.split(","); s.add(x.toFloat(), y.toFloat()) }
                strokes.add(s)
            }
        }
    }

    private fun newStroke() = if (tool == Tool.MARKER)
        Stroke((color and 0x00FFFFFF) or 0x55000000, penWidth * 6) else Stroke(color, penWidth)

    private fun erase(id: Int, x: Float, y: Float) {
        val hit = erasing.getOrPut(id) { HashSet() }
        strokes.forEach { s -> if (s.points.any { hypot(it.x - x, it.y - y) < 28f }) hit.add(s) }
    }

    private fun finish(id: Int, canceled: Boolean) {
        ignored.remove(id)
        val keep = engine.lift(id, canceled, ink = id !in erasing)
        val stroke = drawing.remove(id)
        val hit = erasing.remove(id)
        if (!keep) return
        if (stroke != null) commit(Op(listOf(stroke), emptyList()))
        if (!hit.isNullOrEmpty()) commit(Op(emptyList(), hit.toList()))
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val action = e.actionMasked
        if (action == MotionEvent.ACTION_DOWN) {
            requestUnbufferedDispatch(e); engine.reset(); drawing.clear(); erasing.clear(); ignored.clear()
        }
        for (h in 0..e.historySize) {
            val now = h == e.historySize
            val time = if (now) e.eventTime else e.getHistoricalEventTime(h)
            for (i in 0 until e.pointerCount) {
                val id = e.getPointerId(i)
                val x = if (now) e.getX(i) else e.getHistoricalX(i, h)
                val y = if (now) e.getY(i) else e.getHistoricalY(i, h)
                val major = if (now) e.getTouchMajor(i) else e.getHistoricalTouchMajor(i, h)
                val down = i == e.actionIndex &&
                    (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN)
                if (down && guard > 0 && y > height * (1 - guard)) ignored.add(id)
                if (id in ignored) continue
                if (down && tool != Tool.ERASER) drawing[id] = newStroke()
                engine.update(id, e.getToolType(i), x, y, major, time)
                drawing[id]?.add(x, y)
                if (tool == Tool.ERASER) erase(id, x, y)
                log.addLast("$time,$action,${e.actionIndex},$id,${e.getToolType(i)},$x,$y,$major,${e.getSize(i)},${e.getPressure(i)},${e.pointerCount},${engine.isPalm(id)},${e.flags}")
                if (log.size > 50000) log.removeFirst()
            }
            engine.resolve(time)
        }
        val canceled = Build.VERSION.SDK_INT >= 33 && e.flags and MotionEvent.FLAG_CANCELED != 0
        when (action) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> finish(e.getPointerId(e.actionIndex), canceled)
            MotionEvent.ACTION_CANCEL -> for (i in 0 until e.pointerCount) finish(e.getPointerId(i), true)
        }
        invalidate()
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldW: Int, oldH: Int) {
        if (Build.VERSION.SDK_INT >= 29) systemGestureExclusionRects = listOf(Rect(0, 0, w, h))
    }

    private fun draw(c: Canvas, s: Stroke, faded: Boolean) {
        paint.color = s.color; paint.strokeWidth = s.width
        if (faded) paint.alpha = 50
        c.drawPath(s.path, paint)
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Theme.CREAM)
        val pending = erasing.filterKeys { !engine.isPalm(it) }.values.flatten().toSet()
        strokes.forEach { draw(c, it, it in pending) }
        drawing.forEach { (id, s) -> if (!engine.isPalm(id)) draw(c, s, false) }
        if (guard > 0) {
            paint.style = Paint.Style.FILL; paint.color = 0x226F8F7F
            c.drawRect(0f, height * (1 - guard), width.toFloat(), height.toFloat(), paint)
            paint.style = Paint.Style.STROKE
        }
        if (diagnostics) (drawing.keys + erasing.keys).forEach { id ->
            val p = drawing[id]?.points?.lastOrNull() ?: return@forEach
            paint.color = if (engine.isPalm(id)) Theme.WINE else Theme.SAGE; paint.strokeWidth = 4f
            c.drawCircle(p.x, p.y, 40f, paint)
        }
        if (diagnostics) c.drawText("contatos=${drawing.size + erasing.size} amostras=${log.size} traços=${strokes.size}", 16f, 30f, text)
    }
}
