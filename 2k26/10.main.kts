@file:Import("lib/Timing.kt")
@file:Import("lib/Coords.kt")

import java.io.File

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

fun Grid.instructionsRequired(): Int {
    val allRobots = entries.filter { (_, v) -> v == Tile.ROBOT }.map { it.key }
    val allShelters = entries.filter { (_, v) -> v == Tile.SHELTER }.map { it.key }

    return allRobots
        .map { r ->
            allShelters
                .mapNotNull { s ->
                    path(r, s)?.size
                }.min()
        }.sum()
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

        if (coord == goal) return currentPath.subList(0, currentPath.size - 1)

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

timed("p1") { p1("inputs/d10.txt") }
