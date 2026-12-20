package app.shilex.android.local

import app.shilex.android.control.ActionGate
import app.shilex.android.control.LabelMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The hands-free voice-control brief, as regression tests (no phone, no Gemini, no network). */
class VoiceControlTest {
    private fun m(text: String) = LocalRouter.match(text)

    @Test
    fun theAcceptanceSequenceParsesOnThePhone() {
        assertEquals(LocalCommand.OpenApp("youtube"), m("Open YouTube"))
        assertEquals(LocalCommand.TapLabel("blue"), m("Tap Blue"))
        assertEquals(LocalCommand.Scroll(down = true), m("Scroll down"))
        assertEquals(LocalCommand.Scroll(down = true), m("Please scroll down a little bit for me")) // said on the test phone
        assertEquals(LocalCommand.Back, m("Go back"))
        assertEquals(LocalCommand.StopListening, m("Stop listening"))
    }

    @Test
    fun hindiAndHinglish() {
        assertEquals(LocalCommand.Scroll(down = true), m("neeche scroll karo"))
        assertEquals(LocalCommand.Back, m("wapas jao"))
        assertEquals(LocalCommand.Back, m("पीछे जाओ"))
        assertEquals(LocalCommand.StopListening, m("sunna band karo"))
        assertEquals(LocalCommand.Help, m("madad"))
    }

    @Test
    fun helpCancelHomeAndMicrophoneOff() {
        assertEquals(LocalCommand.Help, m("help"))
        assertEquals(LocalCommand.Stop, m("cancel"))
        assertEquals(LocalCommand.Home, m("go home"))
        assertEquals(LocalCommand.HandsFreeOff, m("microphone off"))
        assertEquals(LocalCommand.HandsFreeOff, m("mic band karo"))
        assertEquals(LocalCommand.HandsFreeOff, m("hands free off"))
    }

    @Test
    fun tappingAVisibleLabel() {
        assertEquals(LocalCommand.TapLabel("subscribe"), m("tap Subscribe"))
        assertEquals(LocalCommand.TapLabel("sign in"), m("click on sign in"))
        assertEquals(LocalCommand.TapLabel("subscribe"), m("Subscribe dabao"))
        assertEquals(LocalCommand.TapLabel("settings"), m("settings pe tap karo"))
        // "Tap Send" is a tap (the action policy then decides), not dictation.
        assertEquals(LocalCommand.TapLabel("send"), m("tap send"))
        // Opening an app stays an app.
        assertEquals(LocalCommand.OpenApp("settings"), m("open settings"))
    }

    @Test
    fun dictationNeverNavigates() {
        listOf(
            "send mummy a message saying go back", "type scroll down", "write go home", "message papa scroll down please",
            "reply saying tap five", "mummy ko bolo wapas jao", "whatsapp karo go back", "likho neeche scroll karo",
        ).forEach { assertNull(it, Steps.plan(it).let { p -> (p as? Steps.Plan.Local)?.commands } ?: NavRouter.match(it)) }
    }

    @Test
    fun twoControlsWithTheSameLabelAreAmbiguous() {
        val labels = listOf("Subscribe", "Sourav Joshi Vlogs", "Subscribe", "Share")
        assertEquals(listOf(0, 2), LabelMatch.find("subscribe", labels))
        assertEquals(listOf(3), LabelMatch.find("share", labels))
        assertEquals(emptyList<Int>(), LabelMatch.find("download", labels))
        // Exact beats partial: "Sign in" is not ambiguous with "Sign in with Google".
        assertEquals(listOf(0), LabelMatch.find("sign in", listOf("Sign in", "Sign in with Google")))
    }

    @Test
    fun protectedActionsAreNeverTappedByLabel() {
        fun tap(label: String, pkg: String = "com.whatsapp", password: Boolean = false) =
            ActionGate.tap(pkg, "app.shilex.android", label, "", password, locked = false, approval = null, now = 0)
        // Send / Call / Delete / Book need JARVIS's own Allow card, by voice entry or any other.
        listOf("Send", "Call", "Delete", "Book now").forEach { assertEquals(it, ActionGate.Verdict.NeedsApproval, tap(it).verdict) }
        // Payments, passwords, ads, protected apps and JARVIS's own windows: refused outright.
        assertEquals(ActionGate.Verdict.Refuse, tap("Pay ₹500", "com.example.shop").verdict)
        assertEquals(ActionGate.Verdict.Refuse, tap("", password = true).verdict)
        assertEquals(ActionGate.Verdict.Refuse, tap("Sponsored").verdict)
        assertEquals(ActionGate.Verdict.Refuse, tap("Allow", pkg = "app.shilex.android").verdict)
        assertEquals(ActionGate.Verdict.Refuse, tap("OK", pkg = "com.google.android.apps.nbu.paisa.user").verdict)
        // A locked phone: nothing is tapped.
        assertEquals(ActionGate.Verdict.Refuse, ActionGate.tap("com.whatsapp", "app.shilex.android", "Chats", "", false, true, null, 0).verdict)
        // An ordinary control is allowed.
        assertEquals(ActionGate.Verdict.Allow, tap("Chats").verdict)
    }

    @Test
    fun longSentencesThatMentionACommandAreNotCommands() {
        // JARVIS never listens while it speaks (the recogniser opens after its reply), and screen
        // text is never routed; still, a sentence that merely mentions a command word isn't one.
        assertNotEquals(LocalCommand.Back, m("Okay, I've stopped. Say Hey Jarvis when you need me."))
        assertNull(m("show me the number of subscribers on this channel"))
    }
}
