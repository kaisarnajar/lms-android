package com.darsequran.academy.ui.manage.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CouponCodeTest {
    @Test fun `a suggested code keeps its prefix and avoids look-alike characters`() {
        repeat(200) {
            val code = suggestCouponCode("SPC-")
            assertEquals(10, code.length)
            assertTrue(code.startsWith("SPC-") && code.drop(4).all { it in COUPON_CODE_ALPHABET })
        }
        assertTrue("01IO".none { it in COUPON_CODE_ALPHABET })
    }

    @Test fun `both fees says a second code is made`() {
        assertTrue(specialCouponCovers("BOTH").contains("-C"))
        assertEquals("Covers one course-fee payment.", specialCouponCovers("COURSE"))
        assertEquals("Covers the enrollment fee.", specialCouponCovers("ENROLLMENT"))
    }
}
