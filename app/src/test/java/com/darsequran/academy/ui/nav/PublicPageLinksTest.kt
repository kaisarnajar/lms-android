package com.darsequran.academy.ui.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PublicPageLinksTest {
    @Test fun `the website's own pages open in the app`() {
        assertEquals(HrefDestination(AboutRoute), routeForHref("/about#contact", Shell.Student))
        assertEquals(HrefDestination(FaqRoute), routeForHref("/faq", Shell.Student))
        assertEquals(HrefDestination(ContactRoute), routeForHref("/contact/", Shell.Student))
        assertEquals(HrefDestination(BookstoreRoute), routeForHref("/bookstore", Shell.Student))
    }

    @Test fun `pages the app does not have stay on the website`() {
        assertNull(routeForHref("/learn", Shell.Student))
        assertNull(routeForHref("/", Shell.Student))
    }
}
