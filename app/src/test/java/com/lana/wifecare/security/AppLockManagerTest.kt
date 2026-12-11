package com.lana.wifecare.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockManagerTest {
    @Test
    fun disabledAppLock_neverLocks() {
        assertFalse(AppLockManager.shouldLock(false, 0L, 100_000L, 0))
    }

    @Test
    fun coldStart_locksWhenEnabled() {
        assertTrue(AppLockManager.shouldLock(true, 0L, 100_000L, 30))
    }

    @Test
    fun timeoutNotElapsed_doesNotLock() {
        assertFalse(AppLockManager.shouldLock(true, 1_000L, 30_000L, 30))
    }

    @Test
    fun timeoutElapsed_locks() {
        assertTrue(AppLockManager.shouldLock(true, 1_000L, 31_000L, 30))
    }
}
