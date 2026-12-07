package com.territory.feature.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FleetCloudTest {
    private val cloud = FleetCloud(maxDots = 30)

    @Test
    fun `at most 30 dots`() {
        assertEquals(5, cloud.dotCount(5))
        assertEquals(30, cloud.dotCount(500))
    }

    @Test
    fun `layout is stable per fleet id and stays inside the cloud`() {
        val again = FleetCloud(maxDots = 30)
        (0 until 100).forEach { id ->
            (0 until 30).forEach { dot ->
                assertEquals(cloud.along(id, dot), again.along(id, dot), 0f)
                assertEquals(cloud.across(id, dot), again.across(id, dot), 0f)
                assertTrue(cloud.across(id, dot) in -1f..1f)
                assertTrue(cloud.along(id, dot) in -1.3f..1.3f)
            }
        }
    }
}
