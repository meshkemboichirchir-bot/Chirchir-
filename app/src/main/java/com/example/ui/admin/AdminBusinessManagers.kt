package com.example.ui.admin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ClientEntity
import com.example.data.local.EnquiryEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RateCardItemEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.StudioProfileEntity
import com.example.ui.StudioUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioImage
import com.example.ui.theme.AmberDraft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory
import com.example.util.IntentActions
import com.example.util.MediaStorageHelper
import com.example.util.PdfExporter
import com.example.util.SeoGenerator
import kotlinx.coroutines.launch

@Composable
fun AdminRateCardTab(
    state: StudioUiState,
    onSaveItem: (RateCardItemEntity, () -> Unit) -> Unit,
    onDeleteItem: (RateCardItemEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingItem by remember { mutableStateOf<RateCardItemEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("KES Pricing", "Rate Card Manager", "Set starting prices, discounts, and negotiable flags.")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "+ Add Rate",
                    icon = Icons.Filled.Add,
                    onClick = { editingItem = null; showDialog = true },
                    modifier = Modifier.weight(1f)
                )
                GoldOutlinedButton(
                    text = "Export PDF",
                    icon = Icons.Filled.Download,
                    onClick = {
                        scope.launch {
                            PdfExporter.exportRateCardPdf(context, state.profile, state.allRateCard)
                                .onSuccess { PdfExporter.shareOrOpenFile(context, it, "application/pdf", "Share Rate Card PDF") }
                        }
                    }
                )
            }
        }

        items(state.allRateCard, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.serviceTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            "${SeoGenerator.formatKes(item.discountedPriceKes ?: item.priceKes)} • ${item.categoryName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldHighlight
                        )
                    }
                    IconButton(onClick = { editingItem = item; showDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit rate", tint = PureWhite)
                    }
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete rate", tint = CrimsonError)
                    }
                }
            }
        }
    }

    if (showDialog) {
        RateCardEditorDialog(
            initial = editingItem,
            onSave = { item -> onSaveItem(item) { showDialog = false } },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun RateCardEditorDialog(
    initial: RateCardItemEntity?,
    onSave: (RateCardItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.serviceTitle ?: "") }
    var category by remember { mutableStateOf(initial?.categoryName ?: "Branding and Logo Design") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var priceText by remember { mutableStateOf(initial?.priceKes?.toString() ?: "") }
    var discountLabel by remember { mutableStateOf(initial?.discountLabel ?: "") }
    var discountPriceText by remember { mutableStateOf(initial?.discountedPriceKes?.toString() ?: "") }
    var turnaround by remember { mutableStateOf(initial?.turnaroundTime ?: "3-5 Business Days") }
    var isStarting by remember { mutableStateOf(initial?.isStartingPrice ?: true) }
    var isNegotiable by remember { mutableStateOf(initial?.isNegotiable ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (initial == null) "Add Rate Card Item" else "Edit Rate Card Item", color = PureWhite) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title *") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Price (KES) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = discountLabel, onValueChange = { discountLabel = it }, label = { Text("Special Offer Label") }, singleLine = true)
                OutlinedTextField(
                    value = discountPriceText,
                    onValueChange = { discountPriceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Offer Price (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = turnaround, onValueChange = { turnaround = it }, label = { Text("Turnaround Time") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Display as Starting Price", color = PureWhite)
                    Switch(checked = isStarting, onCheckedChange = { isStarting = it })
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Mark as Negotiable", color = PureWhite)
                    Switch(checked = isNegotiable, onCheckedChange = { isNegotiable = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val price = priceText.toLongOrNull() ?: return@TextButton
                if (title.isBlank()) return@TextButton
                onSave(
                    RateCardItemEntity(
                        id = initial?.id ?: 0,
                        serviceTitle = title.trim(),
                        categoryName = category.trim(),
                        description = description.trim(),
                        priceKes = price,
                        isStartingPrice = isStarting,
                        isNegotiable = isNegotiable,
                        discountLabel = discountLabel.trim(),
                        discountedPriceKes = discountPriceText.toLongOrNull(),
                        turnaroundTime = turnaround.trim(),
                        isActive = true,
                        sortOrder = initial?.sortOrder ?: 99
                    )
                )
            }) { Text("Save", color = GoldHighlight) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminClientsAndServicesTab(
    state: StudioUiState,
    onSaveClient: (ClientEntity, () -> Unit) -> Unit,
    onDeleteClient: (ClientEntity) -> Unit,
    onSaveService: (ServiceEntity, () -> Unit) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit
) {
    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Clients & Testimonials", "Companies & Clients I've Worked With", "Add verified client names, logos, links, and testimonials.")
            Spacer(Modifier.height(10.dp))
            GoldPrimaryButton(
                text = "+ Add Client / Testimonial",
                onClick = { editingClient = null; showClientDialog = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_client_button"
            )
        }
        if (state.clients.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Business,
                    title = "No Clients Recorded Yet",
                    message = "Add real companies and testimonials here. Nothing fake is ever shown."
                )
            }
        } else {
            items(state.clients, key = { "c_${it.id}" }) { client ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (client.logoUri.isNotBlank()) {
                            StudioImage(client.logoUri, client.companyName, Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)))
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(client.companyName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            if (client.testimonialQuote.isNotBlank()) {
                                Text("\"${client.testimonialQuote}\"", style = MaterialTheme.typography.bodyMedium, color = MutedSlate, maxLines = 1)
                            }
                        }
                        IconButton(onClick = { editingClient = client; showClientDialog = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = PureWhite)
                        }
                        IconButton(onClick = { onDeleteClient(client) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonError)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            GoldDivider()
            Spacer(Modifier.height(12.dp))
            SectionHeader("Offerings", "Services Management")
            Spacer(Modifier.height(10.dp))
            GoldOutlinedButton(
                text = "+ Add Service",
                onClick = { editingService = null; showServiceDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(state.allServices, key = { "s_${it.id}" }) { service ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(service.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        service.startingPriceKes?.let {
                            Text("From ${SeoGenerator.formatKes(it)}", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                        }
                    }
                    IconButton(onClick = { editingService = service; showServiceDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit service", tint = PureWhite)
                    }
                    IconButton(onClick = { onDeleteService(service) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete service", tint = CrimsonError)
                    }
                }
            }
        }
    }

    if (showClientDialog) {
        ClientEditorDialog(
            initial = editingClient,
            onSave = { client -> onSaveClient(client) { showClientDialog = false } },
            onDismiss = { showClientDialog = false }
        )
    }
    if (showServiceDialog) {
        ServiceEditorDialog(
            initial = editingService,
            onSave = { svc -> onSaveService(svc) { showServiceDialog = false } },
            onDismiss = { showServiceDialog = false }
        )
    }
}

@Composable
private fun ClientEditorDialog(
    initial: ClientEntity?,
    onSave: (ClientEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var companyName by remember { mutableStateOf(initial?.companyName ?: "") }
    var logoUri by remember { mutableStateOf(initial?.logoUri ?: "") }
    var projectDesc by remember { mutableStateOf(initial?.projectDescription ?: "") }
    var quote by remember { mutableStateOf(initial?.testimonialQuote ?: "") }
    var personName by remember { mutableStateOf(initial?.clientPersonName ?: "") }
    var personRole by remember { mutableStateOf(initial?.clientRole ?: "") }
    var url by remember { mutableStateOf(initial?.websiteOrSocialUrl ?: "") }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: true) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, uri, "logo").onSuccess { (path, _) ->
                    logoUri = path
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (initial == null) "Add Real Client" else "Edit Client", color = PureWhite) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldOutlinedButton("Upload Company Logo", {
                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, Modifier.fillMaxWidth())
                if (logoUri.isNotBlank()) StatusBadge("Logo attached")
                OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text("Company / Client Name *") }, singleLine = true)
                OutlinedTextField(value = projectDesc, onValueChange = { projectDesc = it }, label = { Text("Project Description") }, minLines = 2)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Website / Social URL") }, singleLine = true)
                OutlinedTextField(value = quote, onValueChange = { quote = it }, label = { Text("Testimonial Quote (Optional)") }, minLines = 2)
                OutlinedTextField(value = personName, onValueChange = { personName = it }, label = { Text("Contact Person Name") }, singleLine = true)
                OutlinedTextField(value = personRole, onValueChange = { personRole = it }, label = { Text("Role / Title") }, singleLine = true)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Feature on Public Homepage", color = PureWhite)
                    Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (companyName.isBlank()) return@TextButton
                onSave(
                    ClientEntity(
                        id = initial?.id ?: 0,
                        companyName = companyName.trim(),
                        logoUri = logoUri,
                        projectDescription = projectDesc.trim(),
                        testimonialQuote = quote.trim(),
                        clientPersonName = personName.trim(),
                        clientRole = personRole.trim(),
                        websiteOrSocialUrl = url.trim(),
                        isFeatured = isFeatured
                    )
                )
            }) { Text("Save", color = GoldHighlight) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ServiceEditorDialog(
    initial: ServiceEntity?,
    onSave: (ServiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var priceText by remember { mutableStateOf(initial?.startingPriceKes?.toString() ?: "") }
    var imageUri by remember { mutableStateOf(initial?.imageUri ?: "drawable://img_hero_studio") }
    var isPopular by remember { mutableStateOf(initial?.isPopular ?: false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, uri, "svc").onSuccess { (path, _) ->
                    imageUri = path
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (initial == null) "Add Service" else "Edit Service", color = PureWhite) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldOutlinedButton("Pick Service Image", {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title *") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description *") }, minLines = 2)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Starting Price KES (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Highlight as Popular", color = PureWhite)
                    Switch(checked = isPopular, onCheckedChange = { isPopular = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank() || desc.isBlank()) return@TextButton
                onSave(
                    ServiceEntity(
                        id = initial?.id ?: 0,
                        title = title.trim(),
                        description = desc.trim(),
                        imageUri = imageUri,
                        startingPriceKes = priceText.toLongOrNull(),
                        isPopular = isPopular,
                        isActive = true
                    )
                )
            }) { Text("Save", color = GoldHighlight) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminProjectsAndEnquiriesTab(
    state: StudioUiState,
    onSaveProject: (ProjectEntity, () -> Unit) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onUpdateEnquiryStatus: (EnquiryEntity, String) -> Unit,
    onDeleteEnquiry: (EnquiryEntity) -> Unit
) {
    val context = LocalContext.current
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Client Leads", "Enquiries Inbox (${state.enquiries.size})")
        }
        if (state.enquiries.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.Inbox, "No Enquiries Yet", "Submissions from the public Contact form appear here.")
            }
        } else {
            items(state.enquiries, key = { "e_${it.id}" }) { enq ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text(enq.senderName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            StatusBadge(
                                enq.status,
                                containerColor = if (enq.status == "New") GoldMetallic.copy(alpha = 0.2f) else EmeraldSuccess.copy(alpha = 0.16f),
                                contentColor = if (enq.status == "New") GoldHighlight else EmeraldSuccess
                            )
                        }
                        Text("${enq.serviceInterest} • ${enq.budgetKes.ifBlank { "Budget flexible" }}", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                        Spacer(Modifier.height(6.dp))
                        Text(enq.message, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (enq.senderPhone.isNotBlank()) {
                                GoldOutlinedButton("WhatsApp", icon = Icons.Outlined.Chat, onClick = {
                                    onUpdateEnquiryStatus(enq, "Replied")
                                    IntentActions.openWhatsApp(context, enq.senderPhone, "Hello ${enq.senderName}, thank you for contacting ${state.profile.studioName} regarding ${enq.serviceInterest}.")
                                })
                            }
                            if (enq.senderEmail.isNotBlank()) {
                                GoldOutlinedButton("Email", icon = Icons.Filled.Email, onClick = {
                                    onUpdateEnquiryStatus(enq, "Replied")
                                    IntentActions.sendEmail(context, enq.senderEmail, "Re: ${enq.serviceInterest} - ${state.profile.studioName}", "Hello ${enq.senderName},\n\n")
                                })
                            }
                            IconButton(onClick = { onDeleteEnquiry(enq) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete enquiry", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            GoldDivider()
            Spacer(Modifier.height(10.dp))
            SectionHeader("Production Tracker", "Studio Projects")
            Spacer(Modifier.height(10.dp))
            GoldPrimaryButton(
                text = "+ Record Project",
                onClick = { editingProject = null; showProjectDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(state.projects, key = { "p_${it.id}" }) { project ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(project.projectName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text("${project.clientName} • ${project.categoryName} • ${project.projectDate}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        Spacer(Modifier.height(4.dp))
                        StatusBadge(project.status, containerColor = AmberDraft.copy(alpha = 0.16f), contentColor = AmberDraft)
                    }
                    IconButton(onClick = { editingProject = project; showProjectDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit project", tint = PureWhite)
                    }
                    IconButton(onClick = { onDeleteProject(project) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete project", tint = CrimsonError)
                    }
                }
            }
        }
    }

    if (showProjectDialog) {
        ProjectEditorDialog(
            initial = editingProject,
            onSave = { proj -> onSaveProject(proj) { showProjectDialog = false } },
            onDismiss = { showProjectDialog = false }
        )
    }
}

@Composable
private fun ProjectEditorDialog(
    initial: ProjectEntity?,
    onSave: (ProjectEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var projectName by remember { mutableStateOf(initial?.projectName ?: "") }
    var clientName by remember { mutableStateOf(initial?.clientName ?: "") }
    var category by remember { mutableStateOf(initial?.categoryName ?: "Branding and Logo Design") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var projectDate by remember { mutableStateOf(initial?.projectDate ?: "2026-12") }
    var status by remember { mutableStateOf(initial?.status ?: "In Progress") }
    var finalFileUri by remember { mutableStateOf(initial?.finalFileUri) }
    var finalFileName by remember { mutableStateOf(initial?.finalFileName) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, uri, "proj").onSuccess { (path, name) ->
                    finalFileUri = path
                    finalFileName = name
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (initial == null) "Record Project" else "Edit Project", color = PureWhite) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project Name *") }, singleLine = true)
                OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Client Name *") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Project Category") }, singleLine = true)
                OutlinedTextField(value = projectDate, onValueChange = { projectDate = it }, label = { Text("Project Date") }, singleLine = true)
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status (In Progress / Completed)") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2)
                GoldOutlinedButton("Attach Final Design File (PDF/Image)", {
                    filePicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp"))
                }, Modifier.fillMaxWidth())
                if (!finalFileName.isNullOrBlank()) StatusBadge("File: $finalFileName")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (projectName.isBlank() || clientName.isBlank()) return@TextButton
                onSave(
                    ProjectEntity(
                        id = initial?.id ?: 0,
                        projectName = projectName.trim(),
                        clientName = clientName.trim(),
                        categoryName = category.trim(),
                        description = description.trim(),
                        projectDate = projectDate.trim(),
                        status = status.trim(),
                        finalFileUri = finalFileUri,
                        finalFileName = finalFileName
                    )
                )
            }) { Text("Save", color = GoldHighlight) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminProfileAndSeoTab(
    state: StudioUiState,
    onSaveProfile: (StudioProfileEntity, () -> Unit) -> Unit,
    onChangePasscode: (String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onLockAdmin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = state.profile

    var studioName by remember(p) { mutableStateOf(p.studioName) }
    var designerName by remember(p) { mutableStateOf(p.designerName) }
    var tagline by remember(p) { mutableStateOf(p.tagline) }
    var heroHeadline by remember(p) { mutableStateOf(p.heroHeadline) }
    var heroIntro by remember(p) { mutableStateOf(p.heroIntro) }
    var bio by remember(p) { mutableStateOf(p.biography) }
    var journey by remember(p) { mutableStateOf(p.creativeJourney) }
    var experience by remember(p) { mutableStateOf(p.experienceYears) }
    var skills by remember(p) { mutableStateOf(p.skills) }
    var qualifications by remember(p) { mutableStateOf(p.qualifications) }
    var mission by remember(p) { mutableStateOf(p.mission) }
    var vision by remember(p) { mutableStateOf(p.vision) }
    var phone by remember(p) { mutableStateOf(p.phone) }
    var whatsapp by remember(p) { mutableStateOf(p.whatsappNumber) }
    var email by remember(p) { mutableStateOf(p.email) }
    var location by remember(p) { mutableStateOf(p.location) }
    var instagram by remember(p) { mutableStateOf(p.instagramUrl) }
    var facebook by remember(p) { mutableStateOf(p.facebookUrl) }
    var tiktok by remember(p) { mutableStateOf(p.tiktokUrl) }
    var domain by remember(p) { mutableStateOf(p.websiteDomain) }
    var photoUri by remember(p) { mutableStateOf(p.photoUri) }
    var seoTitle by remember(p) { mutableStateOf(p.seoTitle) }
    var seoDesc by remember(p) { mutableStateOf(p.seoMetaDescription) }
    var showSeoDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, uri, "profile").onSuccess { (path, _) ->
                    photoUri = path
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldMetallic,
        unfocusedBorderColor = BorderHairline,
        focusedContainerColor = CharcoalSurface,
        unfocusedContainerColor = CharcoalSurface
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionHeader("Studio Content & Web SEO", "Edit Profile & Custom Domain", "Changes update the app & SEO exports immediately.")

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldOutlinedButton("Update Photo", {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, Modifier.weight(1f))
            GoldOutlinedButton("Preview SEO Files", { showSeoDialog = true }, Modifier.weight(1f))
        }

        OutlinedTextField(studioName, { studioName = it }, label = { Text("Studio Name") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(designerName, { designerName = it }, label = { Text("Your Name (Designer)") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(tagline, { tagline = it }, label = { Text("Tagline") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(heroHeadline, { heroHeadline = it }, label = { Text("Homepage Headline") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(heroIntro, { heroIntro = it }, label = { Text("Homepage Intro") }, minLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bio, { bio = it }, label = { Text("Biography") }, minLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(journey, { journey = it }, label = { Text("Creative Journey") }, minLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(experience, { experience = it }, label = { Text("Experience") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(skills, { skills = it }, label = { Text("Skills (comma-separated)") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(qualifications, { qualifications = it }, label = { Text("Qualifications") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(mission, { mission = it }, label = { Text("Mission") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(vision, { vision = it }, label = { Text("Vision") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(whatsapp, { whatsapp = it }, label = { Text("WhatsApp Digits (e.g. 2547...)") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Business Email") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("Location") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(instagram, { instagram = it }, label = { Text("Instagram URL") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(facebook, { facebook = it }, label = { Text("Facebook URL") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(tiktok, { tiktok = it }, label = { Text("TikTok URL") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(domain, { domain = it }, label = { Text("Custom Website Domain URL") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(seoTitle, { seoTitle = it }, label = { Text("Google SEO Title") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(seoDesc, { seoDesc = it }, label = { Text("Google Meta Description") }, minLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())

        GoldPrimaryButton(
            text = "Save Studio Profile & SEO",
            onClick = {
                onSaveProfile(
                    p.copy(
                        studioName = studioName.trim(),
                        designerName = designerName.trim(),
                        tagline = tagline.trim(),
                        heroHeadline = heroHeadline.trim(),
                        heroIntro = heroIntro.trim(),
                        biography = bio.trim(),
                        creativeJourney = journey.trim(),
                        experienceYears = experience.trim(),
                        skills = skills.trim(),
                        qualifications = qualifications.trim(),
                        mission = mission.trim(),
                        vision = vision.trim(),
                        phone = phone.trim(),
                        whatsappNumber = whatsapp.filter { it.isDigit() },
                        email = email.trim(),
                        location = location.trim(),
                        instagramUrl = instagram.trim(),
                        facebookUrl = facebook.trim(),
                        tiktokUrl = tiktok.trim(),
                        websiteDomain = domain.trim(),
                        photoUri = photoUri,
                        seoTitle = seoTitle.trim(),
                        seoMetaDescription = seoDesc.trim()
                    )
                ) {
                    Toast.makeText(context, "Studio profile saved!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        GoldOutlinedButton(
            text = "Lock Admin Session",
            icon = Icons.Filled.Lock,
            onClick = onLockAdmin,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showSeoDialog) {
        val sitemap = remember(state.profile, state.publishedDesigns) {
            SeoGenerator.generateSitemapXml(state.profile, state.publishedDesigns)
        }
        val robots = remember(state.profile) { SeoGenerator.generateRobotsTxt(state.profile) }
        val jsonLd = remember(state.profile, state.publishedDesigns) {
            SeoGenerator.generateSchemaOrgJsonLd(state.profile, state.publishedDesigns)
        }
        AlertDialog(
            onDismissRequest = { showSeoDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Generated Google SEO Assets", color = PureWhite) },
            text = {
                Column(modifier = Modifier.height(380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("robots.txt", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                    Text(robots, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    GoldDivider()
                    Text("sitemap.xml (${state.publishedDesigns.size} portfolio URLs)", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                    Text(sitemap, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    GoldDivider()
                    Text("Schema.org JSON-LD", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                    Text(jsonLd, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    IntentActions.sharePlainText(
                        context,
                        "Creative Empire Studios SEO Bundle",
                        "--- robots.txt ---\n$robots\n\n--- sitemap.xml ---\n$sitemap\n\n--- schema.jsonld ---\n$jsonLd"
                    )
                }) {
                    Text("Share Bundle", color = GoldHighlight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSeoDialog = false }) { Text("Close") }
            }
        )
    }
}
