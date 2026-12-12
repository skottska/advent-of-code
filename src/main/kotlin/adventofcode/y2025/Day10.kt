package adventofcode.y2025 // ktlint-disable filename

import adventofcode.gcd
import adventofcode.matchNumbers
import adventofcode.matches
import adventofcode.readFile
import java.lang.invoke.MethodHandles
import kotlin.math.min

fun main() {
    val schemtics = readFile(MethodHandles.lookup()).map { line ->
        val target = line.substring(1, line.indexOf(']')).map { it == '#' }
        val buttons = matches(line, "\\([^\\)]+").map { matchNumbers(it) }
        val joltage = matches(line, "\\{[^\\}]+").map { matchNumbers(it) }.first()
        Schematic(target, buttons.sortedByDescending { it.size }, joltage)
        //Schematic(target, buttons, joltage)
    }
    println("part1=" + schemtics.sumOf { it.minPresses(it.target.map { false }) })
    // println("part2=" + schemtics.sumOf { it.minPressesJoltage(it.target.map { false }, it.joltage.map { 0 }) })

    val part2 = schemtics.map {
        it.part2().also { println(it) }
    }
    println(part2)
    /*
    schemtics.forEach {
        val pre = it.preprocessJoltage(it.joltage.map { 0 }, 0)
        println(pre)
    }
    var cur = 1
    val minPresses = schemtics.map { it.minPressesJoltage(it.joltage.map { 0 }).also { println("done=" + (cur++) + " answ=" + it) } }
    minPresses.forEach { println("part2=$it") }*/
    // println("part2=" + schemtics.sumOf { it.minPressesJoltage(it.joltage.map { 0 }).also { println("done=" + (cur++)+" answ="+it) } })
}

private fun part2(schematics: List<Schematic>) {
    val newS = schematics.map { s -> s.copy(target = s.joltage.map { it % 2 != 0 }) }
    newS.forEach { s ->
        val minBy = s.minPresses2(s.joltage.map { false }).minBy { it.size }
        val j = s.joltage.map { if (it % 2 == 0) it else it - 1 }
        val gcd = gcd(j)

        // think this bit is wrong?
        val newJ = j.map { it / gcd }
        val minPresses = s.copy(joltage = newJ).minPressesJoltage(s.joltage.map { 0 })
        println(minBy.size + gcd * (minPresses ?: 0))
        println("minBy=$minBy mult=$gcd minPresses=$minPresses newJ=$newJ")
    }
}

// ButtonNums: 0 1 1 1 3 3 3 4 5 5
// 1 1 3 3 5 5
// 1 1 1 3 3 3 4

// ButtonsNums: 0 0 1 1 1 1 1 4 4 4 4 4
private val part2Cache = mutableMapOf<Pair<List<List<Int>>, List<Int>>, Int?>()
private data class Schematic(val target: List<Boolean>, val buttons: List<List<Int>>, val joltage: List<Int>) {
    fun part2(cur: List<Int> = emptyList()): Int? = part2Cache.getOrPut(buttons to joltage) {
        if (joltage.all { it == 0 }) {
            println("size=" + cur.size + " cur=" + cur)
            return 0
        }
        if (joltage.any { it < 0 }) return null
        // println(this)

        val sNewTarget = copy(target = joltage.map { it % 2 != 0 })

        val options = sNewTarget.minPresses2(joltage.map { false }).filter { it.isNotEmpty() }
        // println("options=$options")
        if (options.isEmpty()) return null
        return options.mapNotNull { option ->
            val newJoltage = option.fold(joltage) { j, b -> pressButtonTargetJoltage(j, buttons[b]) }
            if (newJoltage.all { it == 0 }) option.size
            else {
                sNewTarget.copy(joltage = newJoltage).minPressesJoltage(joltage.map { 0 })
            }
        }.minOrNull()

        /*
        val minBy = sNewTarget.minPresses2(joltage.map { false }).minByOrNull { it.size }
        return minBy?.let {
            val j = joltage.map { if (it % 2 == 0) it else it - 1 }
            if (j.all { it == 0 }) return minBy.size
            val gcd = gcd(j)
            if (gcd == 0) return null
            val newJ = j.map { it / gcd }
            val minPresses = sNewTarget.copy(joltage = newJ).part2()
            return minPresses?.let {
                minBy.size + gcd * it
            }
        }*/
    }
    private val cache: MutableMap<List<Boolean>, Long> = mutableMapOf()
    fun minPresses(cur: List<Boolean>, curPresses: Long = 0, curButton: Int = 0): Long {
        if (cache.getOrDefault(cur, Long.MAX_VALUE) <= curPresses) return Long.MAX_VALUE
        cache[cur] = curPresses
        if (cur == target) return curPresses
        if (cache.getOrDefault(target, Long.MAX_VALUE) <= curPresses + 1) return Long.MAX_VALUE

        return (curButton until buttons.size).minOf { buttonNum ->
            minPresses(cur.mapIndexed { i, c -> if (i in buttons[buttonNum]) !c else c }, curPresses + 1, buttonNum)
        }
        // return buttons.minOf { button -> minPresses(cur.mapIndexed { i, c -> if (i in button) !c else c }, curPresses + 1) }
    }

