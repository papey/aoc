import java.io.File

fun parse(filepath: String): List<Position> = File(filepath).readText().trim().map(Position::of)

enum class Position(
    val symbol: Char,
) {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v'),
    ;

    fun distanceTo(target: Position): Int = (target.ordinal - ordinal - 1).mod(entries.size) + 1

    companion object {
        private val bySymbol = entries.associateBy { it.symbol }

        fun of(c: Char): Position = bySymbol.getValue(c)
    }
}

fun distance(program: List<Position>): Int =
    (listOf(Position.RED) + program)
        .zipWithNext { a: Position, b: Position -> a.distanceTo(b) }
        .sum()

fun p1(program: List<Position>): Int = distance(program)

fun p2(program: List<Position>): Int =
    program
        .sortedByDescending { Position.RED.distanceTo(it) }
        .let(::distance)

val program = parse("inputs/d02.txt")

println("p1: ${p1(program)}")

println("p2: ${p2(program)}")
