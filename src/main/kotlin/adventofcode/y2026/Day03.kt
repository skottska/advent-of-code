package adventofcode.y2026 // ktlint-disable filename

import adventofcode.Coord
import adventofcode.mapCoord
import adventofcode.readFile
import java.lang.invoke.MethodHandles

fun main() {
    val coords = readFile(MethodHandles.lookup()).mapCoord().filter { it.value == '#' }.map { it.key }
    val part1 = coords.sumOf { c ->
        coords.filter { it.row == c.row && it.col > c.col }
            .map { it.col - c.col }
            .count { coords.contains(Coord(c.row + it, c.col)) && coords.contains(Coord(c.row + it, c.col + it)) }
    }
    println("part1=$part1")

    val part2 = coords.sumOf { c ->
        coords.filter { it.row >= c.row && it.col > c.col }
            .count {
                val rDiff = it.row - c.row
                val cDiff = it.col - c.col
                coords.contains(Coord(c.row + cDiff, c.col - rDiff)) && coords.contains(Coord(it.row + cDiff, it.col - rDiff))
            }
    }
    println("part2=$part2")
}
