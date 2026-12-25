package com.vknxworks.wakectrl.wake

import com.vknxworks.wakectrl.data.crypto.DataKeyStore
import com.vknxworks.wakectrl.data.crypto.Kept
import com.vknxworks.wakectrl.data.crypto.KeyWrapper
import com.vknxworks.wakectrl.data.forgetSealed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files

/** What a reset leaves of the activity log, and what an export of it may call complete. */
class ActivityLogKeptTest {
    /** Stands in for the Android Keystore. */
    private class Hardware(val secret: Byte = 7, var busy: Boolean = false) : KeyWrapper {
        override fun isBusy(error: Throwable) = error is IOException
        override fun wrap(plain: ByteArray): ByteArray {
            if (busy) throw IOException("busy")
            return byteArrayOf(secret) + plain.reversedArray()
        }
        override fun unwrap(wrapped: ByteArray): ByteArray {
            if (busy) throw IOException("busy")
            check(wrapped[0] == secret) { "wrong key" }
            return wrapped.drop(1).reversed().toByteArray()
        }
    }

    private inner class Log(dir: File, hardware: Hardware = Hardware()) {
        val lines = MutableStateFlow<List<String>>(emptyList())
        val keys = DataKeyStore(dir, hardware)
        val kept = Kept(ActivityLog.file(dir, keys), emptyList(), keys, scope, onChange = { lines.value = it }, goOn = true).also { it.start() }
        fun add(line: String) = kept.post { it + line }
        suspend fun export() = ActivityLog.exportOf(kept, lines)
    }

    private lateinit var dir: File
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Before fun setUp() { dir = Files.createTempDirectory("log").toFile() }
    @After fun tearDown() {
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        dir.deleteRecursively()
    }

    private suspend fun until(what: suspend () -> Boolean) = withTimeout(10_000) { while (!what()) delay(5) }

    @Test fun linesAddedDuringAResetAreGoneOrOpenAfterARestart() = runBlocking {
        repeat(150) { round ->
            val d = File(dir, "r$round").apply { mkdirs() }
            val log = Log(d)
            log.add("first")
            val adding = Thread { repeat(20) { n -> log.add("line $n"); Thread.yield() } }.apply { start() }
            assertTrue(forgetSealed(log.keys, log.kept::wipe))
            adding.join()
            log.add("last")
            until { Log(d).export()?.lines?.lastOrNull() == "last" }
        }
    }

    /** The log itself was never started in this test: that is "not known", never "deleted". */
    @Test fun aLogThatWasNeverStartedDoesNotCountAsDeleted() = runBlocking {
        assertFalse(ActivityLog.forget())
        assertNull(ActivityLog.forExport())
    }

    @Test fun nothingStaysAfterAReset() = runBlocking {
        val log = Log(dir)
        log.add("one")
        until { dir.list()!!.toSet() == setOf("data.key", "data.key.2", "activity.log") }
        assertTrue(forgetSealed(log.keys, log.kept::wipe))
        assertEquals(emptyList<String>(), dir.list()!!.toList())
    }

    @Test fun anExportSaysWhatIsMissingAndIsNotMadeWhileTheLogIsShut() = runBlocking {
        Log(dir).add("one")
        until { File(dir, "activity.log").exists() }
        // Asked at once: the first read is waited for.
        Log(dir).export()!!.let { assertEquals(listOf("one"), it.lines); assertFalse(it.missing) }
        val shut = Log(dir, Hardware(busy = true))
        assertNull(shut.export())
        shut.add("two")
        until { shut.lines.value.isNotEmpty() }
        assertNull(shut.export())
        // The key is lost and a new log has begun.
        val next = Log(dir, Hardware(secret = 9))
        next.add("three")
        until { next.export() != null }
        next.export()!!.let { assertEquals(listOf("three"), it.lines); assertTrue(it.missing) }
    }
}
