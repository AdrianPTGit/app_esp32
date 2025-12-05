package com.example.esp32

import android.bluetooth.BluetoothDevice
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.esp32.ui.theme.ESP32Theme


import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

class MainActivity : ComponentActivity() {

    private val bt = BluetoothController()

    // Lista de permisos necesarios (Android 12+)
    private val permissions = arrayOf(
        android.Manifest.permission.BLUETOOTH_CONNECT,
        android.Manifest.permission.BLUETOOTH_SCAN,
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION
    )

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            // Puedes manejar el resultado aquí si quieres
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pedir permisos
        requestPermissionLauncher.launch(permissions)

        setContent {
            ESP32Theme {
                BluetoothScreen(bt)
            }
        }
    }
}

@Composable
fun BluetoothScreen(bt: BluetoothController) {
    var pairedDevices by remember { mutableStateOf(setOf<BluetoothDevice>()) }
    var connected by remember { mutableStateOf(false) }

    // Cargar dispositivos emparejados
    LaunchedEffect(Unit) {
        pairedDevices = bt.getPairedDevices() ?: emptySet()
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Dispositivos Bluetooth emparejados", fontSize = 20.sp)

        pairedDevices.forEach { device ->
            Button(
                onClick = {
                    val ok = bt.connect(device)
                    connected = ok
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(device.name ?: "Sin nombre")
            }
        }

        if (connected) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Conectado al ESP32", fontSize = 20.sp)

            Row {
                Button(
                    onClick = { bt.send("1") },
                    modifier = Modifier.weight(1f)
                ) { Text("ENCENDER") }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = { bt.send("0") },
                    modifier = Modifier.weight(1f)
                ) { Text("APAGAR") }
            }
        }
    }
    fun Context.getDeviceNameSafe(device: BluetoothDevice): String {
        return if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            device.name ?: "Sin nombre"
        } else {
            "Sin permiso"
        }
    }
}
