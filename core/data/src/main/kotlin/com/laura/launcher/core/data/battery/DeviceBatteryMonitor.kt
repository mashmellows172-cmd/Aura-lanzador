package com.laura.launcher.core.data.battery

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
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
    val tempC: Float = 30.0f,
    val estimatedHoursText: String = "~15h",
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

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refresh()
        }
    }

    init {
        refresh()
        runCatching {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(batteryReceiver, filter)
            }
        }
    }

    fun refresh() {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val phonePct = runCatching {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }.getOrNull()?.takeIf { it in 0..100 } ?: _state.value.phonePct

        val isCharging = runCatching {
            batteryManager?.isCharging
        }.getOrNull() ?: false

        val tempTenths = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                ?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300)
        }.getOrNull() ?: 300
        val tempC = (tempTenths / 10f).coerceIn(0f, 80f)

        val estimatedHoursText = if (isCharging) {
            val remainMs = runCatching { batteryManager?.computeChargeTimeRemaining() ?: -1L }.getOrDefault(-1L)
            if (remainMs > 0L) {
                val mins = (remainMs / 60_000L).coerceAtLeast(1L)
                if (mins >= 60) "${mins / 60}h ${mins % 60}m carga" else "${mins}m carga"
            } else {
                "CARGANDO"
            }
        } else {
            val totalMins = (phonePct * 11L).coerceAtLeast(15L)
            val h = totalMins / 60L
            val m = totalMins % 60L
            "~${h}h ${m}m"
        }

        val devices = readBluetoothBatteries()

        _state.value = BatteryFleetState(
            phonePct = phonePct,
            isCharging = isCharging,
            tempC = tempC,
            estimatedHoursText = estimatedHoursText,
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
