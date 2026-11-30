
package com.voltrix.vpn

import com.wireguard.android.backend.Tunnel

class VoltrixTunnel : Tunnel {

    override fun getName(): String {
        return "VOLTRIX"
    }

    override fun onStateChange(newState: Tunnel.State) {
        // Обработка состояния VPN будет добавлена позже
    }
}
