package com.pulse.musicplayer
import com.pulse.musicplayer.lyrics.LrcParser
import org.junit.Assert.*
import org.junit.Test
class LrcParserTest {
    @Test fun parsesSingleTag() { val r = LrcParser.parse("[00:12.50]Hello world"); assertEquals(1, r.size); assertEquals(12500L, r[0].timeMs); assertEquals("Hello world", r[0].text) }
    @Test fun parsesMultipleTagsAndSorts() { val r = LrcParser.parse("[00:20.00][00:10.00]Chorus\n[00:05.00]Intro"); assertEquals(listOf(5000L, 10000L, 20000L), r.map { it.timeMs }) }
    @Test fun appliesOffset() { val r = LrcParser.parse("[offset:+1000]\n[00:01.00]Line"); assertEquals(2000L, r[0].timeMs) }
    @Test fun ignoresMetadataAndPlainLines() { val r = LrcParser.parse("[ti:Song]\nplain text\n[00:02.00]Sung"); assertEquals(1, r.size) }
    @Test fun currentIndexWorks() { val lines = LrcParser.parse("[00:00.00]A\n[00:10.00]B\n[00:20.00]C"); assertEquals(-1, LrcParser.currentIndex(lines, -1)); assertEquals(1, LrcParser.currentIndex(lines, 15000)); assertEquals(2, LrcParser.currentIndex(lines, 99999)) }
    @Test fun emptyInput() { assertTrue(LrcParser.parse("").isEmpty()) }
}
