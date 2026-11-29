package com.stockfishfloating.analyzer.engine

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/** Runs a bundled Android/Bionic Stockfish executable and exposes its UCI text stream. */
class StockfishController(private val context: Context) {
    private var process: Process? = null
    private var writer: BufferedWriter? = null
    private var readerThread: Thread? = null
    private val output = LinkedBlockingQueue<ReaderEvent>()

    fun isRunning(): Boolean = process?.isAlive == true

    fun isBundled(): Boolean = resolveEngineFile().isFile

    suspend fun start() = withContext(Dispatchers.IO) {
        if (isRunning()) return@withContext
        val executable = resolveEngineFile()
        if (!executable.isFile) {
            throw EngineException(
                "Binary Stockfish untuk ${Build.SUPPORTED_ABIS.firstOrNull() ?: "ABI ini"} belum tersedia. " +
                    "Lihat README dan folder app/src/main/jniLibs."
            )
        }
        if (!executable.canExecute() && !executable.setExecutable(true, true)) {
            throw EngineException("Tidak dapat memberi izin eksekusi pada binary Stockfish.")
        }

        output.clear()
        try {
            val started = ProcessBuilder(executable.absolutePath)
                .directory(context.filesDir)
                .redirectErrorStream(true)
                .start()
            process = started
            writer = BufferedWriter(OutputStreamWriter(started.outputStream, Charsets.UTF_8))
            val reader = BufferedReader(InputStreamReader(started.inputStream, Charsets.UTF_8))
            readerThread = Thread({
                try {
                    while (true) {
                        val line = reader.readLine() ?: break
                        output.offer(ReaderEvent.Line(line))
                    }
                    output.offer(ReaderEvent.End("Stockfish menutup output."))
                } catch (error: Exception) {
                    output.offer(ReaderEvent.End(error.message ?: "Gagal membaca output Stockfish."))
                } finally {
                    runCatching { reader.close() }
                }
            }, "Stockfish-UCI-Reader").apply {
                isDaemon = true
                start()
            }
        } catch (error: Exception) {
            stop()
            throw EngineException("Gagal menjalankan Stockfish: ${error.message}", error)
        }
    }

    suspend fun send(command: String) = withContext(Dispatchers.IO) {
        val out = writer ?: throw EngineException("Engine belum dijalankan.")
        try {
            out.write(command)
            out.newLine()
            out.flush()
        } catch (error: Exception) {
            throw EngineException("Gagal mengirim perintah UCI: ${error.message}", error)
        }
    }

    suspend fun readUntil(
        timeoutMs: Long = 15_000,
        predicate: (String) -> Boolean
    ): List<String> = withContext(Dispatchers.IO) {
        val lines = mutableListOf<String>()
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs)
        while (true) {
            coroutineContext.ensureActive()
            val remaining = deadline - System.nanoTime()
            if (remaining <= 0L) {
                throw EngineException(
                    "Waktu tunggu Stockfish habis. Output terakhir: ${lines.lastOrNull() ?: "(kosong)"}"
                )
            }
            val event = output.poll(remaining, TimeUnit.NANOSECONDS)
                ?: throw EngineException(
                    "Waktu tunggu Stockfish habis. Output terakhir: ${lines.lastOrNull() ?: "(kosong)"}"
                )
            when (event) {
                is ReaderEvent.Line -> {
                    lines += event.value
                    if (predicate(event.value)) return@withContext lines
                }
                is ReaderEvent.End -> throw EngineException(
                    "Proses Stockfish berhenti. ${event.reason} Output terakhir: ${lines.lastOrNull() ?: "(kosong)"}"
                )
            }
        }
        @Suppress("UNREACHABLE_CODE")
        lines
    }

    suspend fun stop() = withContext(Dispatchers.IO) {
        runCatching {
            writer?.apply { write("quit"); newLine(); flush() }
        }
        val current = process
        if (current != null) {
            runCatching { current.waitFor(700, TimeUnit.MILLISECONDS) }
            if (current.isAlive) current.destroy()
            if (current.isAlive) current.destroyForcibly()
        }
        runCatching { writer?.close() }
        process = null
        writer = null
        readerThread = null
        output.clear()
    }

    private fun resolveEngineFile(): File {
        val abi = Build.SUPPORTED_ABIS.firstOrNull { it == "arm64-v8a" || it == "x86_64" }
            ?: throw EngineException("ABI perangkat tidak didukung. Dibutuhkan arm64-v8a atau x86_64.")
        val file = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")
        if (!file.isFile) {
            throw EngineException("Binary Stockfish untuk $abi belum disertakan dalam APK.")
        }
        return file
    }

    private sealed interface ReaderEvent {
        data class Line(val value: String) : ReaderEvent
        data class End(val reason: String) : ReaderEvent
    }
}

class EngineException(message: String, cause: Throwable? = null) : Exception(message, cause)
