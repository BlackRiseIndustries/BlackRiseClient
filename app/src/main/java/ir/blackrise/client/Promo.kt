package ir.blackrise.client

import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/** A promo card shown on Home. Text comes from promo.json on the project site, so it can change without a new release. */
data class Promo(
    val id: String, val titleFa: String, val titleEn: String,
    val textFa: String, val textEn: String, val ctaFa: String, val ctaEn: String,
    val url: String, val enabled: Boolean = true
)

object PromoStore {
    const val URL = "https://blackriseindustries.github.io/BlackRiseClient/promo.json"
    private const val EVERY_MS = 6 * 3600_000L

    val DEFAULT = Promo(
        id = "default-1",
        titleFa = "سرورهای اختصاصی صنایع بلک‌رایز", titleEn = "BlackRise Industries servers",
        textFa = "سریع، پایدار و ساخته‌شده برای شبکه‌های سخت. همین حالا از تلگرام تهیه کن.",
        textEn = "Fast, stable servers built for tough networks. Get yours on Telegram.",
        ctaFa = "تهیه اشتراک", ctaEn = "Get a plan", url = Brand.TELEGRAM
    )

    private fun prefs(c: Context) = c.getSharedPreferences("promo", Context.MODE_PRIVATE)

    fun load(c: Context): Promo = runCatching {
        val o = JSONObject(prefs(c).getString("json", null) ?: return DEFAULT)
        Promo(
            o.optString("id", "remote"), o.optString("title_fa", DEFAULT.titleFa), o.optString("title_en", DEFAULT.titleEn),
            o.optString("text_fa", DEFAULT.textFa), o.optString("text_en", DEFAULT.textEn),
            o.optString("cta_fa", DEFAULT.ctaFa), o.optString("cta_en", DEFAULT.ctaEn),
            o.optString("url", DEFAULT.url).takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: DEFAULT.url,
            o.optBoolean("enabled", true)
        )
    }.getOrDefault(DEFAULT)

    fun dismissedId(c: Context): String = prefs(c).getString("dismissed", "") ?: ""
    fun dismiss(c: Context, id: String) { prefs(c).edit().putString("dismissed", id).apply() }

    /** Blocking; call from Dispatchers.IO. Silent on failure. */
    fun refresh(c: Context) {
        val p = prefs(c)
        if (System.currentTimeMillis() - p.getLong("ts", 0L) < EVERY_MS) return
        runCatching {
            val con = UpdateCheck.open(URL)
            if (con.responseCode != 200) return
            val txt = con.inputStream.bufferedReader().use { it.readText() }
            JSONObject(txt)
            p.edit().putString("json", txt).putLong("ts", System.currentTimeMillis()).apply()
        }
    }
}

/** Glass-style card: translucent layers, bright edge, slow light sweep, soft glow behind. */
@Composable
fun PromoCard(promo: Promo, onClose: () -> Unit) {
    // The promo is always Persian (font + right-to-left), whatever language the app uses.
    CompositionLocalProvider(
        LocalLang provides "FA",
        LocalAppFont provides VazirFamily,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) { PromoCardBody(promo, onClose) }
}

@Composable
private fun PromoCardBody(promo: Promo, onClose: () -> Unit) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val fa = LocalLang.current == "FA"
    val sweep by rememberInfiniteTransition(label = "sweep").animateFloat(
        -0.6f, 1.6f, infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart), label = "x"
    )
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier.matchParentSize().padding(horizontal = 18.dp)
                .drawBehind {
                    drawCircle(
                        Brush.radialGradient(listOf(p.accent.a(0.35f), Color.Transparent), Offset(size.width * 0.2f, size.height * 0.4f), size.width * 0.6f),
                        radius = size.width * 0.6f, center = Offset(size.width * 0.2f, size.height * 0.4f)
                    )
                }
        )
        Column(
            Modifier.fillMaxWidth().shadow(18.dp, shape, ambientColor = p.accent, spotColor = p.accent).clip(shape)
                .background(p.bg.a(0.80f))
                .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.04f))))
                .drawBehind {
                    val w = size.width
                    drawRect(
                        Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.10f), Color.Transparent),
                            Offset(w * sweep, 0f), Offset(w * (sweep + 0.35f), size.height)
                        )
                    )
                }
                .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), p.accent.a(0.12f), Color.White.copy(alpha = 0.10f))), shape)
                .clickable { openLink(ctx, promo.url) }
                .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(p.accent.a(0.18f)).padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(Modifier.size(5.dp).clip(RoundedCornerShape(3.dp)).background(p.accent))
                    Txt(if (fa) "ویژه" else "FEATURED", p.accent, 9.5f, FontWeight.ExtraBold, 1.4f)
                }
                Box(Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClose).padding(8.dp)) {
                    Txt("✕", p.sub, 12f, FontWeight.Bold)
                }
            }
            Txt(if (fa) promo.titleFa else promo.titleEn, p.text, 16f, FontWeight.ExtraBold, maxLines = 2, modifier = Modifier.padding(top = 6.dp, end = 6.dp))
            Txt(if (fa) promo.textFa else promo.textEn, p.sub, 12.5f, maxLines = 4, modifier = Modifier.padding(top = 4.dp, end = 6.dp))
            Row(
                Modifier.padding(top = 12.dp).clip(RoundedCornerShape(12.dp)).background(p.accent)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Txt(if (fa) promo.ctaFa else promo.ctaEn, p.accentText, 13f, FontWeight.ExtraBold)
                SvgIcon(Brand.IconSend, 14.dp, p.accentText, 2f, round = true)
            }
        }
    }
}
