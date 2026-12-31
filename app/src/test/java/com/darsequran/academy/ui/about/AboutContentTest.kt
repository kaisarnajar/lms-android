package com.darsequran.academy.ui.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutContentTest {
    @Test
    fun everyCommitteeMemberHasAPhotoOrInitials() {
        assertEquals(7, COMMITTEE.size)
        assertTrue(COMMITTEE.all { it.image != null || it.initials.length == 2 })
        assertEquals(
            listOf("/team/rayees-ah-magray.jpg", "/team/mufti-shakeel-ah-qasmi.jpg"),
            COMMITTEE.mapNotNull { it.image },
        )
    }

    @Test
    fun leadersHaveTheWebsitesTitles() {
        assertEquals(listOf("Founder & Executive Director", "Chief Technology Officer"), LEADERSHIP.map { it.role })
    }
}
