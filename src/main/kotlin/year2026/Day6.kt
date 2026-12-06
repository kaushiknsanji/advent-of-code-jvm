/**
 * Problem: Day6: Obscured Airfield
 * https://adventofcode.com/2026/day/6
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import extensions.distinctPairs
import utils.Constants.EMPTY
import utils.Constants.HYPHEN_STRING
import utils.Constants.NO_0_CHAR
import utils.findAllInt
import utils.grid.Grid2DGraph
import utils.grid.Point2D
import java.util.*

class Day6 : BaseProblemHandler() {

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
        AirfieldLightArrangementAnalyzer.parse(input)
            .getMiddleLightId()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    @Suppress("UNCHECKED_CAST")
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        AirfieldLightArrangementAnalyzer.parse(input)
            .getLocationOfLight(
                targetLocations = otherArgs[0] as List<LightLocation>,
                lookupLocationOfLightId = otherArgs[1] as Int
            )

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, false, 0, 6)
        solveActual(1, false, 0, 930)
        solveSample(
            2, false, 0, "(12, 22)", listOf(
                LightLocation(11, 20), LightLocation(10, 22), LightLocation(12, 20)
            ), 7
        )
        solveActual(
            2, false, 0, "(32, 44)", listOf(
                LightLocation(47, 30), LightLocation(29, 59), LightLocation(56, 35)
            ), 2026
        )
    }

}

fun main() {
    try {
        Day6().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

/**
 * Class for Light and its connections to other Lights.
 *
 * @property id [Int] value for the ID of the light
 */
private class Light(val id: Int) {
    // Connections to other Lights
    private val connections: MutableList<Light> = mutableListOf()

    /**
     * Adds connection to [Light]
     */
    fun addConnection(light: Light) {
        connections.add(light)
    }

    /**
     * Returns a read-only [List] of all [connections]
     */
    fun getConnections(): List<Light> = connections.toList()

    /**
     * Returns `true` if this [Light] is a corner light when its number of [connections] is 2; `false` otherwise.
     */
    fun isCornerLight(): Boolean = connections.size == 2

    /**
     * Returns a [String] representation of this [Light]
     */
    override fun toString(): String {
        return "$id"
    }

}

private class LightLocation(x: Int, y: Int) : Point2D<Int>(x, y)

private class AirfieldLightGrid(
    pattern: List<String>
) : Grid2DGraph<LightLocation, Int>(pattern) {
    /**
     * Returns location to be used in the grid.
     *
     * @param row [Int] value of location's row
     * @param column [Int] value of location's column
     */
    override fun provideLocation(row: Int, column: Int): LightLocation =
        LightLocation(row, column)


    /**
     * Returns value to be used in the grid.
     *
     * @param locationChar [Char] found at a location in the input pattern
     */
    override fun provideValue(locationChar: Char): Int = locationChar.digitToInt()

}

