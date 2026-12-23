package com.flexiblesoftware.wscode.data

import android.content.Context
import android.content.SharedPreferences

class EditorPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("localdrive_editor_prefs", Context.MODE_PRIVATE)

    var darkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", true)
        set(value) = prefs.edit().putBoolean("dark_theme", value).apply()

    var wordWrap: Boolean
        get() = prefs.getBoolean("word_wrap", false)
        set(value) = prefs.edit().putBoolean("word_wrap", value).apply()

    var lineNumbers: Boolean
        get() = prefs.getBoolean("line_numbers", true)
        set(value) = prefs.edit().putBoolean("line_numbers", value).apply()

    var fontSizeSp: Int
        get() = prefs.getInt("font_size_sp", 14)
        set(value) = prefs.edit().putInt("font_size_sp", value.coerceIn(10, 26)).apply()
}
