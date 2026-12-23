package com.flexiblesoftware.wscode.editor

import android.graphics.Color
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme

object EditorThemes {

    fun createDarkScheme(): EditorColorScheme = EditorColorScheme().apply {
        setColor(EditorColorScheme.WHOLE_BACKGROUND, Color.parseColor("#1E1E1E"))
        setColor(EditorColorScheme.TEXT_NORMAL, Color.parseColor("#D4D4D4"))
        setColor(EditorColorScheme.LINE_NUMBER_BACKGROUND, Color.parseColor("#1E1E1E"))
        setColor(EditorColorScheme.LINE_NUMBER, Color.parseColor("#6E7681"))
        setColor(EditorColorScheme.LINE_NUMBER_CURRENT, Color.parseColor("#C6C6C6"))
        setColor(EditorColorScheme.LINE_DIVIDER, Color.parseColor("#2D2D30"))
        setColor(EditorColorScheme.CURRENT_LINE, Color.parseColor("#2A2D2E"))
        setColor(EditorColorScheme.SELECTION_INSERT, Color.parseColor("#4A9EFF"))
        setColor(EditorColorScheme.SELECTION_HANDLE, Color.parseColor("#4A9EFF"))
        setColor(EditorColorScheme.SELECTED_TEXT_BACKGROUND, Color.parseColor("#264F78"))
        setColor(EditorColorScheme.MATCHED_TEXT_BACKGROUND, Color.parseColor("#515C6A"))
        setColor(EditorColorScheme.KEYWORD, Color.parseColor("#569CD6"))
        setColor(EditorColorScheme.LITERAL, Color.parseColor("#CE9178"))
        setColor(EditorColorScheme.COMMENT, Color.parseColor("#6A9955"))
        setColor(EditorColorScheme.OPERATOR, Color.parseColor("#D4D4D4"))
        setColor(EditorColorScheme.FUNCTION_NAME, Color.parseColor("#DCDCAA"))
        setColor(EditorColorScheme.IDENTIFIER_NAME, Color.parseColor("#9CDCFE"))
        setColor(EditorColorScheme.ATTRIBUTE_NAME, Color.parseColor("#9CDCFE"))
        setColor(EditorColorScheme.HTML_TAG, Color.parseColor("#569CD6"))
    }

    fun createLightScheme(): EditorColorScheme = EditorColorScheme().apply {
        setColor(EditorColorScheme.WHOLE_BACKGROUND, Color.parseColor("#FFFFFF"))
        setColor(EditorColorScheme.TEXT_NORMAL, Color.parseColor("#1F2328"))
        setColor(EditorColorScheme.LINE_NUMBER_BACKGROUND, Color.parseColor("#F6F8FA"))
        setColor(EditorColorScheme.LINE_NUMBER, Color.parseColor("#8C959F"))
        setColor(EditorColorScheme.LINE_NUMBER_CURRENT, Color.parseColor("#24292F"))
        setColor(EditorColorScheme.LINE_DIVIDER, Color.parseColor("#E5E7EB"))
        setColor(EditorColorScheme.CURRENT_LINE, Color.parseColor("#F0F6FC"))
        setColor(EditorColorScheme.SELECTION_INSERT, Color.parseColor("#0969DA"))
        setColor(EditorColorScheme.SELECTION_HANDLE, Color.parseColor("#0969DA"))
        setColor(EditorColorScheme.SELECTED_TEXT_BACKGROUND, Color.parseColor("#BBDFFF"))
        setColor(EditorColorScheme.MATCHED_TEXT_BACKGROUND, Color.parseColor("#FFF8C5"))
        setColor(EditorColorScheme.KEYWORD, Color.parseColor("#CF222E"))
        setColor(EditorColorScheme.LITERAL, Color.parseColor("#0A3069"))
        setColor(EditorColorScheme.COMMENT, Color.parseColor("#6E7781"))
        setColor(EditorColorScheme.OPERATOR, Color.parseColor("#1F2328"))
        setColor(EditorColorScheme.FUNCTION_NAME, Color.parseColor("#8250DF"))
        setColor(EditorColorScheme.IDENTIFIER_NAME, Color.parseColor("#0550AE"))
        setColor(EditorColorScheme.ATTRIBUTE_NAME, Color.parseColor("#0550AE"))
        setColor(EditorColorScheme.HTML_TAG, Color.parseColor("#116329"))
    }
}
