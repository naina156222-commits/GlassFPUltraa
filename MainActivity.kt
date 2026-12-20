package com.glassfp.ultra

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(25, 26, 32)
    private val panel = Color.rgb(43, 44, 52)
    private val muted = Color.rgb(62, 67, 88)
    private val accent = Color.rgb(184, 199, 255)
    private lateinit var preview: FingerprintView
    private var selectedEffect = "Neon Scan"
    private var speed = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(dp(18), dp(18), dp(18), dp(12)) }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(14)); background = rounded(panel, 24) }
        val titleBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titleBox.addView(label("GlassFP Ultra", 23, Color.WHITE, true))
        titleBox.addView(label("Fingerprint effects studio · Offline", 12, accent))
        header.addView(titleBox, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(pill("SAFE MODE", Color.rgb(42, 83, 69), Color.rgb(164, 239, 198)))
        content.addView(header)

        val effectsPanel = panelBox()
        effectsPanel.addView(sectionTitle("ANIMATION LIBRARY"))
        val effects = listOf("Neon Scan", "Combined", "Full Screen", "Water Ripple", "Crystal", "Fire", "Wind", "Gravity", "Lightning", "Spring", "Frost", "Emoji 👻", "Hologram", "Galaxy", "Electric Gold")
        val effectGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        effects.chunked(3).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            group.forEach { name ->
                val b = Button(this).apply { text = name; textSize = 11f; isAllCaps = false; setTextColor(if (name == selectedEffect) Color.rgb(25, 30, 48) else Color.WHITE); background = rounded(if (name == selectedEffect) accent else muted, 24); setOnClickListener { selectedEffect = name; preview.effect = name; refreshEffectButtons(effectGrid, effects) } }
                val lp = LinearLayout.LayoutParams(0, dp(44), 1f); lp.setMargins(dp(3), dp(3), dp(3), dp(3)); row.addView(b, lp)
            }
            effectGrid.addView(row)
        }
        effectsPanel.addView(effectGrid)
        effectsPanel.addView(sectionTitle("SIZE & MOTION"))
        effectsPanel.addView(sliderRow("Fingerprint / GIF size", 80, 360, 220) { preview.rippleScale = it / 220f })
        effectsPanel.addView(sliderRow("Ripple size", 80, 420, 260) { preview.rippleScale = it / 260f })
        effectsPanel.addView(sliderRow("Animation speed", 3, 25, 10) { speed = it / 10f; preview.speed = speed })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("Auto position") { Toast.makeText(this@MainActivity, "Preview is centred automatically", Toast.LENGTH_SHORT).show() }, weight())
        actions.addView(actionButton("Wallpaper") { Toast.makeText(this@MainActivity, "Wallpaper export can be added in the next build", Toast.LENGTH_SHORT).show() }, weight())
        actions.addView(actionButton("Guide") { showGuide() }, weight())
        effectsPanel.addView(actions)
        val overlayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        overlayRow.addView(actionButton("Preview in app") { Toast.makeText(this@MainActivity, "Animation preview is running below", Toast.LENGTH_SHORT).show() }, weight())
        overlayRow.addView(actionButton("Floating mode") { enableFloating() }, weight())
        effectsPanel.addView(overlayRow)
        content.addView(effectsPanel)

        val previewPanel = panelBox()
        previewPanel.addView(sectionTitle("LIVE PREVIEW · $selectedEffect"))
        preview = FingerprintView(this).apply { effect = selectedEffect; layoutParams = LinearLayout.LayoutParams(-1, dp(280)); setBackgroundColor(Color.TRANSPARENT) }
        previewPanel.addView(preview)
        val scanner = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        scanner.addView(label("Visual scanner style", 14, accent, true), LinearLayout.LayoutParams(0, -2, 1f))
        scanner.addView(pill("SIMULATION ONLY", muted, Color.WHITE))
        previewPanel.addView(scanner)
        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modes.addView(actionButton("Ultrasonic look") { preview.effect = "Neon Scan" }, weight())
        modes.addView(actionButton("Optical look") { preview.effect = "Crystal" }, weight())
        previewPanel.addView(modes)
        content.addView(previewPanel)
        content.addView(label("GlassFP Ultra is a visual simulator. It does not read fingerprints or unlock your phone.", 11, Color.LTGRAY).apply { setPadding(dp(8), dp(12), dp(8), dp(18)) })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun refreshEffectButtons(container: LinearLayout, effects: List<String>) {
        container.removeAllViews()
        effects.chunked(3).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            group.forEach { name ->
                val b = Button(this).apply { text = name; textSize = 11f; isAllCaps = false; setTextColor(if (name == selectedEffect) Color.rgb(25, 30, 48) else Color.WHITE); background = rounded(if (name == selectedEffect) accent else muted, 24); setOnClickListener { selectedEffect = name; preview.effect = name; refreshEffectButtons(container, effects) } }
                val lp = LinearLayout.LayoutParams(0, dp(44), 1f); lp.setMargins(dp(3), dp(3), dp(3), dp(3)); row.addView(b, lp)
            }; container.addView(row)
        }
    }
    private fun enableFloating() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Allow Display over other apps, then tap Floating mode again", Toast.LENGTH_LONG).show()
        } else {
            startService(Intent(this, FloatingFingerprintService::class.java))
            Toast.makeText(this, "Floating fingerprint started. Tap its close button to stop.", Toast.LENGTH_LONG).show()
        }
    }
    private fun showGuide() { android.app.AlertDialog.Builder(this).setTitle("Quick guide").setMessage("Choose an animation, adjust its size and speed, then use Floating mode if you want the visual effect over other apps. Floating mode requires Android's explicit Display over other apps permission. This is only an animation, not a biometric scanner.").setPositiveButton("OK", null).show() }
    private fun panelBox() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)); background = rounded(panel, 24); val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(12), 0, dp(4)); layoutParams = lp }
    private fun sectionTitle(s: String) = label(s, 12, accent, true).apply { setPadding(dp(4), dp(10), dp(4), dp(8)) }
    private fun label(s: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply { text = s; textSize = size.toFloat(); setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }
    private fun pill(s: String, color: Int, fg: Int) = TextView(this).apply { text = s; textSize = 10f; setTextColor(fg); gravity = Gravity.CENTER; setPadding(dp(12), dp(9), dp(12), dp(9)); background = rounded(color, 30) }
    private fun actionButton(s: String, click: () -> Unit) = Button(this).apply { text = s; textSize = 11f; isAllCaps = false; setTextColor(Color.WHITE); background = rounded(muted, 22); setOnClickListener { click() } }
    private fun weight() = LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(3), dp(4), dp(3), dp(4)) }
    private fun sliderRow(name: String, min: Int, max: Int, initial: Int, changed: (Int) -> Unit): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val line = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        line.addView(label(name, 13, Color.WHITE), LinearLayout.LayoutParams(0, -2, 1f))
        val value = label("$initial", 12, accent, true); line.addView(value); box.addView(line)
        val seek = SeekBar(this).apply { this.max = max - min; progress = initial - min; progressTintList = android.content.res.ColorStateList.valueOf(accent); thumbTintList = android.content.res.ColorStateList.valueOf(accent); setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(sb: SeekBar?, p: Int, from: Boolean) { val v = p + min; value.text = if (name == "Animation speed") String.format("%.1fx", v / 10f) else "$v px"; changed(v) }; override fun onStartTrackingTouch(sb: SeekBar?) {}; override fun onStopTrackingTouch(sb: SeekBar?) {} }) }
        box.addView(seek); return box
    }
    private fun rounded(color: Int, radius: Int): android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), Color.argb(35, 255, 255, 255)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
