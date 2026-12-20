package com.qrkota.pekanbaru


import java.io.Reader
import java.util.Locale
import kotlin.math.exp

/** Parameter dipelajari oleh ml/train.py. Tidak mengirim teks pengguna ke server. */
class IntentModel(reader: Reader) {
    private val rows = reader.readLines()
    private val labels = rows.first().split('\t')
    private val weights = rows.drop(1).associate { row ->
        val fields = row.split('\t')
        fields.first() to fields.drop(1).map { it.toDouble() }
    }
    fun predict(text: String): Pair<String, Int>? {
        val scores = DoubleArray(labels.size)
        val words = text.lowercase(Locale.ROOT).split(Regex("[^a-z]+")).mapNotNull(weights::get)
        if (words.isEmpty()) return null
        words.forEach { vector -> scores.indices.forEach { scores[it] += vector[it] } }
        val i = scores.indices.maxBy { scores[it] }
        val score = 1.0 / scores.sumOf { exp(it - scores[i]) }
        if (score < 0.30) return null
        return labels[i] to (score * 100).toInt()
    }
}
