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

class PadView @JvmOverloads constructor(context: Context, private val test: WritingTest? = null) : View(context) {
    val engine = PalmRejectionEngine()
    val log = ArrayDeque<String>()
    var tool = Tool.PEN
    var color = Theme.INK
    var penWidth = 4f
    var diagnostics = false
    private var zoom = 1f
    private var offset = 0f // page scroll, in page units
    private var cache: Bitmap? = null
    private val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
    private var guardOn = prefs.getBoolean("guard", false)
    val guardEnabled get() = guardOn
    private var guardX = 0f // corner of the hand rest area, as fractions of the screen
    private var guardY = 0.6f
    private var dragId = -1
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

    init { if (test == null) load() }

    fun resetTest() {
        if (test == null) return
        test.reset()
        engine.reset()
        engine.forget()
        drawing.clear()
        ignored.clear()
        dragId = -1
        strokes.clear()
        cache = null
        invalidate()
    }

    private fun run(op: Op) { cache = null; strokes.removeAll(op.removed.toSet()); strokes.addAll(op.added) }
    private fun commit(op: Op) {
        run(op)
        if (test != null) return
        undoStack.add(op); redoStack.clear(); save()
    }
    fun undo() {
        val op = undoStack.removeLastOrNull() ?: return
        run(Op(op.removed, op.added)); redoStack.add(op); save(); invalidate()
    }
    fun redo() {
        val op = redoStack.removeLastOrNull() ?: return
        run(op); undoStack.add(op); save(); invalidate()
    }
    fun toggleGuard() {
        guardOn = !guardOn
        if (test == null) prefs.edit().putBoolean("guard", guardOn).apply()
        invalidate()
    }
    private fun side() = if (width > height) "L" else "P" // one setting per orientation
    private fun cornerX() = (if (engine.rightHanded) guardX else 1 - guardX) * width
    private fun handleX() = cornerX().coerceIn(36f, maxOf(36f, width - 36f))
    private fun inGuard(x: Float, y: Float) = guardOn && y > guardY * height &&
        if (engine.rightHanded) x > cornerX() else x < cornerX()

