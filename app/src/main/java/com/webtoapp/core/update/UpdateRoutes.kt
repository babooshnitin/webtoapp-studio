package com.webtoapp.core.update

import com.webtoapp.core.logging.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class UpdateRoutes private constructor(
    val direct: String,
    private val fallbacks: List<String> = emptyList()
) {
    suspend fun <T> fetch(request: suspend (url: String, isMirror: Boolean) -> T): T {
        val candidates = buildList {
            add(direct to false)
            fallbacks.forEach { add(it to true) }
        }
        var lastError: Exception? = null
        for ((url, isMirror) in candidates) {
            currentCoroutineContext().ensureActive()
            try {
                return request(url, isMirror)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                AppLogger.w("UpdateRoutes", "Update route failed for $url: ${e.message}")
            }
        }
        throw lastError ?: IllegalStateException("All update routes failed")
    }

    companion object {
        const val OWNER = "babooshnitin"
        const val REPO = "webtoapp-studio"
        private const val MIRROR = "https://v6.gh-proxy.org/"
        private const val RELEASES = "https://api.github.com/repos/$OWNER/$REPO/releases"
        private const val MANIFEST_RAW = "https://raw.githubusercontent.com/$OWNER/$REPO/main/releases.json"
        private const val MANIFEST_CDN = "https://cdn.jsdelivr.net/gh/$OWNER/$REPO@main/releases.json"
        private const val ASSETS = "https://github.com/$OWNER/$REPO/releases/download/"
        private const val RAW_PREFIX = "https://raw.githubusercontent.com/$OWNER/$REPO/"
        private const val CDN_PREFIX = "https://cdn.jsdelivr.net/gh/$OWNER/$REPO@"

        val latest = UpdateRoutes(
            direct = "$RELEASES/latest",
            fallbacks = listOf(MANIFEST_RAW, MANIFEST_CDN, "$MIRROR$RELEASES/latest")
        )
        val history = UpdateRoutes(
            direct = "$RELEASES?per_page=100",
            fallbacks = listOf(MANIFEST_RAW, MANIFEST_CDN, "$MIRROR$RELEASES?per_page=100")
        )

        fun apk(url: String): UpdateRoutes? {
            val direct = url.removePrefix(MIRROR)
            val trusted = direct.startsWith(ASSETS) || direct.startsWith(RAW_PREFIX) || direct.startsWith(CDN_PREFIX)
            if (!trusted || !direct.endsWith(".apk", ignoreCase = true)) return null
            return UpdateRoutes(direct, listOf("$MIRROR$direct"))
        }
    }
}
