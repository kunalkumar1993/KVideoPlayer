package com.example.basicofandroid.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import java.util.UUID

/**
 * A Bluetooth Classic Server implementation that listens for incoming RFCOMM connections.
 */
class BluetoothServer(
    private val bluetoothAdapter: BluetoothAdapter?,
    private val onConnectionReceived: (BluetoothSocket) -> Unit
) {
    companion object {
        private const val TAG = "BluetoothServer"
        private const val NAME = "BasicOfAndroidServer"
        // Standard SPP (Serial Port Profile) UUID
        private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var acceptThread: AcceptThread? = null

    /**
     * Starts the listening thread for incoming connections.
     */
    fun start() {
        if (acceptThread == null) {
            acceptThread = AcceptThread()
            acceptThread?.start()
            Log.d(TAG, "Server started listening...")
        }
    }

    /**
     * Stops the listening thread and releases the server socket.
     */
    fun stop() {
        acceptThread?.cancel()
        acceptThread = null
        Log.d(TAG, "Server stopped.")
    }

    /**
     * Inner class that handles the blocking 'accept' call in a background thread.
     */
    private inner class AcceptThread : Thread() {
        private val mmServerSocket: BluetoothServerSocket? by lazy(LazyThreadSafetyMode.NONE) {
            try {
                // Requires BLUETOOTH_CONNECT permission at runtime on Android 12+
                @SuppressLint("MissingPermission")
                val socket = bluetoothAdapter?.listenUsingInsecureRfcommWithServiceRecord(NAME, MY_UUID)
                socket
            } catch (e: IOException) {
                Log.e(TAG, "Socket's listen() method failed", e)
                null
            }
        }

        override fun run() {
            var shouldLoop = true
            while (shouldLoop) {
                val socket: BluetoothSocket? = try {
                    // This is a blocking call and will only return on a successful connection or an exception
                    mmServerSocket?.accept()
                } catch (e: IOException) {
                    Log.e(TAG, "Socket's accept() method failed", e)
                    shouldLoop = false
                    null
                }

                socket?.let {
                    // Connection accepted. Pass the socket back to the listener.
                    onConnectionReceived(it)
                    
                    // In many server implementations, we close the server socket after one connection 
                    // if we only want one peer. If you want to support multiple peers, keep the loop.
                    // mmServerSocket?.close()
                    // shouldLoop = false
                }
            }
        }

        // Closes the connect socket and causes the thread to finish.
        fun cancel() {
            try {
                mmServerSocket?.close()
            } catch (e: IOException) {
                Log.e(TAG, "Could not close the connect socket", e)
            }
        }
    }
}
