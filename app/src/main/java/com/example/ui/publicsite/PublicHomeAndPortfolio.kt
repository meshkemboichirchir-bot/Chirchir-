package com.example.ui.publicsite

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DesignEntity
import com.example.data.local.StudioProfileEntity
import com.example.ui.StudioUiState
import com.example.ui.components.DesignGalleryCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioImage
import com.example.ui.components.StudioLogoMark
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.GoldSubtle
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory
import com.example.util.IntentActions
import com.example.util.PdfExporter
import com.example.util.SeoGenerator
import kotlinx.coroutines.launch

@Composable
fun PublicHomePage(
    state: StudioUiState,
    onHireMe: () -> Unit,
    onExplorePortfolio: () -> Unit,
    onOpenDesign: (DesignEntity) -> Unit,
    onNavigateSection: (PublicSection) -> Unit
) {
    val featuredDesigns = remember(state.publishedDesigns) {
        val highlighted = state.publishedDesigns.filter { it.isFeatured || it.isPinned }
        (highlighted.ifEmpty { state.publishedDesigns }).take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // HERO SECTION
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                StudioImage(
                    uri = "drawable://img_hero_studio",
                    contentDescription = "Creative Empire Studios hero artwork",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    ObsidianBlack.copy(alpha = 0.72f),
                                    ObsidianBlack
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudioLogoMark(size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = state.profile.studioName,
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldHighlight
                            )
                            Text(
                                text = state.profile.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmIvory
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = state.profile.heroHeadline,
                        style = MaterialTheme.typography.displayMedium,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = state.profile.heroIntro,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmIvory,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Hire Me",
                            onClick = onHireMe,
                            modifier = Modifier.weight(1f),
                            testTag = "hero_hire_me_button"
                        )
                        GoldOutlinedButton(
                            text = "Explore My Portfolio",
                            onClick = onExplorePortfolio,
                            modifier = Modifier.weight(1.3f),
                            testTag = "hero_explore_portfolio_button"
                        )
                    }
                }
            }
        }

        // STUDIO METRICS STRIP
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    value = state.publishedDesigns.size.toString(),
                    label = "Published Works",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    value = state.categories.size.toString(),
                    label = "Specialties",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    value = state.profile.experienceYears,
                    label = "Experience",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // FEATURED DESIGN PROJECTS
        item {
            Spacer(Modifier.height(12.dp))
            SectionHeader(
                eyebrow = "Selected Showcase",
                title = "Featured Design Projects",
                subtitle = "Signature identity systems, editorial posters, and corporate visuals.",
                actionLabel = "View All",
                onAction = onExplorePortfolio,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(14.dp))
        }

        if (featuredDesigns.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Collections,
                    title = "Portfolio Showcase Updating",
                    message = "Published designs will appear here automatically once published from the Studio Admin.",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featuredDesigns, key = { it.id }) { design ->
                        DesignGalleryCard(
                            design = design,
                            onClick = { onOpenDesign(design) },
                            modifier = Modifier.width(285.dp)
                        )
                    }
                }
            }
        }

        // POPULAR SERVICES
        item {
            Spacer(Modifier.height(28.dp))
            GoldDivider(Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(22.dp))
            SectionHeader(
                eyebrow = "Capabilities",
                title = "Popular Studio Services",
                actionLabel = "Rate Card",
                onAction = { onNavigateSection(PublicSection.RATE_CARD) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.activeServices.take(3).forEach { service ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateSection(PublicSection.SERVICES) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudioImage(
                                uri = service.imageUri.ifBlank { "drawable://img_hero_studio" },
                                contentDescription = service.title,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(service.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    service.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                service.startingPriceKes?.let { price ->
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "From ${SeoGenerator.formatKes(price)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldHighlight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SELECTED CLIENTS (ONLY WHEN USER HAS ADDED REAL CLIENTS)
        item {
            Spacer(Modifier.height(28.dp))
            SectionHeader(
                eyebrow = "Collaborations",
                title = "Selected Clients",
                actionLabel = "All Clients",
                onAction = { onNavigateSection(PublicSection.CLIENTS) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            val featuredClients = state.clients.filter { it.isFeatured }
            if (featuredClients.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.Business,
                    title = "Client Showcase Ready",
                    message = "Verified partner companies added via Admin Dashboard appear here. Ready to collaborate on your brand?",
                    actionLabel = "Start a Project",
                    onAction = onHireMe,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredClients, key = { it.id }) { client ->
                        Surface(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onNavigateSection(PublicSection.CLIENTS) },
                            shape = RoundedCornerShape(14.dp),
                            color = CharcoalSurface,
                            border = BorderStroke(1.dp, BorderHairline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (client.logoUri.isNotBlank()) {
                                        StudioImage(
                                            uri = client.logoUri,
                                            contentDescription = "${client.companyName} logo",
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Text(
                                        client.companyName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (client.projectDescription.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        client.projectDescription,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineLarge, color = GoldHighlight)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
        }
    }
}

@Composable
fun PublicPortfolioPage(
    state: StudioUiState,
    initialCategoryFilter: String?,
    onClearInitialFilter: () -> Unit,
    onOpenDesign: (DesignEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategoryFilter) {
        mutableStateOf(initialCategoryFilter ?: "All")
    }

    val filteredDesigns = remember(state.publishedDesigns, searchQuery, selectedCategory) {
        state.publishedDesigns.filter { design ->
            val matchesCat = selectedCategory == "All" || design.categoryName.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesSearch = q.isBlank() ||
                design.title.contains(q, ignoreCase = true) ||
                design.description.contains(q, ignoreCase = true) ||
                design.categoryName.contains(q, ignoreCase = true) ||
                design.collectionName.contains(q, ignoreCase = true)
            matchesCat && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("PORTFOLIO GALLERY", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                    Text("Published Creative Works", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                }
                GoldOutlinedButton(
                    text = "PDF",
                    icon = Icons.Filled.Download,
                    testTag = "export_portfolio_pdf_button",
                    onClick = {
                        scope.launch {
                            PdfExporter.exportPortfolioPdf(context, state.profile, state.publishedDesigns)
                                .onSuccess { file ->
                                    PdfExporter.shareOrOpenFile(
                                        context,
                                        file,
                                        "application/pdf",
                                        "Share Creative Empire Portfolio PDF"
                                    )
                                }
                                .onFailure {
                                    Toast.makeText(context, "Could not generate PDF", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search logos, posters, collections...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search portfolio", tint = GoldMetallic) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = CharcoalSurface,
                    unfocusedContainerColor = CharcoalSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portfolio_search_input")
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val categoryNames = listOf("All") + state.categories.map { it.name }
                categoryNames.forEach { catName ->
                    val selected = selectedCategory == catName
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCategory = catName
                            onClearInitialFilter()
                        },
                        label = { Text(catName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldMetallic,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = CharcoalSurface,
                            labelColor = WarmIvory
                        )
                    )
                }
            }
        }

        if (filteredDesigns.isEmpty()) {
            Box(modifier = Modifier.padding(20.dp)) {
                EmptyStateCard(
                    icon = Icons.Filled.AutoAwesome,
                    title = "No Matching Designs",
                    message = "Try clearing your search or selecting another category.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        searchQuery = ""
                        selectedCategory = "All"
                        onClearInitialFilter()
                    }
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredDesigns, key = { it.id }) { design ->
                    DesignGalleryCard(
                        design = design,
                        onClick = { onOpenDesign(design) }
                    )
                }
            }
        }
    }
}

@Composable
fun DesignDetailScreen(
    design: DesignEntity,
    profile: StudioProfileEntity,
    relatedDesigns: List<DesignEntity>,
    onBack: () -> Unit,
    onOpenRelated: (DesignEntity) -> Unit
) {
    val context = LocalContext.current
    val images = remember(design) {
        design.imageList().ifEmpty { listOf("drawable://img_hero_studio") }
    }
    var activeImageIndex by remember(design.id) { mutableStateOf(0) }
    var zoomScale by remember(design.id) { mutableFloatStateOf(1f) }
    var isZoomModalOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // Top action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("design_detail_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }
            Row {
                IconButton(onClick = { isZoomModalOpen = true }) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom artwork", tint = GoldHighlight)
                }
                IconButton(onClick = { IntentActions.shareDesign(context, design, profile) }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share project", tint = GoldHighlight)
                }
            }
        }

        // Main artwork viewer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(18.dp))
                .background(ElevatedCharcoal)
                .clickable { isZoomModalOpen = true }
        ) {
            StudioImage(
                uri = images[activeImageIndex.coerceIn(0, images.lastIndex)],
                contentDescription = design.altText.ifBlank { design.title },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (images.size > 1) {
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(images.size) { index ->
                    StudioImage(
                        uri = images[index],
                        contentDescription = "Design image ${index + 1}",
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeImageIndex = index }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(design.categoryName)
                if (design.collectionName.isNotBlank()) {
                    StatusBadge(design.collectionName, containerColor = ElevatedCharcoal, contentColor = WarmIvory)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(design.title, style = MaterialTheme.typography.displayMedium, color = PureWhite)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Completed ${design.completionDate.ifBlank { "Recently" }} • ${design.viewCount} views",
                style = MaterialTheme.typography.labelSmall,
                color = GoldMetallic
            )
            if (design.clientName.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Client / Brief: ${design.clientName}", style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
            }
            Spacer(Modifier.height(16.dp))
            Text(design.description, style = MaterialTheme.typography.bodyLarge, color = WarmIvory)

            Spacer(Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("SEO & PUBLIC URL", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${profile.websiteDomain.trimEnd('/')}/portfolio/${design.slug}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite
                    )
                }
            }

            if (!design.pdfFileUri.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                GoldOutlinedButton(
                    text = "Open Attached PDF (${design.pdfFileName ?: "Presentation.pdf"})",
                    icon = Icons.Filled.PictureAsPdf,
                    onClick = { PdfExporter.viewPdfFile(context, design.pdfFileUri) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GoldPrimaryButton(
                    text = "Request Similar Design",
                    icon = Icons.Outlined.Chat,
                    onClick = {
                        IntentActions.openWhatsApp(
                            context,
                            profile.whatsappNumber,
                            "Hello ${profile.studioName}, I saw '${design.title}' (${design.categoryName}) in your portfolio and would like a quotation."
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                GoldOutlinedButton(
                    text = "Share",
                    icon = Icons.Filled.Share,
                    onClick = { IntentActions.shareDesign(context, design, profile) }
                )
            }

            if (relatedDesigns.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                GoldDivider()
                Spacer(Modifier.height(18.dp))
                SectionHeader(eyebrow = "More Work", title = "Related Designs")
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(relatedDesigns, key = { it.id }) { related ->
                        DesignGalleryCard(
                            design = related,
                            onClick = { onOpenRelated(related) },
                            modifier = Modifier.width(240.dp)
                        )
                    }
                }
            }
        }
    }

    if (isZoomModalOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack.copy(alpha = 0.96f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(1f, 4f)
                    }
                }
        ) {
            StudioImage(
                uri = images[activeImageIndex.coerceIn(0, images.lastIndex)],
                contentDescription = design.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale)
            )
            IconButton(
                onClick = {
                    zoomScale = 1f
                    isZoomModalOpen = false
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .background(CharcoalSurface, CircleShape)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close zoom", tint = PureWhite)
            }
        }
    }
}
