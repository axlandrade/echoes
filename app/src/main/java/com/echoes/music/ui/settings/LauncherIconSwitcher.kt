package com.echoes.music.ui.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.echoes.music.domain.model.AppIconVariant

object LauncherIconSwitcher {

    fun applyIconVariant(context: Context, selectedVariant: AppIconVariant) {
        val packageManager = context.packageManager
        val packageName = context.packageName

        for (variant in AppIconVariant.entries) {
            val componentName = ComponentName(packageName, variant.aliasClassName)
            val desiredState = if (variant == selectedVariant) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }

            runCatching {
                if (packageManager.getComponentEnabledSetting(componentName) != desiredState) {
                    packageManager.setComponentEnabledSetting(
                        componentName,
                        desiredState,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        }
    }
}
