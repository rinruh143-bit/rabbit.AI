package app.shilex.android.local

import org.junit.Assert.assertEquals
import org.junit.Test

/** Built-in Hindi navigation, as the phone's recognisers actually write it, plus English. */
class HindiNavTest {
    private fun check(expected: LocalCommand, vararg said: String) = said.forEach {
        assertEquals("\"$it\"", expected, LocalRouter.match(it))
    }

    @Test
    fun scrollDown() = check(
        LocalCommand.Scroll(down = true),
        "नीचे स्क्रीन करो", "नीचे स्क्रॉल करो", "नीचे जाओ", "नीचे करो", "neeche scroll karo", "niche jao", "scroll down",
    )

    @Test
    fun scrollUp() = check(LocalCommand.Scroll(down = false), "ऊपर जाओ", "ऊपर स्क्रॉल करो", "ऊपर करो", "upar jao", "scroll up")

    @Test
    fun back() = check(LocalCommand.Back, "वापस जाओ", "पीछे जाओ", "wapas jao", "vapas jao", "go back", "back")
}
