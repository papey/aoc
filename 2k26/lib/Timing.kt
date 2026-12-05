import kotlin.time.measureTimedValue

fun <T> timed(
    label: String,
    block: () -> T,
) {
    val (value, elapsed) = measureTimedValue(block)
    println("$label: $value (${elapsed.inWholeMilliseconds} ms)")
}
