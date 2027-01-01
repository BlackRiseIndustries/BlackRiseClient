package ir.blackrise.client

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

object Brand {
    const val TELEGRAM = "https://t.me/BlackRise_Industries"
    const val SITE = "http://blackrise.ir/"
    const val SPONSOR = "HYDRA"

    val IconSend = listOf("M22 2L11 13", "M22 2l-7 20-4-9-9-4 20-7z")
    val IconLink = listOf(
        "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71",
        "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"
    )
    val IconShield = listOf("M12 3l7 3v5c0 4.5-3 8-7 9.5C8 19 5 15.5 5 11V6l7-3z", "M9 12l2 2 4-4")
}

/** Small round paper-plane button for the top bar: opens the Telegram channel. */
@Composable
fun TelegramButton(modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    Box(
        modifier.size(40.dp).clip(RoundedCornerShape(13.dp))
            .background(p.accent.a(0.14f))
            .border(1.dp, p.accent.a(0.45f), RoundedCornerShape(13.dp))
            .clickable { openLink(ctx, Brand.TELEGRAM) },
        contentAlignment = Alignment.Center
    ) { SvgIcon(Brand.IconSend, 18.dp, p.accent, 1.9f, round = true) }
}

/** Quiet brand line at the bottom of Home. Tap opens About. */
@Composable
fun BrandFooter(onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().padding(top = 14.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Txt("BLACKRISE INDUSTRIES", p.sub, 10.5f, FontWeight.ExtraBold, 2.2f)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 3.dp)) {
            Txt(ui("Sponsored by"), p.sub.a(0.7f), 10f)
            Txt(Brand.SPONSOR, p.accent, 11f, FontWeight.ExtraBold, 2f)
        }
    }
}

/** Content of the About dialog: brand, links, sponsor. */
@Composable
fun BrandAbout(version: String, fa: Boolean) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(78.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(p.accent.a(0.95f), p.accent.a(0.55f))))
                .border(6.dp, p.accent.a(0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) { SvgIcon(Brand.IconShield, 36.dp, p.accentText, 2f, round = true) }

        Txt("BLACKRISE", p.text, 24f, FontWeight.ExtraBold, 1.5f, modifier = Modifier.padding(top = 14.dp))
        Txt("INDUSTRIES", p.accent, 12.5f, FontWeight.ExtraBold, 6f, modifier = Modifier.padding(top = 2.dp))
        Txt(
            if (fa) "ساخته‌شده برای عبور از هر مانع" else "Built to break through.",
            p.sub, 13f, align = TextAlign.Center, modifier = Modifier.padding(top = 10.dp)
        )
        Txt("v$version", p.sub.a(0.7f), 11f, modifier = Modifier.padding(top = 4.dp))

        Spacer(Modifier.height(18.dp))
        BrandLink(Brand.IconSend, ui("Telegram channel"), "@BlackRise_Industries", true) { openLink(ctx, Brand.TELEGRAM) }
        Spacer(Modifier.height(10.dp))
        BrandLink(Brand.IconLink, ui("Website"), "blackrise.ir", false) { openLink(ctx, Brand.SITE) }

        Column(
            Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(p.accent.a(0.16f), p.panelAlt)))
                .border(1.dp, p.accent.a(0.35f), RoundedCornerShape(18.dp)).padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Txt(ui("Sponsored by"), p.sub, 11f, FontWeight.SemiBold, 1.2f)
            Txt(Brand.SPONSOR, p.accent, 26f, FontWeight.ExtraBold, 8f, modifier = Modifier.padding(top = 4.dp))
        }

        Txt(
            ui("Cores: Xray-core, sing-box, WireGuard. Open-source components keep their own licences."),
            p.sub.a(0.8f), 11f, align = TextAlign.Center, maxLines = 4, modifier = Modifier.padding(top = 16.dp)
        )
        MadeWithLove(p, fa)
    }
}

/** Full-width link card: round icon, title + address, arrow. Everything fits on one line. */
@Composable
private fun BrandLink(icon: List<String>, title: String, subtitle: String, primary: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (primary) Brush.linearGradient(listOf(p.accent.a(0.22f), p.accent.a(0.06f))) else Brush.linearGradient(listOf(p.panelAlt, p.panelAlt)))
            .border(1.dp, if (primary) p.accent.a(0.5f) else p.line, shape)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(if (primary) p.accent else p.line),
            contentAlignment = Alignment.Center
        ) { SvgIcon(icon, 18.dp, if (primary) p.accentText else p.text, 2f, round = true) }
        Column(Modifier.weight(1f)) {
            Txt(title, p.text, 13.5f, FontWeight.Bold, maxLines = 1)
            Txt(subtitle, p.sub, 11.5f, maxLines = 1, modifier = Modifier.padding(top = 1.dp))
        }
        Txt("›", if (primary) p.accent else p.sub, 22f, FontWeight.Bold)
    }
}
