/**
 * Problem: Day11: Reactor
 * https://adventofcode.com/2025/day/11
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2025

import base.BaseProblemHandler
import utils.Constants.COLON_CHAR
import utils.splitContentByWhitespaces

class Day11 : BaseProblemHandler() {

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
        ServerRackAnalyzer.parse(input)
            .getPathCountToOutFromYouDevice()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        ServerRackAnalyzer.parse(input)
            .getPathCountToOutFromServerRackThroughDACAndFFT()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, true, 0, 5L)
        solveActual(1, false, 0, 574L)
        solveSample(2, true, 0, 2L)
        solveActual(2, false, 0, 306594217920240L)
    }

}

fun main() {
    try {
        Day11().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

/**
 * Class for the Server Device.
 *
 * @property deviceName [String] name of the Device
 */
private class ServerDevice(val deviceName: String) {

    // List of Devices this Device outputs to
    private val _outputDevices: MutableList<ServerDevice> = mutableListOf()
    val outputDevices: List<ServerDevice> = _outputDevices

    /**
     * Adds the given [device] to the [List] of [ServerDevice]s this Device outputs to
     */
    fun addOutputDevice(device: ServerDevice) {
        _outputDevices.add(device)
    }

}


private class ServerRackAnalyzer private constructor(
    private val serverDevicesMap: Map<String, ServerDevice>
) {

    companion object {
        const val YOU_DEVICE_NAME = "you"
        const val OUT_DEVICE_NAME = "out"
        const val SERVER_RACK_NAME = "svr"
        const val DAC_DEVICE_NAME = "dac"
        const val FFT_DEVICE_NAME = "fft"

        fun parse(input: List<String>): ServerRackAnalyzer = input.map { line ->
            line.substringBefore(COLON_CHAR).trim() to
                    line.substringAfter(COLON_CHAR).trim().splitContentByWhitespaces()
        }.let { serverDataPairs: List<Pair<String, List<String>>> ->
            val serverDevicesMap: Map<String, ServerDevice> = buildSet {
                serverDataPairs.forEach { (deviceName: String, outputDeviceNames: List<String>) ->
                    add(deviceName)
                    addAll(outputDeviceNames)
                }
            }.associateWith { deviceName: String ->
                ServerDevice(deviceName)
            }

            serverDataPairs.forEach { (deviceName: String, outputDeviceNames: List<String>) ->
                outputDeviceNames.forEach { outputDeviceName ->
                    serverDevicesMap[deviceName]!!.addOutputDevice(serverDevicesMap[outputDeviceName]!!)
                }
            }

            ServerRackAnalyzer(serverDevicesMap)
        }
    }

    // All key devices
    val youDevice: ServerDevice by lazy { serverDevicesMap[YOU_DEVICE_NAME]!! }
    val outDevice: ServerDevice by lazy { serverDevicesMap[OUT_DEVICE_NAME]!! }
    val serverRackDevice: ServerDevice by lazy { serverDevicesMap[SERVER_RACK_NAME]!! }
    val dacDevice: ServerDevice by lazy { serverDevicesMap[DAC_DEVICE_NAME]!! }
    val fftDevice: ServerDevice by lazy { serverDevicesMap[FFT_DEVICE_NAME]!! }

    /**
     * Returns total number of different paths leading from [currentServerDevice] to [lastServerDevice] by using
     * Depth-First Search technique.
     *
     * @param pathCountCacheMap Cache [MutableMap] for the number of Paths that can be taken from any [ServerDevice]
     * till [lastServerDevice].
     */
    fun getPathCount(
        currentServerDevice: ServerDevice,
        lastServerDevice: ServerDevice,
        pathCountCacheMap: MutableMap<ServerDevice, Long> = mutableMapOf()
    ): Long {
        // Base Case: When 'lastServerDevice' is reached successfully, return 1 as its path count
        if (currentServerDevice == lastServerDevice) return 1L

        // Return the path count if present in the cache map for 'currentServerDevice', else compute, save and return
        return pathCountCacheMap.getOrPut(currentServerDevice) {
            var pathCount = 0L

            // Go over to the output devices of current device and repeat this search recursively
            currentServerDevice.outputDevices.forEach { outputServerDevice ->
                // For every output device, update the current path count
                pathCount += getPathCount(outputServerDevice, lastServerDevice, pathCountCacheMap)
            }

            pathCount
        }
    }

    /**
     * [Solution for Part-1]
     *
     * Returns total number of different paths leading from 'you' Device to 'out' Device
     */
    fun getPathCountToOutFromYouDevice(): Long = getPathCount(youDevice, outDevice)

    /**
     * [Solution for Part-2]
     *
     * Returns total number of different paths leading from 'svr' Device to 'out' Device, whilst visiting
     * 'dac' and 'fft' Devices in any order.
     */
    fun getPathCountToOutFromServerRackThroughDACAndFFT(): Long {
        // Get path count from 'fft' device to 'out' device
        val pathCountFromFFT2Out = getPathCount(fftDevice, outDevice)

        // Get path count from 'dac' device to 'out' device
        val pathCountFromDAC2Out = getPathCount(dacDevice, outDevice)

        // Get path count from 'fft' device to 'dac' device
        val pathCountFromFFT2DAC = getPathCount(fftDevice, dacDevice)

        // Get path count from 'dac' device to 'fft' device
        val pathCountFromDAC2FFT = getPathCount(dacDevice, fftDevice)

        // Get path count from 'svr' device to 'fft' device
        val pathCountFromServerRackToFFT = getPathCount(serverRackDevice, fftDevice)

        // Get path count from 'svr' device to 'dac' device
        val pathCountFromServerRackToDAC = getPathCount(serverRackDevice, dacDevice)

        // Return path count through 'svr'->'fft'->'dac'->'out' + 'svr'->'dac'->'fft'->'out', to include 'dac' and 'fft' Devices in any order
        return (pathCountFromServerRackToFFT * pathCountFromFFT2DAC * pathCountFromDAC2Out) + (pathCountFromServerRackToDAC * pathCountFromDAC2FFT * pathCountFromFFT2Out)
    }

}