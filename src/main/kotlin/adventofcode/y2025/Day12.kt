package adventofcode.y2025 // ktlint-disable filename

import adventofcode.matchNumbers
import adventofcode.matches
import adventofcode.readFile
import java.lang.invoke.MethodHandles

fun main() {
    val lines = readFile(MethodHandles.lookup())
    val shapes = (0..5).map { i -> ((i * 5) until i*5+5).sumOf { lines[it].count { ch -> ch == '#' } } }
    val part1 = (30 until lines.size).map { i ->
        val nums = matchNumbers(lines[i])
        val total = nums[0] * nums[1]
        val shapeTotal = nums.drop(2).zip(shapes) { a, b -> a * b}.sum()
        if (total >= shapeTotal) 1 else 0
    }.sum()
    println("part1=$part1")
}
