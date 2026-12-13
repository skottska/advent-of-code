package adventofcode.y2026 // ktlint-disable filename

import adventofcode.Coord
import adventofcode.matches
import adventofcode.readFile
import java.lang.invoke.MethodHandles
import kotlin.math.abs

fun main() {
    val wires = mutableMapOf<Int, Set<Int>>()
    readFile(MethodHandles.lookup()).forEach { l ->
        val nums = matches(l, "[0-9]+").map { it.toInt() }
        wires[nums.first()] = wires.getOrDefault(nums.first(), emptySet()) + nums.drop(1)
        nums.drop(1).forEach { w ->
            wires[w] = wires.getOrDefault(w, emptySet()) + nums.first()
        }
    }
    println("part1=" + findMiddle(wires))

    val corners = wires.filter { it.value.size == 2 }.toList()
    val topRow = corners.drop(1).map { route(wires, listOf(corners.first().first), it.first) }.sortedBy { it.size }.first()
    val grid = grid(wires.toMutableMap(), topRow).mapIndexed { row, line -> line.mapIndexed { col, c -> Coord(row, col) to c } }.flatten().toMap()

    val knownCoords = mapOf(
        1 to Coord(47, 30),
        2 to Coord(29, 59),
        3 to Coord(56, 35)
    )

    val toFind = grid.filter { it.value == 2026 }.toList().first().first
    val opts = knownCoords.flatMap { k ->
        val x = grid.filter { it.value == k.key }.toList().first().first
        val row = abs(toFind.row - x.row)
        val col = abs(toFind.col - x.col)
        listOf(row to col, -row to col, row to -col, -row to -col).flatMap { (r, c) ->
            listOf(
                Coord(k.value.row + r, k.value.col + c),
                Coord(k.value.col + r, k.value.row + c),
                Coord(k.value.row + c, k.value.col + r),
                Coord(k.value.col + c, k.value.row + r)
            )
        }
    }.groupBy { it }.filter { it.value.size == 3 }.map { it.key }

    val known = knownCoords.map { it to distance(wires, setOf(it.key), 2026) }

    val nearest = known.minBy { it.second }
    val nCoord = nearest.first.value

    val options = (nearest.second * -1..nearest.second).flatMap { row ->
        val col = nearest.second - abs(row)
        listOf(col, -col).map {
            Coord(row + nCoord.row, it + nCoord.col)
        }
    }.toSet()

    val intersection = known.map { k ->
        options.filter { o ->
            o.distance(k.first.value) == k.second
        }
    }.flatten().groupBy { it }.filter { it.value.size == 3 }.map { it.key }

    val part2 = (opts + intersection).groupBy { it }.filter { it.value.size == 2 }.toList().first().first
    println("part2=" + part2.row + "," + part2.col)
}

private fun grid(wires: MutableMap<Int, Set<Int>>, topRow: List<Int>): List<List<Int>> {
    val result = mutableListOf<List<Int>>()
    var curRow = topRow
    while (wires.isNotEmpty()) {
        val nextRow = curRow.mapNotNull { e ->
            wires.getValue(e).firstOrNull { it in wires.keys && it !in curRow }
        }
        curRow.forEach { wires.remove(it) }
        curRow = nextRow
        result += curRow
    }
    return result
}

private fun distance(wires: Map<Int, Set<Int>>, cur: Set<Int>, b: Int, seen: Set<Int> = emptySet(), steps: Int = 0): Int {
    if (b in cur) return steps
    val next = cur.flatMap { wires.getOrDefault(it, emptySet()) }.filter { it !in seen }.toSet()
    return distance(wires, next, b, seen + cur, steps + 1)
}

private fun route(wires: Map<Int, Set<Int>>, route: List<Int>, b: Int): List<Int> {
    if (route.last() == b) return route
    val edgeWires = wires.filter { it.value.size < 4 }
    return edgeWires.getValue(route.last()).filter { it !in route && it in edgeWires.keys }.map { route(wires, route + it, b) }.minBy { it.size }
}

private fun findMiddle(wires: Map<Int, Set<Int>>): Int {
    if (wires.size == 1) return wires.keys.first()
    val edges = wires.filter { it.value.size <= 2 }
    return findMiddle(
        wires.filter { it.key !in edges }.map { it.key to it.value.filter { v -> v !in edges }.toSet() }.toMap()
    )
}
