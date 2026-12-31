package com.orbi.agent

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Local, user-initiated UI controls. No background automation, telemetry or remote commands. */
class PhoneAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: PhoneAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onUnbind(intent: android.content.Intent?): Boolean {
        if (instance === this) instance = null
        return super.onUnbind(intent)
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun goHome() = performGlobalAction(GLOBAL_ACTION_HOME)
    fun goBack() = performGlobalAction(GLOBAL_ACTION_BACK)
    fun openRecents() = performGlobalAction(GLOBAL_ACTION_RECENTS)
    fun openNotifications() = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
    fun openQuickSettings() = performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)

    fun visibleText(): String {
        val root = rootInActiveWindow ?: return "No active screen content available."
        val lines = ArrayList<String>()
        fun walk(node: AccessibilityNodeInfo, depth: Int) {
            if (depth > 20 || lines.size >= 80) return
            val text = node.text?.toString()?.trim().orEmpty()
            val description = node.contentDescription?.toString()?.trim().orEmpty()
            val label = if (text.isNotBlank()) text else description
            if (label.isNotBlank() && node.isVisibleToUser) lines.add(label.take(160))
            for (i in 0 until node.childCount) node.getChild(i)?.let {
                try { walk(it, depth + 1) } finally { it.recycle() }
            }
        }
        try { walk(root, 0) } finally { root.recycle() }
        return lines.distinct().joinToString("\n").take(4000).ifBlank { "No readable text on the active screen." }
    }

    fun tapText(label: String): Boolean {
        if (label.isBlank()) return false
        val root = rootInActiveWindow ?: return false
        fun search(node: AccessibilityNodeInfo, depth: Int): Boolean {
            if (depth > 20) return false
            val value = listOfNotNull(node.text, node.contentDescription).any { it.toString().contains(label, true) }
            if (value && node.isVisibleToUser) {
                var current: AccessibilityNodeInfo? = node
                while (current != null) {
                    if (current.isClickable && current.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    current = current.parent
                }
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                val match = search(child, depth + 1)
                child.recycle()
                if (match) return true
            }
            return false
        }
        return try { search(root, 0) } finally { root.recycle() }
    }

    fun swipeUp(): Boolean {
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels / 2f
        val path = Path().apply { moveTo(x, metrics.heightPixels * .78f); lineTo(x, metrics.heightPixels * .3f) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 350)).build()
        return dispatchGesture(gesture, null, null)
    }
}
