package com.echoes.music.ui.permissions

import android.Manifest
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPermissionHelperTest {

    @Test
    fun `requiredPermission selects READ_MEDIA_AUDIO on Android 13 and newer`() {
        assertEquals(
            Manifest.permission.READ_MEDIA_AUDIO,
            AudioPermissionHelper.requiredPermission(Build.VERSION_CODES.TIRAMISU)
        )
        assertEquals(
            Manifest.permission.READ_MEDIA_AUDIO,
            AudioPermissionHelper.requiredPermission(35)
        )
    }

    @Test
    fun `requiredPermission selects READ_EXTERNAL_STORAGE on Android 12L and older`() {
        assertEquals(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            AudioPermissionHelper.requiredPermission(Build.VERSION_CODES.S_V2)
        )
        assertEquals(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            AudioPermissionHelper.requiredPermission(Build.VERSION_CODES.O)
        )
    }
}
