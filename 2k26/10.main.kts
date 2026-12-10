@file:Import("lib/Timing.kt")
@file:Import("lib/Coords.kt")

import java.io.File
import java.util.PriorityQueue

enum class Tile(
    val symbol: Char,
) {
    ROBOT('@'),

    CRYSTAL('#'),

    PATH('.'),

    SHELTER('S'),
    ;

    companion object {
        private val bySymbol = entries.associateBy(Tile::symbol)

        fun fromSymbol(symbol: Char): Tile = bySymbol[symbol] ?: error("Unknown tile: '$symbol'")
    }
}

typealias Grid = Map<Coord, Tile>

fun Grid.allRobots(): List<Coord> = entries.filter { (_, v) -> v == Tile.ROBOT }.map { it.key }

fun Grid.allShelters(): List<Coord> = entries.filter { (_, v) -> v == Tile.SHELTER }.map { it.key }

fun Grid.instructionsRequired(): Int =
    allRobots()
        .map { r ->
            allShelters()
                .mapNotNull { s ->
                    path(r, s)?.size
                }.map { it - 1 }
                .min()
        }.sum()

fun Grid.broadcastedInstructionsRequired(): Int {
    val targets =
        allRobots().map { r ->
            allShelters().find { s -> path(r, s) != null } ?: error("No shelter found for $r")
        }

    fun heuristic(robots: List<Coord>): Int = robots.indices.maxOf { i -> robots[i].manathanDist(targets[i]) }

    val open = PriorityQueue<Pair<List<Coord>, Int>>(compareBy { it.second })
    val score = mutableMapOf(allRobots() to 0)
    val closed = mutableSetOf<List<Coord>>()
    open.add(allRobots() to heuristic(allRobots()))

    while (open.isNotEmpty()) {
        val (current, _) = open.poll()

        if (current == targets) return score.get(targets)!!
        if (!closed.add(current)) continue

        val nextScore = score.get(current)!! + 1

        for ((delta) in Direction.entries) {
            val nextState =
                current.mapIndexed { i, r ->
                    val next = r + delta
                    val tile = this[next]

                    if (tile == null || tile == Tile.CRYSTAL) r else next
                }

            if (nextState in closed) continue

            if (nextScore < score.getOrDefault(nextState, Int.MAX_VALUE)) {
                score[nextState] = nextScore
                open.add(nextState to (nextScore + heuristic(nextState)))
            }
        }
    }

    error("no solution found")
}

fun Grid.path(
    start: Coord,
    goal: Coord,
): List<Coord>? {
    val queue = ArrayDeque<List<Coord>>()
    val visited = mutableSetOf(start)

    queue.addLast(listOf(start))

    while (queue.isNotEmpty()) {
        val currentPath = queue.removeFirst()
        val coord = currentPath.last()

        if (coord == goal) return currentPath

        for (neighbor in coord.neighbors()) {
            val tile = this[neighbor] ?: continue
            if (tile == Tile.CRYSTAL) continue

            if (visited.add(neighbor)) {
                queue.addLast(currentPath + neighbor)
            }
        }
    }

    return null
}

fun parseGrid(rawGrid: String): Grid =
    buildMap {
        rawGrid.split('\n').forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                put(Coord(x, y), Tile.fromSymbol(c))
            }
        }
    }

fun parse(filepath: String): List<Grid> = File(filepath).readText().split("\n\n").map { parseGrid(it) }

fun p1(filepath: String): Long =
    parse(filepath).fold(1L) { acc, grid ->
        acc * grid.instructionsRequired()
    }

fun p2(filepath: String): Long =
    parse(filepath).fold(1L) { acc, grid ->
        acc * grid.broadcastedInstructionsRequired()
    }

timed("p1") { p1("inputs/d10.txt") }
timed("p2") { p2("inputs/d10.txt") }
