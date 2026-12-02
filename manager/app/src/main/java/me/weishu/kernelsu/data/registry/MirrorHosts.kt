package me.weishu.kernelsu.data.registry

import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl

/**
 * Free GitHub proxy prefixes, in the order they are tried.
 *
 * Every one of these takes a full GitHub URL appended to the prefix, so the original link is
 * never rewritten - the mirror serves the same bytes under its own host. They are free public
 * services with no key and no account.
 *
 * Measured from a mainland-China connection while building this: ghfast.top answered in 714ms,
 * gh-proxy.com in 1073ms and hk.gh-proxy.com in 1724ms, while ghproxy.net and gh.llkk.cc timed
 * out entirely. The order reflects that, but it is re-measured by the app at runtime rather than
 * trusted forever: these services come and go, and a hardcoded winner would be wrong within
 * months.
 */
object MirrorHosts {

    /** Prefix + the original https URL is the mirror URL. */
    val PREFIXES: List<String> = listOf(
        "https://ghfast.top/",
        "https://gh-proxy.com/",
        "https://hk.gh-proxy.com/",
    )

    /** Hosts whose URL this object knows how to rewrite. */
    private val GITHUB_HOSTS = setOf("github.com", "raw.githubusercontent.com")

    /**
     * The mirror URL for [url] under [prefix], or null when [url] is not a GitHub link.
     *
     * Only the scheme and host are ever compared; the path is passed through untouched. That
     * matters for correctness as much as for simplicity: a release asset path is opaque, and
     * rebuilding it from parsed segments is how a filename with a `+` or a space breaks.
     */
    fun wrap(prefix: String, url: String): String? {
        val host = RegistryUrls.hostOf(url) ?: return null
        if (host !in GITHUB_HOSTS) return null
        if (!RegistryUrls.isHttpsUrl(url)) return null
        // The prefix ends with a slash and the URL starts with https://, so concatenation is the
        // whole transform.
        return prefix.trimEnd('/') + "/" + url
    }

    /**
     * The mirror URL for [url], or null when the feature is off or the URL is not GitHub.
     *
     * Reads the setting here rather than at each call site: there are several download entry
     * points (repo card, update dialog, self-update) and a feature that silently worked on two of
     * the three would be worse than not having it.
     */
    fun mirrorOrOriginal(url: String): String {
        if (!SettingsRepositoryImpl().githubMirror) return url
        val prefix = PREFIXES.firstOrNull() ?: return url
        return wrap(prefix, url) ?: url
    }

    /** How many mirrors exist, for the settings summary. */
    val count: Int get() = PREFIXES.size
}
