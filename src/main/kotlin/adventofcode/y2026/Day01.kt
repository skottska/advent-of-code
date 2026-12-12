package adventofcode.y2026 // ktlint-disable filename

import adventofcode.matchNumber
import adventofcode.product
import adventofcode.readFile
import java.lang.invoke.MethodHandles

fun main() {
    val lines = readFile(MethodHandles.lookup()).map { matchNumber(it) }

    val frequency = lines.groupBy { it }
        .map { it.key to it.value.size }
        .sortedBy { it.second }
        .map { it.first }

    println("part1=" + frequency.takeLast(3).product())
    println("part2=" + frequency.take(3).product())
}
