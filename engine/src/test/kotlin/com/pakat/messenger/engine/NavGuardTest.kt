package com.pakat.messenger.engine

import com.pakat.messenger.engine.NavGuard.DrawerTap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavGuardTest {
    @Test fun backFromSettledChatPops() {
        assertTrue(NavGuard.canPop(isResumed = true, isCurrentEntry = true, hasPreviousEntry = true))
    }

    /** باگ ۲.۷.۳: لمس دوم روی دکمه‌ی بازگشتِ گفتگویی که در حال محو شدن است نباید صفحه‌ی اصلی را بیرون بیندازد. */
    @Test fun secondTapOnExitingChatBackIsIgnored() {
        // گفتگو پس از pop اول دیگر entry فعلی نیست و RESUMED هم نیست
        assertFalse(NavGuard.canPop(isResumed = false, isCurrentEntry = false, hasPreviousEntry = true))
        assertFalse(NavGuard.canPop(isResumed = true, isCurrentEntry = false, hasPreviousEntry = true))
    }

    @Test fun homeIsNeverPopped() {
        assertFalse(NavGuard.canPop(isResumed = true, isCurrentEntry = true, hasPreviousEntry = false))
    }

    @Test fun navigationOnlyFromSettledCurrentEntry() {
        assertTrue(NavGuard.canNavigate(isResumed = true, isCurrentEntry = true))
        assertFalse(NavGuard.canNavigate(isResumed = false, isCurrentEntry = true))
        assertFalse(NavGuard.canNavigate(isResumed = true, isCurrentEntry = false))
    }

    @Test fun drawerTapWhileHomeStillEnteringIsDeferred() {
        assertEquals(DrawerTap.DEFER, NavGuard.drawerTap(isResumed = false, isCurrentEntry = true))
        assertEquals(DrawerTap.OPEN, NavGuard.drawerTap(isResumed = true, isCurrentEntry = true))
        assertEquals(DrawerTap.IGNORE, NavGuard.drawerTap(isResumed = false, isCurrentEntry = false))
        assertEquals(DrawerTap.IGNORE, NavGuard.drawerTap(isResumed = true, isCurrentEntry = false))
    }

    @Test fun emptyBackStackRecoversHome() {
        assertTrue(NavGuard.needsHomeRecovery(graphReady = true, visibleEntryCount = 0))
        assertFalse(NavGuard.needsHomeRecovery(graphReady = true, visibleEntryCount = 1))
        assertFalse(NavGuard.needsHomeRecovery(graphReady = false, visibleEntryCount = 0))
    }
}
