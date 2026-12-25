package de.jendit.smartmirror.ui.composables

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class SmartMirrorSafeInsetsTest {

    @Test
    fun squareMonitorWithoutCutoutOrRoundedCorners_keepsExactMinimumPadding() {
        val insets = computeSafeEdgeInsetsPx(minPaddingPx = 10)
        assertEquals(SafeEdgeInsetsPx(left = 10, top = 10, right = 10, bottom = 10), insets)
    }

    @Test
    fun roundedCorners_addsGeometricClearancePlusMinimumMargin() {
        val radius = 120
        val minPadding = 15
        val insets = computeSafeEdgeInsetsPx(
            minPaddingPx = minPadding,
            topLeftRadiusPx = radius,
            topRightRadiusPx = radius,
            bottomLeftRadiusPx = radius,
            bottomRightRadiusPx = radius
        )

        // With equal radius on all 4 corners, inset is ceil(120 * (1 - 1/sqrt(2))) + 15 = 36 + 15 = 51
        assertEquals(SafeEdgeInsetsPx(left = 51, top = 51, right = 51, bottom = 51), insets)

        // Verify the padded rectangle corner sits well inside the quarter-circle bezel curve
        val dx = radius - (insets.left - minPadding)
        val dy = radius - (insets.top - minPadding)
        val distanceFromCornerCenter = sqrt((dx * dx + dy * dy).toDouble())
        assertTrue(
            "Expected corner clearance point to sit inside rounded corner radius ($distanceFromCornerCenter <= $radius)",
            distanceFromCornerCenter <= radius.toDouble()
        )
    }

    @Test
    fun displayCutoutExceedingCornerRadius_takesPrecedenceOnAffectedEdge() {
        val insets = computeSafeEdgeInsetsPx(
            minPaddingPx = 10,
            cutoutLeftPx = 110,
            topLeftRadiusPx = 100,
            topRightRadiusPx = 100,
            bottomLeftRadiusPx = 100,
            bottomRightRadiusPx = 100
        )

        // Left edge uses cutout (110 + 10 = 120); other edges use corner clearance (ceil(29.29) + 10 = 40)
        assertEquals(120, insets.left)
        assertEquals(40, insets.top)
        assertEquals(40, insets.right)
        assertEquals(40, insets.bottom)
    }

    @Test
    fun asymmetricCornerRadiiAndNegativeInputs_clampSafely() {
        val insets = computeSafeEdgeInsetsPx(
            minPaddingPx = 5,
            cutoutTopPx = -10,
            topLeftRadiusPx = 100,
            topRightRadiusPx = 0,
            bottomLeftRadiusPx = 0,
            bottomRightRadiusPx = 0
        )

        assertEquals(35, insets.left)
        assertEquals(35, insets.top)
        assertEquals(5, insets.right)
        assertEquals(5, insets.bottom)
    }

    @Test
    fun perEdgeCustomPadding_combinesCleanlyWithCutoutAndRoundedCorners() {
        val insets = computeSafeEdgeInsetsPx(
            minPaddingPx = 0,
            cutoutTopPx = 60,
            topLeftRadiusPx = 100,
            topRightRadiusPx = 100,
            bottomLeftRadiusPx = 100,
            bottomRightRadiusPx = 100,
            minPaddingLeftPx = 10,
            minPaddingTopPx = 20,
            minPaddingRightPx = 30,
            minPaddingBottomPx = 40
        )

        // Corner clearance = ceil(100 * (1 - 1/sqrt(2))) = 30
        assertEquals(40, insets.left)   // 30 + 10
        assertEquals(80, insets.top)    // max(60, 30) + 20
        assertEquals(60, insets.right)  // 30 + 30
        assertEquals(70, insets.bottom) // 30 + 40
    }
}
