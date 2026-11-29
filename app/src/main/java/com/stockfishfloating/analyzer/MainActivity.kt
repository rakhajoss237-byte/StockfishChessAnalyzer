package com.stockfishfloating.analyzer

import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.stockfishfloating.analyzer.engine.ChessEngineManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.stockfishfloating.analyzer.databinding.ActivityMainBinding

/** Main screen for offline FEN analysis and application readiness checks. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var engineManager: ChessEngineManager
    private var analysisJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        engineManager = ChessEngineManager(applicationContext)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.valueAppVersion.text = BuildConfig.VERSION_NAME
        binding.valueAndroid.text = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        binding.valueAbi.text = Build.SUPPORTED_ABIS.firstOrNull() ?: "-"

        binding.btnAnalyzeFen.setOnClickListener {
            if (analysisJob?.isActive == true) {
                binding.valueAnalysisResult.text = "Menghentikan analisis..."
                analysisJob?.cancel()
                return@setOnClickListener
            }

            val fen = binding.inputFen.text?.toString().orEmpty()
            val depth = binding.inputDepth.text?.toString()?.toIntOrNull() ?: 12
            binding.btnAnalyzeFen.setText(R.string.btn_stop)
            binding.valueAnalysisResult.text = "Menyiapkan Stockfish..."
            analysisJob = lifecycleScope.launch {
                try {
                    val result = engineManager.analyze(fen, depth)
                    val score = when {
                        result.mateInMoves != null -> "Mate score: ${result.mateInMoves}"
                        result.scoreCentipawns != null -> "${if (result.scoreCentipawns >= 0) "+" else ""}${"%.2f".format(java.util.Locale.US, result.scoreCentipawns / 100.0)} pawn (cp)"
                        else -> "Tidak tersedia"
                    }
                    binding.valueAnalysisResult.text = buildString {
                        appendLine("Evaluasi: $score")
                        appendLine("Catatan: skor UCI dari sisi pemain yang sedang jalan")
                        appendLine("Depth: ${result.depth ?: "-"}")
                        appendLine("Best move (UCI): ${result.bestMoveUci}")
                        append("PV: ${result.principalVariation ?: "-"}")
                    }
                } catch (cancelled: CancellationException) {
                    if (!isFinishing && !isDestroyed) {
                        binding.valueAnalysisResult.text = "Analisis dihentikan."
                    }
                } catch (error: Exception) {
                    if (!isFinishing && !isDestroyed) {
                        binding.valueAnalysisResult.text = "Analisis gagal: ${error.message}"
                    }
                } finally {
                    if (!isFinishing && !isDestroyed) {
                        binding.btnAnalyzeFen.setText(R.string.btn_analyze)
                    }
                    analysisJob = null
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val engineReady = engineManager.isEngineBundled()
        setStatus(
            binding.valueEngine,
            ok = engineReady,
            okText = getString(R.string.value_ok),
            failText = getString(R.string.engine_missing)
        )
    }


    private fun setStatus(view: TextView, ok: Boolean, okText: String, failText: String) {
        view.text = if (ok) okText else failText
        view.setTextColor(
            ContextCompat.getColor(this, if (ok) R.color.ok_green else R.color.warn_yellow)
        )
    }
}
