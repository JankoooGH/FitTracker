package pl.twojanazwa.fittracker

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.twojanazwa.fittracker.util.userInitials

class UserUtilsTest {

    @Test
    fun userInitials_validNameWithMultipleWords_returnsFirstAndLastLetters() {
        assertEquals("JK", userInitials("Jan Kowalski", ""))
        assertEquals("AN", userInitials("  anna   maria  nowak ", ""))
    }

    @Test
    fun userInitials_singleWordName_returnsSingleLetter() {
        assertEquals("J", userInitials("jan", ""))
    }

    @Test
    fun userInitials_emptyNameWithEmail_returnsEmailLocalPartInitials() {
        assertEquals("TU", userInitials("", "test.user@example.com"))
        assertEquals("J", userInitials("", "jan@x.pl"))
    }

    @Test
    fun userInitials_emptyNameAndEmail_returnsQuestionMark() {
        assertEquals("?", userInitials("", ""))
    }
}
