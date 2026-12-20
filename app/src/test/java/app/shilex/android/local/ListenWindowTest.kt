package app.shilex.android.local

import app.shilex.android.local.ListenWindow.Next
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenWindowTest {
    private var now = 0L
    private var limit = 20_000L
    private fun window() = ListenWindow({ limit }, { now })

    @Test
    fun speakingAtSecond19IsNotCutOffAndTheNextCommandGetsAFreshInterval() {
        val w = window()
        w.ready(fresh = true)
        now = 19_000
        w.speechStarted() // the interval pauses here
        now = 26_000 // a long command and a slow reply
        w.heard()
        w.ready(fresh = true) // listening reopens after the reply
        assertEquals(20_000L, w.remainingMs())
    }

    @Test
    fun theEngineEndingARequestKeepsTheSameInterval() {
        val w = window()
        w.ready(fresh = true)
        now = 8_000 // the recogniser gave up on silence by itself
        assertEquals(Next.Rearm(ListenWindow.REARM_MS), w.nothingHeard())
        w.ready(fresh = false)
        assertEquals(12_000L, w.remainingMs())
        now = 20_000
        assertEquals(Next.Expire, w.nothingHeard())
    }

    @Test
    fun anUnclearUtteranceGetsAFreshTry() {
        val w = window()
        w.ready(fresh = true)
        now = 19_500
        w.speechStarted()
        now = 21_000
        assertEquals(Next.Rearm(ListenWindow.REARM_MS), w.nothingHeard())
        w.ready(fresh = false)
        assertEquals(20_000L, w.remainingMs())
    }

    @Test
    fun neverMeansNoDeadline() {
        limit = 0
        val w = window()
        w.ready(fresh = true)
        now = 10 * 60_000L
        assertNull(w.remainingMs())
        assertTrue(w.nothingHeard() is Next.Rearm)
    }

    @Test
    fun failuresBackOffThenGiveUp() {
        limit = 0
        val w = window()
        w.ready(fresh = true)
        assertEquals(Next.Rearm(1_000), w.failed())
        assertEquals(Next.Rearm(2_000), w.failed())
        assertEquals(Next.Rearm(4_000), w.failed())
        assertEquals(Next.Rearm(8_000), w.failed())
        assertEquals(Next.GiveUp, w.failed())
        w.heard()
        assertEquals(Next.Rearm(1_000), w.failed())
    }

    @Test
    fun yesAndNo() {
        listOf("yes", "Haan", "हाँ", "haan ji", "okay", "turn it on", "kar do").forEach { assertTrue(it, YesNo.yes(it)) }
        listOf("no", "nahi", "नहीं", "rehne do").forEach { assertTrue(it, YesNo.no(it)) }
        assertFalse(YesNo.yes("go back"))
    }

    @Test
    fun endingTheSessionByVoice() {
        listOf(
            "OK Jarvis, bandh ho jao", "Jarvis band ho jao", "Jarvis band karo", "Turn off Jarvis", "Jarvis off",
            "जार्विस बंद करो", "जार्विस बंद हो जाओ", "Hey Jarvis band karo",
        ).forEach { assertTrue(it, NavRouter.turnOff(it)) }
        // Dictated or longer sentences don't end it.
        listOf("type Jarvis band karo", "message mummy saying jarvis band karo", "jarvis band karo aur volume badhao")
            .forEach { assertFalse(it, NavRouter.turnOff(it)) }
        assertEquals(LocalCommand.TurnOff, LocalRouter.match("Jarvis band karo"))
        // Gemini's running transcript carries earlier room talk before the phrase.
        assertTrue(NavRouter.endsWithTurnOff("itna utaar kari pada pahla Jarvis band karo"))
        assertFalse(NavRouter.endsWithTurnOff("jarvis band karo aur volume badhao"))
        // "Microphone off" stays the separate, stronger command.
        assertEquals(LocalCommand.HandsFreeOff, LocalRouter.match("mic poora band karo"))
    }

    @Test
    fun theNewNameWorksAndTheOldOneStillDoes() {
        listOf(
            "Shilex off", "Turn off Shilex", "Shilex band karo", "OK Shilex, bandh ho jao", "Hey shy lex band karo",
            "शिलेक्स बंद करो", "Jarvis band karo",
        ).forEach { assertTrue(it, NavRouter.turnOff(it)) }
        assertFalse(NavRouter.turnOff("type Shilex band karo"))
        assertEquals(LocalCommand.TurnOff, LocalRouter.match("Shilex band karo"))
        assertEquals(LocalCommand.OpenApp("youtube"), LocalRouter.match("Hey Shilex, YouTube kholo."))
        assertEquals(listOf("what time is it"), Steps.split("Hey Shilex, what time is it"))
        assertEquals("Rabbit off", LocalCommand.TurnOff.label)
    }

    /** What the offline model wrote on a Mac test for "Shilex …" said by Indian-English voices. */
    @Test
    fun theOfflineModelsSpellingsOfTheName() {
        listOf("she looks of", "jarvis of", "she looks banker or", "she looks band crow", "officially lux")
            .forEach { assertTrue(it, NavRouter.turnOff(it)) }
        assertEquals(LocalCommand.OpenApp("youtube"), LocalRouter.match("lux open youtube"))
        assertEquals(LocalCommand.Time, LocalRouter.match("yeah she looks what time is it"))
        assertEquals(LocalCommand.Time, LocalRouter.match("yeah she likes what time is it"))
        assertTrue(app.shilex.android.wake.WakePhrase.onlyThePhrase("yeah she looks"))
        // Not at the start: a message's own words stay as they are.
        assertEquals("tell her she likes it", app.shilex.android.Branding.callName("tell her she likes it"))
        assertFalse(NavRouter.turnOff("she likes it"))
    }
}
