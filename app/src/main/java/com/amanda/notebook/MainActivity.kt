package com.amanda.notebook

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.widget.*

private val BG = Color.parseColor("#F7F4EE")
private val SAGE = Color.parseColor("#6F8F7F")
private val INK = Color.parseColor("#2F3E46")
private val ROSE = Color.parseColor("#C08070")
private val SAND = Color.parseColor("#C9A66B")

class MainActivity : Activity() {
    private lateinit var pad: PadView
    private val prefs by lazy { getSharedPreferences("calib", MODE_PRIVATE) }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        pad = PadView(this, PalmRejectionEngine(prefs.getFloat("base", 0f)))
        val bar = LinearLayout(this).apply { setBackgroundColor(SAGE) }
        fun button(text: String, action: Button.() -> Unit) = bar.addView(Button(this).apply {
            this.text = text; setOnClickListener { action() }
        })
        val labels = listOf("livre", "caneta", "palma", "ambos")
        button("Teste: livre") { pad.label = labels[(labels.indexOf(pad.label) + 1) % 4]; text = "Teste: ${pad.label}" }
        button("Rejeição: ligada") { pad.reject = !pad.reject; text = "Rejeição: " + if (pad.reject) "ligada" else "desligada" }
        button("Limpar tela") { pad.clear() }
        button("Zerar dados") { pad.log.clear(); pad.engine.penBaseline = 0f; pad.invalidate() }
        button("Exportar CSV") {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("text/csv").putExtra(Intent.EXTRA_TITLE, "toques-${System.currentTimeMillis()}.csv"), 1)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(HorizontalScrollView(context).apply { addView(bar) })
            addView(pad, LinearLayout.LayoutParams(-1, 0, 1f))
        })
    }

    override fun onPause() { super.onPause(); prefs.edit().putFloat("base", pad.engine.penBaseline).apply() }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        val uri = data?.data ?: return
        val ok = runCatching {
            contentResolver.openOutputStream(uri)!!.bufferedWriter().use { w ->
                val d = resources.displayMetrics
                w.appendLine("# ${Build.MANUFACTURER} ${Build.MODEL} sdk=${Build.VERSION.SDK_INT} ${d.widthPixels}x${d.heightPixels} dpi=${d.xdpi}")
                w.appendLine("time,label,action,id,tool,x,y,major,minor,toolMajor,toolMinor,size,pressure,orientation,pointers,class,confidence,reason,delayMs,flags")
                pad.log.forEach { w.appendLine(it) }
            }
        }.isSuccess
        Toast.makeText(this, if (ok) "Exportado" else "Falha ao exportar", Toast.LENGTH_LONG).show()
    }
}

class PadView(context: Context, val engine: PalmRejectionEngine) : View(context) {
    var label = "livre"
    var reject = true
    val log = ArrayDeque<String>()
    private val strokes = ArrayList<Path>()
    private val active = HashMap<Int, Path>()
    private val info = HashMap<Int, Pair<PointF, String>>()
    private val colors = HashMap<Int, Int>()
    private var events = 0
    private var since = 0L
    private var hz = 0
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = INK; strokeWidth = 4f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK; textSize = 24f }

    fun clear() { strokes.clear(); active.clear(); invalidate() }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val action = e.actionMasked
        if (action == MotionEvent.ACTION_DOWN) { requestUnbufferedDispatch(e); engine.reset(); info.clear() }
        val now = SystemClock.uptimeMillis()
        events++
        if (now - since >= 1000) { hz = events; events = 0; since = now }
        for (i in 0 until e.pointerCount) {
            val id = e.getPointerId(i)
            val isActor = i == e.actionIndex
            val down = isActor && (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN)
            val up = action == MotionEvent.ACTION_CANCEL ||
                (isActor && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP))
            val canceled = action == MotionEvent.ACTION_CANCEL ||
                (up && Build.VERSION.SDK_INT >= 33 && e.flags and MotionEvent.FLAG_CANCELED != 0)
            val tool = e.getToolType(i)
            if (down) active[id] = Path().apply { moveTo(e.getX(i), e.getY(i)); strokes.add(this) }
            var v = Verdict(Kind.UNKNOWN, 0f, "")
            // h == historySize is the current sample
            for (h in 0..e.historySize) {
                val cur = h == e.historySize
                val x = if (cur) e.getX(i) else e.getHistoricalX(i, h)
                val y = if (cur) e.getY(i) else e.getHistoricalY(i, h)
                val major = if (cur) e.getTouchMajor(i) else e.getHistoricalTouchMajor(i, h)
                val minor = if (cur) e.getTouchMinor(i) else e.getHistoricalTouchMinor(i, h)
                val size = if (cur) e.getSize(i) else e.getHistoricalSize(i, h)
                val pressure = if (cur) e.getPressure(i) else e.getHistoricalPressure(i, h)
                val time = if (cur) e.eventTime else e.getHistoricalEventTime(h)
                v = engine.classify(id, tool, x, y, major, canceled)
                if (label == "caneta" && e.pointerCount == 1) engine.calibrate(major)
                log.addLast("$time,$label,$action,$id,$tool,$x,$y,$major,$minor,${e.getToolMajor(i)},${e.getToolMinor(i)},$size,$pressure,${e.getOrientation(i)},${e.pointerCount},${v.kind},${v.confidence},\"${v.reason}\",${now - time},${e.flags}")
                if (log.size > 50000) log.removeFirst()
                active[id]?.lineTo(x, y)
            }
            if (canceled || (reject && v.kind == Kind.PALM)) active.remove(id)?.let { p -> strokes.removeAll { it === p } }
            colors[id] = when (v.kind) { Kind.PEN -> SAGE; Kind.PALM -> ROSE; else -> SAND }
            info[id] = PointF(e.getX(i), e.getY(i)) to
                "#$id tool=$tool área=${e.getTouchMajor(i).toInt()} p=${"%.2f".format(e.getPressure(i))} ${v.kind} ${(v.confidence * 100).toInt()}% ${v.reason}"
            if (up) { active.remove(id); engine.end(id); info.remove(id) }
        }
        invalidate()
        return true
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(BG)
        strokes.forEach { c.drawPath(it, pen) }
        c.drawText("contatos=${info.size}  eventos/s=$hz  base caneta=${engine.penBaseline.toInt()}px  amostras=${log.size}", 16f, 32f, txt)
        var line = 64f
        info.forEach { (id, pair) ->
            dot.color = colors[id] ?: SAND; dot.alpha = 110
            c.drawCircle(pair.first.x, pair.first.y, 40f, dot)
            c.drawText(pair.second, 16f, line, txt); line += 30f
        }
    }
}
