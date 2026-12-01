package com.fgol.port;

import java.net.URI;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D7). Which of the game's 2012 links the port opens, and how.
 * The game opens five fixed URLs (FrontEnd "more games" screen, IAPScreen Facebook "like"):
 *   market://details?id=com.fgol.sharkfree, market://details?id=com.fgol.sharkfree2  -> Google Play web page on PC
 *   http://www.youtube.com/watch?v=...  (two trailers)                                 -> https
 *   http://www.futuregamesnetwork.mobi/.../facebooklike.html                            -> the game's Facebook page
 *   other http://www.futuregamesnetwork.mobi/...                                        -> not opened
 *   http://www.facebook.com/grabatron (Host.showFacebookLogin, Hi-Scores button)       -> https
 * Only hosts on the allow-list are opened: a 2012 domain may since have lapsed or changed hands, and the port should
 * not send players to whatever it serves now.
 */
public final class LinkPolicy {
    private static final String[] ALLOWED_HOSTS = {"play.google.com", "www.youtube.com", "youtube.com", "www.facebook.com"};
    /** The game's Facebook page (original Facebooker activity, smali Facebooker$1). */
    static final String FACEBOOK_PAGE = "https://www.facebook.com/grabatron";

    private LinkPolicy() {
    }

    /** The URL to open in a desktop browser, or null to not open it. */
    public static String forDesktop(String url) {
        if (url == null) return null;
        String u = url.trim();
        // Shop "Like" button: a 2012 futuregamesnetwork.mobi page that led to the Facebook like; the domain is not trusted
        // any more, so the port sends the player to the game's Facebook page instead (owner request 2026-11-12).
        if (u.contains("futuregamesnetwork.mobi/") && u.endsWith("/facebooklike.html")) return FACEBOOK_PAGE;
        if (u.startsWith("market://details?")) {
            u = "https://play.google.com/store/apps/details?" + u.substring("market://details?".length());
        } else if (u.startsWith("http://")) {
            u = "https://" + u.substring("http://".length());
        }
        return allowed(u) ? u : null;
    }

    /** For Android: market:// stays as is (the Play app handles it); web links as on desktop. */
    public static String forAndroid(String url) {
        if (url != null && url.trim().startsWith("market://details?")) return url.trim();
        return forDesktop(url);
    }

    static boolean allowed(String u) {
        try {
            URI uri = new URI(u);
            if (!"https".equals(uri.getScheme()) || uri.getHost() == null) return false;
            String h = uri.getHost().toLowerCase();
            for (String a : ALLOWED_HOSTS) if (h.equals(a)) return true;
        } catch (Exception e) {
            return false;
        }
        return false;
    }
}
