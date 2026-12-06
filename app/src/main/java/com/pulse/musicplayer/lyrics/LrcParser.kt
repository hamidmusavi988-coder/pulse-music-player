package com.pulse.musicplayer.lyrics
import java.io.File
data class LyricLine(val timeMs: Long, val text: String)
object LrcParser {
    private val timeTag = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")
    private val metaTag = Regex("""\[(ar|ti|al|by|offset):([^\]]*)]""", RegexOption.IGNORE_CASE)
    fun parse(content: String): List<LyricLine> {
        var offsetMs = 0L
        metaTag.findAll(content).forEach { m -> if (m.groupValues[1].equals("offset", true)) offsetMs = m.groupValues[2].trim().toLongOrNull() ?: 0L }
        val lines = mutableListOf<LyricLine>()
        content.lineSequence().forEach { raw ->
            val tags = timeTag.findAll(raw).toList()
            if (tags.isEmpty()) return@forEach
            val text = raw.replace(timeTag, "").trim()
            tags.forEach { m ->
                val min = m.groupValues[1].toLong(); val sec = m.groupValues[2].toLong()
                val fracRaw = m.groupValues[3]; val frac = when (fracRaw.length) { 1 -> fracRaw.toLong()*100; 2 -> fracRaw.toLong()*10; 3 -> fracRaw.toLong(); else -> 0 }
                lines += LyricLine(((min*60+sec)*1000+frac+offsetMs).coerceAtLeast(0), text)
            }
        }
        return lines.sortedBy { it.timeMs }
    }
    fun parseFile(file: File): List<LyricLine> = if (file.exists()) parse(file.readText(Charsets.UTF_8)) else emptyList()
    fun sidecarFor(audioPath: String): File = File(audioPath.substringBeforeLast('.', audioPath) + ".lrc")
    fun loadFor(audioPath: String): List<LyricLine> = parseFile(sidecarFor(audioPath))
    fun currentIndex(lines: List<LyricLine>, positionMs: Long): Int {
        var idx = -1; for (i in lines.indices) { if (lines[i].timeMs <= positionMs) idx = i else break }; return idx
    }
}