    fun minPresses2(cur: List<Boolean>, curButton: Int = 0, presses: Set<Int> = emptySet()): List<Set<Int>> {
        // if (cache2.getOrDefault(cur, Long.MAX_VALUE) <= presses.size) return emptyList()
        // cache2[cur] = presses.size
        if (cur == target) return listOf(presses)
        if (curButton >= buttons.size) return emptyList()
        // if (cache2.getOrDefault(target, Long.MAX_VALUE) <= presses.size + 1) return emptyList()

        val unpressed = minPresses2(cur, curButton + 1, presses)
        val pressed = minPresses2(pressButtonTarget(cur, buttons[curButton]), curButton + 1, presses + curButton)
        return pressed + unpressed
    }

    fun pressButtonTarget(inTarget: List<Boolean>, b: List<Int>) = inTarget.mapIndexed { i, c -> if (i in b) !c else c }
    fun pressButtonTargetJoltage(inJoltage: List<Int>, b: List<Int>) = inJoltage.mapIndexed { i, c -> if (i in b) c - 1 else c }

    private val cacheJoltageOld: MutableMap<Pair<List<Boolean>, List<Int>>, Long> = mutableMapOf()
    fun minPressesJoltageOld(cur: List<Boolean>, curJoltage: List<Int>, curPresses: Long = 0, curButton: Int = 0): Long {
        // if (cacheJoltage.getOrDefault(cur to curJoltage, Long.MAX_VALUE) <= curPresses) return Long.MAX_VALUE
        if (curJoltage.zip(joltage).any { it.first > it.second }) return Long.MAX_VALUE
        // cacheJoltage[cur to curJoltage] = curPresses
        if (cur == target && curJoltage == joltage) return curPresses
        // if (cacheJoltage.getOrDefault(target to joltage, Long.MAX_VALUE) <= curPresses + 1) return Long.MAX_VALUE
        return (curButton until buttons.size).minOf { buttonNum ->
            minPressesJoltageOld(
                cur = cur.mapIndexed { i, c -> if (i in buttons[buttonNum]) !c else c },
                curJoltage = curJoltage.mapIndexed { i, c -> if (i in buttons[buttonNum]) c + 1 else c },
                curPresses = curPresses + 1,
                curButton = buttonNum
            )
        }
    }

    private val cacheJoltage: MutableMap<List<Int>, Int> = mutableMapOf()

    fun minPressesJoltage(curJoltage: List<Int>, curPresses: Int = 0, curButton: Int = 0): Int? {
        if (cacheJoltage.getOrDefault(curJoltage, Int.MAX_VALUE) <= curPresses) return null
        if (curJoltage.zip(joltage).any { it.first > it.second }) return null
        cacheJoltage[curJoltage] = curPresses
        if (curJoltage == joltage) return curPresses // .also { println("found="+it) }

        if (cacheJoltage.getOrDefault(joltage, Int.MAX_VALUE) <= curPresses + 1) return null

        preprocessJoltage(curJoltage, curPresses)?.let { (newJoltage, newPresses) ->
            if (newJoltage != curJoltage) return minPressesJoltage(newJoltage, newPresses, curButton)
        } ?: return null

        return (curButton until buttons.size).firstNotNullOfOrNull { buttonNum ->
            minPressesJoltage(
                curJoltage = curJoltage.mapIndexed { i, c -> if (i in buttons[buttonNum]) c + 1 else c },
                curPresses = curPresses + 1,
                curButton = buttonNum
            )
        }
    }

