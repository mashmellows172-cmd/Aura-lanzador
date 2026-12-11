package com.laura.launcher.core.data.battery

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class BtDeviceBattery(
    val name: String,
    val batteryPct: Int,
    val kind: String, // "WATCH", "BUDS", or "BT"
)

data class BatteryFleetState(
    val phonePct: Int = 84,
    val isCharging: Boolean = false,
    val devices: List<BtDeviceBattery> = emptyList(),
)

/**
 * Monitors local phone battery telemetry and connected Bluetooth peripheral battery levels.
 */
@Singleton
class DeviceBatteryMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val _state = MutableStateFlow(BatteryFleetState())
    val state: StateFlow<BatteryFleetState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val phonePct = runCatching {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }.getOrNull()?.takeIf { it in 0..100 } ?: _state.value.phonePct

        val isCharging = runCatching {
            batteryManager?.isCharging
        }.getOrNull() ?: false

        val devices = readBluetoothBatteries()

        _state.value = BatteryFleetState(
            phonePct = phonePct,
            isCharging = isCharging,
            devices = devices,
        )
    }

    @SuppressLint("MissingPermission")
    private fun readBluetoothBatteries(): List<BtDeviceBattery> {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT,
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return emptyList()

        return runCatching {
            val bluetoothManager =
                context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                    ?: return emptyList()
            val bonded = bluetoothManager.adapter?.bondedDevices.orEmpty()
            val getBatteryLevel = BluetoothDevice::class.java.getMethod("getBatteryLevel")

            bonded.mapNotNull { device ->
                val level = runCatching {
                    getBatteryLevel.invoke(device) as? Int
                }.getOrNull() ?: return@mapNotNull null

                if (level !in 0..100) return@mapNotNull null

                val name = runCatching { device.name }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "BT Device"

                BtDeviceBattery(
                    name = name,
                    batteryPct = level,
                    kind = classifyDevice(device, name),
                )
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun classifyDevice(device: BluetoothDevice, name: String): String {
        val lower = name.lowercase()
        return when {
            "watch" in lower || "band" in lower -> "WATCH"
            "buds" in lower || "ear" in lower || "pods" in lower -> "BUDS"
            else -> when (runCatching { device.bluetoothClass?.majorDeviceClass }.getOrNull()) {
                BluetoothClass.Device.Major.WEARABLE -> "WATCH"
                BluetoothClass.Device.Major.AUDIO_VIDEO -> "BUDS"
                else -> "BT"
            }
        }
    }
}
