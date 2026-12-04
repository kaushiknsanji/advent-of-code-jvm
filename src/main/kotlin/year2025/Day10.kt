/**
 * Problem: Day10: Factory
 * https://adventofcode.com/2025/day/10
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2025

import base.BaseProblemHandler
import utils.Constants.CURLY_OPEN_BRACE_CHAR
import utils.Constants.DOT_CHAR
import utils.Constants.LEFT_PARENTHESIS_CHAR
import utils.Constants.SQUARE_CLOSE_BRACE_CHAR
import utils.Constants.SQUARE_OPEN_BRACE_CHAR
import utils.findAllPositiveInt
import utils.splitContentByWhitespaces

class Day10 : BaseProblemHandler() {

    /**
     * Returns the Package name of this problem class
     */
    override fun getCurrentPackageName(): String = this::class.java.packageName

    /**
     * Returns the Class name of this problem class
     */
    override fun getClassName(): String = this::class.java.simpleName

    /**
     * Executes "Part-1" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart1(input: List<String>, otherArgs: Array<out Any?>): Any =
        FactoryMachineAnalyzer.parse(input)
            .getFewestButtonPressesToConfigureLights()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        FactoryMachineAnalyzer.parse(input)
            .getFewestButtonPressesToConfigureJoltages()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, false, 0, 7)
        solveActual(1, false, 0, 401)
        solveSample(2, false, 0, 33)
        solveActual(2, false, 0, 15017)
    }

}

fun main() {
    try {
        Day10().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

/**
 * A Factory Machine with [indicator lights][lights], one or more [Button wiring schematics][buttonSchema] and
 * [joltage requirements][joltages].
 */
