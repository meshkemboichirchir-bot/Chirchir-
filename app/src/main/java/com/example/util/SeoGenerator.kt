package com.example.util

import com.example.data.local.DesignEntity
import com.example.data.local.StudioProfileEntity
import java.text.NumberFormat
import java.util.Locale

object SeoGenerator {

    fun formatKes(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "KES ${formatter.format(amount)}"
    }

    fun generateRobotsTxt(profile: StudioProfileEntity): String {
        val domain = profile.websiteDomain.trimEnd('/')
        return """
            User-agent: *
            Allow: /
            Disallow: /admin
            Disallow: /admin/

            Sitemap: $domain/sitemap.xml
        """.trimIndent()
    }

    fun generateSitemapXml(
        profile: StudioProfileEntity,
        publishedDesigns: List<DesignEntity>
    ): String {
        val domain = profile.websiteDomain.trimEnd('/')
        val staticPaths = listOf(
            "" to "1.0",
            "/about" to "0.8",
            "/portfolio" to "0.95",
            "/categories" to "0.85",
            "/services" to "0.9",
            "/rate-card" to "0.9",
            "/clients" to "0.75",
            "/testimonials" to "0.75",
            "/contact" to "0.85"
        )
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">""")
        for ((path, priority) in staticPaths) {
            sb.appendLine("  <url>")
            sb.appendLine("    <loc>$domain$path</loc>")
            sb.appendLine("    <changefreq>weekly</changefreq>")
            sb.appendLine("    <priority>$priority</priority>")
            sb.appendLine("  </url>")
        }
        for (design in publishedDesigns) {
            sb.appendLine("  <url>")
            sb.appendLine("    <loc>$domain/portfolio/${design.slug}</loc>")
            sb.appendLine("    <changefreq>monthly</changefreq>")
            sb.appendLine("    <priority>0.8</priority>")
            sb.appendLine("  </url>")
        }
        sb.append("</urlset>")
        return sb.toString()
    }

    fun generateSchemaOrgJsonLd(
        profile: StudioProfileEntity,
        publishedDesigns: List<DesignEntity>
    ): String {
        val domain = profile.websiteDomain.trimEnd('/')
        val worksJson = publishedDesigns.take(10).joinToString(",\n    ") { design ->
            """
            {
              "@type": "CreativeWork",
              "name": "${escapeJson(design.title)}",
              "url": "$domain/portfolio/${design.slug}",
              "genre": "${escapeJson(design.categoryName)}",
              "description": "${escapeJson(design.seoDescription.ifBlank { design.description })}"
            }
            """.trimIndent()
        }
        return """
            {
              "@context": "https://schema.org",
              "@type": "ProfessionalService",
              "name": "${escapeJson(profile.studioName)}",
              "url": "$domain",
              "email": "${escapeJson(profile.email)}",
              "telephone": "${escapeJson(profile.phone)}",
              "address": {
                "@type": "PostalAddress",
                "addressLocality": "${escapeJson(profile.location)}",
                "addressCountry": "KE"
              },
              "founder": {
                "@type": "Person",
                "name": "${escapeJson(profile.designerName)}",
                "jobTitle": "Creative Director & Graphic Designer"
              },
              "sameAs": [
                "${escapeJson(profile.instagramUrl)}",
                "${escapeJson(profile.facebookUrl)}",
                "${escapeJson(profile.tiktokUrl)}"
              ],
              "workExample": [
                $worksJson
              ]
            }
        """.trimIndent()
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")
}
