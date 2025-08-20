package com.project.autobrowse.data

import android.content.Context
import android.util.Log
import android.webkit.CookieManager
import androidx.core.content.edit

object CookieStorage {
    private const val PREFS_NAME = "cookies_prefs"
    private const val TAG = "CookieStorage"

    fun saveCookies(context: Context, url: String) {
        try {
            val cookieManager = CookieManager.getInstance()
            val cookies = cookieManager.getCookie(url)

            if (!cookies.isNullOrEmpty()) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit {
                        putString(getKeyForUrl(url), cookies)
                    }
                Log.d(TAG, "Saved cookies for: $url")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving cookies for $url", e)
        }
    }

    fun restoreCookies(context: Context, url: String) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val cookies = prefs.getString(getKeyForUrl(url), null)

            if (!cookies.isNullOrEmpty()) {
                val cookieManager = CookieManager.getInstance()
                cookies.split(";").forEach { cookie ->
                    val trimmedCookie = cookie.trim()
                    if (trimmedCookie.isNotEmpty()) {
                        cookieManager.setCookie(url, trimmedCookie)
                    }
                }
                cookieManager.flush()
                Log.d(TAG, "Restored cookies for: $url")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error restoring cookies for $url", e)
        }
    }

    fun clearCookies(context: Context, url: String? = null) {
        try {
            if (url != null) {
                // Clear cookies for specific URL
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit {
                        remove(getKeyForUrl(url))
                    }
                CookieManager.getInstance().setCookie(url, "")
            } else {
                // Clear all cookies
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit {
                        clear()
                    }
                CookieManager.getInstance().removeAllCookies(null)
            }
            CookieManager.getInstance().flush()
            Log.d(TAG, "Cleared cookies${if (url != null) " for: $url" else " (all)"}")
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing cookies", e)
        }
    }

    private fun getKeyForUrl(url: String): String {
        // Create a safe key from URL by removing special characters
        return url.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    }
}