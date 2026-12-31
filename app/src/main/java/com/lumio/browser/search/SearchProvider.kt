package com.lumio.browser.search

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build

object UrlUtils {
    private val ipv4Regex = Regex("^\\d{1,3}(\\.\\d{1,3}){3}(:\\d+)?(/.*)?$")
    private val domainRegex = Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+(:\\d+)?(/.*)?$")

    fun isLikelyUrl(input: String): Boolean {
        val text = input.trim()
        if (text.isEmpty() || text.contains(" ")) return false
        val lower = text.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) return true
        if (lower.startsWith("localhost") && (lower.length == 9 || lower[9] == ':' || lower[9] == '/')) return true
        if (ipv4Regex.matches(text)) return true
        if (domainRegex.matches(text)) return true
        return false
    }

    fun normalizeUrl(input: String): String {
        val text = input.trim()
        if (text.startsWith("http://", ignoreCase = true) || text.startsWith("https://", ignoreCase = true)) {
            return text
        }
        if (text.startsWith("localhost", ignoreCase = true) || ipv4Regex.matches(text)) {
            return "http://$text"
        }
        return "https://$text"
    }

    fun buildSearchUrl(query: String): String {
        return "https://www.google.com/search?q=" + Uri.encode(query.trim())
    }

    /**
     * Strictly matches Google web search result pages ONLY (never sign-in, accounts, or other sites).
     */
    fun isSearchResultPage(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase().orEmpty()
        if (host.startsWith("accounts.") || host.startsWith("myaccount.") || host.startsWith("signin.")) {
            return false
        }
        val isSearchHost = host == "google.com" ||
            host == "www.google.com" ||
            Regex("^(www\\.|m\\.)?google\\.[a-z]{2,3}(\\.[a-z]{2})?$").matches(host)
        if (!isSearchHost) return false
        val path = uri.path.orEmpty()
        if (!path.startsWith("/search")) return false
        return !uri.getQueryParameter("q").isNullOrBlank()
    }

    /**
     * Extracts the search words from a search result page URL so the address bar
     * can display the query text instead of the raw URL.
     */
    fun extractSearchQuery(url: String?): String? {
        if (!isSearchResultPage(url)) return null
        return runCatching {
            Uri.parse(url).getQueryParameter("q")?.trim()?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun extractDisplayDomain(url: String): String {
        return runCatching {
            val host = Uri.parse(url).host.orEmpty()
            host.removePrefix("www.").ifBlank { url }
        }.getOrDefault(url)
    }

    @Suppress("DEPRECATION")
    fun isDeviceOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            cm.activeNetworkInfo?.isConnected == true
        }
    }

    /**
     * JavaScript injected early on Google search result pages ONLY.
     * Hides logo and top branding elements while preserving the search box,
     * result tabs, results, ads, and links untouched.
     */
    val EARLY_HIDE_SEARCH_BRANDING_JS: String = """
        (function() {
            var STYLE_ID = 'paper-browser-clean-header';
            var CSS = [
                '/* Hide top branding / logo on mobile & desktop search result headers only */',
                'a#logo, #logo, .logo, a[aria-label*="Google Home"], a[title*="Google Home"],',
                'a[data-hveid][href*="google.com/webhp"], a[href="/webhp"], a[href^="/?sa="],',
                'a[href^="https://www.google.com/webhp"], a[href*="tab=ww"],',
                '#logocont, .logocont, .XCKyNd, .jZWadf, .Q3DXx, .oHglmf,',
                'header > div > a[aria-label], .sfbg .logo,',
                'div[role="banner"] a#logo, div[role="banner"] .logo,',
                '.Fh5mGf, .M8H8pb, .uU7dJb, .K8w7Cc, .CvDJxb .logo,',
                'header .k1zIA, .k1zIA, .lnXdpd, .jfN4p,',
                'div[aria-label*="Google"], a[href^="https://www.google."][href*="webhp"],',
                '.gb_Pd, .gb_Qd, .gb_z, .gb_A, a.gb_d[aria-label*="Google"],',
                'svg[aria-label="Google"], svg.lnXdpd, img[alt="Google"], img[data-atf][alt="Google"],',
                'span[aria-label="Google"], .S8ee5 .logo, .gws-lite__logo,',
                'footer [aria-label*="Google"], #fbar .b0KoTc {',
                '  display: none !important;',
                '  visibility: hidden !important;',
                '  height: 0 !important;',
                '  min-height: 0 !important;',
                '  max-height: 0 !important;',
                '  margin: 0 !important;',
                '  padding: 0 !important;',
                '  overflow: hidden !important;',
                '  pointer-events: none !important;',
                '}',
                '/* Keep mobile top bar compact after logo row hides without breaking search box or tabs */',
                'header, #searchform, .sfbg, .yg51vc, #cnt, #hdtb {',
                '  margin-top: 0 !important;',
                '}',
                '/* Mobile top branding row containing only the logo/brand link */',
                '.P3mIxe, .ZDHp, .e9EfHf > header > div:first-child:has(a[aria-label]),',
                '#header-branding, .mobile-header-logo, .gLFyf-logo {',
                '  display: none !important;',
                '  height: 0 !important;',
                '  padding: 0 !important;',
                '  margin: 0 !important;',
                '  overflow: hidden !important;',
                '}',
                '/* Keep Google doodle/brand SVG headers hidden */',
                'div[data-hveid]:has(> a > svg[viewBox="0 0 272 92"]),',
                'a:has(> svg[viewBox="0 0 272 92"]),',
                'a:has(> img[alt="Google"]),',
                'div:has(> a#logo) {',
                '  display: none !important;',
                '}'
            ].join('\n');

            function inject() {
                var root = document.head || document.documentElement;
                if (!root) return false;
                var style = document.getElementById(STYLE_ID);
                if (!style) {
                    style = document.createElement('style');
                    style.id = STYLE_ID;
                    style.type = 'text/css';
                    style.appendChild(document.createTextNode(CSS));
                    if (root.firstChild) {
                        root.insertBefore(style, root.firstChild);
                    } else {
                        root.appendChild(style);
                    }
                }
                return true;
            }

            function hideDynamicLogos() {
                var candidates = document.querySelectorAll('header a, [role="banner"] a, #searchform a, #cnt header img, #cnt header svg');
                for (var i = 0; i < candidates.length; i++) {
                    var el = candidates[i];
                    if (el.closest('form') && el.tagName.toLowerCase() !== 'img' && el.tagName.toLowerCase() !== 'svg') {
                        continue;
                    }
                    var label = (el.getAttribute('aria-label') || el.getAttribute('alt') || el.getAttribute('title') || '').toLowerCase();
                    var href = (el.getAttribute('href') || '').toLowerCase();
                    var isLogo = label.indexOf('google') !== -1 ||
                        href.indexOf('/webhp') !== -1 ||
                        href === '/' ||
                        href.indexOf('/?sa=') !== -1 ||
                        el.id === 'logo';
                    if (isLogo) {
                        // Never hide search button, tabs, or result links
                        if (el.closest('#rso') || el.closest('#search') || el.closest('#top_nav') || el.closest('[role="tablist"]') || el.closest('[role="navigation"]')) {
                            continue;
                        }
                        el.style.setProperty('display', 'none', 'important');
                        el.style.setProperty('visibility', 'hidden', 'important');
                        el.style.setProperty('height', '0', 'important');
                        el.style.setProperty('margin', '0', 'important');
                        el.style.setProperty('padding', '0', 'important');
                    }
                }
            }

            inject();
            hideDynamicLogos();

            if (!window.__paperBrowserLogoObserver) {
                window.__paperBrowserLogoObserver = true;
                var observer = new MutationObserver(function() {
                    inject();
                    hideDynamicLogos();
                });
                if (document.documentElement) {
                    observer.observe(document.documentElement, { childList: true, subtree: true });
                } else {
                    document.addEventListener('DOMContentLoaded', function() {
                        inject();
                        hideDynamicLogos();
                        if (document.documentElement) {
                            observer.observe(document.documentElement, { childList: true, subtree: true });
                        }
                    });
                }
                setTimeout(function() {
                    inject();
                    hideDynamicLogos();
                }, 80);
                setTimeout(function() {
                    inject();
                    hideDynamicLogos();
                }, 250);
            }
        })();
    """.trimIndent()
}
