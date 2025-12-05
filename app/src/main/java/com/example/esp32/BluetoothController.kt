package com.example.esp32

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.IOException
import java.util.UUID

class BluetoothController {

    private val adapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null

    // UUID serie estándar (SPP)
    private val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun getPairedDevices(): Set<BluetoothDevice>? {
        return adapter?.bondedDevices
    }

    fun connect(device: BluetoothDevice): Boolean {
        return try {
            socket = device.createRfcommSocketToServiceRecord(uuid)
            socket?.connect()
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun send(message: String) {
        socket?.outputStream?.write(message.toByteArray())
    }

    fun disconnect() {
        socket?.close()
    }
}