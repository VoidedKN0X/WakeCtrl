package com.vknxworks.wakectrl.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.vknxworks.wakectrl.BuildConfig
import com.vknxworks.wakectrl.ui.components.CtrlBottomSheet
import com.vknxworks.wakectrl.ui.components.GroupRow
import com.vknxworks.wakectrl.wake.LogExport
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.wakectrl.R
import com.vknxworks.wakectrl.container
import com.vknxworks.wakectrl.ui.components.CtrlSecondaryButton
import com.vknxworks.wakectrl.ui.components.CtrlSquareButton
import com.vknxworks.wakectrl.ui.components.MessageView
import com.vknxworks.wakectrl.ui.components.ScreenTopBar
import com.vknxworks.wakectrl.ui.components.WarningCard
import com.vknxworks.wakectrl.ui.theme.CtrlColors
import com.vknxworks.wakectrl.ui.theme.CtrlType
import com.vknxworks.wakectrl.ui.theme.Gutter
import com.vknxworks.wakectrl.wake.ActivityLog

/** What WakeCtrl did and why, newest first. Kept on the phone only. */
@Composable
fun LogScreen() {
    val entries by ActivityLog.entries.collectAsStateWithLifecycle()
    val ready by ActivityLog.ready.collectAsStateWithLifecycle()
    val unreadable by ActivityLog.unreadable.collectAsStateWithLifecycle()
    val aside by ActivityLog.aside.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exporting by rememberSaveable { mutableStateOf(false) }
    // The log leaves the phone only when you ask: as a text file where you choose, or through Android's share sheet.
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.container.appScope.launch(Dispatchers.Main) {
            // Read now, not when the button was tapped: Android may have ended WakeCtrl behind its file page.
            val log = ActivityLog.forExport()
            if (log == null) {
                withContext(Dispatchers.IO) { com.vknxworks.wakectrl.data.ChosenFile.deleteIfEmpty(context.contentResolver, uri) }
                Toast.makeText(context, R.string.log_save_unreadable, Toast.LENGTH_LONG).show()
                return@launch
            }
            val ok = try {
                val text = LogExport.text(log.lines, BuildConfig.VERSION_NAME, Build.VERSION.RELEASE)
                withContext(Dispatchers.IO) {
                    com.vknxworks.wakectrl.data.ChosenFile.write(context.contentResolver, uri) { it.write(text.toByteArray(Charsets.UTF_8)) }
                }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            // Nothing got as far as the file: a new one is still empty then.
            if (!ok) withContext(Dispatchers.IO) { com.vknxworks.wakectrl.data.ChosenFile.deleteIfEmpty(context.contentResolver, uri) }
            Toast.makeText(context, if (!ok) R.string.log_save_failed else if (log.missing) R.string.log_saved_part else R.string.log_saved, Toast.LENGTH_LONG).show()
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.activity_log)) {
            if (entries.isNotEmpty()) {
                CtrlSquareButton(Icons.Outlined.IosShare, stringResource(R.string.log_export), onClick = { exporting = true })
                Spacer(Modifier.width(8.dp))
            }
            if (entries.isNotEmpty() || aside) {
                CtrlSquareButton(Icons.Outlined.DeleteSweep, stringResource(R.string.clear), onClick = { ActivityLog.clear() })
            }
        }
        if (aside) {
            // An earlier log is encrypted and can't be opened. It is kept as it is.
            WarningCard(
                stringResource(R.string.log_unreadable),
                Icons.Outlined.ReceiptLong,
                Modifier.padding(horizontal = Gutter, vertical = 8.dp),
            )
            if (unreadable) Row(
                Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CtrlSecondaryButton(onClick = { ActivityLog.retry() }) { Text(stringResource(R.string.log_try_again)) }
            }
        }
        if (entries.isEmpty()) {
            // Not while the stored log is still being read, and not next to the "can't open" card.
            if (ready && !aside) {
                MessageView(Icons.Outlined.ReceiptLong, stringResource(R.string.log_empty), stringResource(R.string.log_empty_body))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().navigationBarsPadding()) {
                items(entries.asReversed()) { line ->
                    Text(line, style = CtrlType.Data, color = CtrlColors.Text, modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 6.dp))
                }
            }
        }
    }
    if (exporting) {
        ExportSheet(
            onDismiss = { exporting = false },
            onSave = {
                exporting = false
                // Coming back from the file picker isn't a reason for the app lock to ask again.
                com.vknxworks.wakectrl.ui.lock.AppLock.expectReturn()
                runCatching { save.launch(LogExport.fileName(java.time.LocalDate.now())) }
            },
            onShare = {
                exporting = false
                scope.launch {
                    val log = ActivityLog.forExport()
                    if (log == null) {
                        Toast.makeText(context, R.string.log_share_unreadable, Toast.LENGTH_LONG).show()
                        return@launch
                    }
                    if (log.missing) Toast.makeText(context, R.string.log_shared_part, Toast.LENGTH_LONG).show()
                    val text = LogExport.text(log.lines, BuildConfig.VERSION_NAME, Build.VERSION.RELEASE)
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                    runCatching { context.startActivity(Intent.createChooser(send, null)) }
                }
            },
        )
    }
}

/** "Export": save the log as a text file or hand it to another app. */
@Composable
private fun ExportSheet(onDismiss: () -> Unit, onSave: () -> Unit, onShare: () -> Unit) {
    CtrlBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.log_export), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
            Text(
                stringResource(R.string.log_export_note),
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Column(Modifier.navigationBarsPadding().padding(vertical = 8.dp)) {
                GroupRow(stringResource(R.string.log_export_save), stringResource(R.string.log_export_save_sub), icon = Icons.Outlined.SaveAlt, onClick = onSave)
                GroupRow(stringResource(R.string.log_export_share), stringResource(R.string.log_export_share_sub), icon = Icons.Outlined.Share, onClick = onShare)
            }
        }
    }
}
