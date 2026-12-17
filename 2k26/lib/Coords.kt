import kotlin.math.abs

data class Coord(
    val x: Long,
    val y: Long,
) {
    constructor(x: Int, y: Int) : this(x.toLong(), y.toLong())

    operator fun plus(other: Coord) = Coord(x + other.x, y + other.y)

    operator fun minus(other: Coord) = Coord(x - other.x, y - other.y)

    operator fun times(k: Long) = Coord(x * k, y * k)

    operator fun unaryMinus() = Coord(-x, -y)

    fun manhattanDist(other: Coord): Long = abs(other.x - x) + abs(other.y - y)
}

enum class Direction(
    val delta: Coord,
) {
    UP(Coord(0, -1)),
    DOWN(Coord(0, 1)),
    LEFT(Coord(-1, 0)),
    RIGHT(Coord(1, 0)),
    ;

    operator fun component1(): Coord = delta

    val opposite: Direction
        get() =
            when (this) {
                UP -> DOWN
                DOWN -> UP
                LEFT -> RIGHT
                RIGHT -> LEFT
            }

    companion object {
        val deltas = entries.map { it.delta }
    }
}
