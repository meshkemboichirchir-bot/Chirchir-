package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "designs")
data class DesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val slug: String,
    val categoryId: Long,
    val categoryName: String,
    val collectionName: String = "",
    val description: String,
    val clientName: String = "",
    val completionDate: String = "",
    /** Pipe-separated local file paths or drawable:// keys */
    val imageUris: String = "",
    val pdfFileUri: String? = null,
    val pdfFileName: String? = null,
    val isFeatured: Boolean = false,
    val isPinned: Boolean = false,
    val isPublished: Boolean = false,
    val viewCount: Long = 0,
    val seoTitle: String = "",
    val seoDescription: String = "",
    val altText: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun imageList(): List<String> =
        imageUris.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val slug: String,
    val description: String = "",
    val sortOrder: Int = 0,
    val isDefault: Boolean = false
)

@Entity(tableName = "rate_card_items")
data class RateCardItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceTitle: String,
    val categoryName: String,
    val description: String,
    val priceKes: Long,
    val isStartingPrice: Boolean = true,
    val isNegotiable: Boolean = false,
    val discountLabel: String = "",
    val discountedPriceKes: Long? = null,
    val turnaroundTime: String = "3-5 Business Days",
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val imageUri: String = "",
    val startingPriceKes: Long? = null,
    val isPopular: Boolean = false,
    val isActive: Boolean = true
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val logoUri: String = "",
    val projectDescription: String = "",
    val testimonialQuote: String = "",
    val clientPersonName: String = "",
    val clientRole: String = "",
    val websiteOrSocialUrl: String = "",
    val isFeatured: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,
    val clientName: String,
    val categoryName: String,
    val description: String,
    val projectDate: String,
    val status: String = "In Progress",
    val finalFileUri: String? = null,
    val finalFileName: String? = null,
    val imageUris: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "enquiries")
data class EnquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val senderEmail: String,
    val senderPhone: String,
    val serviceInterest: String,
    val budgetKes: String = "",
    val message: String,
    val source: String = "Contact Form",
    val status: String = "New",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "studio_profile")
data class StudioProfileEntity(
    @PrimaryKey val id: Int = 1,
    val studioName: String = "CREATIVE EMPIRE STUDIOS",
    val designerName: String = "Lead Creative Director",
    val tagline: String = "Graphic Design • Branding • Creative Media",
    val heroHeadline: String = "Crafting Iconic Visual Identities That Command Attention.",
    val heroIntro: String = "Creative Empire Studios is a full-service graphic design, branding, and digital media powerhouse based in Kenya, serving visionary brands worldwide.",
    val biography: String = "Specializing in high-impact brand architecture, editorial print systems, campaign visuals, and luxury visual storytelling tailored for modern businesses, institutions, and creators.",
    val experienceYears: String = "6+ Years",
    val creativeJourney: String = "Built from an independent graphic design desk into a multidisciplinary creative studio delivering brand identities, campaign posters, corporate stationery, and digital assets across East Africa and beyond.",
    val skills: String = "Brand Identity, Poster & Editorial Design, Logo Systems, Social Media Art Direction, Print & Packaging, Photo Retouching",
    val qualifications: String = "B.A. Design & Visual Communication • Adobe Certified Visual Design Specialist",
    val mission: String = "To elevate businesses and leaders through fearless, timeless, and strategic visual design.",
    val vision: String = "To be Africa's premier creative design empire recognized globally for precision, innovation, and measurable brand impact.",
    val phone: String = "+254 700 000 000",
    val whatsappNumber: String = "254700000000",
    val email: String = "studio@creativeempirestudios.co.ke",
    val location: String = "Nairobi, Kenya",
    val instagramUrl: String = "https://instagram.com/creativeempirestudios",
    val facebookUrl: String = "https://facebook.com/creativeempirestudios",
    val tiktokUrl: String = "https://tiktok.com/@creativeempirestudios",
    val websiteDomain: String = "https://creativeempirestudios.co.ke",
    val photoUri: String = "drawable://img_designer_portrait",
    val seoTitle: String = "CREATIVE EMPIRE STUDIOS | Graphic Design & Branding Agency Kenya",
    val seoMetaDescription: String = "Official portfolio and rate card of Creative Empire Studios — premium graphic design, logos, posters, corporate branding, and creative media in Kenya.",
    val totalSiteVisits: Long = 142
)
