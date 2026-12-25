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
        val bar = LinearLayout(this).apply { setBackgroundColor(Theme.SAGE) }
        fun button(text: String, action: Button.() -> Unit) = bar.addView(Button(this).apply {
            this.text = text; isAllCaps = false; setOnClickListener { action() }
        })
        fun <T> cycle(prefix: String, options: List<Pair<String, T>>, apply: (T) -> Unit) {
            var i = 0
            button(prefix + options[0].first) { i = (i + 1) % options.size; text = prefix + options[i].first; apply(options[i].second) }
        }
        cycle("", listOf("Caneta" to Tool.PEN, "Marca-texto" to Tool.MARKER, "Borracha" to Tool.ERASER)) { pad.tool = it }
        cycle("Cor: ", listOf("grafite" to Theme.INK, "azul" to Theme.BLUE, "vinho" to Theme.WINE, "verde" to Theme.SAGE)) { pad.color = it }
        cycle("Traço: ", listOf("médio" to 4f, "grosso" to 8f, "fino" to 2f)) { pad.penWidth = it }
        cycle("Apoio: ", listOf("não" to 0f, "30%" to 0.3f, "45%" to 0.45f, "60%" to 0.6f, "75%" to 0.75f)) { pad.guard = it; pad.invalidate() }
        cycle("Teste: ", listOf("não" to "", "1" to "1: só a caneta, 3 linhas", "2" to "2: só a mão, leve",
            "3" to "3: só a mão, com força", "4" to "4: escreva com a mão apoiada",
            "5" to "5: mão parada, toque a caneta 20 vezes", "6" to "6: tablet deitado, escreva apoiando")) { pad.label = it; pad.invalidate() }
        button("▲") { pad.scrollPage(-300f) }
        button("▼") { pad.scrollPage(300f) }
        button("Desfazer") { pad.undo() }
        button("Refazer") { pad.redo() }
        button("Limpar") { pad.clear() }
        button(hand()) { pad.engine.rightHanded = !pad.engine.rightHanded
            prefs.edit().putBoolean("right", pad.engine.rightHanded).apply(); text = hand() }
        button("Diagnóstico") { pad.diagnostics = !pad.diagnostics; pad.invalidate() }
        button("Exportar CSV") {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("text/csv").putExtra(Intent.EXTRA_TITLE, "toques-${System.currentTimeMillis()}.csv"), 1)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(HorizontalScrollView(context).apply { setBackgroundColor(Theme.SAGE); addView(bar) })
            addView(pad, LinearLayout.LayoutParams(-1, 0, 1f))
        })
    }

    @Suppress("DEPRECATION") // full screen keeps system gestures away from the resting hand
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
    }

    private fun hand() = if (pad.engine.rightHanded) "Mão: direita" else "Mão: esquerda"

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
