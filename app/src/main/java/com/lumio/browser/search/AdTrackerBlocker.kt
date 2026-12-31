package com.lumio.browser.search

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdTrackerBlocker {
    private val blockedDomains = setOf(
        "doubleclick.net",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "ssl.google-analytics.com",
        "www.google-analytics.com",
        "googletagmanager.com",
        "www.googletagmanager.com",
        "googletagservices.com",
        "connect.facebook.net",
        "pixel.facebook.com",
        "graph.facebook.com",
        "ads-twitter.com",
        "analytics.twitter.com",
        "static.ads-twitter.com",
        "analytics.tiktok.com",
        "ads.tiktok.com",
        "taboola.com",
        "cdn.taboola.com",
        "outbrain.com",
        "widgets.outbrain.com",
        "scorecardresearch.com",
        "sb.scorecardresearch.com",
        "quantserve.com",
        "hotjar.com",
        "static.hotjar.com",
        "mixpanel.com",
        "api.mixpanel.com",
        "segment.io",
        "cdn.segment.com",
        "amplitude.com",
        "api.amplitude.com",
        "criteo.com",
        "criteo.net",
        "adnxs.com",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "adsrvr.org",
        "advertising.com",
        "moatads.com",
        "serving-sys.com",
        "adroll.com",
        "clarity.ms",
        "mc.yandex.ru",
        "yektanet.com",
        "cdn.yektanet.com",
        "sabavision.com",
        "mediaad.org",
        "tapsell.ir",
        "analytics.yahoo.com",
        "bat.bing.com",
        "newrelic.com",
        "js-agent.newrelic.com",
        "sentry.io",
        "bugsnag.com",
        "popads.net",
        "propellerads.com",
        "exoclick.com",
        "amazon-adsystem.com"
    )

    fun shouldBlock(requestUrl: Uri?): Boolean {
        val host = requestUrl?.host?.lowercase()?.trim() ?: return false
        if (host.isEmpty()) return false
        if (blockedDomains.contains(host)) return true
        for (domain in blockedDomains) {
            if (host.endsWith(".$domain")) return true
        }
        return false
    }

    fun emptyResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
}
