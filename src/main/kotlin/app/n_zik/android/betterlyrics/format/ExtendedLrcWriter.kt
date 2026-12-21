package app.n_zik.android.betterlyrics.format

import app.n_zik.android.betterlyrics.TTMLParser

internal fun serializeExtendedLrc(lines: List<TTMLParser.ParsedLine>): String {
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

    val hasBackgroundLine = lines.any { it.isBackground }
    val multi =
        agentMap.size > 1 ||
            (agentMap.size == 1 && !agentMap.containsKey("v1")) ||
            (hasBackgroundLine && agentMap.size == 1 && agentMap.containsKey("v1"))

    val sb = StringBuilder(lines.size * 128)
    var lastBg = false
    lines.forEach { line ->
        val time = formatLrcTime(line.startTime)
        val isBg = line.isBackground
        if (!isBg) lastBg = false

        val agentId = agentMap[line.agent?.lowercase()]
        val tag = when {
            isBg -> if (lastBg) "" else "{bg}"
            multi && agentId != null -> "{agent:$agentId}"
            else -> ""
        }
        if (isBg) lastBg = true

        sb.append(time).append(tag).append(line.text).append('\n')
        if (line.words.isNotEmpty()) {
            sb.append('<')
            line.words.forEachIndexed { i, w ->
                sb.append(w.text).append(':').append(w.startTime).append(':').append(w.endTime)
                if (i < line.words.lastIndex) sb.append('|')
            }
            sb.append(">\n")
        }
        line.backgroundLines.forEach { bg ->
            val bTag = if (lastBg) "" else "{bg}"
            sb.append(formatLrcTime(bg.startTime)).append(bTag).append(bg.text).append('\n')
            lastBg = true
            if (bg.words.isNotEmpty()) {
                sb.append('<')
                bg.words.forEachIndexed { i, w ->
                    sb.append(w.text).append(':').append(w.startTime).append(':').append(w.endTime)
                    if (i < bg.words.lastIndex) sb.append('|')
                }
                sb.append(">\n")
            }
        }
    }
    return sb.toString()
}

private fun formatLrcTime(time: Double): String {
    val ms = (time * 1000).toLong()
    val m = ms / 60000
    val s = (ms % 60000) / 1000
    val c = (ms % 1000) / 10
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
