package com.bousaid.os.protection

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.bousaid.os.BousaidApplication
import com.bousaid.os.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Optional, explicit-consent AccessibilityService for enforcing user-selected app locks.
 * canRetrieveWindowContent is false in XML: this service never reads text, messages, or UI contents.
 */
class BousaidAccessibilityGuard : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return

        scope.launch {
            val db = (application as BousaidApplication).database
            val blocked = db.protectionDao().observeBlockedApps().first()
            val rule = blocked.firstOrNull { it.packageName == pkg }
            if (rule != null && rule.isBlockedCompletely) {
                val homeIntent = Intent(this@BousaidAccessibilityGuard, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                startActivity(homeIntent)
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
