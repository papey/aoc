import kotlin.math.abs

data class Coord(
    val x: Int,
    val y: Int,
) {
    operator fun plus(other: Coord) = Coord(x + other.x, y + other.y)

    operator fun minus(other: Coord) = Coord(x - other.x, y - other.y)

    operator fun unaryMinus() = Coord(-x, -y)

    private fun neighbor(direction: Direction) = this + direction.delta

    fun neighbors() = Direction.entries.map { neighbor(it) }

    fun manathanDist(other: Coord): Int = abs(other.x - x) + abs(other.y - y)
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

    companion object {
        val deltas = entries.map { it.delta }
    }
}
