@file:Import("lib/Timing.kt")
@file:Import("lib/Coords.kt")

import java.io.File
import java.util.PriorityQueue

typealias Route = Pair<Direction, Direction>
typealias CostMap = Map<Route, Long>
typealias CostTable = Map<Char, CostMap>

private data class State(
    val entry: Direction,
    val coord: Coord,
)

private data class Node(
    val state: State,
    val dist: Long,
) : Comparable<Node> {
    override fun compareTo(other: Node) = dist.compareTo(other.dist)
}

fun p1(filepath: String): Long {
    val rooms =
        File(filepath)
            .readText()
            .trim()
            .split("\n\n\n")
            .map(Room::parse)
            .associateBy(Room::id)

    val initialCosts: CostTable = rooms.mapValues { (_, room) -> room.baseCosts }

    val finalCosts =
        (1..9).fold(initialCosts) { costs, _ ->
            rooms.mapValues { (_, room) -> room.expandedCosts(costs) }
        }

    return finalCosts.getValue('T').getValue(Direction.LEFT to Direction.RIGHT) - 1
}

enum class Tile(
    val ch: Char,
) {
    EMPTY('.'),
    WALL('#'),
    ;

    companion object {
        private val byChar = entries.associateBy(Tile::ch)

        fun of(c: Char): Tile = byChar.getValue(c)
    }
}

class Room(
    val id: Char,
    val recursiveGrid: Map<Coord, Char>,
    val mundaneGrid: Map<Coord, Tile>,
    val height: Int,
    val width: Int,
) {
    val openings: Map<Direction, Coord> =
        mapOf(
            Direction.UP to Coord(width / 2, 0),
            Direction.DOWN to Coord(width / 2, height - 1),
            Direction.LEFT to Coord(0, height / 2),
            Direction.RIGHT to Coord(width - 1, height / 2),
        )

    private val openingAt: Map<Coord, Direction> =
        openings.entries.associate { (dir, coord) -> coord to dir }

    val baseCosts: CostMap =
        buildMap {
            for ((enterDir, enterCoord) in openings) {
                val dists = bfs(enterCoord)
                for ((exitDir, exitCoord) in openings) {
                    if (enterDir != exitDir) {
                        dists[exitCoord]?.let { put(enterDir to exitDir, it + 1) }
                    }
                }
            }
        }

    fun expandedCosts(costs: CostTable): CostMap =
        buildMap {
            for (start in openings.keys) {
                for ((exit, dist) in shortestExits(start, costs)) {
                    if (start != exit) put(start to exit, dist)
                }
            }
        }

    private fun shortestExits(
        from: Direction,
        costs: CostTable,
    ): Map<Direction, Long> {
        val bestExits = mutableMapOf<Direction, Long>()
        val visited = mutableSetOf<State>()
        val queue =
            PriorityQueue<Node>().apply {
                add(Node(State(from, openings.getValue(from)), 0L))
            }

        while (queue.isNotEmpty()) {
            val (state, dist) = queue.poll()
            if (!visited.add(state)) continue

            val subRoomCosts = costs.getValue(recursiveGrid.getValue(state.coord))

            openingAt[state.coord]?.takeIf { dist > 0L }?.let { exitDir ->
                subRoomCosts[state.entry to exitDir]?.let { stepCost ->
                    bestExits.merge(exitDir, dist + stepCost, ::minOf)
                }
            }

            for (exitDir in Direction.entries) {
                val nextCoord = state.coord + exitDir.delta
                if (nextCoord !in recursiveGrid) continue

                val stepCost = subRoomCosts[state.entry to exitDir] ?: continue
                queue.add(Node(State(exitDir.opposite, nextCoord), dist + stepCost))
            }
        }

        return bestExits
    }

    private fun bfs(start: Coord): Map<Coord, Long> =
        buildMap {
            val queue = ArrayDeque<Pair<Coord, Long>>().apply { add(start to 0L) }
            while (queue.isNotEmpty()) {
                val (coord, dist) = queue.removeFirst()
                if (coord in this) continue
                put(coord, dist)

                for (dir in Direction.entries) {
                    val next = coord + dir.delta
                    if (mundaneGrid[next] == Tile.EMPTY && next !in this) {
                        queue.addLast(next to dist + 1)
                    }
                }
            }
        }

    companion object {
        fun parse(input: String): Room {
            val (header, recursiveBlock, mundaneBlock) = input.split("\n\n").map(String::lines)
            val id = header.first().substringAfter('"').first()

            return Room(
                id = id,
                recursiveGrid = recursiveBlock.toGrid { it },
                mundaneGrid = mundaneBlock.toGrid(Tile::of),
                height = recursiveBlock.size,
                width = recursiveBlock.first().length,
            )
        }

        private fun <T> List<String>.toGrid(transform: (Char) -> T): Map<Coord, T> =
            buildMap {
                forEachIndexed { y, line ->
                    line.forEachIndexed { x, ch -> put(Coord(x, y), transform(ch)) }
                }
            }
    }
}

timed("p1") { p1("inputs/d12.txt") }
timed("p2") { "🎄" }
