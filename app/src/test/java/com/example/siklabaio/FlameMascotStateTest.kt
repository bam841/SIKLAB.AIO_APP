package com.example.siklabaio

import com.example.siklabaio.ui.FlameMascotView
import com.example.siklabaio.ui.FlameMascotView.MascotState
import org.junit.Assert.assertEquals
import org.junit.Test

class FlameMascotStateTest {

    @Test
    fun calculateLookX_mapsEmptyToLeftEdge() {
        assertEquals(-1f, FlameMascotView.calculateLookX(0, 24), 0.0001f)
    }

    @Test
    fun calculateLookX_mapsMidpointToCenter() {
        assertEquals(0f, FlameMascotView.calculateLookX(12, 24), 0.0001f)
    }

    @Test
    fun calculateLookX_mapsMaxAndAboveToRightEdge() {
        assertEquals(1f, FlameMascotView.calculateLookX(24, 24), 0.0001f)
        assertEquals(1f, FlameMascotView.calculateLookX(60, 24), 0.0001f)
    }

    @Test
    fun calculateLookX_clampsNegativeAndZeroMaxSafely() {
        assertEquals(-1f, FlameMascotView.calculateLookX(-5, 24), 0.0001f)
        assertEquals(0f, FlameMascotView.calculateLookX(5, 0), 0.0001f)
    }

    @Test
    fun resolveFocusState_handlesAllFormFocusAndVisibilityCombinations() {
        assertEquals(
            MascotState.IDLE,
            FlameMascotView.resolveFocusState(
                isUsernameFocused = false,
                isPasswordFocused = false,
                isPasswordVisible = false
            )
        )
        assertEquals(
            MascotState.TRACKING,
            FlameMascotView.resolveFocusState(
                isUsernameFocused = true,
                isPasswordFocused = false,
                isPasswordVisible = false
            )
        )
        assertEquals(
            MascotState.PASSWORD_HIDDEN,
            FlameMascotView.resolveFocusState(
                isUsernameFocused = false,
                isPasswordFocused = true,
                isPasswordVisible = false
            )
        )
        assertEquals(
            MascotState.PASSWORD_PEEK,
            FlameMascotView.resolveFocusState(
                isUsernameFocused = false,
                isPasswordFocused = true,
                isPasswordVisible = true
            )
        )
    }
}
