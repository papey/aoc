import java.io.File

val wildcard = 0b111111

val colorMasks: Map<Char, Int> =
    "roygbv".withIndex().associate { (i, c) -> c to (1 shl i) } + ('?' to wildcard)

fun toMask(color: Char): Int = colorMasks[color] ?: error("unsupported color: $color")

fun List<Int>.shortestPeriod(): Int =
    (1..size).first { n ->
        (0 until n).all { col -> slice(col until size step n).fold(wildcard, Int::and) != 0 }
    }

fun period(line: String): Int = line.map(::toMask).shortestPeriod()

fun p1(input: List<String>): Int = input.sumOf(::period)

fun p2(input: List<String>): Int = period(input.joinToString(""))

val input: List<String> = File("inputs/d04.txt").readLines()

println("p1: ${p1(input)}")
println("p2: ${p2(input)}")
