@file:Import("lib/Timing.kt")

import java.io.File
import kotlin.math.sqrt

class Grid(
    private val graph: Map<String, Set<String>>,
) {
    val size: Int = graph.size
    val keys: Set<String> = graph.keys
    val values: Collection<Set<String>> = graph.values

    fun peel(): Grid? {
        if (size <= 1) return null
        val minDegree = values.minOf { it.size }
        val layer = graph.filterValues { it.size == minDegree }.keys
        if (layer.size == size) return null
        return Grid(graph.filterKeys { it !in layer }.mapValues { (_, ns) -> ns - layer })
    }

    fun findOrientedCoordinatesOf(
        target: String,
        shift: Pair<Int, Int>,
    ): Pair<Int, Int> {
        val map = map()
        var n1 = findCoordinates(map, "1")
        val n2 = findCoordinates(map, "2")
        var t = findCoordinates(map, target)

        return (shift.first - n1.first + t.first) to (shift.second - n1.second + t.second)
    }

    private fun neighbours(cell: String): Set<String> = graph.getValue(cell)

    private fun corner(): String = graph.entries.first { (_, ns) -> ns.size == 2 }.key

    private fun edge(
        start: String,
        towards: String,
    ): List<String> =
        generateSequence(start to towards) { (previous, current) ->
            if (neighbours(current).size == 2) {
                null
            } else {
                neighbours(current)
                    .firstOrNull { it != previous && neighbours(it).size <= 3 }
                    ?.let { current to it }
            }
        }.map { (_, current) -> current }
            .toList()

    private fun distances(from: Collection<String>): Map<String, Int> {
        val dist = from.associateWith { 0 }.toMutableMap()
        val queue = ArrayDeque(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val step = dist.getValue(current) + 1
            for (neighbour in neighbours(current)) {
                if (dist.putIfAbsent(neighbour, step) == null) queue.addLast(neighbour)
            }
        }
        return dist
    }

    private fun distances(from: String): Map<String, Int> = distances(listOf(from))

    typealias GridMap = Map<Pair<Int, Int>, String>

    private fun map(): GridMap {
        val start = corner()
        val top = listOf(start) + edge(start, neighbours(start).first())
        val row = distances(top)
        val fromStart = distances(start)
        return keys.associate { cell ->
            val r = row.getValue(cell)
            (r to fromStart.getValue(cell) - r) to cell
        }
    }

    private fun findCoordinates(
        map: GridMap,
        target: String,
    ): Pair<Int, Int> = map.entries.find { (_, v) -> v == target }?.key ?: error("not found")
}

fun parse(filepath: String): Grid =
    File(filepath)
        .readLines()
        .flatMap { line ->
            val (id, ns) = line.split("-")
            ns.split(",").flatMap { listOf(id to it, it to id) }
        }.groupBy({ it.first }, { it.second })
        .mapValues { (_, ns) -> ns.toSet() }
        .let { Grid(it) }

fun p1(grid: Grid): String = generateSequence(grid, Grid::peel).last().keys.first()

fun p2(grid: Grid): String = grid.findOrientedCoordinatesOf("2026", 47 to 30).let { "${it.first},${it.second}" }

val grid = parse("inputs/d06.txt")

timed("p1") { p1(grid) }
timed("p2") { p2(grid) }
