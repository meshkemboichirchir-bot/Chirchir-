package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.DesignEntity
import com.example.data.local.StudioProfileEntity

object IntentActions {

    fun openWhatsApp(context: Context, whatsappNumber: String, prefilledMessage: String) {
        val digits = whatsappNumber.filter { it.isDigit() }
        val encoded = Uri.encode(prefilledMessage)
        val url = "https://wa.me/$digits?text=$encoded"
        openUrl(context, url)
    }

    fun sendEmail(context: Context, email: String, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(email)}")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Send Email")) }
            .onFailure { Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show() }
    }

    fun dialPhone(context: Context, phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}"))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show() }
    }

    fun openUrl(context: Context, url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show() }
    }

    fun shareDesign(context: Context, design: DesignEntity, profile: StudioProfileEntity) {
        val link = "${profile.websiteDomain.trimEnd('/')}/portfolio/${design.slug}"
        val shareText = buildString {
            append("${design.title} — ${profile.studioName}\n")
            append("Category: ${design.categoryName}\n\n")
            append("${design.description}\n\n")
            append("View online: $link")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${design.title} | ${profile.studioName}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Design Project"))
    }

    fun sharePlainText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }
}
