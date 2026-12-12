package adventofcode.y2026 // ktlint-disable filename

import adventofcode.concat
import adventofcode.readFile
import java.lang.invoke.MethodHandles

fun main() {
    val lines = readFile(MethodHandles.lookup())
    println("part1=" + lines.sumOf { numInstructions(it) })
    println("part2=" + numInstructions(lines.concat()))
}

private fun numInstructions(line: String): Int = (1..line.length).first { len ->
    (0 until len).all { drop ->
        val distinct = line.drop(drop).filterIndexed { i, _ -> i % len == 0 }.toSet().filter { it != '?' }
        distinct.size <= 1
    }
}
