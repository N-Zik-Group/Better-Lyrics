package app.n_zik.android.betterlyrics

import kotlin.test.Test
import kotlin.test.assertEquals

class TTMLParserTest {
    @Test
    fun `rejects document types without confusing comments with declarations`() {
        val lyrics = """<tt><body><div><p begin="1s">Test</p></div></body></tt>"""
        val prolog = """<?xml version="1.0"?><!-- metadata -->"""
        assertEquals(emptyList(), TTMLParser.parseTTML("$prolog<!DOCTYPE tt>$lyrics"))
        val safe = TTMLParser.parseTTML("$prolog<!-- <!DOCTYPE tt> -->$lyrics")
        assertEquals(listOf("Test"), safe.map { it.text })
        assertEquals(safe, TTMLParser.parseTTML("\uFEFF$prolog$lyrics"))
        assertEquals(emptyList(), TTMLParser.parseTTML("\uFEFF$prolog<!DOCTYPE tt>$lyrics"))
    }

    @Test
    fun `background word times stay with their line and reset after the next lead`() {
        val word = TTMLParser.ParsedWord("Echo", 65.5, 65.75)
        val echo = TTMLParser.ParsedLine("Echo", 65.5, listOf(word), isBackground = true)
        val lead = TTMLParser.ParsedLine("Lead", 65.0, emptyList(), "v1", backgroundLines = listOf(echo, echo))
        val expected = listOf(
            "[01:05.00]Lead",
            "[01:05.50]{bg}Echo",
            "<Echo:65.5:65.75>",
            "[01:05.50]Echo",
            "<Echo:65.5:65.75>",
        )
        assertEquals(expected + expected, TTMLParser.toLRC(listOf(lead, lead)).trimEnd().lines())
    }

