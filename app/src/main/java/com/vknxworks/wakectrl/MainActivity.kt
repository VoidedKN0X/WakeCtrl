package com.vknxworks.wakectrl

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.wakectrl.ui.lock.AppLockGate
import com.vknxworks.wakectrl.ui.lock.GuardWindow
import com.vknxworks.wakectrl.ui.lock.lockCovering
import com.vknxworks.wakectrl.ui.nav.AppRoot
import com.vknxworks.wakectrl.ui.theme.WakeCtrlTheme

class MainActivity : ComponentActivity() {
    private val handledIntents = HandledIntents()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        handledIntents.save(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (handledIntents.shouldTake(savedInstanceState, intent)) {
            handledIntents.taken(intent)
            take(intent)
        }
        setContent { CtrlWindow(this) { AppRoot() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handledIntents.taken(intent)
        setIntent(intent)
        take(intent)
    }

    /** The status notification opens the Wake tab. */
    private fun take(intent: Intent?) {
        if (intent?.action == ACTION_SHOW_WAKE) container.openTab.value = 0
    }

    companion object {
        const val ACTION_SHOW_WAKE = "com.vknxworks.wakectrl.SHOW_WAKE"
    }
}

/**
 * The Ctrl window: follows the phone's dark theme, applies "Hide in screenshots" / "Hide in recent apps",
 * and shows nothing of the app while the app lock is locked.
 */
@Composable
fun CtrlWindow(activity: ComponentActivity, content: @Composable () -> Unit) {
    val c = activity.container
    val dark = isSystemInDarkTheme()
    DisposableEffect(dark) {
        val bars = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        activity.enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        onDispose { }
    }
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    // Until the saved settings are read, both stay on: the placeholder defaults would lift them for a moment.
    val loaded by c.settings.loaded.collectAsStateWithLifecycle()
    val secure = !loaded || settings.hideScreenshots || lockCovering(c.vault)
    val blankRecents = !loaded || settings.hideRecents || c.vault.enabled
    // No overlays over the lock and PIN screens, and their content hidden from accessibility misuse.
    GuardWindow(lockCovering(c.vault), sensitive = true)
    LaunchedEffect(secure, blankRecents) {
        if (secure) activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        activity.setRecentsScreenshotEnabled(!blankRecents)
    }
    WakeCtrlTheme(dark) {
        AppLockGate { content() }
    }
}

private val DARK_BAR = android.graphics.Color.rgb(8, 8, 10)
private val LIGHT_BAR = android.graphics.Color.rgb(245, 245, 241)