private class Machine private constructor(
    val lights: IntArray,
    val buttonSchema: Array<IntArray>,
    val joltages: IntArray
) {

    companion object {

        fun parse(machineLine: String): Machine = Machine(
            lights = machineLine.substringAfter(SQUARE_OPEN_BRACE_CHAR)
                .substringBefore(SQUARE_CLOSE_BRACE_CHAR)
                .map { lightCharacter ->
                    if (lightCharacter == DOT_CHAR) {
                        // OFF state
                        0
                    } else {
                        // ON state
                        1
                    }
                }.toIntArray(),

            buttonSchema = machineLine.substringAfter(LEFT_PARENTHESIS_CHAR)
                .substringBefore(CURLY_OPEN_BRACE_CHAR)
                .splitContentByWhitespaces()
                .filterNot { splitContentString -> splitContentString.trim().isEmpty() }
                .map { splitContentString ->
                    splitContentString.findAllPositiveInt().toIntArray()
                }.toTypedArray(),

            joltages = machineLine.substringAfter(CURLY_OPEN_BRACE_CHAR).findAllPositiveInt().toIntArray()
        )
    }

    // Total number of indicator lights
    private val totalLights = lights.size

    // Total number of Buttons
    private val totalButtons = buttonSchema.size

    // Total number of joltages
    private val totalJoltageCount = joltages.size

    // Bitmask of indicator lights
    val lightMask: Int = lights.foldIndexed(0) { index, mask, light ->
        mask or (light shl (totalLights - 1 - index)) // Reversing indices to keep the most significant bit on the left
    }

    // [IntArray] containing the bitmask of each button by index
    private val buttonMasks: IntArray = IntArray(totalButtons) { buttonIndex ->
        var mask = 0

        buttonSchema[buttonIndex].forEach { wireIndex ->
            mask = mask or (1 shl (totalLights - 1 - wireIndex)) // Reversing indices to keep the most significant bit
            // on the left
        }

        mask
    }

    // Precomputed number of buttons pressed in each subset
    val subsetButtonPressCountCache = IntArray(1 shl totalButtons) { subsetButtonMask ->
        Integer.bitCount(subsetButtonMask)
    }

    /**
     * Returns all subsets of buttons (by index) whose XOR of all its masks equals the [targetMask].
     *
     * @param targetMask The desired [Int] bit pattern after toggling buttons.
     *
     * @return [IntArray] of subsetButtonMasks, where bit i = 1 means "button 'i' is included in this subset".
     */
    fun getButtonCombinations(
        targetMask: Int
    ): IntArray = buildList {

        if (targetMask == 0) {
            // Special case: When targetMask is 0, the empty subset is also a valid solution.
            // Empty subset means no buttons are pressed and so no bits are toggled.
            add(0)
        }

        // Total subsets = 2 ^ totalButtons
        val end = 1 shl totalButtons

        // Mask for chosen buttons
        var subsetButtonMask = 0

        // XOR of all chosen button masks' effects
        var patternMask = 0

        // Iterate till (2 ^ totalButtons - 1) from 1, and use Gray-code to flip exactly one button's inclusion
        // at each step
        for (i in 1 until end) {
            // Retain the least significant bit set in i using two's complement
            val lowestSetBit = i and -i

            // Flip the corresponding button bit in the current subset to include or exclude that button
            subsetButtonMask = subsetButtonMask xor lowestSetBit

            // Find the Button index this bit corresponds to
            val buttonIndex = Integer.numberOfTrailingZeros(lowestSetBit)

            // Update the current pattern by XORing this button's effect
            patternMask = patternMask xor buttonMasks[buttonIndex]

            // If the pattern matches the target, record this subset
            if (patternMask == targetMask) {
                add(subsetButtonMask)
            }
        }

    }.toIntArray() // Convert accumulated results to primitive IntArray

    /**
     * Returns an [Int] Parity mask of the joltage [values].
     *
     * @throws IllegalArgumentException when size of [values] is more than the supported 32.
     */
    private fun joltageParity(values: IntArray): Int {
        require(values.size <= 32) {
            "At most 32 values are supported for parity. Found ${values.size} instead."
        }

        var mask = 0
        var bit = 1 shl (totalJoltageCount - 1) // Reversing order to keep the most significant bit on the left
        for (value in values) {
            if (value and 1 == 1) {
                // Set the bit on mask when the value is odd
                mask = mask or bit
            }
            bit = bit ushr 1 // Move to the next lower significant bit
        }

        // Return the Parity mask built
        return mask
    }

    // Precomputed single Button press effects for Joltages
    private val buttonPressJoltageEffects: Array<IntArray> = Array(totalButtons) { buttonIndex ->
        IntArray(totalJoltageCount).also { joltagePattern: IntArray ->
            for (joltageIndex in buttonSchema[buttonIndex]) {
                // Set the corresponding Joltage index this button is wired to update
                joltagePattern[joltageIndex] = 1
            }
        }
    }

    /**
     * Simulates a single Button press of the given Button by its [index][buttonIndex] and updates the
     * [remaining] joltages for the Joltage indices this Button is wired to update.
     *
     * @return Returns `false` when any Joltage goes negative; otherwise `true`.
     */
    private fun pressButtonForJoltage(
        buttonIndex: Int,
        remaining: IntArray
    ): Boolean {
        val buttonPressEffect = buttonPressJoltageEffects[buttonIndex]
        for (joltageIndex in remaining.indices) {
            remaining[joltageIndex] -= buttonPressEffect[joltageIndex]

            if (remaining[joltageIndex] < 0) return false
        }

        return true
    }

    /**
     * Returns the Minimum number of Button presses required to achieve the specified [target] Joltages
     * by pressing any button combinations obtained from [getButtonCombinations].
     *
     * @param combinationsCacheMap [MutableMap] of [target]'s Parity Mask obtained through [joltageParity] and
     * the Button combinations needed to produce this exact parity.
     */
    fun getMinButtonPressesForJoltages(
        target: IntArray = joltages,
        combinationsCacheMap: MutableMap<Int, IntArray> = mutableMapOf()
    ): Int {
        // Base case: If all Joltages required to reach is 0, then no more Button presses are needed. Hence, return 0.
        // (Not using the lamba 'all' as the current function is called many times recursively)
        var allZeroInTarget = true
        for (value in target) {
            if (value != 0) {
                allZeroInTarget = false
                break
            }
        }
        if (allZeroInTarget) return 0

        // Build Parity mask of the target
        val parityMask = joltageParity(target)

        // Get combinations of buttons to produce this exact parity when pressed at most once
        val parityCombinations: IntArray = combinationsCacheMap.getOrPut(parityMask) {
            getButtonCombinations(parityMask)
        }

        // Base case: If no Button combinations can produce the exact parity, then the required minimum number of
        // Button presses to achieve the target cannot be deduced. Hence, return infinity.
        if (parityCombinations.isEmpty()) return Int.MAX_VALUE

        // Set the current best minimum number of Button presses to infinity
        var bestButtonPresses = Int.MAX_VALUE

        // For each Button combination that achieves the parity
        outer@ for (subsetButtonMask in parityCombinations) {
            // Get number of button presses required for parity
            val pressesForSubset = subsetButtonPressCountCache[subsetButtonMask]

            // Copy over target into remaining
            val remaining = target.copyOf()

            // Apply each button in the subset once
            for (buttonIndex in buttonMasks.indices) {
                if (subsetButtonMask and (1 shl buttonIndex) != 0) {
                    // If the button is part of this subset Button combination, then press the button once
                    if (!pressButtonForJoltage(buttonIndex, remaining)) {
                        // This subset overshoots a particular Joltage. Discard and go to the next combination
                        continue@outer
                    }
                }
            }

            // At this point, 'remaining' should have all even Joltages.
            // Divide all by 2
            for (index in remaining.indices) {
                remaining[index] = remaining[index] ushr 1
            }

            // Compute the minimum number of presses required for the 'remaining'
            val additionalPresses = getMinButtonPressesForJoltages(remaining, combinationsCacheMap)
            // Current total presses is the sum of presses for the parity and twice those required for
            // the halved 'remaining' target
            val currentButtonPresses = pressesForSubset + 2 * additionalPresses

            // Save the current presses as the best minimum if it is less than the current best
            if (additionalPresses < Int.MAX_VALUE && currentButtonPresses < bestButtonPresses) {
                bestButtonPresses = currentButtonPresses
            }
        }

        // Return the Best minimum number of Button presses
        return bestButtonPresses
    }

}

private class FactoryMachineAnalyzer private constructor(
    private val machines: List<Machine>
) {

    companion object {

        fun parse(input: List<String>): FactoryMachineAnalyzer = FactoryMachineAnalyzer(
            input.map { line ->
                Machine.parse(line)
            }
        )

    }

    /**
     * [Solution for Part-1]
     *
     * Returns the fewest button presses required to correctly configure indicator [lights][Machine.lights]
     * on all [machines]
     */
    fun getFewestButtonPressesToConfigureLights(): Int = machines.sumOf { machine ->
        with(machine) {
            getButtonCombinations(
                lightMask
            ).minOf { subsetButtonMask: Int ->
                subsetButtonPressCountCache[subsetButtonMask]
            }
        }
    }

    /**
     * [Solution for Part-2]
     *
     * Returns the fewest button presses required to correctly configure the [joltage level counters][Machine.joltages]
     * on all [machines]
     */
    fun getFewestButtonPressesToConfigureJoltages(): Int = machines.sumOf { machine ->
        machine.getMinButtonPressesForJoltages()
    }

}