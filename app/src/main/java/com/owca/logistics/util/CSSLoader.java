package com.owca.logistics.util;

import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Utility class for managing CSS file caching and retrieval
 */
public class CSSLoader {
    private static final Map<String, String> CSS_CACHE = new ConcurrentHashMap<>();

    static {
        preloadAllCSS();
    }

    /**
     * Preloads and caches all CSS files at application startup
     */
    private static void preloadAllCSS() {
        System.out.println("\n🔍 Preloading CSS files...");
        
        // Define all possible CSS files to cache
        String[] cssFiles = {
            "/css/styles.css",
            "/css/theme.css",
            "/css/admin-dashboard.css",
            "/css/courier-dashboard.css",
            "/css/login.css",
            "/css/dashboard.css",
            "/css/sidebar.css",
        };

        int cachedCount = 0;
        for (String cssPath : cssFiles) {
            URL cssUrl = CSSLoader.class.getResource(cssPath);
            if (cssUrl != null) {
                CSS_CACHE.put(cssPath, cssUrl.toExternalForm());
                cachedCount++;
                System.out.println("   ✅ Cached: " + cssPath);
            } else {
                System.out.println("  ⚠️  Not found: " + cssPath);
            }
        }

        System.out.println("🚀 CSS Cache initialized: " + cachedCount + " files cached");
    }

    /**
     * Retrieves the cached CSS URL for the given path
     *
     * @param cssPath The relative path to the CSS file
     * @return The cached CSS URL, or null if not found
     */
    public static String getCSS(String cssPath) {
        return CSS_CACHE.get(cssPath);
    }

    /**
     * Debug: Prints the current cache status
     */
    public static void printCacheStatus() {
        System.out.println("📊 CSS Cache Status:");
        CSS_CACHE.forEach((path, url) -> 
            System.out.println("  " + path + " -> " + url));
    }
}