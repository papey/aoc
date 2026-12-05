@file:Import("lib/Timing.kt")

import java.io.File

fun <T> sequences(
    maxLen: Int,
    items: List<T>,
): Sequence<List<T>> =
    sequence {
        for (x in items) {
            yield(listOf(x))
            if (maxLen > 1) for (tail in sequences(maxLen - 1, items)) yield(listOf(x) + tail)
        }
    }

typealias Button = (Long) -> Long

val rules: List<Pair<Regex, (List<String>) -> Button>> =
    listOf(
        Regex("""\[(\d+)]""") to { (a) -> { v -> if (v == 0L) a.toLong() else "$v$a".toLong() } },
        Regex("""\[\*(\d+)]""") to { (a) -> { v -> v * a.toLong() } },
        Regex("""\[/(\d+)]""") to { (a) -> { v -> v / a.toLong() } },
        Regex("""\[(\d+)->(\d+)]""") to { (a, b) -> { v -> v.toString().replace(a, b).toLong() } },
        Regex("""\[oct]""") to { _ -> { v -> v.toString(8).toLong() } },
        Regex("""\[bksp]""") to { _ -> { v -> v / 10 } },
    )

fun parseButton(token: String): Button =
    rules.firstNotNullOfOrNull { (regex, builder) ->
        regex.matchEntire(token)?.let { builder(it.groupValues.drop(1)) }
    } ?: error("unknown button: $token")

fun parse(filepath: String): List<Button> =
    File(filepath)
        .readLines()
        .first()
        .split(" ")
        .map(::parseButton)

fun p1(buttons: List<Button>): Long =
    sequences(3, buttons)
        .map { buttons -> buttons.fold(0L, { v, press -> press(v) }) }
        .toSet()
        .sum()

fun p2(buttons: List<Button>): Long {
    val seen = mutableSetOf(0L)
    val candidates = ArrayDeque(listOf(0L))

    while (candidates.isNotEmpty()) {
        val candidate = candidates.removeFirst()
        for (press in buttons) {
            val output = press(candidate)
            if (output in 0..9999 && seen.add(output)) candidates.addLast(output)
        }
    }

    return seen.sum()
}

val input = parse("inputs/d05.txt")

timed("p1") { p1(input) }
timed("p2") { p2(input) }
