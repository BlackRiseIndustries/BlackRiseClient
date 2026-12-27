package ir.blackrise.client

import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL

/** Checks the latest GitHub Release and picks the APK that matches this phone's CPU. */
object UpdateCheck {
    const val REPO = "aminshotorbaniofficial-web/BlackRise-Client"

    data class Latest(
        val version: String, val url: String, val notes: String,
        val apkUrl: String?, val apkSize: Long
    )

    /** While the VPN is up the app itself is excluded from it, so GitHub is reached through the local SOCKS port. */
    fun open(url: String): HttpURLConnection {
        val port = XrayVpnService.socksPort
        val u = URL(url)
        val c = if (port != 0 && SingBoxVpnService.state.value == CoreState.CONNECTED)
            u.openConnection(Proxy(Proxy.Type.SOCKS, InetSocketAddress("127.0.0.1", port)))
        else u.openConnection()
        return (c as HttpURLConnection).apply {
            connectTimeout = 10000; readTimeout = 15000
            setRequestProperty("Accept", "application/vnd.github+json")
        }
    }

    fun latest(): Latest {
        val c = open("https://api.github.com/repos/$REPO/releases/latest")
        if (c.responseCode != 200) error("HTTP ${c.responseCode}")
        val o = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
        val assets = o.optJSONArray("assets")
        val apks = (0 until (assets?.length() ?: 0)).map { assets!!.getJSONObject(it) }
            .filter { it.getString("name").endsWith(".apk") }
        val abis = Build.SUPPORTED_ABIS.toList()
        val pick = abis.firstNotNullOfOrNull { abi -> apks.firstOrNull { it.getString("name").contains(abi) } }
            ?: apks.firstOrNull { it.getString("name").contains("universal") }
            ?: apks.firstOrNull()
        return Latest(
            o.getString("tag_name").trimStart('v', 'V'), o.getString("html_url"),
            o.optString("body", "").trim(),
            pick?.getString("browser_download_url"), pick?.optLong("size", 0L) ?: 0L
        )
    }

    private fun parts(v: String) = v.split('.', '-').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }

    fun isNewer(remote: String, local: String): Boolean {
        val a = parts(remote); val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