    @Test
    fun testV1000AgentMapping() {
        val ttmlBackground = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <head>
                <metadata>
                  <ttm:agent xml:id="v1000" type="group"/>
                  <ttm:agent xml:id="v1" type="person"/>
                </metadata>
              </head>
              <body>
                <div>
                  <p begin="00:01.500" ttm:agent="v1000">
                    <span>(Group vocal)</span>
                  </p>
                  <p begin="00:02.000" ttm:agent="v1">
                    <span>Main vocal</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttmlBackground)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.50]{agent:v2}(Group vocal)",
                "[00:02.00]{agent:v1}Main vocal"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testTimeFormats() {
        val ttmlTimes = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="1.5s">
                    <span>1.5 seconds</span>
                  </p>
                  <p begin="2000ms">
                    <span>2000 milliseconds</span>
                  </p>
                  <p begin="00:03.50">
                    <span>Standard format</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttmlTimes)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.50]1.5 seconds",
                "[00:02.00]2000 milliseconds",
                "[00:03.50]Standard format"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testRoleXBgMapping() {
        val ttmlRoleBg = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body>
                <div>
                  <p begin="00:05.000">
                    <span ttm:role="x-bg">Background role</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttmlRoleBg)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals("[00:05.00]{bg}Background role", lrc.trimEnd())
    }

    @Test
    fun testWordLevelSync() {
        val ttmlWordSync = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="00:10.000">
                    <span begin="00:10.000" end="00:10.500">Hello</span>
                    <span begin="00:10.600" end="00:11.000">world</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttmlWordSync)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:10.00]Hello world",
                "<Hello:10.0:10.5|world:10.6:11.0>"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testSingleVocalistWithBackground() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body>
                <div>
                  <p begin="00:01.000" ttm:agent="v1">
                    <span>Main line</span>
                  </p>
                  <p begin="00:01.200" ttm:agent="v1">
                    <span ttm:role="x-bg">bg</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.00]{agent:v1}Main line",
                "[00:01.20]{bg}bg"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testSingleVocalistNotV1() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body>
                <div>
                  <p begin="00:01.000" ttm:agent="v2">
                    <span>Only singer is v2</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals("[00:01.00]{agent:v2}Only singer is v2", lrc.trimEnd())
    }

    @Test
    fun testLyricOffset() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <head>
                <metadata>
                  <audio lyricOffset="10.5"/>
                </metadata>
              </head>
              <body>
                <div>
                  <p begin="00:01.000">
                    <span begin="00:01.000" end="00:02.000">Hello</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(listOf("[00:11.50]Hello", "<Hello:11.5:12.5>"), lrc.trimEnd().lines())
    }

    @Test
    fun testTranslationAndRomanSpansAreSkipped() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body>
                <div>
                  <p begin="00:01.000">
                    <span begin="00:01.000" end="00:02.000">Main lyric</span>
                    <span ttm:role="x-roman" begin="00:02.000" end="00:03.000">Romanization</span>
                    <span ttm:role="x-translation" begin="00:02.000" end="00:03.000">Translation</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        assertEquals(1, parsedLines.size)
        assertEquals("Main lyric", parsedLines[0].text)
    }

    @Test
    fun testSplitSyllableSpansAreMerged() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="00:01.000">
                    <span begin="00:01.000" end="00:01.500">hel</span><span begin="00:01.500" end="00:02.000">lo</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        assertEquals(1, parsedLines.size)
        val line = parsedLines[0]
        assertEquals("hello", line.text)
        assertEquals(1, line.words.size)
        val word = line.words[0]
        assertEquals("hello", word.text)
        assertEquals(1.0, word.startTime, 0.001)
        assertEquals(2.0, word.endTime, 0.001)
    }

    @Test
    fun testMultipleBackgroundSpansInOneP() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body>
                <div>
                  <p begin="00:01.000">
                    <span begin="00:01.000" end="00:02.000">Main lyric</span>
                    <span ttm:role="x-bg" begin="00:01.200">
                      <span begin="00:01.200" end="00:01.500">Bg1</span>
                    </span>
                    <span ttm:role="x-bg" begin="00:01.600">
                      <span begin="00:01.600" end="00:01.900">Bg2</span>
                    </span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.00]Main lyric",
                "<Main lyric:1.0:2.0>",
                "[00:01.20]{bg}Bg1 Bg2",
                "<Bg1:1.2:1.5|Bg2:1.6:1.9>"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testV2000AgentMapping() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <head>
                <metadata>
                  <ttm:agent xml:id="v1" type="person"/>
                  <ttm:agent xml:id="v2000" type="other"/>
                </metadata>
              </head>
              <body>
                <div>
                  <p begin="00:01.000" ttm:agent="v1">
                    <span>Main vocal</span>
                  </p>
                  <p begin="00:02.000" ttm:agent="v2000">
                    <span>Outro vocal</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.00]{agent:v1}Main vocal",
                "[00:02.00]{agent:v2}Outro vocal"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testSequentialBackgroundDeDuplication() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <head>
                <metadata>
                  <ttm:agent xml:id="v1" type="person"/>
                  <ttm:agent xml:id="v2" type="person"/>
                </metadata>
              </head>
              <body>
                <div>
                  <p begin="00:01.000" ttm:role="x-bg" ttm:agent="v1">
                    <span>Line 1</span>
                  </p>
                  <p begin="00:02.000" ttm:role="x-bg" ttm:agent="v1">
                    <span>Line 2</span>
                  </p>
                  <p begin="00:03.000" ttm:agent="v1">
                    <span>Main Line</span>
                    <span ttm:role="x-bg" begin="00:03.500">
                      <span>Nested Bg</span>
                    </span>
                  </p>
                  <p begin="00:04.000" ttm:role="x-bg" ttm:agent="v1">
                    <span>Line 4</span>
                  </p>
                  <p begin="00:05.000" ttm:agent="v2">
                    <span>Line 5</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(
            listOf(
                "[00:01.00]{bg}Line 1",
                "[00:02.00]Line 2",
                "[00:03.00]{agent:v1}Main Line",
                "[00:03.50]{bg}Nested Bg",
                "[00:04.00]Line 4",
                "[00:05.00]{agent:v2}Line 5"
            ),
            lrc.trimEnd().lines(),
        )
    }

    @Test
    fun testTtpTimingOnParagraph() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttp="http://www.w3.org/ns/ttml#parameter">
              <body>
                <div>
                  <p ttp:begin="2.5" ttp:end="4.0">
                    <span>Only timing on ttp</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(2.5, parsedLines.single().startTime, 0.001)
        assertEquals("[00:02.50]Only timing on ttp", lrc.trimEnd())
    }

    @Test
    fun testParagraphInheritsBeginFromFirstSpan() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p>
                    <span begin="00:05.000" end="00:05.500">No</span>
                    <span begin="00:05.500" end="00:06.000">begin</span>
                    <span begin="00:06.000" end="00:06.500">on p</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val parsedLines = TTMLParser.parseTTML(ttml)
        val lrc = TTMLParser.toLRC(parsedLines)

        assertEquals(5.0, parsedLines.single().startTime, 0.001)
        assertEquals("[00:05.00]No begin on p", lrc.lineSequence().first())
    }
}
