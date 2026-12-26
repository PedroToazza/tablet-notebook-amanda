package com.amanda.notebook

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    private lateinit var pad: PadView
    private val prefs by lazy { getSharedPreferences("app", MODE_PRIVATE) }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        pad = PadView(this)
        pad.engine.rightHanded = prefs.getBoolean("right", true)
        val bar = FlowLayout(this).apply { setBackgroundColor(Theme.SAGE) }
        fun button(text: String, action: Button.() -> Unit) = Button(this).apply {
            this.text = text; isAllCaps = false; minWidth = 0; minimumWidth = 0
            setOnClickListener { action() }
        }.also { bar.addView(it) }
        fun <T> cycle(prefix: String, options: List<Pair<String, T>>, apply: (T) -> Unit) {
            var i = 0
            button(prefix + options[0].first) { i = (i + 1) % options.size; text = prefix + options[i].first; apply(options[i].second) }
        }
        val tools = listOf("Caneta" to Tool.PEN, "Marca-texto" to Tool.MARKER, "Borracha" to Tool.ERASER)
            .map { (name, tool) -> button(name) {} to tool }
        fun select(chosen: Tool) { pad.tool = chosen; tools.forEach { (b, t) -> b.alpha = if (t == chosen) 1f else 0.55f } }
        tools.forEach { (b, t) -> b.setOnClickListener { select(t) } }
        select(Tool.PEN)
        cycle("Cor: ", listOf("grafite" to Theme.INK, "azul" to Theme.BLUE, "vinho" to Theme.WINE, "verde" to Theme.SAGE)) { pad.color = it }
        cycle("Traço: ", listOf("médio" to 4f, "grosso" to 8f, "fino" to 2f)) { pad.penWidth = it }
        button("Apoio") { pad.toggleGuard() }
        button("Desfazer") { pad.undo() }
        button("Refazer") { pad.redo() }
        button("▲") { pad.scrollPage(-0.6f) }
        button("▼") { pad.scrollPage(0.6f) }
        button("⋯") {
            val menu = PopupMenu(this@MainActivity, this)
            listOf("Limpar página", hand(), "Diagnóstico", "Exportar CSV", getString(R.string.test_title))
                .forEachIndexed { n, t -> menu.menu.add(0, n, n, t) }
            menu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    0 -> pad.clear()
                    1 -> {
                        pad.engine.rightHanded = !pad.engine.rightHanded
                        prefs.edit().putBoolean("right", pad.engine.rightHanded).apply()
                    }
                    2 -> pad.diagnostics = !pad.diagnostics
                    4 -> showWritingTest(pad.engine.rightHanded)
                    else -> startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("text/csv").putExtra(Intent.EXTRA_TITLE, "toques-${System.currentTimeMillis()}.csv"), 1)
                }
                pad.invalidate(); true
            }
            menu.show()
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(bar, LinearLayout.LayoutParams(-1, -2))
            addView(pad, LinearLayout.LayoutParams(-1, 0, 1f))
        })
    }

    private fun hand() = if (pad.engine.rightHanded) "Mão: direita (trocar)" else "Mão: esquerda (trocar)"

    @Suppress("DEPRECATION") // full screen keeps system gestures away from the resting hand
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        val uri = data?.data ?: return
        val ok = runCatching {
            contentResolver.openOutputStream(uri)!!.bufferedWriter().use { w ->
                w.appendLine("# ${Build.MANUFACTURER} ${Build.MODEL} sdk=${Build.VERSION.SDK_INT}")
                android.view.InputDevice.getDeviceIds().toList().mapNotNull { android.view.InputDevice.getDevice(it) }.forEach { d ->
                    w.appendLine("# ${d.name}: " + d.motionRanges.joinToString { "${it.axis}=${it.min}..${it.max}" })
                }
                w.appendLine("time,action,actionIndex,id,tool,x,y,major,size,pressure,pointers,palm,flags,label,minor,toolMajor,toolMinor,orientation")
                pad.log.forEach { w.appendLine(it) }
            }
        }.isSuccess
        Toast.makeText(this, if (ok) "Exportado" else "Falha ao exportar", Toast.LENGTH_LONG).show()
    }
}
