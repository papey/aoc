@file:Import("lib/Timing.kt")

import java.io.File

data class Coord(
    val x: Int,
    val y: Int,
) {
    operator fun plus(other: Coord) = Coord(x + other.x, y + other.y)

    operator fun minus(other: Coord) = Coord(x - other.x, y - other.y)

    operator fun unaryMinus() = Coord(-x, -y)

    private fun neighbor(direction: Direction) = this + direction.delta

    fun neighbors() = Direction.entries.map { neighbor(it) }
}

enum class Direction(
    val delta: Coord,
) {
    UP(Coord(0, -1)),
    DOWN(Coord(0, 1)),
    LEFT(Coord(-1, 0)),
    RIGHT(Coord(1, 0)),
    ;

    companion object {
        val deltas = entries.map { it.delta }
    }
}

enum class Tile(
    val symbol: Char,
    val printTime: Int,
    connections: Set<Direction>,
) {
    OBSTRUCTION('#', 0, emptySet()),

    DAMAGED('.', 0, emptySet()),

    VERTICAL('|', 2, setOf(Direction.UP, Direction.DOWN)),

    HORIZONTAL('-', 3, setOf(Direction.LEFT, Direction.RIGHT)),

    CORNER_DOWN_RIGHT('F', 5, setOf(Direction.DOWN, Direction.RIGHT)),

    CORNER_DOWN_LEFT('7', 7, setOf(Direction.DOWN, Direction.LEFT)),

    CORNER_UP_RIGHT('L', 11, setOf(Direction.UP, Direction.RIGHT)),

    CORNER_UP_LEFT('J', 13, setOf(Direction.UP, Direction.LEFT)),
    ;

    val isTrace: Boolean = connections.size == 2
    val offsets: Set<Coord> = connections.mapTo(HashSet()) { it.delta }

    companion object {
        val traces = entries.filter { it.isTrace }
        private val bySymbol = entries.associateBy(Tile::symbol)

        fun fromSymbol(symbol: Char): Tile = bySymbol[symbol] ?: error("Unknown tile: '$symbol'")
    }
}

fun parseGrid(filepath: String): MutableMap<Coord, Tile> =
    HashMap<Coord, Tile>().apply {
        File(filepath).readLines().forEachIndexed { y, line ->
            line.forEachIndexed { x, s ->
                put(Coord(x, y), Tile.fromSymbol(s))
            }
        }
    }

fun Map<Coord, Tile>.score(): Long =
    entries.sumOf { (coord, tile) ->
        val factor = 1L + coord.y + (1000L * coord.x)
        factor * tile.printTime
    }

fun Map<Coord, Tile>.candidates(at: Coord): List<Tile> =
    Tile.traces.filter { candidate ->
        Direction.deltas.all { offset ->
            val opens = offset in candidate.offsets
            when (val other = get(at + offset)) {
                null, Tile.OBSTRUCTION -> !opens
                Tile.DAMAGED -> true
                else -> opens == (-offset in other.offsets)
            }
        }
    }

fun Map<Coord, Tile>.candidate(at: Coord): Tile? {
    var match: Tile? = null
    for (candidate in Tile.traces) {
        val fits =
            Direction.deltas.all { offset ->
                val opens = offset in candidate.offsets
                when (val other = get(at + offset)) {
                    null, Tile.OBSTRUCTION -> !opens
                    Tile.DAMAGED -> true
                    else -> opens == (-offset in other.offsets)
                }
            }
        if (fits) {
            if (match != null) return null
            match = candidate
        }
    }
    return match
}

fun propagate(grid: MutableMap<Coord, Tile>) {
    val queue = ArrayDeque<Coord>()
    val inQueue = HashSet<Coord>()

    for ((coord, tile) in grid) {
        if (tile == Tile.DAMAGED) {
            queue.addLast(coord)
            inQueue.add(coord)
        }
    }

    while (queue.isNotEmpty()) {
        val coord = queue.removeFirst()
        inQueue.remove(coord)
        if (grid[coord] != Tile.DAMAGED) continue

        val solved = grid.candidate(coord) ?: continue
        grid[coord] = solved

        for (delta in Direction.deltas) {
            val neighbor = coord + delta
            if (grid[neighbor] == Tile.DAMAGED && inQueue.add(neighbor)) {
                queue.addLast(neighbor)
            }
        }
    }
}

fun Map<Coord, Tile>.rejectInvalidLoops(
    start: Coord,
    totalTraces: Int,
): Boolean {
    val startTile = get(start) ?: return false
    var prev = start
    var curr = start + startTile.offsets.first()
    var length = 1

    while (curr != start) {
        val tile = get(curr) ?: return false
        if (!tile.isTrace) return false
        val next = tile.offsets.map { curr + it }.firstOrNull { it != prev } ?: return false
        prev = curr
        curr = next
        length++
    }
    return length < totalTraces
}

fun propagateLoop(
    initial: Map<Coord, Tile>,
    totalTraces: Int,
): MutableMap<Coord, Tile>? {
    val grid = HashMap(initial)
    val queue = ArrayDeque<Coord>()
    val inQueue = HashSet<Coord>()

    for ((coord, tile) in grid) {
        if (tile == Tile.DAMAGED) {
            queue.addLast(coord)
            inQueue.add(coord)
        }
    }

    while (queue.isNotEmpty()) {
        val coord = queue.removeFirst()
        inQueue.remove(coord)
        if (grid[coord] != Tile.DAMAGED) continue

        val candidates = grid.candidates(coord)
        when (candidates.size) {
            0 -> {
                return null
            }

            1 -> {
                grid[coord] = candidates.single()
                if (grid.rejectInvalidLoops(coord, totalTraces)) return null
                for (delta in Direction.deltas) {
                    val neighbor = coord + delta
                    if (grid[neighbor] == Tile.DAMAGED && inQueue.add(neighbor)) {
                        queue.addLast(neighbor)
                    }
                }
            }
        }
    }
    return grid
}

fun findLoop(
    state: Map<Coord, Tile>,
    totalTraces: Int,
): Map<Coord, Tile>? {
    val propagated = propagateLoop(state, totalTraces) ?: return null

    val (coord, _) =
        propagated.entries
            .filter { it.value == Tile.DAMAGED }
            .minByOrNull { (coord, _) -> propagated.candidates(coord).size }
            ?: return propagated

    for (candidate in propagated.candidates(coord)) {
        val nextState = HashMap(propagated).apply { put(coord, candidate) }
        if (!nextState.rejectInvalidLoops(coord, totalTraces)) {
            findLoop(nextState, totalTraces)?.let { return it }
        }
    }

    return null
}

fun p1(filepath: String): Long {
    val grid = parseGrid(filepath)
    propagate(grid)
    return grid.score()
}

fun p2(filepath: String): Long {
    val grid = parseGrid(filepath)
    val totalTraces = grid.values.count { it != Tile.OBSTRUCTION }
    val solved = findLoop(grid, totalTraces) ?: error("No giant loop found")
    return solved.score()
}

timed("p1") { p1("inputs/d09.txt") }
timed("p2") { p2("inputs/d09.txt") }
