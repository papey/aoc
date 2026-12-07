@file:Import("lib/Timing.kt")

import java.io.File

typealias Id = String

data class Point(
    val x: Int,
    val y: Int,
) {
    operator fun plus(other: Point): Point = Point(x + other.x, y + other.y)

    operator fun div(divisor: Int): Point = Point(x / divisor, y / divisor)

    override fun toString(): String = "$x,$y"
}

sealed interface Node {
    val id: Id

    fun position(others: Map<Id, Node>): Point

    data class Direct(
        override val id: Id,
        val at: Point,
    ) : Node {
        override fun position(others: Map<Id, Node>): Point = at
    }

    data class Relative(
        override val id: Id,
        val from: Id,
        val offset: Point,
    ) : Node {
        override fun position(others: Map<Id, Node>): Point = others.getValue(from).position(others) + offset
    }

    data class Between(
        override val id: Id,
        val a: Id,
        val b: Id,
    ) : Node {
        override fun position(others: Map<Id, Node>): Point =
            (others.getValue(a).position(others) + others.getValue(b).position(others)) / 2
    }

    companion object {
        fun parse(line: String): Node {
            val t = line.split(' ')
            val id = t[0]
            return when {
                t[2] == "at" -> Direct(id, t[3].toCoordinates())
                t[2] == "between" -> Between(id, t[3], t[5])
                t[3] == "from" -> Relative(id, from = t[4], offset = t[2].toCoordinates())
                else -> error("invalid line: $line")
            }
        }

        private fun String.toCoordinates(): Point = split(',').let { (x, y) -> Point(x.toInt(), y.toInt()) }
    }
}

fun readNodes(filepath: String): Map<Id, Node> =
    File(filepath)
        .readLines()
        .filter(String::isNotBlank)
        .map(Node::parse)
        .associateBy(Node::id)

fun p1(filepath: String): String =
    readNodes(filepath).let { nodes ->
        nodes.getValue("SHOVEL").position(nodes).toString()
    }

timed("p1") { p1("inputs/d07.txt") }
