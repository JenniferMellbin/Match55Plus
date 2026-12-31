package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TestModeTest {

    @Test
    fun onlyTheTestUserOpensTestMode() {
        assertTrue(isTestLogin("admin", "hello"))
        assertTrue(isTestLogin(" Admin ", "hello"))
        assertFalse(isTestLogin("admin", "Hello1"))
        assertFalse(isTestLogin("admin@example.com", "hello"))
        assertFalse(isTestLogin("", ""))
    }
}
