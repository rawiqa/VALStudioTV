package com.valstudio.tv.data.system

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import com.valstudio.tv.data.model.NetworkState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class NetworkStatusMonitor(private val context: Context) {

    fun observeNetworkState(): Flow<NetworkState> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun evaluate(): NetworkState {
            val active = cm.activeNetwork
            val caps = active?.let { cm.getNetworkCapabilities(it) }
            val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

            // Android exposes the active VPN as the default network for ordinary app traffic.
            // Inspecting the active network avoids registering the same callback twice.
            val vpnActive = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true

            return NetworkState(
                isWifiConnected = hasWifi,
                isVpnActive = vpnActive,
                hasInternet = hasInternet
            )
        }

        trySend(evaluate())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(evaluate())
            }

            override fun onLost(network: Network) {
                trySend(evaluate())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(evaluate())
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                cm.registerDefaultNetworkCallback(callback)
            } else {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(request, callback)
            }
        } catch (_: Exception) {
            // Keep the last known state if the device refuses network callback registration.
        }

        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}
