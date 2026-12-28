package app.n_zik.android.betterlyrics.format

import app.n_zik.android.betterlyrics.TTMLParser

internal fun serializeExtendedLrc(lines: List<TTMLParser.ParsedLine>): String {
    val agents = agentLabels(lines)
    val multi = agents.size > 1 || (agents.size == 1 && ("v1" !in agents || lines.any { it.isBackground }))
    return buildString(lines.size * 128) {
        var lastBackground = false
        for (line in lines) {
            val agentId = agents[line.agent?.lowercase()]
            val tag = when {
                line.isBackground -> if (lastBackground) "" else "{bg}"
                multi && agentId != null -> "{agent:$agentId}"
                else -> ""
            }
            appendLineWithTiming(line, tag)
            lastBackground = line.isBackground
            for (background in line.backgroundLines) {
                appendLineWithTiming(background, if (lastBackground) "" else "{bg}")
                lastBackground = true
            }
        }
    }
}

private fun StringBuilder.appendLineWithTiming(line: TTMLParser.ParsedLine, tag: String) {
    append(formatLrcTime(line.startTime)).append(tag).append(line.text).append('\n')
    if (line.words.isEmpty()) return
    append('<')
    line.words.forEachIndexed { index, word ->
        if (index > 0) append('|')
        append(word.text).append(':').append(word.startTime).append(':').append(word.endTime)
    }
    append(">\n")
}

private fun agentLabels(lines: List<TTMLParser.ParsedLine>): Map<String, String> {
    val agentMap = mutableMapOf<String, String>()

    lines.forEach { line ->
        line.agent?.lowercase()?.let { raw ->
            if (raw == "v1" || raw == "v2" || raw == "v1000") {
                agentMap[raw] = raw
            }
        }
    }

    var nextNum = 1
    lines.forEach { line ->
        line.agent?.lowercase()?.let { raw ->
            if (!agentMap.containsKey(raw)) {
                while (nextNum <= 2 && (agentMap.containsKey("v$nextNum") || agentMap.values.contains("v$nextNum"))) {
                    nextNum++
                }
                agentMap[raw] = if (nextNum <= 2) "v$nextNum" else "v1"
            }
        }
    }

    // v1000 (group) shares display slot with v2 when a primary v1 vocalist exists
    if (agentMap.containsKey("v1000") && agentMap.containsKey("v1")) {
        agentMap["v1000"] = "v2"
    }

    return agentMap
}

private fun formatLrcTime(time: Double): String {
    val ms = (time * 1000).toLong()
    val m = ms / 60000
    val s = ms % 60000 / 1000
    val c = ms % 1000 / 10
    val sb = StringBuilder(10)
    sb.append('[')
    if (m < 10) sb.append('0')
    sb.append(m).append(':')
    if (s < 10) sb.append('0')
    sb.append(s).append('.')
    if (c < 10) sb.append('0')
    sb.append(c).append(']')
    return sb.toString()
}
