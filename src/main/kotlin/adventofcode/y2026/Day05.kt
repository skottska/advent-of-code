package adventofcode.y2026 // ktlint-disable filename

import adventofcode.matchNumbers
import adventofcode.readFile
import adventofcode.split
import java.lang.invoke.MethodHandles

fun main() {
    val buttons = split(readFile(MethodHandles.lookup()).first()).map {
        val text = it.drop(1).dropLast(1)
        val numbers = matchNumbers(text)
        when {
            text.startsWith("*") -> Mult(numbers.first())
            text.startsWith("/") -> Div(numbers.first())
            text == "oct" -> Oct()
            text == "bksp" -> Bksp()
            numbers.size == 1 -> Number(numbers.first())
            else -> To(numbers.first(), numbers.last())
        }
    }
    iteratePart1(buttons, 0, 0)
    println("part1=" + best.keys.sum())

    iteratePart2(buttons, 0)
    println("part2=" + seen.sum())
}

private val best = mutableMapOf(0 to 0)
private val seen = mutableSetOf(0)

private fun iteratePart1(buttons: List<Button>, cur: Int, moves: Int) {
    best[cur] = moves
    if (moves == 3) return
    buttons.forEach { b ->
        val next = b.apply(cur)
        val prevBest = best.getOrDefault(next, Int.MAX_VALUE)
        if (prevBest > moves + 1) iteratePart1(buttons, next, moves + 1)
    }
}

private fun iteratePart2(buttons: List<Button>, cur: Int) {
    seen += cur
    buttons.forEach { b ->
        val next = b.apply(cur)
        if (next < 10000 && next !in seen) iteratePart2(buttons, next)
    }
}

private interface Button { fun apply(cur: Int): Int }
private data class Number(val num: Int) : Button {
    override fun apply(cur: Int): Int = if (cur == 0) num else (cur.toString() + num).toInt()
}
private data class Mult(val num: Int) : Button {
    override fun apply(cur: Int): Int = cur * num
}
private data class Div(val num: Int) : Button {
    override fun apply(cur: Int): Int = cur / num
}
private data class To(val from: Int, val to: Int) : Button {
    override fun apply(cur: Int): Int = cur.toString().replace(from.toString(), to.toString()).toInt()
}
private class Oct() : Button {
    override fun apply(cur: Int): Int = cur.toString(8).toInt()
}
private class Bksp() : Button {
    override fun apply(cur: Int): Int = if (cur < 10) 0 else cur.toString().dropLast(1).toInt()
}

