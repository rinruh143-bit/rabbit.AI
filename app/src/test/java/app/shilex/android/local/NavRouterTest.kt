package app.shilex.android.local

import app.shilex.android.local.LocalCommand.Back
import app.shilex.android.local.LocalCommand.HandsFreeOff
import app.shilex.android.local.LocalCommand.Home
import app.shilex.android.local.LocalCommand.PlayVideo
import app.shilex.android.local.LocalCommand.Scroll
import app.shilex.android.local.LocalCommand.Stop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Voice navigation phrases, including exactly what the test phone's recogniser wrote. */
class NavRouterTest {
    private fun check(expected: LocalCommand?, vararg phrases: String) =
        phrases.forEach { assertEquals(it, expected, LocalRouter.match(it)) }

    @Test
    fun backInEveryLanguage() = check(
        Back,
        "go back", "Back", "पीछे जाओ", "Piche jao", "peeche jao", "wapas jao", "वापस जाओ", "Hey Jarvis, go back.",
        "પાછળ જાઓ", "pachhal jao", "मागे जा", "পিছনে যাও", "பின்னால் போ", "వెనక్కి వెళ్ళు", "ಹಿಂದೆ ಹೋಗು",
        "പിന്നോട്ട് പോകൂ", "ਪਿੱਛੇ ਜਾਓ", "پیچھے جاؤ",
    )

    @Test
    fun scrollingInEveryLanguage() {
        check(Scroll(down = true), "scroll down", "niche karo", "नीचे करो", "neeche jao", "નીચે કરો", "खाली करा", "নিচে যাও", "கீழே போ", "కిందకి", "ಕೆಳಗೆ ಹೋಗು", "താഴേക്ക്", "ਥੱਲੇ ਕਰੋ", "نیچے کرو")
        check(Scroll(down = false), "scroll up", "upar karo", "ऊपर करो", "open karo", "upper karo", "ઉપર કરો", "वर करा", "উপরে যাও", "மேலே போ", "పైకి", "ಮೇಲೆ ಹೋಗು", "മുകളിലേക്ക്", "ਉੱਪਰ ਕਰੋ", "اوپر کرو")
    }

    @Test
    fun homeAndCancel() {
        check(Home, "go home", "home screen", "होम", "હોમ")
        check(Stop, "cancel", "रद કરો".replace("रद", "રદ"), "रद्द करा", "বাতিল করো", "ரத்து", "ఆపు", "ਰੁਕੋ")
        check(HandsFreeOff, "hands-free off", "hands free band karo")
    }

    @Test
    fun numbersAreNoLongerCommands() {
        // "Show numbers" was removed: these must not tap or show anything.
        check(null, "show numbers", "number dikhao", "hide numbers", "show grid", "3", "tap 3")
    }
}
