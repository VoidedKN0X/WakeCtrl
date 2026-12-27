package com.vknxworks.wakectrl.ui.wake
import androidx.lifecycle.repeatOnLifecycle
import com.vknxworks.wakectrl.wake.CountdownTick
import com.vknxworks.wakectrl.ui.nav.AutomationsRoute
import com.vknxworks.wakectrl.ui.nav.WakeRoute
import com.vknxworks.wakectrl.ui.nav.ScrollToTopOnReselect
import com.vknxworks.wakectrl.ui.theme.EggKind
import com.vknxworks.wakectrl.ui.theme.rememberEgg

import com.vknxworks.wakectrl.ui.theme.PulseRingHero
import android.annotation.SuppressLint
import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.wakectrl.R
import com.vknxworks.wakectrl.container
import com.vknxworks.wakectrl.data.settings.AppSettings
import com.vknxworks.wakectrl.data.settings.WakeTimer
import com.vknxworks.wakectrl.ui.common.formatDuration
import com.vknxworks.wakectrl.ui.common.hasPermission
import com.vknxworks.wakectrl.ui.common.launch
import com.vknxworks.wakectrl.ui.common.openSystemPage
import com.vknxworks.wakectrl.ui.components.CtrlButton
import com.vknxworks.wakectrl.ui.components.CtrlHeroCard
import com.vknxworks.wakectrl.ui.components.CtrlSwitch
import com.vknxworks.wakectrl.ui.components.CtrlTextField
import com.vknxworks.wakectrl.ui.components.Group
import com.vknxworks.wakectrl.ui.components.GroupChoice
import com.vknxworks.wakectrl.ui.components.GroupRow
import com.vknxworks.wakectrl.ui.components.GroupSwitch
import com.vknxworks.wakectrl.ui.components.MessageView
import com.vknxworks.wakectrl.ui.components.ScreenTopBar
import com.vknxworks.wakectrl.ui.components.TabTitle
import com.vknxworks.wakectrl.ui.components.WarningCard
import com.vknxworks.wakectrl.ui.components.bottomClearance
import com.vknxworks.wakectrl.ui.nav.AppPickerRoute
import com.vknxworks.wakectrl.ui.nav.DevicePickerRoute
import com.vknxworks.wakectrl.ui.nav.LocalNavigator
import com.vknxworks.wakectrl.ui.theme.CtrlColors
import com.vknxworks.wakectrl.ui.theme.CtrlType
import com.vknxworks.wakectrl.ui.theme.Gutter
import com.vknxworks.wakectrl.wake.Method
import com.vknxworks.wakectrl.wake.Reason
import com.vknxworks.wakectrl.wake.WakeService
import com.vknxworks.wakectrl.wake.WakeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Re-checks Android permissions each time the screen comes back (after a trip to Android's settings). */
@Composable
private fun rememberResumeTick(): Int {
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    return tick
}

@Composable
fun reasonLabel(r: Reason): String = stringResource(
    when (r) {
        Reason.MANUAL -> R.string.reason_manual
        Reason.APP -> R.string.reason_app
        Reason.CHARGING -> R.string.reason_charging
        Reason.BLUETOOTH -> R.string.reason_bluetooth
        Reason.SCHEDULE -> R.string.reason_schedule
        Reason.MEDIA -> R.string.reason_media
        Reason.DOCK -> R.string.reason_dock
        Reason.HEADSET -> R.string.reason_headset
    },
)

/** The Wake tab: the big switch, the timer and what WakeCtrl is doing right now. */
@Composable
fun WakeScreen() {
    val context = LocalContext.current
    val texts = LocalResources.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val status by WakeState.status.collectAsStateWithLifecycle()
    val tick = rememberResumeTick()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // The countdown: one tick a second, on the second, and only while the page is on screen (not with the app in
    // the background or the screen off).
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(status.manualUntil, lifecycle) {
        val until = status.manualUntil
        if (until <= 0) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                val left = until - now
                if (left <= 0) break
                delay(CountdownTick.untilNextSecond(left))
            }
        }
    }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Easter egg: switch it on and off five times within five seconds and the phone protests.
    val upEgg = rememberEgg()
    val imUp = stringResource(R.string.egg_im_up)
    val taps = remember { mutableListOf<Long>() }

    fun toggle() {
        val now = android.os.SystemClock.elapsedRealtime()
        taps.add(now); taps.removeAll { now - it > 5000 }
        if (taps.size >= 5) { taps.clear(); upEgg.fire(imUp, EggKind.Note) }
        if (!context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        WakeService.send(context, if (status.manual) WakeService.ACTION_OFF else WakeService.ACTION_ON, texts.getString(R.string.log_source_app))
    }

    val page = rememberScrollState()
    ScrollToTopOnReselect(WakeRoute, page)
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(page)) {
        TabTitle(stringResource(R.string.tab_wake))
        // Pulse: on or off (or the time left on a timer) inside one glowing ring, lit while the screen is held.
        val timed = status.manual && status.manualUntil > 0
        val detail = when {
            status.stoodDown -> stringResource(R.string.detail_stood_down)
            status.heatStopped -> stringResource(R.string.detail_heat, com.vknxworks.wakectrl.wake.formatCelsius(status.batteryTenths ?: 0))
            status.pocketPaused -> stringResource(R.string.detail_pocket)
            timed -> stringResource(R.string.detail_left, formatDuration(status.manualUntil - now))
            status.active -> stringResource(R.string.detail_because, status.reasons.map { reasonLabel(it) }.joinToString())
            settings.anyAutomation -> stringResource(R.string.detail_watching)
            else -> stringResource(R.string.detail_off)
        }
        PulseRingHero(
            value = if (timed) formatDuration((status.manualUntil - now).coerceAtLeast(0)) else stringResource(if (status.active) R.string.state_on else R.string.state_off),
            label = stringResource(R.string.hero_label),
            fraction = if (status.active) 1f else 0f,
            line = detail,
            sub = listOfNotNull(
                status.method?.let { stringResource(methodLabel(it)) },
                status.triggerApp?.let { appLabel(context.packageManager, it) },
            ).joinToString(", ").ifBlank { null },
            onClick = ::toggle,
        )
        Spacer(Modifier.height(16.dp))
        CtrlButton(
            stringResource(if (status.manual) R.string.turn_off else R.string.turn_on),
            onClick = ::toggle,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter),
            icon = Icons.Outlined.LightMode,
        )
        Spacer(Modifier.height(20.dp))

        TimerGroup(settings) { transform -> scope.launch { c.settings.update(transform) } }

        // What helps WakeCtrl hold the screen reliably.
        // Asked once per return to the screen (tick), not on every status change (the timer counts down each second).
        val batteryOk = remember(tick) {
            context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
        }
        key(tick) {
            if (!batteryOk && (settings.anyAutomation || status.active)) {
                WarningCard(
                    stringResource(R.string.warn_battery),
                    Icons.Outlined.BatteryAlert,
                    Modifier.padding(horizontal = Gutter, vertical = 6.dp).clickable { requestUnrestrictedBattery(context) },
                )
            }
        }
        Spacer(Modifier.bottomClearance())
    }
}

