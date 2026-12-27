package ir.blackrise.client

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

/** Downloads the release APK into the app cache and hands it to Android's package installer. */
object Updater {
    private fun dir(ctx: Context) = File(ctx.cacheDir, "updates").apply { mkdirs() }

    /** Blocking; call from Dispatchers.IO. [onProgress] gets 0..100 (or -1 when the size is unknown). */
    fun download(ctx: Context, url: String, onProgress: (Int) -> Unit): File {
        val out = File(dir(ctx), "BlackRise-update.apk")
        dir(ctx).listFiles()?.forEach { it.delete() }
        val c = UpdateCheck.open(url).apply { readTimeout = 30000 }
        if (c.responseCode != 200) error("HTTP ${c.responseCode}")
        val total = c.contentLengthLong
        var done = 0L
        var last = -2
        c.inputStream.use { inp ->
            out.outputStream().use { o ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = inp.read(buf)
                    if (n < 0) break
                    o.write(buf, 0, n)
                    done += n
                    val p = if (total > 0) (done * 100 / total).toInt() else -1
                    if (p != last) { last = p; onProgress(p) }
                }
            }
        }
        if (total > 0 && done != total) { out.delete(); error("Incomplete download") }
        return out
    }

    /** True when the installer was launched; false when the user must first allow installs from BlackRise. */
    fun install(ctx: Context, apk: File): Boolean {
        if (!ctx.packageManager.canRequestPackageInstalls()) {
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return false
        }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", apk)
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return true
    }
}
