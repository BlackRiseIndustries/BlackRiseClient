package ir.blackrise.client

import kotlinx.coroutines.flow.MutableStateFlow
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

/**
 * "Real delay" through the tunnel (like v2rayNG): time of one full HTTP request
 * (connect + TLS-free GET /generate_204) sent through the core's local SOCKS port.
 */
object Latency {
    /** null = not measured yet, -1 = failed / timeout, else milliseconds. */
    val ms = MutableStateFlow<Int?>(null)

    /** Local SOCKS port that the sing-box config exposes (0 = none, e.g. raw JSON configs). */
    @Volatile var sbPort = 0

    fun port(): Int = if (XrayVpnService.socksPort != 0) XrayVpnService.socksPort else sbPort

    fun reservePort(): Int {
        val p = runCatching { ServerSocket(0).use { it.localPort } }.getOrDefault(0)
        sbPort = p
        return p
    }

    fun measure(): Int {
        val port = port()
        if (port == 0) return -1
        val t0 = System.nanoTime()
        return runCatching {
            Socket().use { s ->
                s.soTimeout = 8000
                s.connect(InetSocketAddress("127.0.0.1", port), 2000)
                val o = s.getOutputStream(); val i = DataInputStream(s.getInputStream())
                o.write(byteArrayOf(5, 1, 0)); o.flush()
                i.readFully(ByteArray(2))
                val host = "cp.cloudflare.com".toByteArray()
                o.write(byteArrayOf(5, 1, 0, 3, host.size.toByte()) + host + byteArrayOf(0, 80)); o.flush()
                val r = ByteArray(10); i.readFully(r)
                if (r[1].toInt() != 0) return@use -1
                o.write("GET /generate_204 HTTP/1.1\r\nHost: cp.cloudflare.com\r\nConnection: close\r\n\r\n".toByteArray()); o.flush()
                val first = ByteArray(12); i.readFully(first)
                if (String(first).contains("204") || String(first).contains("200")) ((System.nanoTime() - t0) / 1_000_000).toInt() else -1
            }
        }.getOrDefault(-1)
    }
}