private class AirfieldLightArrangementAnalyzer private constructor(
    private val lights: List<Light>
) {
    companion object {
        fun parse(input: List<String>): AirfieldLightArrangementAnalyzer =
            input.map { line ->
                line.substringBefore(HYPHEN_STRING).toInt() to line.substringAfter(HYPHEN_STRING)
            }.let { lightConnectionPairs: List<Pair<Int, String>> ->
                // A Map of Light ID and its instance
                val lightMap: MutableMap<Int, Light> = mutableMapOf()

                lightConnectionPairs.forEach { (lightId, connectionsStr) ->
                    // Get all connecting IDs of lights
                    val connections: List<Int> = connectionsStr.findAllInt()

                    // Get current Light instance, update Map if not present
                    val currentLight = lightMap.getOrPut(lightId) {
                        Light(lightId)
                    }

                    connections.forEach { connectingLightId ->
                        // Add all connections for the current light instance
                        currentLight.addConnection(
                            // Get light instance of the connecting Light ID
                            lightMap.getOrPut(connectingLightId) {
                                // Update Map if not present
                                Light(connectingLightId)
                            }
                        )

                        // Add reverse connection as well, since it is bidirectional
                        lightMap[connectingLightId]!!.addConnection(currentLight)
                    }
                }

                AirfieldLightArrangementAnalyzer(lightMap.values.toList())
            }
    }

    // Pairs of Corner Lights
    private val cornerLightPairs: Collection<Pair<Light, Light>> by lazy {
        lights.filter(Light::isCornerLight).distinctPairs()
    }

    /**
     * Returns a [List] of connecting [Light]s of [this] excluding the given [previous Light][previousLight]
     */
    private fun Light.getNextConnections(previousLight: Light): List<Light> =
        getConnections().filterNot { nextLight ->
            nextLight == previousLight
        }

    /**
     * Returns the shortest path to [endLight] from [startLight].
     *
     * Shortest path is obtained by following [Dijkstra](https://en.wikipedia.org/wiki/Dijkstra%27s_algorithm) algorithm
     * using [PriorityQueue] which prioritizes on distance accumulated in reaching [endLight].
     */
    private fun getShortestPathToEnd(
        startLight: Light,
        endLight: Light
    ): List<Light> {
        // A PriorityQueue based Frontier that prioritizes on the distance thus far, for minimizing the
        // distance accumulated
        val frontier = PriorityQueue<Pair<Light, Int>>(
            compareBy { it.second }
        ).apply {
            // Begin with start light for an accumulated distance of 0
            add(startLight to 0)
        }

        // Map that saves which Light we came from for current Light along with their distances as Pairs.
        // This facilitates to build traversed paths without the need for storing them in a List of Lists
        // for each path discovered.
        // Begin with a Pair of start light and a distance of 0 as both key and value.
        val cameFromMap: MutableMap<Pair<Light, Int>, Pair<Light, Int>> =
            mutableMapOf((startLight to 0) to (startLight to 0))

        // Map of lights reached along with their best distance. Begin with start light
        // for an accumulated distance of 0
        val distanceMap: MutableMap<Light, Int> = mutableMapOf(startLight to 0)

        // Generates a sequence of Lights traversed by backtracking from the given pair of Light and its distance.
        // Sequence generated will be in the reverse direction, till and including the start light.
        val pathSequence: (currentPair: Pair<Light, Int>) -> Sequence<Light> = {
            sequence {
                var currentPair: Pair<Light, Int> = it
                while (currentPair.first != startLight) {
                    yield(currentPair.first)
                    currentPair = cameFromMap[currentPair]!!
                }
                yield(currentPair.first)
            }
        }

        // Repeat till the PriorityQueue based Frontier becomes empty
        while (frontier.isNotEmpty()) {
            // Get the top Light + Distance pair
            val current = frontier.poll()

            // Exit when end light is reached
            if (current.first == endLight) break

            // Retrieve next list of connecting Lights
            current.first.getNextConnections(cameFromMap[current]!!.first)
                .forEach { nextLight ->
                    // Calculate the new distance to this next Light
                    val newDistance = current.second + 1

                    // When we have found the next best distance to this next Light
                    if (newDistance < distanceMap.getOrDefault(nextLight, Int.MAX_VALUE)) {
                        // Update the distance map with the new distance for this next Light
                        distanceMap[nextLight] = newDistance
                        // Save the current Light Distance pair as the value of
                        // this next Light Distance pair in the Map
                        cameFromMap[nextLight to newDistance] = current
                        // Add this next Light Distance pair to the Frontier
                        frontier.add(nextLight to newDistance)
                    }
                }
        }

        // Build and return the shortest path
        return pathSequence(endLight to distanceMap[endLight]!!).toList().reversed()
    }

    /**
     * Prepares and returns a [Grid of Lights][AirfieldLightGrid].
     */
    private fun prepareGrid(): AirfieldLightGrid {
        // Get the shortest paths between all corners
        val allCornerToCornerPaths: List<List<Light>> = cornerLightPairs.map { cornerLightPair ->
            getShortestPathToEnd(cornerLightPair.first, cornerLightPair.second)
        }

        // Get distance between opposite corners, obtained through the length of longest path found between any corners
        val oppositeCornerDistance = allCornerToCornerPaths.maxOf(List<Light>::size)
        // Deduce Opposite corner Light Pairs using its distance
        val oppositeCornerPairs: List<Pair<Light, Light>> = allCornerToCornerPaths.filter { path ->
            path.size == oppositeCornerDistance
        }.map { path ->
            path.first() to path.last()
        }

        // Get length of any edge, obtained through the length of shortest path found between any corners
        val edgeLength = allCornerToCornerPaths.minOf(List<Light>::size)
        // Get all paths that define the edges of the square grid of lights
        val edgePaths: List<List<Light>> = allCornerToCornerPaths.filter { path ->
            path.size == edgeLength
        }
        // Deduce Edge corner Light Pairs using their paths
        val edgePairs: List<Pair<Light, Light>> = edgePaths.map { path ->
            path.first() to path.last()
        }

        // Pick an opposite corner pair of Lights
        val chosenOppositeCornerPair: Pair<Light, Light> = oppositeCornerPairs.first()

        // Pick an Edge Light Pair containing one Light of the chosen opposite corner pair
        val chosenEdgePair: Pair<Light, Light> = edgePairs.first { edgePair ->
            chosenOppositeCornerPair.first in edgePair.toList()
        }
        // Get the path of the chosen Edge Light Pair
        val chosenEdgePath: List<Light> = edgePaths.single { path ->
            path.first() == chosenEdgePair.first && path.last() == chosenEdgePair.second
        }

        // Get the Light Pair for the opposite Edge of the chosen Edge
        val oppositeEdgePair: Pair<Light, Light> = edgePairs.single { edgePair ->
            chosenOppositeCornerPair.second in edgePair.toList()
                    && edgePair.toList().none { light -> light in chosenEdgePair.toList() }
        }
        // Get the path of the opposite Edge Light Pair
        val oppositeEdgePath: List<Light> = edgePaths.first { path ->
            path.first() == oppositeEdgePair.first && path.last() == oppositeEdgePair.second
        }.let { path ->
            // Preserve chosen opposite corner lights in opposite ends of the paths
            if (listOf(chosenEdgePath.first(), path.first()).all { light ->
                    light in chosenOppositeCornerPair.toList()
                }) {
                path.reversed()
            } else {
                path
            }
        }

        // Form a template Light Grid with required dimensions and default ID of '0' for every light location
        val lightGrid = AirfieldLightGrid(
            pattern = buildList {
                repeat(edgeLength) {
                    add(
                        CharArray(edgeLength) { NO_0_CHAR }.joinToString(EMPTY)
                    )
                }
            }
        )

        for (row in 0 until edgeLength) {
            // For every light on the edges chosen, consider each as row and get the path connecting them
            val currentPath: List<Light> = getShortestPathToEnd(chosenEdgePath[row], oppositeEdgePath[row])
            // Treat every light on the resulting path as column, and update the grid accordingly
            currentPath.forEachIndexed { column, light ->
                lightGrid[lightGrid.getLocation(row, column)] = light.id
            }
        }

        // Return the grid of Lights
        return lightGrid
    }

    /**
     * [Solution for Part-1]
     *
     * Returns the ID of the Light present in the center of the [Light Grid][AirfieldLightGrid].
     */
    fun getMiddleLightId(): Int = with(prepareGrid()) {
        // Prepare the Grid and get its center location
        val center = (rows - 1) ushr 1
        // Return the Light ID at the center location
        this[getLocation(center, center)]
    }

    /**
     * [Solution for Part-2]
     *
     * Returns the coordinates of the Light with [ID][lookupLocationOfLightId] after translating locations of
     * lights with IDs 1, 2, and 3 to their [target Locations][targetLocations] given in the same order.
     */
    fun getLocationOfLight(
        targetLocations: List<LightLocation>,
        lookupLocationOfLightId: Int
    ): String = with(prepareGrid()) {
        // Prepare the Grid and get all Light locations
        val allLightLocations = getAllLocations()

        // Pair current locations of known Lights with IDs 1, 2 and 3 to their target locations
        val knownLightLocationsToTarget: List<Pair<LightLocation, LightLocation>> =
            targetLocations.mapIndexed { index, targetLocation ->
                allLightLocations.single { location ->
                    this[location] == index + 1
                } to targetLocation
            }

        // List of Lambda functions for eight possible grid rotations and flips
        val orientations: List<(LightLocation) -> LightLocation> = listOf(
            { l -> LightLocation(l.xPos, l.yPos) },
            { l -> LightLocation(l.xPos, -l.yPos) },
            { l -> LightLocation(-l.xPos, l.yPos) },
            { l -> LightLocation(-l.xPos, -l.yPos) },
            { l -> LightLocation(l.yPos, l.xPos) },
            { l -> LightLocation(l.yPos, -l.xPos) },
            { l -> LightLocation(-l.yPos, l.xPos) },
            { l -> LightLocation(-l.yPos, -l.xPos) }
        )

        return orientations.firstNotNullOf { orient ->
            // Try all grid rotations and flips to find the first translation that works for all known light locations

            // Get the first of the known light location and its target to test
            val (source, target) = knownLightLocationsToTarget.first()
            // Apply the orientation change to the current location of the known light selected
            val rotated = orient(source)
            // Calculate the shift needed to make the above re-oriented location match its known target location
            val offset = LightLocation(target.xPos - rotated.xPos, target.yPos - rotated.yPos)

            // Test if the same orientation change and shift works for all known light locations
            val isCompatible = knownLightLocationsToTarget.all { (s, t) ->
                val r = orient(s)
                // Check if they meet their target after applying same orientation change and shift
                LightLocation(r.xPos + offset.xPos, r.yPos + offset.yPos) == t
            }

            // Return a pair of orientation change to its shift when compatible
            if (isCompatible) {
                orient to offset
            } else null

        }.let { (orient, offset) ->
            // Apply the compatible orientation change on the Light whose translated location is needed
            val rotated = orient(
                allLightLocations.single { location ->
                    this[location] == lookupLocationOfLightId
                }
            )

            // Return the translated location of the Light needed
            // after applying compatible orientation change and shift
            LightLocation(rotated.xPos + offset.xPos, rotated.yPos + offset.yPos).toString()
        }
    }

}