@Composable
private fun key(tick: Int, content: @Composable () -> Unit) = androidx.compose.runtime.key(tick) { content() }

private fun methodLabel(m: Method) = when (m) {
    Method.WAKE_LOCK_BRIGHT -> R.string.method_wake_lock
    Method.WAKE_LOCK_DIM -> R.string.method_dim
}

@android.annotation.SuppressLint("BatteryLife")
fun requestUnrestrictedBattery(context: android.content.Context) {
    val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, android.net.Uri.fromParts("package", context.packageName, null))
    if (!context.launch(direct)) openSystemPage(context, Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, withPackage = false)
}

fun appLabel(pm: PackageManager, pkg: String): String =
    runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

/** The Automations tab: AppWake, ChargeWake, BTWake, ScheduleWake, MediaWake, DockWake and HeadsetWake. */
@Composable
fun AutomationsScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val tick = rememberResumeTick()
    fun set(transform: (AppSettings) -> AppSettings) {
        scope.launch {
            c.settings.update(transform)
            c.refreshWake()
        }
    }
    val bt = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) nav.navigate(DevicePickerRoute)
    }

    val page = rememberScrollState()
    ScrollToTopOnReselect(AutomationsRoute, page)
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(page)) {
        TabTitle(stringResource(R.string.tab_automations))
        val usageOk = remember(tick) { WakeService.hasUsageAccess(context) }

        Group(stringResource(R.string.app_wake), footer = stringResource(R.string.app_wake_footer)) {
            GroupSwitch(stringResource(R.string.app_wake_switch), stringResource(R.string.app_wake_sub), settings.appWake, Icons.Outlined.Apps) { on -> set { it.copy(appWake = on) } }
            val selected = pluralStringResource(R.plurals.apps_selected, settings.appWakePackages.size, settings.appWakePackages.size)
            val chargingOnly = settings.appWakeChargingOnly.count { it in settings.appWakePackages }
            GroupRow(
                stringResource(R.string.choose_apps),
                if (chargingOnly > 0) stringResource(R.string.apps_selected_charging, selected, chargingOnly) else selected,
                icon = Icons.Outlined.Search,
                showChevron = true,
                onClick = { nav.navigate(AppPickerRoute) },
            )
            if (settings.appWake && !usageOk) UsageAccessRow()
        }
        Group(stringResource(R.string.charge_wake), footer = stringResource(R.string.charge_wake_footer)) {
            GroupSwitch(stringResource(R.string.charge_wake_switch), null, settings.chargeWake, Icons.Outlined.BatteryChargingFull) { on -> set { it.copy(chargeWake = on) } }
        }
        Group(stringResource(R.string.bt_wake), footer = stringResource(R.string.bt_wake_footer)) {
            GroupSwitch(stringResource(R.string.bt_wake_switch), null, settings.btWake, Icons.Outlined.Bluetooth) { on ->
                set { it.copy(btWake = on) }
                if (on && !context.hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) bt.launch(Manifest.permission.BLUETOOTH_CONNECT)
            }
            GroupRow(
                stringResource(R.string.choose_devices),
                pluralStringResource(R.plurals.devices_selected, settings.btWakeDevices.size, settings.btWakeDevices.size),
                icon = Icons.Outlined.Search,
                showChevron = true,
                onClick = {
                    if (context.hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) nav.navigate(DevicePickerRoute)
                    else bt.launch(Manifest.permission.BLUETOOTH_CONNECT)
                },
            )
        }
        ScheduleGroup(settings, tick) { set(it) }
        MoreTriggerGroups(settings) { set(it) }
        val notificationsOk = remember(tick) { context.hasPermission(Manifest.permission.POST_NOTIFICATIONS) }
        if (!notificationsOk) {
            Group {
                GroupRow(
                    stringResource(R.string.allow_notifications),
                    stringResource(R.string.allow_notifications_sub),
                    icon = Icons.Outlined.Notifications,
                    showChevron = true,
                    onClick = { openSystemPage(context, Settings.ACTION_APP_NOTIFICATION_SETTINGS, withPackage = false) },
                )
            }
        }
        Spacer(Modifier.bottomClearance())
    }
}

