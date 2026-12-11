@file:Import("lib/Timing.kt")

import java.io.File

typealias Operation = (Long) -> Long
typealias Condition = (Long) -> Boolean

class Instruction(
    val operation: Operation,
    private val condition: Condition,
) {
    fun apply(acc: Long): Long {
        if (!condition(acc)) {
            return acc
        }

        return operation(acc)
    }

    companion object {
        fun fromExpr(expr: String): Instruction {
            val parts = expr.subSequence("acc = ".length, expr.length).split(" if ")
            return Instruction(parseOperation(parts.first()), parseCondition(parts.getOrNull(1)))
        }

        private fun parseCondition(expr: String?): Condition {
            if (expr == null) {
                return { _ -> true }
            }

            val (_, op, n) = expr.split(" ")
            val value = n.toLong()
            return when (op) {
                "<" -> { acc -> acc < value }
                ">" -> { acc -> acc > value }
                else -> error("Unknown condition: $expr")
            }
        }

        private fun parseOperation(expr: String): Operation {
            val parts = expr.split(" ")
            return when {
                parts[0] == "acc" && parts[1] == "+" -> { acc -> acc + parts[2].toLong() }
                parts[2] == "acc" && parts[1] == "-" -> { acc -> parts[0].toLong() - acc }
                else -> error("Unknown operation: $expr")
            }
        }
    }
}

fun parse(filepath: String): List<Instruction> =
    buildList {
        File(filepath).readLines().forEach {
            add(Instruction.fromExpr(it))
        }
    }

fun p1(filepath: String): Long =
    parse(filepath).fold(2026L) { acc, inst ->
        inst.apply(acc)
    }

timed("p1") { p1("inputs/d11.txt") }