    private fun dragGuard(e: MotionEvent) {
        val i = e.findPointerIndex(dragId)
        if (i >= 0) {
            val fx = e.getX(i) / width
            guardX = (if (engine.rightHanded) fx else 1 - fx).coerceIn(0f, 0.8f)
            guardY = (e.getY(i) / height).coerceIn(0.2f, 0.92f)
        }
        val action = e.actionMasked
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL ||
            (action == MotionEvent.ACTION_POINTER_UP && e.getPointerId(e.actionIndex) == dragId)) {
            dragId = -1
            if (test == null) prefs.edit().putFloat("gx" + side(), guardX).putFloat("gy" + side(), guardY).apply()
        }
        invalidate()
    }

    fun scrollPage(screens: Float) { offset = (offset + screens * height / zoom).coerceAtLeast(0f); cache = null; invalidate() }
    fun clear() { if (strokes.isNotEmpty()) commit(Op(emptyList(), strokes.toList())); invalidate() }

    private fun save() {
        if (test != null) return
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
        val result = engine.finish(id, canceled, ink = id !in erasing && !diagnostics)
        test?.counters?.finish(id, result)
        val stroke = drawing.remove(id)
        val hit = erasing.remove(id)
        if (result != ContactResult.KEPT) return
        if (stroke != null) commit(Op(listOf(stroke), emptyList()))
        if (!hit.isNullOrEmpty()) commit(Op(emptyList(), hit.toList()))
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val action = e.actionMasked
        test?.record(e, height)
        if (guardOn && action == MotionEvent.ACTION_DOWN && hypot(e.x - handleX(), e.y - guardY * height) < 48f)
            dragId = e.getPointerId(0)
        if (dragId >= 0) {
            test?.counters?.blockAll()
            if (action != MotionEvent.ACTION_MOVE) test?.refresh()
            dragGuard(e)
            return true
        }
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
                if (inGuard(x, y) && ignored.add(id)) {
                    // a hand that enters the rest area is dropped entirely
                    test?.counters?.block(id)
                    drawing.remove(id); erasing.remove(id); engine.lift(id, true)
                }
                if (id in ignored) continue
                val px = x / zoom
                val py = y / zoom + offset
                if (down && tool != Tool.ERASER) drawing[id] = newStroke()
                engine.update(id, e.getToolType(i), x, y, major, time)
                drawing[id]?.add(px, py)
                if (tool == Tool.ERASER) erase(id, px, py)
                if (diagnostics) log.addLast("$time,$action,${e.actionIndex},$id,${e.getToolType(i)},$x,$y,$major,${e.getSize(i)},${e.getPressure(i)},${e.pointerCount},${engine.isPalm(id)},${e.flags},,${e.getTouchMinor(i)},${e.getToolMajor(i)},${e.getToolMinor(i)},${e.getOrientation(i)}")
                if (log.size > 50000) log.removeFirst()
            }
            engine.resolve(time)
        }
        val canceled = Build.VERSION.SDK_INT >= 33 && e.flags and MotionEvent.FLAG_CANCELED != 0
        when (action) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> finish(e.getPointerId(e.actionIndex), canceled)
            MotionEvent.ACTION_CANCEL -> for (i in 0 until e.pointerCount) finish(e.getPointerId(i), true)
        }
        if (action != MotionEvent.ACTION_MOVE) test?.refresh()
        invalidate()
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldW: Int, oldH: Int) {
        zoom = w / 1200f; cache = null
        guardX = prefs.getFloat("gx" + side(), 0f); guardY = prefs.getFloat("gy" + side(), 0.6f)
        engine.forget()
        if (test != null && oldW > 0 && oldH > 0) resetTest()
        if (Build.VERSION.SDK_INT >= 29) systemGestureExclusionRects = listOf(Rect(0, 0, w, h))
    }

    private fun toPage(c: Canvas) { c.scale(zoom, zoom); c.translate(0f, -offset) }

    private fun draw(c: Canvas, s: Stroke, faded: Boolean) {
        paint.color = s.color; paint.strokeWidth = s.width
        if (faded) paint.alpha = 50
        c.drawPath(s.path, paint)
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Theme.CREAM)
        test?.draw(c, width, height)
        val pending = erasing.filterKeys { !engine.isPalm(it) }.values.flatten().toSet()
        if (erasing.isEmpty()) {
            // finished strokes come from a bitmap, so a full page does not slow the pen down
            val bitmap = cache ?: Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { b ->
                val bc = Canvas(b); toPage(bc); strokes.forEach { draw(bc, it, false) }; cache = b
            }
            c.drawBitmap(bitmap, 0f, 0f, null)
        }
        c.save(); toPage(c)
        if (erasing.isNotEmpty()) strokes.forEach { draw(c, it, it in pending) }
        drawing.forEach { (id, s) ->
            if (engine.isPalm(id)) return@forEach
            draw(c, s, false)
            val n = s.points.size
            if (n > 1) { // short prediction ahead of the pen to hide screen delay
                val a = s.points[n - 2]; val b = s.points[n - 1]
                c.drawLine((a.x + b.x) / 2, (a.y + b.y) / 2, b.x, b.y, paint)
                c.drawLine(b.x, b.y, b.x + (b.x - a.x) * 1.5f, b.y + (b.y - a.y) * 1.5f, paint)
            }
        }
        c.restore()
        if (guardOn) {
            paint.style = Paint.Style.FILL; paint.color = 0x226F8F7F
            val top = guardY * height
            if (engine.rightHanded) c.drawRect(cornerX(), top, width.toFloat(), height.toFloat(), paint)
            else c.drawRect(0f, top, cornerX(), height.toFloat(), paint)
            paint.color = Theme.SAGE
            c.drawCircle(handleX(), top, 24f, paint) // drag to adjust
            paint.style = Paint.Style.STROKE
        }
        if (diagnostics) (drawing.keys + erasing.keys).forEach { id ->
            val p = drawing[id]?.points?.lastOrNull() ?: return@forEach
            paint.color = if (engine.isPalm(id)) Theme.WINE else Theme.SAGE; paint.strokeWidth = 4f
            c.drawCircle(p.x * zoom, (p.y - offset) * zoom, 40f, paint)
        }
        if (diagnostics) c.drawText("contatos=${drawing.size + erasing.size} amostras=${log.size} traços=${strokes.size}", 16f, 30f, text)
    }
}