@Composable
private fun UsageAccessRow() {
    val context = LocalContext.current
    GroupRow(
        stringResource(R.string.allow_usage),
        stringResource(R.string.allow_usage_sub),
        icon = Icons.Outlined.DataUsage,
        iconTint = CtrlColors.Warning,
        showChevron = true,
        onClick = { openSystemPage(context, Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false) },
    )
}

private data class AppEntry(val pkg: String, val label: String, val icon: ImageBitmap?)

/** Pick the apps that keep the screen on while they're open (AppWake). */
@Composable
fun AppPickerScreen() {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    var apps by remember { mutableStateOf<List<AppEntry>?>(null) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                .map { it.activityInfo.packageName }
                .distinct()
                .filter { it != context.packageName }
                .map { pkg ->
                    AppEntry(pkg, appLabel(pm, pkg), runCatching { pm.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull())
                }
                .sortedBy { it.label.lowercase() }
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.choose_apps))
        CtrlTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp),
            placeholder = { Text(stringResource(R.string.search_apps)) },
            leadingIcon = { androidx.compose.material3.Icon(Icons.Outlined.Search, null) },
            singleLine = true,
        )
        val list = apps
        if (list == null) {
            MessageView(Icons.Outlined.Apps, stringResource(R.string.loading_apps))
        } else {
            val shown = list.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
            LazyColumn(Modifier.fillMaxSize().navigationBarsPadding()) {
                item(key = "note") {
                    Text(
                        stringResource(R.string.app_picker_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = CtrlColors.Muted,
                        modifier = Modifier.padding(horizontal = Gutter, vertical = 4.dp),
                    )
                }
                items(shown, key = { it.pkg }) { a ->
                    val checked = a.pkg in settings.appWakePackages
                    val chargingOnly = checked && a.pkg in settings.appWakeChargingOnly
                    val limit = if (checked) settings.appWakeTimers[a.pkg] ?: 0 else 0
                    fun flip() {
                        scope.launch {
                            c.settings.update { s ->
                                if (checked) {
                                    s.copy(appWakePackages = s.appWakePackages - a.pkg, appWakeChargingOnly = s.appWakeChargingOnly - a.pkg, appWakeTimers = s.appWakeTimers - a.pkg)
                                } else {
                                    s.copy(appWakePackages = s.appWakePackages + a.pkg)
                                }
                            }
                            c.refreshWake()
                        }
                    }
                    fun flipCharging(on: Boolean) {
                        scope.launch {
                            c.settings.update { s -> s.copy(appWakeChargingOnly = if (on) s.appWakeChargingOnly + a.pkg else s.appWakeChargingOnly - a.pkg) }
                            c.refreshWake()
                        }
                    }
                    Column {
                        Row(
                            Modifier.fillMaxWidth().clickable { flip() }.padding(horizontal = Gutter, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            if (a.icon != null) Image(a.icon, null, Modifier.size(36.dp)) else Spacer(Modifier.size(36.dp))
                            Column(Modifier.weight(1f)) {
                                Text(a.label, style = MaterialTheme.typography.bodyLarge, color = CtrlColors.Text)
                                Text(a.pkg, style = CtrlType.Data, color = CtrlColors.Muted)
                            }
                            CtrlSwitch(checked, { flip() })
                        }
                        // Per-app option, shown once the app is chosen: keep the screen on only while charging.
                        if (checked) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { flipCharging(!chargingOnly) }
                                    .padding(start = Gutter + 50.dp, end = Gutter, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Outlined.BatteryChargingFull, null,
                                    Modifier.size(18.dp),
                                    tint = if (chargingOnly) CtrlColors.AccentText else CtrlColors.Muted,
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.app_wake_charging_only), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Text)
                                    Text(stringResource(R.string.app_wake_charging_only_sub), style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted)
                                }
                                CtrlSwitch(chargingOnly, { flipCharging(it) })
                            }
                            AppTimeLimitRow(a.pkg, limit)
                        }
                    }
                }
            }
        }
    }
}

