@file:Import("lib/Timing.kt")

import java.io.File

data class Config(
    val seed: String,
    val start: Int,
    val length: Int,
    val seedLen: Int = seed.length,
) {
    // https://en.wikipedia.org/wiki/Triangular_number
    fun lenAt(round: Long): Long = seedLen + (round * (round + 1)) / 2

    fun letterAt(index: Long): Char =
        if (index < seedLen) {
            return seed[index.toInt()]
        } else {
            // minimum number of round needed to have enough chars generated
            val addedByRound = generateSequence(1L) { it + 1 }.find { lenAt(it) > index } ?: error("no len found from candidate")
            // find the offset from reversed output
            val reversedOffset = index - lenAt(addedByRound - 1)
            letterAt(2L * addedByRound - 2L - reversedOffset)
        }
}

fun parse(filepath: String): Config =
    File(filepath)
        .readLines()
        .map {
            it.substringAfter(": ")
        }.let { (seed, start, len) -> Config(seed, start.toInt(), len.toInt()) }

fun p1(filepath: String): String =
    parse(filepath).let { config ->
        (0 until config.length).map { config.letterAt(config.start.toLong() - 1 + it) }.joinToString("")
    }

fun p2(filepath: String): String =
    parse(filepath).let { config ->
        (0 until config.length).map { config.letterAt(config.start.toLong() - 1 + it + 100000000000000L) }.joinToString("")
    }

timed("p1") { p1("inputs/d08.txt") }
timed("p2") { p2("inputs/d08.txt") }
