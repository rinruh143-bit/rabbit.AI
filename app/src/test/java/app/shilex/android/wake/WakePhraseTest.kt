package app.shilex.android.wake

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakePhraseTest {
    @Test
    fun onlyTheNameIsNotARequest() {
        assertTrue(WakePhrase.onlyThePhrase("hey Jarvis"))
        assertTrue(WakePhrase.onlyThePhrase("hey Shilex"))
        assertTrue(WakePhrase.onlyThePhrase("hey shy lex"))
        assertTrue(WakePhrase.onlyThePhrase("शिलेक्स"))
        assertFalse(WakePhrase.onlyThePhrase("Shilex go back"))
        assertFalse(WakePhrase.onlyThePhrase("Jarvis go back"))
    }
}
