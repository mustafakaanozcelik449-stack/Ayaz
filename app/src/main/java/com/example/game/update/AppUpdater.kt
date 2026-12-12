package com.example.game.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class RemoteReleaseInfo(
    val releaseKey: String,
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val versionName: String,
    val versionCode: Int,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val publishedAtMs: Long,
    val versionJsonUrl: String? = null
)

enum class AppUpdateStatus {
    IDLE,
    CHECKING,
    AVAILABLE,
    DOWNLOADING,
    NEEDS_INSTALL_PERMISSION,
    READY_TO_INSTALL,
    UP_TO_DATE,
    ERROR
}

data class AppUpdateUiState(
    val status: AppUpdateStatus = AppUpdateStatus.IDLE,
    val visible: Boolean = false,
    val release: RemoteReleaseInfo? = null,
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val downloadedApkPath: String? = null,
    val errorMessage: String? = null,
    val manualCheck: Boolean = false
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val release: RemoteReleaseInfo) : UpdateCheckResult()
    data object UpToDate : UpdateCheckResult()
    data class Skipped(val release: RemoteReleaseInfo) : UpdateCheckResult()
    data class Failed(val message: String) : UpdateCheckResult()
}

object AppUpdater {
    const val GITHUB_OWNER = "mustafakaanozcelik449-stack"
    const val GITHUB_REPO = "Ku-Akvaryum-D-nyas-"
    private const val RELEASES_LATEST_API =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    private const val ALLOWED_DOWNLOAD_PREFIX =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/"
    private const val PREFS_NAME = "kus_akva_updater_prefs"
    private const val KEY_DISMISSED_RELEASE = "dismissed_release_key"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun checkForUpdate(
        context: Context,
        forceManual: Boolean
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(RELEASES_LATEST_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "KusAkvaDunyasi-Android/${BuildConfig.VERSION_NAME}")
                .build()

            val bodyJson = client.newCall(req).execute().use { resp ->
                if (resp.code == 404) return@withContext UpdateCheckResult.UpToDate
                if (!resp.isSuccessful) {
                    return@withContext UpdateCheckResult.Failed("GitHub bağlantısı yanıt vermedi (HTTP ${resp.code}).")
                }
                resp.body?.string().orEmpty()
            }

            if (bodyJson.isBlank()) {
                return@withContext UpdateCheckResult.Failed("Sürüm bilgisi okunamadı.")
            }

            var parsed = parseReleaseJson(bodyJson, BuildConfig.VERSION_CODE)
                ?: return@withContext UpdateCheckResult.UpToDate

            // Fetch optional version.json asset if present for exact versionCode/versionName
            parsed.versionJsonUrl?.let { vjUrl ->
                if (vjUrl.startsWith(ALLOWED_DOWNLOAD_PREFIX)) {
                    runCatching {
                        val vReq = Request.Builder()
                            .url(vjUrl)
                            .header("User-Agent", "KusAkvaDunyasi-Android/${BuildConfig.VERSION_NAME}")
                            .build()
                        client.newCall(vReq).execute().use { vResp ->
                            if (vResp.isSuccessful) {
                                val vStr = vResp.body?.string().orEmpty()
                                if (vStr.isNotBlank()) {
                                    val vj = JSONObject(vStr)
                                    val vCode = vj.optInt("versionCode", parsed.versionCode)
                                    val vName = vj.optString("versionName", parsed.versionName).ifBlank { parsed.versionName }
                                    parsed = parsed.copy(
                                        versionCode = vCode,
                                        versionName = vName
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!parsed.apkDownloadUrl.startsWith(ALLOWED_DOWNLOAD_PREFIX)) {
                return@withContext UpdateCheckResult.Failed("APK indirme bağlantısı doğrulanamadı.")
            }

            val installedLastUpdateMs = readInstalledLastUpdateMs(context)
            val newer = isRemoteReleaseNewer(
                remoteVersionCode = parsed.versionCode,
                remotePublishedAtMs = parsed.publishedAtMs,
                localVersionCode = BuildConfig.VERSION_CODE,
                localInstalledTimeMs = installedLastUpdateMs
            )

            if (!newer) return@withContext UpdateCheckResult.UpToDate

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val dismissedKey = prefs.getString(KEY_DISMISSED_RELEASE, null)
            if (!forceManual && dismissedKey == parsed.releaseKey) {
                return@withContext UpdateCheckResult.Skipped(parsed)
            }

            UpdateCheckResult.UpdateAvailable(parsed)
        } catch (e: Exception) {
            UpdateCheckResult.Failed(e.localizedMessage ?: "Güncelleme kontrolü başarısız oldu.")
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: RemoteReleaseInfo,
        onProgress: (progress: Float, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            if (!release.apkDownloadUrl.startsWith(ALLOWED_DOWNLOAD_PREFIX)) {
                return@withContext Result.failure(IllegalArgumentException("Güvenli olmayan indirme adresi."))
            }

            val updateDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updateDir.listFiles()?.forEach { old -> old.delete() }
            val targetApk = File(updateDir, "KusAkvaDunyasi-update.apk")

            val req = Request.Builder()
                .url(release.apkDownloadUrl)
                .header("User-Agent", "KusAkvaDunyasi-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("APK indirilemedi (HTTP ${resp.code})."))
                }
                val body = resp.body
                    ?: return@withContext Result.failure(IllegalStateException("Boş indirme yanıtı."))

                val total = body.contentLength().takeIf { it > 0L } ?: release.apkSizeBytes.coerceAtLeast(1L)
                var downloaded = 0L
                var lastReportMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(targetApk).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 90L || downloaded >= total) {
                                lastReportMs = now
                                val pct = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                onProgress(pct, downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (!targetApk.exists() || targetApk.length() < 100_000L) {
                return@withContext Result.failure(IllegalStateException("İndirilen APK dosyası eksik veya bozuk."))
            }
            Result.success(targetApk)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun markReleaseSkipped(context: Context, releaseKey: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DISMISSED_RELEASE, releaseKey)
            .apply()
    }

    fun clearSkippedRelease(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_DISMISSED_RELEASE)
            .apply()
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildManageUnknownSourcesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildInstallApkIntent(context: Context, apkFile: File): Intent {
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun readInstalledLastUpdateMs(context: Context): Long {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.lastUpdateTime
        }.getOrDefault(0L)
    }

    fun parseReleaseJson(rawJson: String, fallbackVersionCode: Int): RemoteReleaseInfo? {
        val root = JSONObject(rawJson)
        if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) {
            return null
        }
        val assets = root.optJSONArray("assets") ?: return null
        var apkUrl: String? = null
        var apkSize = 0L
        var apkUpdatedAtMs = 0L
        var versionJsonUrl: String? = null

        for (i in 0 until assets.length()) {
            val item = assets.optJSONObject(i) ?: continue
            val name = item.optString("name")
            val dlUrl = item.optString("browser_download_url")
            if (name.equals("version.json", ignoreCase = true) && dlUrl.isNotBlank()) {
                versionJsonUrl = dlUrl
            } else if (name.endsWith(".apk", ignoreCase = true) && dlUrl.isNotBlank()) {
                val isPreferred = name.equals("KusAkvaDunyasi-latest.apk", ignoreCase = true)
                if (apkUrl == null || isPreferred) {
                    apkUrl = dlUrl
                    apkSize = item.optLong("size", 0L)
                    apkUpdatedAtMs = parseIso8601UtcMs(item.optString("updated_at"))
                }
            }
        }

        val finalApkUrl = apkUrl ?: return null
        val tagName = root.optString("tag_name", "latest").ifBlank { "latest" }
        val title = root.optString("name", tagName).ifBlank { "Yeni Güncelleme" }
        val body = root.optString("body", "")
        val publishedMs = maxOf(
            apkUpdatedAtMs,
            parseIso8601UtcMs(root.optString("published_at"))
        )

        val versionCodeMatch = Regex("""versionCode\s*:\s*(\d+)""", RegexOption.IGNORE_CASE).find(body)
        val parsedVersionCode = versionCodeMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: fallbackVersionCode
        val parsedVersionName = tagName
            .removePrefix("v")
            .substringBefore("-b")
            .ifBlank { BuildConfig.VERSION_NAME }

        val cleanNotes = body
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("Aşağıdaki **KusAkvaDunyasi") }
            .take(5)
            .joinToString("\n")
            .ifBlank { "Yeni özellikler, performans iyileştirmeleri ve hata düzeltmeleri içerir." }

        val releaseKey = "${tagName}_$publishedMs"
        return RemoteReleaseInfo(
            releaseKey = releaseKey,
            tagName = tagName,
            title = title,
            releaseNotes = cleanNotes,
            versionName = parsedVersionName,
            versionCode = parsedVersionCode,
            apkDownloadUrl = finalApkUrl,
            apkSizeBytes = apkSize,
            publishedAtMs = publishedMs,
            versionJsonUrl = versionJsonUrl
        )
    }

    fun isRemoteReleaseNewer(
        remoteVersionCode: Int,
        remotePublishedAtMs: Long,
        localVersionCode: Int,
        localInstalledTimeMs: Long
    ): Boolean {
        if (remoteVersionCode > localVersionCode) return true
        if (remoteVersionCode == localVersionCode &&
            remotePublishedAtMs > 0L &&
            localInstalledTimeMs > 0L &&
            remotePublishedAtMs > (localInstalledTimeMs + 120_000L)
        ) {
            return true
        }
        return false
    }

    fun parseIso8601UtcMs(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            fmt.parse(raw.trim())?.time ?: 0L
        }.getOrDefault(0L)
    }

    fun formatBytesMb(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val mb = bytes / (1024f * 1024f)
        return String.format(Locale.US, "%.1f MB", mb)
    }
}
