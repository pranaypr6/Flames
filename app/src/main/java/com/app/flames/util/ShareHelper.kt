package com.app.flames.util

import android.content.Context
import android.content.Intent

object ShareHelper {
    fun shareResult(context: Context, yourName: String, partnerName: String, resultType: FlamesResultType, percentage: Int) {
        val shareText = """
            🔥 FLAMES Compatibility Result 🔥
            
            💖 $yourName + $partnerName
            ✨ Result: ${resultType.title} ${resultType.emoji}
            📊 Match Score: $percentage%
            
            "${resultType.description}"
            
            Check out FLAMES on Google Play:
            https://play.google.com/store/apps/details?id=com.app.flames
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "FLAMES Match Result")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share FLAMES Result"))
    }
}
