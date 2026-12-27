package com.echoes.music.billing

import org.junit.Assert.assertTrue
import org.junit.Test

class FossSupporterManagerTest {

    @Test
    fun `FOSS flavor unlocks all supporter cosmetics by default`() {
        val manager = FossSupporterManager()
        assertTrue(manager.isSupporter.value)
        assertTrue(manager.state.value.isSupporter)
    }
}
