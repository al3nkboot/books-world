package com.midroid5g.booksworld.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderDeciderTest {

    @Test
    fun goalAlreadyMetStaysSilent() {
        assertEquals(
            ReminderDecision.Skip,
            ReminderDecider.decide(true, 20, 20, "كتاب"),
        )
        assertEquals(
            ReminderDecision.Skip,
            ReminderDecider.decide(true, 20, 35, "كتاب"),
        )
    }

    @Test
    fun disabledReminderStaysSilent() {
        assertEquals(
            ReminderDecision.Skip,
            ReminderDecider.decide(false, 20, 0, "كتاب"),
        )
    }

    @Test
    fun partialReadingShowsActualRemainingAndBook() {
        assertEquals(
            ReminderDecision.Notify(remainingPages = 13, currentBookTitle = "كتاب"),
            ReminderDecider.decide(true, 20, 7, "كتاب"),
        )
    }

    @Test
    fun noBookInProgressShowsRemainingOnly() {
        assertEquals(
            ReminderDecision.Notify(remainingPages = 20, currentBookTitle = null),
            ReminderDecider.decide(true, 20, 0, null),
        )
        assertEquals(
            ReminderDecision.Notify(remainingPages = 20, currentBookTitle = null),
            ReminderDecider.decide(true, 20, 0, "  "),
        )
    }
}
