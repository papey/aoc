import java.io.File

fun parse(filepath: String): List<List<Char>> = File(filepath).readLines().map { it.trim().toList() }

typealias Trees = Set<Point>

fun toTrees(input: List<List<Char>>): Trees =
    buildSet {
        input.forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                if (c == '#') add(Point(x, y))
            }
        }
    }

data class Point(
    val x: Int,
    val y: Int,
) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)

    operator fun minus(other: Point) = Point(x - other.x, y - other.y)

    fun r90() = Point(-y, x)
}

data class Square(
    val corners: Set<Point>,
)

fun alignedSquaresFrom(
    trees: Trees,
    point: Point,
    w: Int,
    h: Int,
): List<Square> =
    buildList {
        for (s in 1 until minOf(w - point.x, h - point.y)) {
            val corners =
                setOf(
                    point,
                    Point(point.x + s, point.y),
                    Point(point.x, point.y + s),
                    Point(point.x + s, point.y + s),
                )
            if (trees.containsAll(corners)) add(Square(corners))
        }
    }

fun squaresFrom(
    trees: Trees,
    p: Point,
): List<Square> =
    (trees - p).mapNotNull { candidate ->
        val r = (candidate - p).r90()
        if (p + r in trees && candidate + r in trees) Square(setOf(p, candidate, candidate + r, p + r)) else null
    }

val parsed = parse("inputs/d03.txt")
val trees = toTrees(parsed)
val height = parsed.size
val width = parsed.first().size

fun p1(
    trees: Trees,
    w: Int,
    h: Int,
): Int = trees.flatMap { alignedSquaresFrom(trees, it, w, h) }.toSet().size

fun p2(trees: Trees): Int = trees.flatMap { squaresFrom(trees, it) }.toSet().size

println("p1: ${p1(trees, width, height)}")
println("p2: ${p2(trees)}")
