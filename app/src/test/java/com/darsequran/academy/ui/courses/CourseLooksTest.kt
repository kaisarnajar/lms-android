package com.darsequran.academy.ui.courses

import com.darsequran.academy.data.remote.Course
import org.junit.Assert.assertEquals
import org.junit.Test

class CourseLooksTest {
    @Test fun `the first word the website looks for decides a course's picture`() {
        assertEquals(CourseKind.Tajweed, CourseKind.of("Quran & Tajweed"))
        assertEquals(CourseKind.Hifz, CourseKind.of("Hifz ul Quran"))
        assertEquals(CourseKind.Duas, CourseKind.of("Daily Adhkar"))
        assertEquals(CourseKind.Islamic, CourseKind.of("ISLAMIC STUDIES"))
        assertEquals(CourseKind.Other, CourseKind.of(""))
    }

    @Test fun `key facts say what is missing instead of leaving a gap`() {
        val facts = courseKeyFacts(Course(id = "c", title = "Nazira")).toMap()
        assertEquals("To be announced", facts["Starts"])
        assertEquals("To be announced", facts["Teacher"])
        assertEquals("All levels", facts["Level"])
        assertEquals("Free", facts["Enrollment fee"])
        assertEquals("Yes, on completion", facts["Certificate"])
    }
}