/** Pick the Bluetooth devices that keep the screen on while connected (BTWake). */
// Both ways here (the row, and the answer to Android's question) check BLUETOOTH_CONNECT first; without it the list is empty.
@SuppressLint("MissingPermission")
@Composable
fun DevicePickerScreen() {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val devices = remember {
        runCatching {
            context.getSystemService(BluetoothManager::class.java)?.adapter?.bondedDevices
                ?.map { (it.name ?: it.address) to it.address }
                ?.sortedBy { it.first.lowercase() }
        }.getOrNull().orEmpty()
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.choose_devices))
        if (devices.isEmpty()) {
            MessageView(
                Icons.Outlined.Bluetooth,
                stringResource(R.string.no_devices),
                stringResource(R.string.no_devices_body),
                actionLabel = stringResource(R.string.open_bt_settings),
                onAction = { context.launch(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
            )
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(top = 8.dp)) {
                Group {
                    devices.forEach { (name, address) ->
                        val checked = address in settings.btWakeDevices
                        GroupSwitch(name, address, checked, Icons.Outlined.Bluetooth) { on ->
                            scope.launch {
                                c.settings.update { s -> s.copy(btWakeDevices = if (on) s.btWakeDevices + address else s.btWakeDevices - address) }
                                c.refreshWake()
                            }
                        }
                    }
                }
            }
        }
    }
}
