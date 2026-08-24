package com.wavegotchi.app.scan

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class WifiScanner(
    private val context: Context,
) {

    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasRequiredPermissions(): Boolean {
        val hasLocation = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasNearbyWifi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.NEARBY_WIFI_DEVICES,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return hasLocation && hasNearbyWifi
    }

    fun isWifiEnabled(): Boolean = wifiManager.isWifiEnabled

    fun isLocationEnabled(): Boolean = locationManager.isLocationEnabled

    suspend fun scanOnce(): List<String> {
        if (!hasRequiredPermissions()) {
            throw SecurityException("Missing Wi-Fi scan permissions.")
        }
        if (!isLocationEnabled()) {
            throw IllegalStateException("Location services are disabled.")
        }
        if (!isWifiEnabled()) {
            throw IllegalStateException("Wi-Fi is turned off.")
        }

        return suspendCancellableCoroutine { continuation ->
            var receiver: BroadcastReceiver? = null

            fun unregisterReceiver() {
                receiver?.let {
                    runCatching {
                        appContext.unregisterReceiver(it)
                    }
                }
                receiver = null
            }

            receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    unregisterReceiver()
                    val results = runCatching {
                        wifiManager.scanResults
                            .orEmpty()
                            .mapNotNull { it.SSID?.trim() }
                            .filter { it.isNotBlank() && it != "<unknown ssid>" }
                            .distinct()
                    }

                    results
                        .onSuccess(continuation::resume)
                        .onFailure(continuation::resumeWithException)
                }
            }

            ContextCompat.registerReceiver(
                appContext,
                receiver,
                IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )

            val didStart = wifiManager.startScan()
            if (!didStart) {
                unregisterReceiver()
                continuation.resumeWithException(
                    IllegalStateException("Wi-Fi scan could not be started."),
                )
            }

            continuation.invokeOnCancellation {
                unregisterReceiver()
            }
        }
    }
}
