import java.io.File

fun parse(filepath: String): List<Int> = File(filepath).readLines().map { it.toInt() }

fun p1(input: List<Int>): Int =
    input
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { (_, count) -> count }
        .take(3)
        .map { it.key }
        .fold(1, Int::times)

fun p2(input: List<Int>): Int =
    input
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedBy { (_, count) -> count }
        .take(3)
        .map { it.key }
        .fold(1, Int::times)

val input = parse("inputs/d01.txt")
println("p1: ${p1(input)}")
println("p2: ${p2(input)}")
