package com.local.tamiltv.network.nsd

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

data class DiscoveredTvDevice(
    val serviceName: String,
    val host: InetAddress,
    val port: Int
)

class SendToTvManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onIncomingPayload: (type: String, url: String, title: String) -> Unit
) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val serviceType = "_alagutv._tcp."

    private var serverSocket: ServerSocket? = null
    private var regListener: NsdManager.RegistrationListener? = null
    private var discListener: NsdManager.DiscoveryListener? = null

    private val _devices = MutableStateFlow<List<DiscoveredTvDevice>>(emptyList())
    val devices: StateFlow<List<DiscoveredTvDevice>> = _devices

    fun startReceiver(deviceName: String) {
        stopReceiver()
        scope.launch(Dispatchers.IO) {
            try {
                val socket = ServerSocket(0)
                serverSocket = socket
                val port = socket.localPort

                val info = NsdServiceInfo().apply {
                    serviceName = "AlaguTV-$deviceName"
                    serviceType = this@SendToTvManager.serviceType
                    setPort(port)
                }

                val listener = object : NsdManager.RegistrationListener {
                    override fun onServiceRegistered(nsdServiceInfo: NsdServiceInfo) {}
                    override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                    override fun onServiceUnregistered(arg0: NsdServiceInfo) {}
                    override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                }
                regListener = listener
                nsdManager?.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)

                while (!socket.isClosed) {
                    val client = socket.accept()
                    val line = BufferedReader(InputStreamReader(client.getInputStream())).readLine()
                    client.close()
                    if (!line.isNullOrBlank()) {
                        try {
                            val json = JSONObject(line)
                            val type = json.optString("type", "stream")
                            val url = json.optString("url", "")
                            val title = json.optString("title", "Shared Stream")
                            if (url.isNotBlank()) {
                                withContext(Dispatchers.Main) {
                                    onIncomingPayload(type, url, title)
                                }
                            }
                        } catch (e: Exception) {
                            Log.w("SendToTv", "Invalid payload", e)
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun stopReceiver() {
        try {
            regListener?.let { nsdManager?.unregisterService(it) }
        } catch (_: Exception) {}
        regListener = null
        try {
            serverSocket?.close()
        } catch (_: Exception) {}
        serverSocket = null
    }

    fun startDiscovery() {
        stopDiscovery()
        _devices.value = emptyList()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType != serviceType) return
                nsdManager?.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        val host = resolved.host ?: return
                        val dev = DiscoveredTvDevice(resolved.serviceName, host, resolved.port)
                        _devices.value = (_devices.value.filterNot { it.serviceName == dev.serviceName } + dev)
                    }
                })
            }
            override fun onServiceLost(service: NsdServiceInfo) {
                _devices.value = _devices.value.filterNot { it.serviceName == service.serviceName }
            }
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        discListener = listener
        try {
            nsdManager?.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {}
    }

    fun stopDiscovery() {
        try {
            discListener?.let { nsdManager?.stopServiceDiscovery(it) }
        } catch (_: Exception) {}
        discListener = null
    }

    suspend fun sendToDevice(
        device: DiscoveredTvDevice,
        type: String,
        url: String,
        title: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            Socket(device.host, device.port).use { socket ->
                val payload = JSONObject().apply {
                    put("type", type)
                    put("url", url)
                    put("title", title)
                }.toString()
                PrintWriter(socket.getOutputStream(), true).println(payload)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
