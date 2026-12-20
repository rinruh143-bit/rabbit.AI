package app.shilex.android.learn

import app.shilex.android.local.LocalCommand
import app.shilex.android.local.RoutineTalk
import app.shilex.android.local.RoutineTalk.Ask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RoutinesTest {
    @get:Rule val tmp = TemporaryFolder()
    private var now = 1_000_000L
    private fun book() = Routines(tmp.root.resolve("routines.json")) { now }
    private val yt = LocalCommand.OpenApp("youtube")

    private fun session(b: Routines, id: Long, vararg commands: LocalCommand) {
        var prev: LocalCommand? = null
        commands.forEach { b.observe(id, prev, it); prev = it }
    }

    @Test
    fun nothingIsOfferedAutomaticallyAnyMore() {
        // The only automatic routine was "show numbers", which was removed.
        val b = book()
        (1L..5L).forEach { session(b, it, yt, LocalCommand.Back) }
        assertNull(b.suggestion("youtube"))
    }



    @Test
    fun approvedForgottenAndStaysForgottenAfterRestart() {
        val b = book()
        b.approve(Routines.Routine("youtube", "scroll:down"))
        assertEquals(Routines.Routine("youtube", "scroll:down"), book().after("YouTube"))
        assertNull(book().after("whatsapp")) // exact scope only
        assertEquals(1, book().forgetApp("youtube"))
        assertNull(book().after("youtube"))
        (1L..5L).forEach { session(book(), it, yt, LocalCommand.Back) }
        assertNull(book().suggestion("youtube")) // not offered again after forgetting
    }

    @Test
    fun phrasesOnlyForSafeCommandsAndOnlyWhenConfirmed() {
        val b = book()
        assertTrue(b.teach("neeche wala", LocalCommand.Scroll(true)))
        assertEquals(LocalCommand.Scroll(true), book().alias(listOf("Neeche wala")))
        // Taps, the microphone and session controls can't get a phrase.
        assertEquals(false, b.teach("bye", LocalCommand.TapLabel("send")))
        assertEquals(false, b.teach("quiet", LocalCommand.HandsFreeOff))
        b.forgetAll()
        assertNull(book().alias(listOf("neeche wala")))
    }

    @Test
    fun teachingByVoice() {
        assertEquals(Ask.Teach("peeche", LocalCommand.Back), RoutineTalk.match("Shilex, when I say peeche, go back"))
        assertEquals(Ask.Teach("upar", LocalCommand.Scroll(false)), RoutineTalk.match("when I say upar then scroll up"))
        // Protected or unknown meanings are refused, never saved.
        assertEquals(Ask.TeachRefused, RoutineTalk.match("when I say bye send a message to mummy"))
        assertEquals(Ask.TeachRefused, RoutineTalk.match("when I say ok tap send"))
        assertEquals(Ask.TeachRefused, RoutineTalk.match("when I say pay now pay five hundred rupees"))
    }

    @Test
    fun managingByVoice() {
        assertEquals(Ask.WhatLearned, RoutineTalk.match("What have you learned about me?"))
        assertEquals(Ask.Why, RoutineTalk.match("Why did you show numbers?"))
        assertEquals(Ask.ForgetApp("youtube"), RoutineTalk.match("Forget my YouTube routine"))
        assertEquals(Ask.StopLearning, RoutineTalk.match("Stop learning"))
        assertEquals(Ask.ForgetAll, RoutineTalk.match("forget everything you learned"))
        assertEquals(Ask.RoutinesOff, RoutineTalk.match("turn off my routines"))
        assertNull(RoutineTalk.match("open YouTube"))
    }
}
