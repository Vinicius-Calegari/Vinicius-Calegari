package com.calegari.carrinhorc

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID
import kotlin.math.roundToInt

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D30)
private val Accent = Color(0xFF36D6C3)
private val SppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

class MainActivity : ComponentActivity() {
    private var socket: BluetoothSocket? = null
    private var output: OutputStream? = null
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 31 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)

        setContent { ControllerApp(
            isConnected = { socket?.isConnected == true },
            connect = { address -> connectDevice(address) },
            send = { command -> sendCommand(command) },
            disconnect = { closeConnection() }
        ) }
    }

    private fun connectDevice(address: String): Boolean {
        return try {
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: return false
            val device = adapter.getRemoteDevice(address)
            val newSocket = device.createRfcommSocketToServiceRecord(SppUuid)
            newSocket.connect()
            socket = newSocket
            output = newSocket.outputStream
            true
        } catch (_: Exception) {
            closeConnection()
            false
        }
    }

    @Synchronized private fun sendCommand(command: String) {
        try { output?.write((command + "\n").toByteArray()) } catch (_: Exception) { closeConnection() }
    }

    @Synchronized private fun closeConnection() {
        try { output?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        output = null
        socket = null
    }

    override fun onDestroy() {
        sendCommand("M:0:0")
        closeConnection()
        super.onDestroy()
    }
}

@Composable
private fun ControllerApp(
    isConnected: () -> Boolean,
    connect: (String) -> Boolean,
    send: (String) -> Unit,
    disconnect: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var connected by remember { mutableStateOf(false) }
    var devices by remember { mutableStateOf(emptyList<android.bluetooth.BluetoothDevice>()) }
    var selectedAddress by remember { mutableStateOf("") }
    var speed by remember { mutableFloatStateOf(65f) }
    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var driving by remember { mutableStateOf(false) }
    var headlights by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(false) }
    var right by remember { mutableStateOf(false) }
    var hazard by remember { mutableStateOf(false) }

    fun refreshDevices() {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
            devices = adapter?.bondedDevices?.toList()?.sortedBy { it.name ?: it.address } ?: emptyList()
            if (selectedAddress.isBlank()) selectedAddress = devices.firstOrNull()?.address ?: ""
        } catch (_: SecurityException) { }
    }

    LaunchedEffect(Unit) { refreshDevices() }
    LaunchedEffect(driving, x, y, speed, connected) {
        while (driving && connected) {
            val throttle = (-y * speed).roundToInt().coerceIn(-100, 100)
            val steering = (x * speed).roundToInt().coerceIn(-100, 100)
            val leftMotor = (throttle + steering).coerceIn(-100, 100)
            val rightMotor = (throttle - steering).coerceIn(-100, 100)
            send("M:$leftMotor:$rightMotor")
            delay(100)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CARRINHO RC", color = Color.White, fontSize = 22.sp)
                        Text("CONTROLE BLUETOOTH", color = Color.Gray, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.Bluetooth, contentDescription = null, tint = if (connected) Accent else Color.Gray)
                    Text(if (connected) " CONECTADO" else " DESCONECTADO", color = if (connected) Accent else Color.Gray, fontSize = 11.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Dispositivo pareado", color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            var expanded by remember { mutableStateOf(false) }
                            Box(Modifier.weight(1f)) {
                                OutlinedButton(onClick = { refreshDevices(); expanded = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(devices.firstOrNull { it.address == selectedAddress }?.name ?: if (selectedAddress.isBlank()) "Selecionar ESP32" else selectedAddress)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    devices.forEach { device ->
                                        DropdownMenuItem(text = { Text(device.name ?: device.address) }, onClick = {
                                            selectedAddress = device.address; expanded = false
                                        })
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                if (connected) { send("M:0:0"); disconnect(); connected = false }
                                else if (selectedAddress.isNotBlank()) scope.launch(Dispatchers.IO) {
                                    val ok = connect(selectedAddress)
                                    withContext(Dispatchers.Main) { connected = ok }
                                }
                            }) { Text(if (connected) "Sair" else "Conectar") }
                        }
                        Text("Pareie o ESP32 nas configurações Bluetooth do Android antes de conectar.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VELOCIDADE", color = Color.White, modifier = Modifier.weight(1f))
                    Text("${speed.roundToInt()}%", color = Accent)
                }
                Slider(value = speed, onValueChange = { speed = it }, valueRange = 20f..100f)
                Card(Modifier.weight(1f).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("JOYSTICK", color = Color.Gray, fontSize = 12.sp)
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Joystick(x, y, onMove = { nx, ny -> x = nx; y = ny; driving = true },
                                onRelease = { x = 0f; y = 0f; driving = false; if (connected) send("M:0:0") })
                        }
                        Text("Arraste para dirigir • solte para parar", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeatureButton("Faróis", headlights, Modifier.weight(1f)) {
                        headlights = !headlights; send("LIGHT:${if (headlights) 1 else 0}")
                    }
                    FeatureButton("Esquerda", left, Modifier.weight(1f)) {
                        left = !left; if (left) right = false
                        send("LEFT:${if (left) 1 else 0}"); if (!right) send("RIGHT:0")
                    }
                    FeatureButton("Direita", right, Modifier.weight(1f)) {
                        right = !right; if (right) left = false
                        send("RIGHT:${if (right) 1 else 0}"); if (!left) send("LEFT:0")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeatureButton("Alerta", hazard, Modifier.weight(1f)) {
                        hazard = !hazard; send("HAZARD:${if (hazard) 1 else 0}")
                    }
                    FeatureButton("Buzina", false, Modifier.weight(1f)) { send("H") }
                    Button(
                        onClick = { driving = false; x = 0f; y = 0f; send("M:0:0") },
                        modifier = Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB83245))
                    ) { Text("STOP") }
                }
            }
        }
    }
}

@Composable
private fun FeatureButton(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(52.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (active) Accent else Color.White)) {
        Text(label, fontSize = 11.sp)
    }
}

@Composable
private fun Joystick(
    x: Float, y: Float,
    onMove: (Float, Float) -> Unit,
    onRelease: () -> Unit
) {
    var center by remember { mutableStateOf(Offset.Zero) }
    var knob by remember { mutableStateOf(Offset.Zero) }
    Canvas(
        Modifier.size(250.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        center = offset
                        knob = offset
                    },
                    onDragEnd = onRelease,
                    onDragCancel = onRelease
                ) { change, drag ->
                    change.consume()
                    val maxRadius = 250f * 0.36f
                    val next = knob + drag
                    val delta = next - center
                    val length = kotlin.math.sqrt(delta.x * delta.x + delta.y * delta.y)
                    knob = if (length > maxRadius) center + delta * (maxRadius / length) else next
                    val nx = ((knob.x - center.x) / maxRadius).coerceIn(-1f, 1f)
                    val ny = ((knob.y - center.y) / maxRadius).coerceIn(-1f, 1f)
                    onMove(nx, ny)
                }
            }
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.43f
        drawCircle(Color(0xFF26344D), radius, c)
        drawCircle(Color(0xFF52627A), radius, c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        val maxRadius = size.minDimension * 0.36f
        val delta = if (center == Offset.Zero) Offset.Zero else knob - center
        drawCircle(Accent, size.minDimension * 0.17f, c + delta)
    }
}
