package com.vknxworks.wakectrl.wake

import android.content.Context
import com.vknxworks.wakectrl.data.crypto.DataKeyStore
import com.vknxworks.wakectrl.data.crypto.KeystoreWrapper
import com.vknxworks.wakectrl.data.crypto.Kept
import com.vknxworks.wakectrl.data.crypto.KeptFile
import com.vknxworks.wakectrl.data.forgetSealed
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Why the screen is being kept on. */
enum class Reason { MANUAL, APP, CHARGING, BLUETOOTH, SCHEDULE, MEDIA, DOCK, HEADSET }

data class WakeStatus(
    /** The service is running (keeping awake or watching for an automation). */
    val running: Boolean = false,
    val reasons: Set<Reason> = emptySet(),
    /** Wall-clock time a manual keep-awake ends, or 0 for no limit. */
    val manualUntil: Long = 0L,
    /** How the screen is held: a bright screen wake lock, or a dim one for "Allow dimming". */
    val method: Method? = null,
    /** Stood down because the battery got low; automations wait until the phone charges. */
    val stoodDown: Boolean = false,
    /** The app on screen that triggered AppWake, if any. */
    val triggerApp: String? = null,
    /** While a Schedule window keeps the screen on: when it ends (epoch ms), or 0. */
    val scheduleUntil: Long = 0L,
    /** The length the manual keep-awake was started with, in minutes (0: no limit); only meaningful while it's on. */
    val manualMinutes: Int = 0,
    /** Pocket guard: the proximity sensor is covered, so the screen is allowed to sleep for now. */
    val pocketPaused: Boolean = false,
    /** Stopped because the battery got hot; automations wait until it cools down. */
    val heatStopped: Boolean = false,
    /** The battery temperature in tenths of a degree Celsius when it was last read, or null. */
    val batteryTenths: Int? = null,
) {
    val active: Boolean get() = reasons.isNotEmpty()
    val manual: Boolean get() = Reason.MANUAL in reasons
}

enum class Method { WAKE_LOCK_BRIGHT, WAKE_LOCK_DIM }

/** Process-wide state shared by the service, the tile and the UI. */
object WakeState {
    private val _status = MutableStateFlow(WakeStatus())
    val status: StateFlow<WakeStatus> = _status.asStateFlow()

    internal fun set(transform: (WakeStatus) -> WakeStatus) = _status.update(transform)
}

/**
 * A small local log of what WakeCtrl did and why (Settings > Activity log). Kept in the app's
 * private storage, last 300 lines, never sent anywhere.
 *
 * The file (`filesDir/activity.log`) is encrypted at rest under the app's data key and never written unencrypted
 * ([KeptFile]). WakeCtrl goes on without it ([Kept]): while the phone's secure storage is busy, new lines wait in
 * memory; when the key is lost a new log starts and the earlier one is kept aside. Its lines come back if it ever opens
 * again. Only "Clear" and "Forgot PIN?" delete it.
 */
object ActivityLog {
    private const val MAX = 300
    private const val KEY_ALIAS = "wakectrl_data_at_rest"
    private val lines = MutableStateFlow<List<String>>(emptyList())
    val entries: StateFlow<List<String>> = lines.asStateFlow()

    private val _ready = MutableStateFlow(false)
    /** The stored log has been read, or can't be opened ([unreadable]). */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val _unreadable = MutableStateFlow(false)
    /** The stored log can't be opened now. */
    val unreadable: StateFlow<Boolean> = _unreadable.asStateFlow()

    private val _aside = MutableStateFlow(false)
    /** A log that can't be opened is kept: the stored one, or one from before a new start. */
    val aside: StateFlow<Boolean> = _aside.asStateFlow()

    private var kept: Kept<List<String>>? = null
    private var keys: DataKeyStore? = null
    private val fmt = SimpleDateFormat("d MMM HH:mm:ss", Locale.getDefault())

    /** One line at a time, in order, never on the main thread. A failure here must never close the app. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default.limitedParallelism(1) + CoroutineExceptionHandler { _, _ -> })

    @Synchronized
    fun init(context: Context) {
        if (kept != null) return
        val keys = DataKeyStore(context.filesDir, KeystoreWrapper(KEY_ALIAS))
        this.keys = keys
        val k = Kept(file(context.filesDir, keys), emptyList(), keys, scope, onChange = { lines.value = it }, goOn = true)
        kept = k
        scope.launch { k.ready.collect { _ready.value = it } }
        scope.launch { k.unreadable.collect { _unreadable.value = it } }
        scope.launch { k.aside.collect { _aside.value = it } }
        k.start()
    }

    @Synchronized
    fun add(text: String) {
        val line = fmt.format(Date()) + "  " + text
        kept?.post { (it + line).takeLast(MAX) }
    }

    /** "Clear" and "Forgot PIN?": the log goes, also one that can't be opened. */
    @Synchronized
    fun clear() {
        val k = kept ?: return
        scope.launch { runCatching { k.wipe() } }
    }

    /** For "Forgot PIN?": the log and the key it is encrypted with are gone when this returns. False when something stayed. */
    suspend fun forget(): Boolean {
        val (k, key) = synchronized(this) { kept to keys }
        // Not started: nothing is known, so nothing counts as deleted.
        if (k == null || key == null) return false
        return forgetSealed(key, k::wipe)
    }

    /** What an export holds: [lines], and whether an earlier log that can't be opened is [missing] from them. */
    class Export(val lines: List<String>, val missing: Boolean)

    /** Waits until the log was read. Null when it can't be opened: an export would look like all of it. */
    suspend fun forExport(): Export? = synchronized(this) { kept }?.let { exportOf(it, lines) }

    internal suspend fun exportOf(kept: Kept<List<String>>, lines: StateFlow<List<String>>): Export? {
        kept.ready.first { it }
        return if (kept.unreadable.value) null else Export(lines.value, kept.aside.value)
    }

    /** "Try again" on the log screen. */
    fun retry() {
        kept?.retry()
    }

    internal fun file(dir: File, keys: DataKeyStore) = KeptFile(
        dir, "activity.log", keys, emptyList(),
        decode = { text -> text.lines().filter { it.isNotEmpty() }.takeLast(MAX) },
        encode = { it.joinToString("\n") + "\n" },
        merge = { now, older -> (older + now).takeLast(MAX) },
    )
}
