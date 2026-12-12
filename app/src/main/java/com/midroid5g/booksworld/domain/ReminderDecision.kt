package com.midroid5g.booksworld.domain

/** What the daily reminder should do when its time arrives. */
sealed interface ReminderDecision {

    /** Stay silent: the reminder is off, or today's goal is already met. */
    data object Skip : ReminderDecision

    /** Notify, showing how many pages are left and the current book if any. */
    data class Notify(
        val remainingPages: Int,
        val currentBookTitle: String?,
    ) : ReminderDecision
}

object ReminderDecider {

    fun decide(
        reminderEnabled: Boolean,
        targetPages: Int,
        pagesReadToday: Int,
        currentBookTitle: String?,
    ): ReminderDecision {
        if (!reminderEnabled) return ReminderDecision.Skip
        val remaining = targetPages - pagesReadToday.coerceAtLeast(0)
        if (remaining <= 0) return ReminderDecision.Skip
        return ReminderDecision.Notify(
            remainingPages = remaining,
            currentBookTitle = currentBookTitle?.takeIf { it.isNotBlank() },
        )
    }
}
