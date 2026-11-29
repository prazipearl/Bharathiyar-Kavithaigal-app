package com.bulkpe.bharathi.services.sharing

import android.content.Context
import android.content.Intent

object ShareManager {

    fun sharePoem(context: Context, title: String, poem: String) {
        val shareText = buildString {
            appendLine("📜 $title")
            appendLine()
            appendLine(poem)
            appendLine()
            appendLine("— மகாகவி சுப்பிரமணிய பாரதியார்")
            appendLine()
            appendLine("📱 பாரதியார் கவிதைகள் App")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, "கவிதையைப் பகிரவும் — Share Poem")

        if (sendIntent.resolveActivity(context.packageManager) != null || true) {
            context.startActivity(shareIntent)
        }
    }
}
