package ir.blackrise.client

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/** blackrise://sub?url=<subscription>&name=<title>&support=<https link>&renew=<https link> */
object DeepLink {
    data class Pending(val url: String, val name: String, val support: String, val renew: String)

    val pending = MutableStateFlow<Pending?>(null)

    private fun web(s: String?): String = s?.trim()?.takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: ""

    fun handle(intent: Intent?) {
        val d = intent?.data ?: return
        if (d.scheme != "blackrise" || d.host != "sub") return
        val url = web(d.getQueryParameter("url"))
        if (url.isEmpty()) return
        pending.value = Pending(
            url, d.getQueryParameter("name")?.trim()?.take(40) ?: "",
            web(d.getQueryParameter("support")), web(d.getQueryParameter("renew"))
        )
        intent.data = null
    }
}
