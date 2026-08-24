package com.wavegotchi.app.scan

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

data class PermissionState(
    val hasRuntimeAccess: Boolean,
) {
    companion object {
        fun from(context: Context, permissions: Array<String>): PermissionState {
            val granted = permissions.all { permission ->
                ContextCompat.checkSelfPermission(
                    context,
                    permission,
                ) == PackageManager.PERMISSION_GRANTED
            }
            return PermissionState(hasRuntimeAccess = granted)
        }
    }
}
