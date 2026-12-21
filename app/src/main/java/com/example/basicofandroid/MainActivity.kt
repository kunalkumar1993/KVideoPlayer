package com.example.basicofandroid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.basicofandroid.ui.theme.BasicOfAndroidTheme
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.basicofandroid.viewModel.HlsPlaylistViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContentProviderCompat
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Lifecycling
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.material3.Player
import androidx.media3.ui.compose.state.rememberPlayPauseButtonState
import com.example.basicofandroid.ui.components.VideoRenderSurface
import com.example.basicofandroid.webrtc.WebRtcClient
import com.example.basicofandroid.bluetooth.BluetoothServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import okhttp3.internal.concurrent.formatDuration
import org.webrtc.*
import java.util.Locale
import kotlin.jvm.java
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {

  /*  private var bluetoothServer: BluetoothServer? = null
    private var serverStatus by mutableStateOf("Server Stopped")

    private var webRtcClient: WebRtcClient? = null
    private var localRenderer: SurfaceViewRenderer? = null
    private var remoteRenderer: SurfaceViewRenderer? = null

    private val peerConnectionObserver = object : PeerConnection.Observer {
        override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
        override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {}
        override fun onIceConnectionReceivingChange(receiving: Boolean) {}
        override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
        override fun onIceCandidate(candidate: IceCandidate?) {
            Log.d("WebRTC", "New ICE candidate: $candidate")
        }
        override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
        override fun onAddStream(stream: MediaStream?) {
            Log.d("WebRTC", "Stream added")
            stream?.videoTracks?.firstOrNull()?.addSink(remoteRenderer)
        }
        override fun onRemoveStream(stream: MediaStream?) {}
        override fun onDataChannel(channel: DataChannel?) {}
        override fun onRenegotiationNeeded() {}
        override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    private val bluetoothLeScanner by lazy {
        bluetoothAdapter?.bluetoothLeScanner
    }

    private var bluetoothGatt: BluetoothGatt? = null

    private var isScanning by mutableStateOf(false)
    private val discoveredDevices = mutableStateListOf<BluetoothDevice>()
    private var connectionStatus by mutableStateOf("Disconnected")

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            // Ensure we don't add duplicates to the list
            if (discoveredDevices.none { it.address == device.address }) {
                discoveredDevices.add(device)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("BLE", "Scan failed with error: $errorCode")
            isScanning = false
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            connectionStatus = when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.d("BLE", "Connected")
                    gatt.discoverServices()
                    "Connected"
                }
                BluetoothProfile.STATE_CONNECTING -> "Connecting"
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.d("BLE", "Disconnected")
                    "Disconnected"
                }
                else -> "Disconnected"
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLE", "Services discovered")
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(device: BluetoothDevice) {
        connectionStatus = "Connecting"
        bluetoothGatt?.close()
        // FIX: Use 'this' instead of 'context'
        bluetoothGatt = device.connectGatt(this, false, gattCallback)
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            startScan()
        } else {
            Log.e("BLE", "Permissions not granted")
        }
    }

    @SuppressLint("MissingPermission")
    private fun startScan() {
        if (!hasPermissions()) {
            requestPermissions()
            return
        }
        if (webRtcClient == null) {
            webRtcClient = WebRtcClient(this, peerConnectionObserver)
        }
        
        // Start Bluetooth Classic Server when scanning or interacting
        if (bluetoothServer == null) {
            bluetoothServer = BluetoothServer(bluetoothAdapter) { socket ->
                val deviceName = socket.remoteDevice.name ?: "Unknown Device"
                Log.d("BluetoothServer", "Connected to $deviceName")
                serverStatus = "Connected to $deviceName"
            }
            bluetoothServer?.start()
            serverStatus = "Server Listening..."
        }

        discoveredDevices.clear()
        isScanning = true
        bluetoothLeScanner?.startScan(scanCallback)
    }

    @SuppressLint("MissingPermission")
    private fun stopScan() {
        isScanning = false
        bluetoothLeScanner?.stopScan(scanCallback)
    }

    private fun hasPermissions(): Boolean {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        return permissions.all {
            ActivityCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        requestPermissionLauncher.launch(permissions.toTypedArray())
    }

    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        // Ensure BluetoothGatt is closed in onDestroy
        bluetoothGatt?.close()
        bluetoothGatt = null
        if (isScanning) {
            bluetoothLeScanner?.stopScan(scanCallback)
        }
        webRtcClient?.close()
        bluetoothServer?.stop()
    }
*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BasicOfAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        HlsPlaylistScreen()
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun HlsPlaylistScreen(
    context: Context = LocalContext.current,
    viewModel: HlsPlaylistViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        HlsPlaylistViewModel(context)
    }
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            PlayerSurface(
                player = viewModel.player,
                modifier = Modifier.fillMaxSize()
            )

            if (uiState.isBuffering) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }

            uiState.errorMessage?.let { error ->
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = error, color = Color.Red, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.retry() }) {
                        Text("Retry")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val duration = uiState.durationMs
                val position = uiState.positionMs
                val fraction = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

                Slider(
                    value = fraction,
                    onValueChange = { value ->
                        if (duration > 0L) {
                            viewModel.seekTo((value * duration).toLong())
                        }
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.togglePlayPause() }) {
                            Text(
                                text = if (uiState.isPlaying) "❚❚" else "▶",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        IconButton(onClick = { viewModel.seekTo((position - 10_000L).coerceAtLeast(0L)) }) {
                            Text("-10s", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                        IconButton(onClick = { viewModel.seekTo((position + 10_000L).coerceAtMost(duration)) }) {
                            Text("+10s", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    IconButton(onClick = { viewModel.setFullscreen(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Enter fullscreen",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "${formateDuration(position)} / ${formateDuration(duration)}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "HLS Playlist",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        /*LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(uiState.videos) { index, video ->
                val isSelected = index == uiState.selectedIndex
                androidx.compose.material3.Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectVideo(index) },
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = video.url,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }*/
    }

    if (uiState.isFullscreen) {
        Dialog(
            onDismissRequest = { viewModel.setFullscreen(false) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            FullScreenSystemUI(isFullScreen = true)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                PlayerSurface(
                    player = viewModel.player,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { viewModel.setFullscreen(false) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = "Exit fullscreen",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

private fun formateDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
@Composable
fun FullScreenSystemUI(isFullScreen:Boolean){
    val context = LocalContext.current
    val activity = context.findActivity() ?: return
    DisposableEffect(isFullScreen,activity) {
    val window = activity.window
        val controller = WindowInsetsControllerCompat(window,window.decorView)
        val previousOrientation = activity.requestedOrientation
        if(isFullScreen){
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = previousOrientation
        }
    }

}

fun Context.findActivity(): android.app.Activity? {
    var context = this
    while (context is android.content.ContextWrapper) {
        if (context is android.app.Activity) return context
        context = context.baseContext
    }
    return null
}
@SuppressLint("MissingPermission")
@Composable
fun BLEScannerScreen(
    isScanning: Boolean,
    discoveredDevices: List<BluetoothDevice>,
    connectionStatus: String,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onDeviceClick: (BluetoothDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope ()
    val context = LocalContext.current
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "Status: $connectionStatus", style = MaterialTheme.typography.titleLarge)
        
        Button(
            onClick = { if (isScanning) onStopScan() else onStartScan()
                scope.launch { getResult()/*checkCoroutineLaunch(context)*/ }
            },
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(if (isScanning) "Stop Scan" else "Start Scan")
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(discoveredDevices) { device ->
                DeviceItem(device = device, onClick = { onDeviceClick(device) })
                HorizontalDivider()
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun DeviceItem(device: BluetoothDevice, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(text = device.name ?: "Unknown Device", style = MaterialTheme.typography.bodyLarge)
        Text(text = device.address, style = MaterialTheme.typography.bodySmall)
    }
}

suspend fun checkCoroutineLaunch(context: Context) {
    coroutineScope {
        val job = launch(Dispatchers.IO) {
            delay(3000L)
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                Toast.makeText(context, "Message after delay", Toast.LENGTH_LONG).show()
            }
        }
        job.join()
        Toast.makeText(context, "After join", Toast.LENGTH_LONG).show()
    }
}
suspend fun fetchUser():String{
    delay(1000L)
    return "kunal kumar"
}
suspend fun fetchUserOrder():List<String>{
delay(1200L)
    return listOf("Order1, Order2, Order3")
}
suspend fun getResult() = coroutineScope{

    val deferedFetchUser = async{ fetchUser()}
    val deferredOrder = async { fetchUserOrder() }
    val resultUser = deferedFetchUser.await()
    val resultOrder =deferredOrder.await()
    Log.e("MainActivity::: ","user :: ${resultUser} resultOrder:: ${resultOrder}")
}
