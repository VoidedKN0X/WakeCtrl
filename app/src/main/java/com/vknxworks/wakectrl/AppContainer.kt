package com.vknxworks.wakectrl

import android.content.Context
import com.vknxworks.wakectrl.data.lock.LockVault
import com.vknxworks.wakectrl.data.settings.SettingsRepository
import com.vknxworks.wakectrl.ui.lock.AppLock
import com.vknxworks.wakectrl.wake.ActivityLog
import com.vknxworks.wakectrl.wake.WakeService
import com.vknxworks.wakectrl.wake.WakeState
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /** Background work that outlives a screen. A failure there must never close the app. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)

    /** Which tab to open (the notification opens the Wake tab). */
    val openTab = kotlinx.coroutines.flow.MutableStateFlow<Int?>(null)

    /** The app lock's PIN and fingerprint key (the shared Ctrl series lock). */
    val vault = LockVault(context, "wakectrl")

    init {
        ActivityLog.init(context)
        AppLock.onLocked = { onLocked() }
        // Settings that can be read again: the automations start watching as they say.
        appScope.launch {
            settings.loaded.first { it }
            settings.settings.map { it.own }.distinctUntilChanged().drop(1).collect { own -> if (own) refreshWake() }
        }
        // Other apps can only reach AutomationReceiver while "Allow other apps" is on: the component follows the
        // setting (also right after an update, which starts the process through BootReceiver).
        appScope.launch {
            settings.allowAutomation.collect { on ->
                withContext(Dispatchers.IO) { com.vknxworks.wakectrl.widget.AutomationReceiver.setEnabled(context, on) }
            }
        }
    }

    /** Applies changed settings to the running service (or starts it when an automation was switched on). */
    fun refreshWake() {
        if (WakeState.status.value.running || settings.settings.value.anyAutomation) {
            WakeService.send(context, WakeService.ACTION_REFRESH)
        }
    }

    suspend fun enableLock(pin: String) {
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
    }

    /** After the PIN was confirmed. Nothing is sealed with the lock here. Throws, still on, when it can't or the app locked. */
    fun disableLock() = vault.turnOff()

    /**
     * The key behind the PIN can't be used any more and the fingerprint doesn't open the lock either. Unlike "Forgot
     * PIN?" everything stays: nothing is encrypted with that key. The old lock stays until [pin] is saved, so cut off
     * before that, this can be done again.
     */
    suspend fun replaceLostLock(pin: String): Unit = withContext(Dispatchers.Default) { vault.setUp(pin) }

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so every
     * setting, automation and the activity log are deleted and the lock turned off.
     */
    suspend fun forgetEverything(): Boolean = withContext(NonCancellable) { erase() }

    private suspend fun erase(): Boolean {
        WakeService.send(context, WakeService.ACTION_OFF)
        // Something stayed: the lock stays too.
        if (!settings.clear()) return false
        // The log and its key: nothing else is encrypted with it.
        if (!ActivityLog.forget()) return false
        // The lock last; when that can't be saved it stays on.
        try {
            vault.disable()
        } catch (_: java.io.IOException) {
            return false
        }
        AppLock.markUnlocked()
        context.stopService(android.content.Intent(context, WakeService::class.java))
        return true
    }

    fun onLocked() {
        vault.close()
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
    }
}

val Context.container: AppContainer
    get() = (applicationContext as WakeCtrlApp).container
