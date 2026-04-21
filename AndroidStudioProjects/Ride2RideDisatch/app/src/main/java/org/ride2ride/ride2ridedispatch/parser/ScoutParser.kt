package org.ride2ride.ride2ridedispatch.parser

import android.view.accessibility.AccessibilityNodeInfo
import timber.log.Timber
import java.util.UUID

/**
 * RIDE2RIDE DISPATCH - THE EXTRACTION ENGINE
 * Logic: Anchor-First Protocol using Dynamic Dashboard Overrides.
 * PROTOCOL: FULL FILE ONLY. SYNCED TO 12-POINT MANIFEST.
 */
object ScoutParser {

    // --- High-Precision Regex Tools ---
    private val ratingRegex = Regex("""(?<![\d$])([3-5]\.\d{1,2})(?!\s*(mi|min|h|ms|hr))""")
    private val logisticsRegex = Regex("""(?:(\d+)\s*h[rs]*\s*)?(\d+)\s*mins?.*?(\d{1,2}\.?\d*)\s*mi""", RegexOption.IGNORE_CASE)
    private val surgeRegex = Regex("""(\d+%\s*.*included)""", RegexOption.IGNORE_CASE)
    private val fareRegex = Regex("""\$(\d+\.\d{2})""")

    fun parseActiveScreen(
        rootNode: AccessibilityNodeInfo?,
        t1: String,
        t2: String,
        bot: String
    ): TripData? {
        if (rootNode == null) return null

        // --- 1. PREPARE DYNAMIC ANCHOR LISTS ---
        val topList = (t1 + "," + t2).split(",").map { it.trim() }.filter { it.isNotBlank() }
        val botList = bot.split(",").map { it.trim() }.filter { it.isNotBlank() }

        val allNodes = mutableListOf<AccessibilityNodeInfo>()
        flattenTree(rootNode, allNodes)

        // --- 2. THE "LEAD ELECTRICIAN" BOUNDARY CHECK ---
        var startIndex = -1
        var endIndex = -1

        // Scan forward for Bottom Anchor (Accept/Status)
        for (i in allNodes.indices) {
            val text = getNodeText(allNodes[i])
            if (botList.any { text.contains(it, ignoreCase = true) }) {
                endIndex = i
                break
            }
        }

        // If no bottom anchor is found, we aren't on an active offer screen
        if (endIndex == -1) return null

        // Scan backward from Bottom Anchor to find the Top Anchor
        for (i in endIndex downTo 0) {
            val text = getNodeText(allNodes[i])
            if (topList.any { text.contains(it, ignoreCase = true) }) {
                startIndex = i
                break
            }
        }

        // Fallback: If top anchor is missing, scan the full offer context
        if (startIndex == -1) startIndex = 0

        // --- 3. 12-POINT PRECISION EXTRACTION ---
        val uuid = UUID.randomUUID().toString()
        var type = ""
        var context = "UBER_OFFER"
        var fare = ""
        var rating = ""
        var surge = ""
        var pTime = ""
        var pDist = ""
        var dTime = ""
        var dDist = ""
        var offerDetected = false

        for (i in startIndex..endIndex) {
            val targetText = getNodeText(allNodes[i])
            if (targetText.isEmpty()) continue

            if (targetText.contains("Exclusive", ignoreCase = true)) context = "UBER_EXCLUSIVE"

            // Fare
            fareRegex.find(targetText)?.let {
                if (fare.isEmpty()) {
                    fare = targetText
                    offerDetected = true
                }
            }

            // Rating
            ratingRegex.find(targetText)?.let {
                if (rating.isEmpty()) rating = it.groupValues[1]
            }

            // Surge/Perks
            if (targetText.contains("included", ignoreCase = true)) surge = targetText

            // Logistics (Time/Distance)
            logisticsRegex.find(targetText)?.let {
                val time = if (it.groupValues[1].isNotEmpty()) "${it.groupValues[1]}h ${it.groupValues[2]}m" else "${it.groupValues[2]}m"
                val dist = "${it.groupValues[3]} mi"

                if (pTime.isEmpty()) {
                    pTime = time; pDist = dist
                } else if (dTime.isEmpty()) {
                    dTime = time; dDist = dist
                }
            }

            // Ride Type Selection
            topList.forEach { if (targetText.contains(it, ignoreCase = true) && type.isEmpty()) type = it }
        }

        if (offerDetected) {
            Timber.d("Lead Electrician Capture: %s | %s", type, fare)
            return TripData(
                uuid = uuid,
                type = type,
                context = context,
                fare = fare,
                rating = rating,
                surge = surge,
                pTime = pTime,
                pDist = pDist,
                pLoc = "",
                dTime = dTime,
                dDist = dDist,
                dLoc = ""
            )
        }

        return null
    }

    private fun flattenTree(node: AccessibilityNodeInfo, list: MutableList<AccessibilityNodeInfo>) {
        list.add(node)
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { flattenTree(it, list) }
        }
    }

    private fun getNodeText(node: AccessibilityNodeInfo): String {
        return (node.text?.toString() ?: node.contentDescription?.toString() ?: "").trim()
    }
}