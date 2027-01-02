package com.yeditepe.lostandfound.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Safe Android Intent helpers for contacting an item's poster directly via email or dialer.
 */
object ContactIntentHelper {

    fun launchEmailIntent(
        context: Context,
        recipientEmail: String,
        itemTitle: String
    ): Boolean {
        if (recipientEmail.isBlank()) return false
        val subject = Uri.encode("Yeditepe Lost & Found: $itemTitle")
        val body = Uri.encode(
            "Hi,\n\nI'm reaching out regarding \"$itemTitle\" posted on Yeditepe Lost & Found."
        )
        val mailtoUri = Uri.parse("mailto:${recipientEmail.trim()}?subject=$subject&body=$body")
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = mailtoUri
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun launchDialIntent(
        context: Context,
        phoneNumber: String
    ): Boolean {
        if (phoneNumber.isBlank()) return false
        val dialUri = Uri.parse("tel:${phoneNumber.trim()}")
        val intent = Intent(Intent.ACTION_DIAL, dialUri)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
