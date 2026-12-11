@file:Import("lib/Timing.kt")

import java.io.File

enum class OperationOperator {
    ADD {
        override fun apply(
            acc: Long,
            value: Long,
        ) = acc + value

        override fun preimage(
            range: LongRange,
            delta: Long,
        ): LongRange = (range.first - delta)..(range.last - delta)
    },
    SUB {
        override fun apply(
            acc: Long,
            value: Long,
        ) = value - acc

        override fun preimage(
            range: LongRange,
            delta: Long,
        ): LongRange = (delta - range.last)..(delta - range.first)
    }, ;

    abstract fun apply(
        acc: Long,
        value: Long,
    ): Long

    abstract fun preimage(
        range: LongRange,
        delta: Long,
    ): LongRange
}

data class Operation(
    val op: OperationOperator,
    val value: Long,
) {
    fun apply(acc: Long) = op.apply(acc, value)

    fun preimage(range: LongRange): LongRange = op.preimage(range, value)
}

enum class ConditionOperator {
    ALWAYS {
        override fun test(
            acc: Long,
            value: Long,
        ) = true
    },
    LESS {
        override fun test(
            acc: Long,
            value: Long,
        ) = acc < value
    },
    GREATER {
        override fun test(
            acc: Long,
            value: Long,
        ) = acc > value
    }, ;

    abstract fun test(
        acc: Long,
        value: Long,
    ): Boolean
}

data class Condition(
    val op: ConditionOperator,
    val value: Long = 0,
) {
    fun test(acc: Long) = op.test(acc, value)
}

data class Instruction(
    val operation: Operation,
    val condition: Condition,
) {
    infix fun LongRange.intersects(other: LongRange): LongRange {
        val start = maxOf(first, other.first)
        val end = minOf(last, other.last)
        return start..end
    }

    fun apply(acc: Long): Long = if (condition.test(acc)) operation.apply(acc) else acc

    fun preimage(range: LongRange): List<LongRange> {
        val whenApplied =
            when (condition.op) {
                ConditionOperator.ALWAYS -> Long.MIN_VALUE..Long.MAX_VALUE
                ConditionOperator.LESS -> Long.MIN_VALUE..condition.value.dec()
                ConditionOperator.GREATER -> condition.value.inc()..Long.MAX_VALUE
            }

        val whenNotApplied =
            when (condition.op) {
                ConditionOperator.ALWAYS -> Long.MAX_VALUE..Long.MIN_VALUE
                ConditionOperator.LESS -> condition.value..Long.MAX_VALUE
                ConditionOperator.GREATER -> Long.MIN_VALUE..condition.value
            }

        return listOfNotNull(
            operation.preimage(range) intersects whenApplied,
            range intersects whenNotApplied,
        ).filterNot(LongRange::isEmpty)
    }

    companion object {
        fun fromExpr(expr: String): Instruction {
            val parts = expr.substringAfter(" = ").split(" if ")
            return Instruction(parseOperation(parts.first()), parseCondition(parts.getOrNull(1)))
        }

        private fun parseCondition(expr: String?): Condition {
            if (expr == null) {
                return Condition(ConditionOperator.ALWAYS)
            }

            val (_, op, n) = expr.split(" ")
            val value = n.toLong()
            return when (op) {
                "<" -> Condition(ConditionOperator.LESS, value)
                ">" -> Condition(ConditionOperator.GREATER, value)
                else -> error("Unknown condition: $expr")
            }
        }

        private fun parseOperation(expr: String): Operation {
            val parts = expr.split(" ")
            return when {
                parts[0] == "acc" && parts[1] == "+" -> Operation(OperationOperator.ADD, parts[2].toLong())
                parts[2] == "acc" && parts[1] == "-" -> Operation(OperationOperator.SUB, parts[0].toLong())
                else -> error("Unknown operation: $expr")
            }
        }
    }
}

fun LongRange.touches(other: LongRange): Boolean = other.first <= last + 1

fun LongRange.mergeWith(other: LongRange): LongRange = first..maxOf(last, other.last)

fun List<LongRange>.mergeOverlaps(): List<LongRange> =
    filterNot { it.isEmpty() }
        .sortedBy { it.first }
        .fold(emptyList<LongRange>()) { acc, range ->
            val last = acc.lastOrNull()
            if (last != null && last.touches(range)) {
                acc.dropLast(1) + listOf(last.mergeWith(range))
            } else {
                acc + listOf(range)
            }
        }

fun parse(filepath: String): List<Instruction> = File(filepath).readLines().map(Instruction::fromExpr)

fun p1(filepath: String): Long =
    parse(filepath).fold(2026L) { acc, inst ->
        inst.apply(acc)
    }

fun p2(filepath: String): Long =
    parse(filepath)
        .asReversed()
        .fold(listOf(2026L..2026L)) { ranges, instruction ->
            ranges.flatMap(instruction::preimage).mergeOverlaps()
        }.sumOf { it.last - it.first + 1 }

timed("p1") { p1("inputs/d11.txt") }
timed("p2") { p2("inputs/d11.txt") }
