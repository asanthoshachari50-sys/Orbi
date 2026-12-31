package com.orbi.agent

import android.accessibilityservice.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.view.accessibility.*
import android.widget.*
import androidx.compose.runtime.mutableStateOf

class PhoneAccessibilityService : AccessibilityService() {
    companion object {
        val connected = mutableStateOf<PhoneAccessibilityService?>(null)
    }
    private val wm by lazy { getSystemService(WindowManager::class.java) }
    private var overlay: View? = null
    val showing = mutableStateOf(false)
    private var side = Gravity.END
    private fun dp(n: Int) = (resources.displayMetrics.density * n).toInt()
    override fun onServiceConnected() {
        super.onServiceConnected()
        connected.value = this
    }
    override fun onDestroy() {
        hide()
        if (connected.value === this) connected.value = null
        super.onDestroy()
    }
    override fun onUnbind(intent: android.content.Intent?): Boolean {
        hide()
        if (connected.value === this) connected.value = null
        return super.onUnbind(intent)
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { hide() }

    fun hide() {
        overlay?.let { runCatching { wm.removeViewImmediate(it) } }
        overlay = null
        showing.value = false
    }
    private fun note(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun button(name: String, action: () -> Unit) = Button(this).apply {
        text = name
        isAllCaps = false
        textSize = 14f
        setTextColor(Color.rgb(139,245,221))
        background = GradientDrawable().apply {
            setColor(Color.rgb(27,27,54))
            cornerRadius = dp(20).toFloat()
        }
        setPadding(dp(8),0,dp(8),0)
        setOnClickListener { action() }
    }
    private fun show(view: View, w: Int, h: Int) {
        hide()
        val params = WindowManager.LayoutParams(w,h,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply { gravity = side or Gravity.CENTER_VERTICAL }
        try {
            wm.addView(view,params)
            overlay = view
            showing.value = true
        } catch (_: RuntimeException) { note("Android blocked the floating controls") }
    }
    fun bubble() {
        val b = button("◎") { menu() }
        b.contentDescription = "Open Orbi controls"
        b.textSize = 26f
        b.setOnLongClickListener {
            side = if (side == Gravity.END) Gravity.START else Gravity.END
            bubble()
            true
        }
        show(b,dp(52),dp(52))
    }
    private fun menu(labels: List<Pair<String,AccessibilityNodeInfo>>? = null) {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(14,14,32))
            setPadding(dp(6),dp(6),dp(6),dp(6))
        }
        fun item(s: String, f: () -> Unit) {
            col.addView(button(s,f),LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(4) })
        }
        item("Minimize") { bubble() }
        item("Hide Orbi") { hide() }
        if (labels == null) {
            item("Choose a label") { inspect() }
            Command.values().forEach { cmd -> item(cmd.title) { bubble(); act(cmd) } }
        } else {
            item("All controls") { menu() }
            labels.forEach { (label, target) ->
                item("Tap · $label") {
                    bubble()
                    val success = runCatching {
                        target.refresh() && target.isVisibleToUser && target.isEnabled &&
                        !target.isPassword && target.packageName == rootInActiveWindow?.packageName &&
                        labelOf(target) == label && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    }.getOrDefault(false)
                    if (!success) note("Control changed or unavailable. Choose again.")
                }
            }
        }
        show(ScrollView(this).apply { addView(col) },dp(190),minOf(dp(408),resources.displayMetrics.heightPixels / 2))
    }
    private fun labelOf(n: AccessibilityNodeInfo) =
        (n.text?.toString()?.takeIf { it.isNotBlank() } ?: n.contentDescription?.toString()).orEmpty().trim()

    private fun inspect() {
        val root = rootInActiveWindow ?: return note("No screen available")
        val found = mutableListOf<Pair<String,AccessibilityNodeInfo>>()
        var budget = 180
        fun visit(n: AccessibilityNodeInfo, depth: Int) {
            if (--budget < 0 || depth > 18 || n.isPassword || n.isEditable) return
            if (n.isClickable && n.isVisibleToUser && n.isEnabled) {
                val s = labelOf(n)
                if (s.length in 1..80) found.add(s to n)
            }
            for (i in 0 until n.childCount) {
                if (budget <= 0 || found.size >= 30) break
                n.getChild(i)?.let { visit(it,depth+1) }
            }
        }
        visit(root,0)
        val distinct = found.filter { entry -> found.count { it.first == entry.first } == 1 }
        if (distinct.isEmpty()) note("No distinct clickable labels found") else menu(distinct)
    }
    fun act(cmd: Command) {
        val ok = when (cmd) {
            Command.HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
            Command.BACK -> performGlobalAction(GLOBAL_ACTION_BACK)
            Command.RECENT -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            Command.ALERT -> performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            Command.SETTINGS -> performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
            else -> {
                val m = resources.displayMetrics
                val x = m.widthPixels * .5f
                val start = if (cmd == Command.DOWN) .73f else .27f
                val path = Path().apply {
                    moveTo(x,m.heightPixels * start)
                    lineTo(x,m.heightPixels * (1f-start))
                }
                dispatchGesture(GestureDescription.Builder().addStroke(
                    GestureDescription.StrokeDescription(path,0,300)).build(),null,null)
            }
        }
        if (!ok) note("Android declined this action")
    }
}
