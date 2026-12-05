/**
 * Problem: Day5: Rhythmic Factory
 * https://adventofcode.com/2026/day/5
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>KaushikNSanji</a>
 */

package year2026

import base.BaseProblemHandler
import utils.Constants.DIVIDE_STRING
import utils.Constants.PRODUCT_STRING
import utils.Constants.RIGHT_ARROW
import utils.splitContentByWhitespaces

class Day5 : BaseProblemHandler() {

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
        FancyMicrowaveAnalyzer.parse(input)
            .getTotalOfReachableNumbers(otherArgs[0] as Int)

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        FancyMicrowaveAnalyzer.parse(input)
            .getTotalOfReachableNumbers()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, false, 0, 4268, 3)
        solveActual(1, false, 0, 24972, 3)
        solveSample(2, false, 0, 35332647)
        solveActual(2, false, 0, 38828852)
    }

}

fun main() {
    try {
        Day5().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

private class FancyMicrowaveAnalyzer private constructor(
    private val unusualButtons: List<String>
) {

    companion object {
        fun parse(input: List<String>): FancyMicrowaveAnalyzer = FancyMicrowaveAnalyzer(
            input.single().splitContentByWhitespaces().map { buttonStr ->
                buttonStr.substring(1, buttonStr.length - 1)
            }
        )
    }

    /**
     * Applies the operation of [fancy button][buttonStr] on to the [currentValue], and then
     * returns its result as [Int]
     */
    private fun pressButton(
        currentValue: Int,
        buttonStr: String
    ): Int = when {
        buttonStr.startsWith(PRODUCT_STRING) -> {
            // Multiply by the value in `buttonStr`
            currentValue * buttonStr.substring(1).toInt()
        }

        buttonStr.startsWith(DIVIDE_STRING) -> {
            // Divide by the value in `buttonStr`
            currentValue / buttonStr.substring(1).toInt()
        }

        buttonStr.contains(RIGHT_ARROW) -> {
            // Replace all instances of the number
            "$currentValue".replace(
                buttonStr.substringBefore(RIGHT_ARROW),
                buttonStr.substringAfter(RIGHT_ARROW)
            ).toInt()
        }

        buttonStr == "oct" -> {
            // octal conversion of current value
            currentValue.toString(8).toInt()
        }

        buttonStr == "bksp" -> {
            // delete last digit of current value
            currentValue / 10
        }

        else -> {
            // Append new number present in `buttonStr` when current value is non-zero; else
            // replace with the new number
            currentValue * 10 + buttonStr.toInt()
        }
    }.let { newValue ->
        // Part-2: Display limitation of 4 digits - does not update to new value when it exceeds 4 digits
        if (newValue >= 10000) {
            currentValue
        } else {
            newValue
        }
    }

    /**
     * [Solution for Part 1 & 2]
     *
     * Returns the sum of every distinct number reachable with button presses of given [fancy buttons][unusualButtons].
     *
     * @param maxCountOfButtonPresses [Int] for maximum number of button presses allowed. For Part-1, this is 3
     * and for Part-2, this can be left at default value of `null` meaning any number of button presses are allowed.
     */
    fun getTotalOfReachableNumbers(maxCountOfButtonPresses: Int? = null): Int {
        require(maxCountOfButtonPresses == null || maxCountOfButtonPresses > 0) {
            "Maximum number of Button presses cannot be negative or 0"
        }

        // Set to collate results from every stage of operations
        val distinctNumbersReached = mutableSetOf(0)
        // Set to propagate results for every stage of operations
        var lastOperationValues = setOf(0)
        // Counter on number of buttons pressed
        var countOfButtonPressed = 1

        // Repeat applying operations while the number of button presses is still valid
        while (maxCountOfButtonPresses == null || countOfButtonPressed <= maxCountOfButtonPresses) {
            // Rebuild results for the next stage of operations using previous stage results
            lastOperationValues = buildSet {
                // Apply all buttons on every result of the previous stage
                unusualButtons.forEach { buttonToPress ->
                    lastOperationValues.forEach { value ->
                        add(pressButton(value, buttonToPress))
                    }
                }
            }

            // Collate results
            // Part-2: If results have not changed, then all next stage results have reached the display limitation. So,
            // skip the next iterations.
            if (!distinctNumbersReached.addAll(lastOperationValues)) break

            // Increment the number of button presses for the next stage
            countOfButtonPressed++
        }

        // Return the sum of all distinct numbers reached
        return distinctNumbersReached.sum()
    }

}