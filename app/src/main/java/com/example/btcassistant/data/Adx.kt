package com.example.btcassistant.data

import kotlin.math.abs
import kotlin.math.max

/** Standard Wilder ADX. Returns 0 when there are fewer than 2 * period + 1 candles. */
internal fun wilderAdx(xs: List<StrategyCandle>, period: Int): Double {
    if (xs.size < period * 2 + 1) return 0.0
    var plus = 0.0; var minus = 0.0; var tr = 0.0
    var dxSum = 0.0; var adx = 0.0
    for (i in 1 until xs.size) {
        val a = xs[i - 1]; val b = xs[i]
        val up = b.high - a.high; val down = a.low - b.low
        val p = if (up > down && up > 0) up else 0.0
        val m = if (down > up && down > 0) down else 0.0
        val range = max(b.high - b.low, max(abs(b.high - a.close), abs(b.low - a.close)))
        if (i <= period) { plus += p; minus += m; tr += range }
        else { plus += p - plus / period; minus += m - minus / period; tr += range - tr / period }
        if (i < period) continue
        val sum = plus + minus
        val dx = if (tr > 0 && sum > 0) abs(plus - minus) / sum * 100.0 else 0.0
        val n = i - period + 1
        if (n <= period) { dxSum += dx; if (n == period) adx = dxSum / period }
        else adx = (adx * (period - 1) + dx) / period
    }
    return adx.coerceIn(0.0, 100.0)
}
