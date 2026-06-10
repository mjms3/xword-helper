package com.example.xwordhelper.manifest

import android.content.pm.PackageManager
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ManifestPermissionsTest {
    @Test
    fun appDoesNotDeclareInternetPermission() {
        val pm = RuntimeEnvironment.getApplication().packageManager
        val info =
            pm.getPackageInfo(
                "com.example.xwordhelper",
                PackageManager.GET_PERMISSIONS,
            )
        val permissions = info.requestedPermissions?.toList() ?: emptyList()
        assertFalse(
            "INTERNET permission must not be declared",
            permissions.contains("android.permission.INTERNET"),
        )
    }
}
