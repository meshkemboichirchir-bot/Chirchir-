package com.example.data.local

object SeedData {

    fun slugify(input: String): String =
        input.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "design-item" }

    suspend fun ensureSeeded(dao: StudioDao) {
        if (dao.getStudioProfile() == null) {
            dao.upsertStudioProfile(StudioProfileEntity())
        }

        if (dao.getCategoryCount() == 0) {
            val defaultCategories = listOf(
                "Posters and Flyers",
                "Branding and Logo Design",
                "Business Cards",
                "Social Media Graphics",
                "Church and Religious Designs",
                "Political Campaign Designs",
                "Event Posters",
                "Banners and Invitations",
                "Certificates",
                "Corporate Designs",
                "Photo Editing and Manipulation",
                "Other Creative Projects"
            ).mapIndexed { index, name ->
                CategoryEntity(
                    name = name,
                    slug = slugify(name),
                    description = "Curated $name showcase by Creative Empire Studios.",
                    sortOrder = index + 1,
                    isDefault = true
                )
            }
            dao.insertCategories(defaultCategories)
        }

        if (dao.getDesignCount() == 0) {
            val now = System.currentTimeMillis()
            val sampleDesigns = listOf(
                DesignEntity(
                    title = "Aurelia Executive Identity Suite",
                    slug = "aurelia-executive-identity-suite",
                    categoryId = 2,
                    categoryName = "Branding and Logo Design",
                    collectionName = "Sample Showcase",
                    description = "Sample portfolio item: Complete executive stationery system featuring gold foil monogram, letterheads, matte black business cards, and brand guidelines manual. Replace or edit anytime in Admin.",
                    clientName = "Sample Showcase",
                    completionDate = "2026-10",
                    imageUris = "drawable://img_portfolio_branding",
                    isFeatured = true,
                    isPinned = true,
                    isPublished = true,
                    viewCount = 48,
                    seoTitle = "Executive Brand Identity & Gold Foil Stationery | Creative Empire Studios",
                    seoDescription = "Luxury corporate branding, monogram logo system, and matte black gold-foil business cards.",
                    altText = "Matte black and metallic gold embossed brand identity folder and business cards",
                    createdAt = now - 86_400_000L * 10,
                    updatedAt = now - 86_400_000L * 2
                ),
                DesignEntity(
                    title = "Modernist Editorial Exhibition Poster",
                    slug = "modernist-editorial-exhibition-poster",
                    categoryId = 1,
                    categoryName = "Posters and Flyers",
                    collectionName = "Sample Showcase",
                    description = "Sample portfolio item: High-contrast gallery poster blending Swiss grid discipline with metallic gold accents and editorial typography. Edit or replace in Admin.",
                    clientName = "Sample Showcase",
                    completionDate = "2026-11",
                    imageUris = "drawable://img_portfolio_poster",
                    isFeatured = true,
                    isPinned = false,
                    isPublished = true,
                    viewCount = 34,
                    seoTitle = "Editorial Exhibition Poster Design | Creative Empire Studios",
                    seoDescription = "Modernist graphic design poster in black, ivory, and metallic gold.",
                    altText = "Framed black, white, and gold modernist exhibition poster under gallery spotlight",
                    createdAt = now - 86_400_000L * 7,
                    updatedAt = now - 86_400_000L * 1
                ),
                DesignEntity(
                    title = "Empire Liquid Gold Visual Key Art",
                    slug = "empire-liquid-gold-visual-key-art",
                    categoryId = 10,
                    categoryName = "Corporate Designs",
                    collectionName = "Sample Showcase",
                    description = "Sample portfolio item: Bespoke architectural black-and-gold hero art crafted for digital campaigns, keynote backdrops, and premium web headers.",
                    clientName = "Sample Showcase",
                    completionDate = "2026-12",
                    imageUris = "drawable://img_hero_studio",
                    isFeatured = true,
                    isPinned = false,
                    isPublished = true,
                    viewCount = 29,
                    seoTitle = "Corporate Key Visual & Architectural Gold Art | Creative Empire Studios",
                    seoDescription = "Bespoke dark-and-gold digital key art for premium corporate brands.",
                    altText = "Architectural obsidian black planes with flowing liquid metallic gold ribbons",
                    createdAt = now - 86_400_000L * 4,
                    updatedAt = now
                )
            )
            sampleDesigns.forEach { dao.upsertDesign(it) }
        }

        if (dao.getServiceCount() == 0) {
            val sampleServices = listOf(
                ServiceEntity(
                    title = "Brand Identity & Logo Systems",
                    description = "Logo suites, typography hierarchy, color architecture, and complete brand guidelines.",
                    imageUri = "drawable://img_portfolio_branding",
                    startingPriceKes = 15000,
                    isPopular = true,
                    isActive = true
                ),
                ServiceEntity(
                    title = "Event, Church & Campaign Posters",
                    description = "High-converting digital and print-ready posters, flyers, banners, and invitations.",
                    imageUri = "drawable://img_portfolio_poster",
                    startingPriceKes = 2500,
                    isPopular = true,
                    isActive = true
                ),
                ServiceEntity(
                    title = "Corporate & Social Media Suites",
                    description = "Company profiles, annual reports, pitch decks, certificates, and monthly social kits.",
                    imageUri = "drawable://img_hero_studio",
                    startingPriceKes = 8000,
                    isPopular = true,
                    isActive = true
                )
            )
            sampleServices.forEach { dao.upsertService(it) }
        }

        if (dao.getRateCardCount() == 0) {
            val sampleRates = listOf(
                RateCardItemEntity(
                    serviceTitle = "Logo Design & Brand Mark",
                    categoryName = "Branding and Logo Design",
                    description = "3 initial concepts, vector source files (AI/PDF/SVG), and transparent PNG exports.",
                    priceKes = 15000,
                    isStartingPrice = true,
                    isNegotiable = true,
                    discountLabel = "Starter Package",
                    turnaroundTime = "4-6 Business Days",
                    sortOrder = 1
                ),
                RateCardItemEntity(
                    serviceTitle = "Event / Church / Campaign Poster",
                    categoryName = "Posters and Flyers",
                    description = "Print-ready CMYK + social-ready HD format with up to 3 revision rounds.",
                    priceKes = 2500,
                    isStartingPrice = true,
                    isNegotiable = false,
                    discountLabel = "",
                    turnaroundTime = "24-48 Hours",
                    sortOrder = 2
                ),
                RateCardItemEntity(
                    serviceTitle = "Executive Business Card Design",
                    categoryName = "Business Cards",
                    description = "Double-sided luxury layout prepared for matte, spot-UV, or gold foil print.",
                    priceKes = 3500,
                    isStartingPrice = true,
                    isNegotiable = false,
                    discountLabel = "",
                    turnaroundTime = "2 Business Days",
                    sortOrder = 3
                ),
                RateCardItemEntity(
                    serviceTitle = "Social Media Graphics Pack (10 Designs)",
                    categoryName = "Social Media Graphics",
                    description = "Cohesive Instagram, Facebook, and TikTok promotional carousel & story templates.",
                    priceKes = 12000,
                    isStartingPrice = false,
                    isNegotiable = true,
                    discountLabel = "15% Bundle Save",
                    discountedPriceKes = 10200,
                    turnaroundTime = "5 Business Days",
                    sortOrder = 4
                ),
                RateCardItemEntity(
                    serviceTitle = "Corporate Profile / Brochure (Up to 12 Pages)",
                    categoryName = "Corporate Designs",
                    description = "Editorial layout, infographics, typography styling, and interactive PDF export.",
                    priceKes = 18000,
                    isStartingPrice = true,
                    isNegotiable = true,
                    discountLabel = "",
                    turnaroundTime = "5-7 Business Days",
                    sortOrder = 5
                ),
                RateCardItemEntity(
                    serviceTitle = "Certificates & Official Invitations",
                    categoryName = "Certificates",
                    description = "Bespoke crest framing, gold borders, and print-ready high-DPI PDF.",
                    priceKes = 3000,
                    isStartingPrice = true,
                    isNegotiable = false,
                    discountLabel = "",
                    turnaroundTime = "48 Hours",
                    sortOrder = 6
                )
            )
            sampleRates.forEach { dao.upsertRateCardItem(it) }
        }
    }
}
