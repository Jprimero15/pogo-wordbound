package com.pogo.wordbound.performance

import com.badlogic.gdx.Gdx
import kotlin.math.ceil

/** Low-allocation rolling frame and SpriteBatch draw-call sampler for device profiling. */
class GamePerformanceMetrics(
    private val logTag: String = "PogoPerformance",
    private val reportIntervalSeconds: Float = 5f,
    private val windowSize: Int = 240
) {
    private val frameMillis = FloatArray(windowSize.coerceAtLeast(30))
    private val drawCalls = IntArray(frameMillis.size)
    private var writeIndex = 0
    private var sampleCount = 0
    private var elapsed = 0f
    private var totalFrames = 0L

    fun record(deltaSeconds: Float, calls: Int) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        frameMillis[writeIndex] = dt * 1000f
        drawCalls[writeIndex] = calls.coerceAtLeast(0)
        writeIndex = (writeIndex + 1) % frameMillis.size
        sampleCount = (sampleCount + 1).coerceAtMost(frameMillis.size)
        totalFrames++
        elapsed += dt
        if (elapsed >= reportIntervalSeconds) {
            report()
            elapsed = 0f
        }
    }

    private fun report() {
        if (sampleCount == 0) return
        val times = frameMillis.copyOf(sampleCount)
        times.sort()
        var drawTotal = 0L
        var drawMax = 0
        for (index in 0 until sampleCount) {
            val calls = drawCalls[index]
            drawTotal += calls.toLong()
            drawMax = maxOf(drawMax, calls)
        }
        val average = times.average()
        val p95 = times[(ceil(sampleCount * 0.95).toInt() - 1).coerceIn(0, sampleCount - 1)]
        val maximum = times.last()
        Gdx.app.log(
            logTag,
            "Battle profile: samples=$sampleCount totalFrames=$totalFrames " +
                "frameMs(avg=${"%.2f".format(average)}, p95=${"%.2f".format(p95)}, max=${"%.2f".format(maximum)}) " +
                "drawCalls(avg=${"%.2f".format(drawTotal.toDouble() / sampleCount)}, max=$drawMax)"
        )
    }
}
