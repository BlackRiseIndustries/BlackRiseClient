package ir.blackrise.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** "New version" dialog: notes, then download with a progress bar, then the system installer. */
@Composable
fun UpdateDialog(info: UpdateCheck.Latest, current: String, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fa = LocalLang.current == "FA"
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(-1) }
    var error by remember { mutableStateOf<String?>(null) }
    var apk by remember { mutableStateOf<File?>(null) }
    var hint by remember { mutableStateOf<String?>(null) }

    fun start() {
        val u = info.apkUrl ?: return
        busy = true; error = null; hint = null; progress = -1
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                runCatching { Updater.download(ctx, u) { v -> progress = v } }
            }
            busy = false
            r.onSuccess {
                apk = it
                val ok = runCatching { Updater.install(ctx, it) }.getOrDefault(false)
                if (!ok) hint = if (fa) "اجازهٔ «نصب برنامه‌های ناشناس» را برای BlackRise روشن کن و دوباره «نصب» را بزن."
                else "Allow \"Install unknown apps\" for BlackRise, then tap Install again."
            }.onFailure {
                error = (if (fa) "دانلود ناموفق: " else "Download failed: ") + (it.message ?: "") +
                    (if (fa) "\nاگر گیت‌هاب بسته است، اول به VPN وصل شو." else "\nIf GitHub is blocked, connect to a server first.")
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = p.panel,
        shape = RoundedCornerShape(24.dp),
        title = { AText("Update available", color = p.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Txt("v$current  →  v${info.version}", p.accent, 14f, FontWeight.Bold)
                if (info.apkSize > 0)
                    Txt(String.format("%.1f MB", info.apkSize / 1048576.0), p.sub, 12f, modifier = Modifier.padding(top = 4.dp))
                val notes = info.notes.substringBefore("---").trim().take(900)
                if (notes.isNotEmpty())
                    Txt(notes, p.sub, 12.5f, maxLines = 14, modifier = Modifier.padding(top = 12.dp))
                if (info.apkUrl == null)
                    Txt(ui("No APK is attached to this release. Open it in the browser."), p.bad, 12f, maxLines = 3, modifier = Modifier.padding(top = 12.dp))
                if (busy) {
                    Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(p.line)) {
                        Box(
                            Modifier.fillMaxWidth(if (progress in 0..100) progress / 100f else 0.15f)
                                .height(6.dp).clip(RoundedCornerShape(3.dp)).background(p.accent)
                        )
                    }
                    Txt(if (progress >= 0) "$progress%" else ui("Downloading…"), p.sub, 11.5f, modifier = Modifier.padding(top = 6.dp))
                }
                error?.let { Txt(it, p.bad, 12f, maxLines = 5, modifier = Modifier.padding(top = 12.dp)) }
                hint?.let { Txt(it, p.accent, 12f, maxLines = 5, modifier = Modifier.padding(top = 12.dp)) }
            }
        },
        confirmButton = {
            if (info.apkUrl != null && !busy) {
                TextButton(onClick = {
                    val f = apk
                    if (f != null && f.exists()) {
                        val ok = runCatching { Updater.install(ctx, f) }.getOrDefault(false)
                        if (!ok) hint = if (fa) "اجازهٔ نصب را بده و دوباره بزن." else "Allow installs, then tap again."
                    } else start()
                }) { AText(if (apk != null) "Install" else "Update now", color = p.accent, fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            Column {
                TextButton(onClick = {
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(info.url))
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }) { AText("Open in browser", color = p.sub) }
                if (!busy) TextButton(onClick = onDismiss) { AText("Later", color = p.sub) }
            }
        }
    )
}
