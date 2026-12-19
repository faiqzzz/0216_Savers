package com.savers.app.viewmodel

import com.savers.app.data.repository.AuthUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardUserSyncTest {

    private val baseUser = AuthUser(
        id = "11111111-1111-4111-8111-111111110001",
        name = "Ridho",
        email = "ridho@example.com",
        role = "STANDARD",
    )

    @Test
    fun identicalUserDoesNotTriggerRefreshLoop() {
        val state = DashboardUiState(user = baseUser)
        val (next, shouldRefresh) = state.applySyncedUser(baseUser.copy())
        assertFalse(shouldRefresh)
        assertEquals(baseUser, next.user)
    }

    @Test
    fun roleChangeToProAndBackToStandardUpdatesStateAndRequestsRefresh() {
        val initial = DashboardUiState(user = baseUser)

        val proUser = baseUser.copy(role = "PRO")
        val (proState, refreshToPro) = initial.applySyncedUser(proUser)
        assertTrue(refreshToPro)
        assertEquals("PRO", proState.user.role)

        val standardAgain = proUser.copy(role = "STANDARD")
        val (stdState, refreshToStd) = proState.applySyncedUser(standardAgain)
        assertTrue(refreshToStd)
        assertEquals("STANDARD", stdState.user.role)
    }

    @Test
    fun nameChangeUpdatesDashboardUserAndRequestsRefresh() {
        val initial = DashboardUiState(user = baseUser)
        val renamed = baseUser.copy(name = "Ridho Faiq")
        val (next, shouldRefresh) = initial.applySyncedUser(renamed)
        assertTrue(shouldRefresh)
        assertEquals("Ridho Faiq", next.user.name)
    }
}
