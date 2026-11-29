package com.stockfishfloating.analyzer.engine

import android.content.Context
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Application-level API for offline analysis of a supplied FEN position. */
class ChessEngineManager(context: Context) {
    private val controller = StockfishController(context.applicationContext)
    private val mutex = Mutex()

    fun isEngineBundled(): Boolean = runCatching { controller.isBundled() }.getOrDefault(false)

    suspend fun analyze(fen: String, depth: Int = 12): AnalysisResult = mutex.withLock {
        require(depth in 1..30) { "Depth harus antara 1 dan 30." }
        require(FenValidator.isPlausible(fen)) { "Format FEN tidak valid." }
        controller.start()
        try {
            controller.send("uci")
            controller.readUntil { it == "uciok" }
            controller.send("setoption name Threads value 1")
            controller.send("setoption name Hash value 32")
            controller.send("isready")
            controller.readUntil { it == "readyok" }
            controller.send("position fen ${fen.trim()}")
            controller.send("go depth $depth")
            val output = controller.readUntil(timeoutMs = 180_000) { it.startsWith("bestmove ") }
            parseOutput(output)
        } finally {
            withContext(NonCancellable) { controller.stop() }
        }
    }

    private fun parseOutput(lines: List<String>): AnalysisResult {
        val info = lines.lastOrNull { it.startsWith("info ") && it.contains(" score ") }
        val bestMove = lines.lastOrNull { it.startsWith("bestmove ") }
            ?.trim()?.split(Regex("\\s+"))?.getOrNull(1) ?: "(tidak tersedia)"
        if (info == null) return AnalysisResult(null, null, null, null, bestMove, lines)

        val tokens = info.trim().split(Regex("\\s+"))
        fun valueAfter(key: String): String? = tokens.indexOf(key).takeIf { it >= 0 }
            ?.let { tokens.getOrNull(it + 1) }
        val depth = valueAfter("depth")?.toIntOrNull()
        val scoreIndex = tokens.indexOf("score")
        val scoreType = tokens.getOrNull(scoreIndex + 1)
        val scoreValue = tokens.getOrNull(scoreIndex + 2)?.toIntOrNull()
        val centipawns = scoreValue.takeIf { scoreType == "cp" }
        val mateInMoves = scoreValue.takeIf { scoreType == "mate" }
        val pv = tokens.indexOf("pv").takeIf { it >= 0 }
            ?.let { tokens.drop(it + 1).joinToString(" ") }
        return AnalysisResult(centipawns, mateInMoves, depth, pv, bestMove, lines)
    }

    suspend fun close() = mutex.withLock { controller.stop() }
}

data class AnalysisResult(
    /** Centipawn score, when Stockfish reports score cp. */
    val scoreCentipawns: Int?,
    /** Mate distance in moves, when Stockfish reports score mate. */
    val mateInMoves: Int?,
    val depth: Int?,
    val principalVariation: String?,
    val bestMoveUci: String,
    val rawOutput: List<String>
)

object FenValidator {
    fun isPlausible(fen: String): Boolean {
        val fields = fen.trim().split(Regex("\\s+"))
        if (fields.size != 6) return false
        val ranks = fields[0].split('/')
        if (ranks.size != 8) return false
        if (!ranks.withIndex().all { (rankIndex, rank) ->
                var count = 0
                var previousWasDigit = false
                rank.forEach { c ->
                    when {
                        c in '1'..'8' -> {
                            if (previousWasDigit) return@all false
                            count += c.digitToInt()
                            previousWasDigit = true
                        }
                        c in "prnbqkPRNBQK" -> {
                            if ((rankIndex == 0 || rankIndex == 7) && c.lowercaseChar() == 'p') return@all false
                            count++
                            previousWasDigit = false
                        }
                        else -> return@all false
                    }
                }
                count == 8
            }) return false
        if (fields[0].count { it == 'K' } != 1 || fields[0].count { it == 'k' } != 1) return false
        if (fields[1] !in setOf("w", "b")) return false
        if (fields[2] != "-" && (!fields[2].all { it in "KQkq" } || fields[2].toSet().size != fields[2].length)) return false
        if (fields[3] != "-") {
            val expectedRank = if (fields[1] == "w") '6' else '3'
            if (!Regex("[a-h][36]").matches(fields[3]) || fields[3].last() != expectedRank) return false
        }
        if (fields[4].toIntOrNull()?.let { it >= 0 } != true) return false
        if (fields[5].toIntOrNull()?.let { it >= 1 } != true) return false
        return true
    }
}
