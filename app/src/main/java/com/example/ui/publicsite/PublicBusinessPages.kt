package com.example.ui.publicsite

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ui.StudioUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioImage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldSuccess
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
fun PublicCategoriesPage(
    state: StudioUiState,
    onSelectCategory: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Disciplines",
                title = "Design Categories",
                subtitle = "Explore specialized graphic and creative media sections."
            )
            Spacer(Modifier.height(6.dp))
        }
        items(state.categories, key = { it.id }) { category ->
            val count = state.publishedDesigns.count { it.categoryName.equals(category.name, ignoreCase = true) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCategory(category.name) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldSubtle,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Category, contentDescription = null, tint = GoldMetallic)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(category.name, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        if (category.description.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(category.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                    StatusBadge("$count Works")
                }
            }
        }
    }
}

@Composable
fun PublicServicesPage(
    state: StudioUiState,
    onHireForService: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Studio Offerings",
                title = "Our Creative Services",
                subtitle = "Tailored graphic design, branding, and visual production."
            )
        }
        items(state.activeServices, key = { it.id }) { service ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column {
                    StudioImage(
                        uri = service.imageUri.ifBlank { "drawable://img_hero_studio" },
                        contentDescription = service.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(service.title, style = MaterialTheme.typography.titleLarge, color = PureWhite, modifier = Modifier.weight(1f))
                            if (service.isPopular) {
                                StatusBadge("Popular")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(service.description, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = service.startingPriceKes?.let { "From ${SeoGenerator.formatKes(it)}" } ?: "Custom Quote",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldHighlight
                            )
                            GoldPrimaryButton(
                                text = "Request Quote",
                                onClick = { onHireForService(service.title) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PublicRateCardPage(
    state: StudioUiState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Transparent Pricing",
                title = "Official Rate Card (KES)",
                subtitle = "Kenyan Shillings pricing with package options and flexible scopes."
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "Download Rate Card PDF",
                    icon = Icons.Filled.Download,
                    testTag = "download_rate_card_pdf",
                    onClick = {
                        scope.launch {
                            PdfExporter.exportRateCardPdf(context, state.profile, state.activeRateCard)
                                .onSuccess { file ->
                                    PdfExporter.shareOrOpenFile(
                                        context,
                                        file,
                                        "application/pdf",
                                        "Share Creative Empire Rate Card PDF"
                                    )
                                }
                                .onFailure {
                                    Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        items(state.activeRateCard, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.categoryName.uppercase(), style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                            Spacer(Modifier.height(4.dp))
                            Text(item.serviceTitle, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            val activePrice = item.discountedPriceKes ?: item.priceKes
                            Text(
                                text = (if (item.isStartingPrice) "From " else "") + SeoGenerator.formatKes(activePrice),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldHighlight,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.discountedPriceKes != null) {
                                Text(
                                    text = SeoGenerator.formatKes(item.priceKes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(item.turnaroundTime, containerColor = ElevatedCharcoal, contentColor = WarmIvory)
                        if (item.isNegotiable) {
                            StatusBadge("Negotiable")
                        }
                        if (item.discountLabel.isNotBlank()) {
                            StatusBadge(item.discountLabel, containerColor = EmeraldSuccess.copy(alpha = 0.16f), contentColor = EmeraldSuccess)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GoldSubtle,
                border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Need a Custom Package or Retainer?", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Request a tailored quotation directly via WhatsApp or Email.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvory
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "WhatsApp Quote",
                            icon = Icons.Outlined.Chat,
                            onClick = {
                                IntentActions.openWhatsApp(
                                    context,
                                    state.profile.whatsappNumber,
                                    "Hello ${state.profile.studioName}, I viewed your Rate Card and would like to request a custom quotation."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GoldOutlinedButton(
                            text = "Email",
                            icon = Icons.Filled.Email,
                            onClick = {
                                IntentActions.sendEmail(
                                    context,
                                    state.profile.email,
                                    "Quotation Request - ${state.profile.studioName}",
                                    "Hello, I would like to request a design quotation based on your rate card."
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PublicClientsPage(state: StudioUiState) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Trusted Partnerships",
                title = "Companies & Clients I've Worked With",
                subtitle = "Verified organizations, ministries, campaigns, and entrepreneurs served by the studio."
            )
        }
        if (state.clients.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Business,
                    title = "No Clients Added Yet",
                    message = "Company logos, project descriptions, and external links added in the Admin Dashboard will display here."
                )
            }
        } else {
            items(state.clients, key = { it.id }) { client ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (client.logoUri.isNotBlank()) {
                                StudioImage(
                                    uri = client.logoUri,
                                    contentDescription = "${client.companyName} logo",
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(client.companyName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                if (client.isFeatured) {
                                    Spacer(Modifier.height(4.dp))
                                    StatusBadge("Featured Partner")
                                }
                            }
                        }
                        if (client.projectDescription.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(client.projectDescription, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                        }
                        if (client.websiteOrSocialUrl.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            GoldOutlinedButton(
                                text = "Visit Website / Social",
                                icon = Icons.Filled.Language,
                                onClick = { IntentActions.openUrl(context, client.websiteOrSocialUrl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PublicTestimonialsPage(state: StudioUiState) {
    val withQuotes = remember(state.clients) {
        state.clients.filter { it.testimonialQuote.isNotBlank() }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Client Voices",
                title = "Testimonials",
                subtitle = "Authentic feedback entered directly from real client collaborations."
            )
        }
        if (withQuotes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.FormatQuote,
                    title = "No Testimonials Published Yet",
                    message = "Client endorsements added in the Admin Client Manager will appear here."
                )
            }
        } else {
            items(withQuotes, key = { it.id }) { client ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Icon(Icons.Filled.FormatQuote, contentDescription = null, tint = GoldMetallic, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "\"${client.testimonialQuote}\"",
                            style = MaterialTheme.typography.bodyLarge,
                            fontStyle = FontStyle.Italic,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = client.clientPersonName.ifBlank { client.companyName },
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldHighlight
                        )
                        if (client.clientRole.isNotBlank()) {
                            Text(
                                text = "${client.clientRole} • ${client.companyName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicAboutPage(
    state: StudioUiState,
    onContactClick: () -> Unit
) {
    val context = LocalContext.current
    val p = state.profile
    val skills = remember(p.skills) {
        p.skills.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(eyebrow = "About The Studio", title = p.studioName)

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                StudioImage(
                    uri = p.photoUri.ifBlank { "drawable://img_designer_portrait" },
                    contentDescription = p.designerName,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(p.designerName, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("${p.experienceYears} Experience • ${p.location}", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                    Spacer(Modifier.height(6.dp))
                    Text(p.qualifications, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                }
            }
        }

        InfoBlock("Biography", p.biography)
        InfoBlock("Creative Journey", p.creativeJourney)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoBlock("Mission", p.mission, modifier = Modifier.weight(1f))
            InfoBlock("Vision", p.vision, modifier = Modifier.weight(1f))
        }

        if (skills.isNotEmpty()) {
            Column {
                Text("CORE SKILLS", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { skill ->
                        AssistChip(
                            onClick = {},
                            label = { Text(skill, color = WarmIvory) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = ElevatedCharcoal),
                            border = BorderStroke(1.dp, BorderHairline)
                        )
                    }
                }
            }
        }

        GoldDivider()
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldPrimaryButton(text = "Work With Us", onClick = onContactClick, modifier = Modifier.weight(1f))
            GoldOutlinedButton(
                text = "Instagram",
                icon = Icons.Filled.Public,
                onClick = { IntentActions.openUrl(context, p.instagramUrl) }
            )
        }
    }
}

@Composable
private fun InfoBlock(title: String, body: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicContactPage(
    state: StudioUiState,
    preselectedService: String?,
    onSubmitEnquiry: (
        name: String,
        email: String,
        phone: String,
        service: String,
        budget: String,
        message: String,
        onDone: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val p = state.profile

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var serviceInterest by remember(preselectedService) {
        mutableStateOf(preselectedService ?: state.activeServices.firstOrNull()?.title ?: "Branding & Logo Design")
    }
    var budgetKes by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var serviceExpanded by remember { mutableStateOf(false) }
    var submittedBanner by remember { mutableStateOf(false) }

    val serviceOptions = remember(state.activeServices, state.categories) {
        (state.activeServices.map { it.title } + state.categories.map { it.name }).distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            eyebrow = "Let's Build Your Brand",
            title = "Contact Creative Empire Studios",
            subtitle = "Reach out directly on WhatsApp, email, phone, or send your project brief below."
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldPrimaryButton(
                text = "WhatsApp Now",
                icon = Icons.Outlined.Chat,
                onClick = {
                    IntentActions.openWhatsApp(
                        context,
                        p.whatsappNumber,
                        "Hello ${p.studioName}, I would like to discuss a design project."
                    )
                },
                modifier = Modifier.weight(1f),
                testTag = "contact_whatsapp_button"
            )
            GoldOutlinedButton(
                text = "Call Studio",
                icon = Icons.Filled.Call,
                onClick = { IntentActions.dialPhone(context, p.phone) }
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ContactRow(Icons.Filled.Email, p.email) {
                    IntentActions.sendEmail(context, p.email, "Project Enquiry - ${p.studioName}", "")
                }
                ContactRow(Icons.Filled.Call, p.phone) {
                    IntentActions.dialPhone(context, p.phone)
                }
                ContactRow(Icons.Filled.LocationOn, p.location) {}
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlinedButton("Instagram", { IntentActions.openUrl(context, p.instagramUrl) }, Modifier.weight(1f))
                    GoldOutlinedButton("Facebook", { IntentActions.openUrl(context, p.facebookUrl) }, Modifier.weight(1f))
                    GoldOutlinedButton("TikTok", { IntentActions.openUrl(context, p.tiktokUrl) }, Modifier.weight(1f))
                }
            }
        }

        GoldDivider()

        Text("PROJECT ENQUIRY FORM", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
        if (submittedBanner) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldSuccess.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmeraldSuccess)
            ) {
                Text(
                    text = "Enquiry saved! Our studio team has received your brief and will respond shortly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldMetallic,
            unfocusedBorderColor = BorderHairline,
            focusedContainerColor = CharcoalSurface,
            unfocusedContainerColor = CharcoalSurface
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Full Name *") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("enquiry_name_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone / WhatsApp *") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }

        ExposedDropdownMenuBox(
            expanded = serviceExpanded,
            onExpandedChange = { serviceExpanded = !serviceExpanded }
        ) {
            OutlinedTextField(
                value = serviceInterest,
                onValueChange = {},
                readOnly = true,
                label = { Text("Design Service Needed") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = serviceExpanded) },
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = serviceExpanded,
                onDismissRequest = { serviceExpanded = false }
            ) {
                serviceOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            serviceInterest = option
                            serviceExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = budgetKes,
            onValueChange = { budgetKes = it },
            label = { Text("Estimated Budget (KES)") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Project Brief & Timeline *") },
            minLines = 3,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("enquiry_message_input")
        )

        GoldPrimaryButton(
            text = "Submit Enquiry",
            icon = Icons.AutoMirrored.Filled.Send,
            testTag = "submit_enquiry_button",
            onClick = {
                if (name.isBlank() || (phone.isBlank() && email.isBlank()) || message.isBlank()) {
                    Toast.makeText(context, "Please enter your name, contact, and project brief.", Toast.LENGTH_SHORT).show()
                    return@GoldPrimaryButton
                }
                onSubmitEnquiry(name, email, phone, serviceInterest, budgetKes, message) {
                    submittedBanner = true
                    name = ""
                    email = ""
                    phone = ""
                    budgetKes = ""
                    message = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = GoldMetallic, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = PureWhite)
    }
}
