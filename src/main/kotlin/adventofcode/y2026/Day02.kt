package adventofcode.y2026 // ktlint-disable filename

import adventofcode.asString
import adventofcode.readFile
import java.lang.invoke.MethodHandles

fun main() {
    val input = readFile(MethodHandles.lookup()).first()
    val colours = "roygbv"
    println("part1=" + move(input, colours))
    val furthestColours = colours.first() + colours.drop(1).reversed()
    println("part2=" + move(input.map { it }.sortedBy { furthestColours.indexOf(it) }.asString(), colours))
}

private fun move(input: String, colours: String) = input.fold(0) { pos, next ->
    val jump = (colours + colours).drop(pos % colours.length + 1).indexOf(next) + 1
    pos + jump
}