    private val maxPressesCache: MutableMap<Pair<List<Int>, List<Int>>, Int> = mutableMapOf()
    private fun maxPresses(button: List<Int>, inJoltage: List<Int>): Int {
        val processedJoltage = inJoltage.mapIndexed { index, i -> if (index in button) i else 0 }
        return maxPressesCache.getOrPut(button to processedJoltage) { maxPressesInner(button, processedJoltage) }
    }

    private fun maxPressesDuo(b1: List<Int>, b2: List<Int>, inJoltage: List<Int>): Int {
        val maxPresses1 = maxPresses(b1, inJoltage)
        return maxPresses1 + maxPresses(b2, inJoltage.mapIndexed { i, c -> if (i in b1) c + maxPresses1 else c })
    }

    /**
     * This is giving some wrong results
     */
    private fun maxPressesTrio(inButtons: List<List<Int>>, inJoltage: List<Int>): Int {
        return inButtons.maxOf { cur ->
            val others = inButtons.filter { it != cur }
            val maxPressesA = maxPresses(others.first(), inJoltage)
            maxPressesA + maxPressesDuo(others.last(), cur, inJoltage.mapIndexed { i, c -> if (i in others.first()) c + maxPressesA else c })
        }
    }

    private fun maxPressesInnerOld(button: List<Int>, inJoltage: List<Int>): Int {
        println(button to inJoltage)
        var curJoltage = inJoltage
        var count = 0
        while (true) {
            if (curJoltage.zip(joltage).any { it.first > it.second }) return count - 1
            curJoltage = curJoltage.mapIndexed { i, c -> if (i in button) c + 1 else c }
            count++
        }
    }

    private fun maxPressesInner(button: List<Int>, inJoltage: List<Int>): Int = inJoltage.mapIndexedNotNull { index, i ->
        if (index !in button) null else joltage[index] - i
    }.min()

    private val mustCache: MutableMap<List<Int>, Pair<List<Int>, Int>?> = mutableMapOf()
    fun pressMustButtons(curJoltage: List<Int>): Pair<List<Int>, Int>? = mustCache.getOrPut(curJoltage) { pressMustButtonsInner(curJoltage) }
    private fun pressMustButtonsInner(curJoltage: List<Int>): Pair<List<Int>, Int>? {
        if (curJoltage.zip(joltage).any { it.first > it.second }) return curJoltage to 0
        val maxButtons = buttons.associateWith { maxPresses(it, curJoltage) }
        joltage.indices.forEach { jIndex ->
            val indexButtons = buttons.filter { jIndex in it }
            val totalPresses = indexButtons.sumOf { maxButtons.getValue(it) }
            val joltageRemaining = joltage[jIndex] - curJoltage[jIndex]
            if (joltageRemaining > totalPresses) return null // impossible to fulfil joltage
            indexButtons.forEach {
                val pressesExcludingMe = if (indexButtons.size == 3) {
                    val others = indexButtons.filter { ib -> ib != it }
                    maxPressesDuo(others[0], others[1], curJoltage)
                }
                /*else if (indexButtons.size == 4) {
                    val others = indexButtons.filter { ib -> ib != it }
                    maxPressesTrio(others, curJoltage)
                } */
                else totalPresses - maxButtons.getValue(it)
                val left = min(maxButtons.getValue(it), joltageRemaining - pressesExcludingMe)
                if (left > 0) {
                    return curJoltage.mapIndexed { i, c -> if (i in it) c + left else c } to left
                }
            }
        }
        return curJoltage to 0
    }

    fun preprocessJoltage(curJoltage: List<Int>, curPresses: Int): Pair<List<Int>, Int>? {
        var before = curJoltage
        var (after, num) = pressMustButtons(curJoltage) ?: return null
        while (before != after) {
            before = after
            pressMustButtons(before)?.let { after = it.first; num += it.second } ?: return null
        }

        if (num != 0) return after to (num + curPresses)
        return buttons.fold(after to (num + curPresses)) { status, b ->
            val removed = copy(buttons = buttons.filter { it != b }).preprocessJoltage(status.first, status.second)
            if (removed == null) status.first.mapIndexed { i, c -> if (i in b) c + 1 else c } to status.second + 1 else status
        }
    }
}
