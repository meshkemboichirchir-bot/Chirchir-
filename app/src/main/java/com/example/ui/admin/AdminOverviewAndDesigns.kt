package com.example.ui.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.DesignEntity
import com.example.data.local.SeedData
import com.example.ui.StudioUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioImage
import com.example.ui.publicsite.DesignDetailScreen
import com.example.ui.theme.AmberDraft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.GoldSubtle
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory
import com.example.util.MediaStorageHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AdminOverviewTab(
    state: StudioUiState,
    onQuickUploadDesign: () -> Unit,
    onOpenEnquiries: () -> Unit,
    onOpenSeoSuite: () -> Unit
) {
    val totalViews = remember(state.allDesigns) { state.allDesigns.sumOf { it.viewCount } }
    val draftCount = remember(state.allDesigns) { state.allDesigns.count { !it.isPublished } }
    val newEnquiries = remember(state.enquiries) { state.enquiries.count { it.status == "New" } }
    val topDesigns = remember(state.allDesigns) {
        state.allDesigns.sortedByDescending { it.viewCount }.take(5)
    }
    val maxViews = (topDesigns.firstOrNull()?.viewCount ?: 1L).coerceAtLeast(1L)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Business Command Center",
                title = "Studio Analytics & Overview"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldSubtle,
                border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudOff, contentDescription = null, tint = GoldHighlight)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("On-Device Studio Mode Active", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            "All designs, rate cards, clients, and enquiries persist locally in SQLite. Use Web & SEO Tools to export your Next.js website & sitemap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Published", state.publishedDesigns.size.toString(), Modifier.weight(1f))
                AdminStatCard("Drafts", draftCount.toString(), Modifier.weight(1f))
                AdminStatCard("Site Visits", state.profile.totalSiteVisits.toString(), Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Portfolio Views", totalViews.toString(), Modifier.weight(1f))
                AdminStatCard("New Enquiries", newEnquiries.toString(), Modifier.weight(1f))
                AdminStatCard("Clients", state.clients.size.toString(), Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "Upload Design",
                    icon = Icons.Filled.Add,
                    onClick = onQuickUploadDesign,
                    modifier = Modifier.weight(1f),
                    testTag = "admin_quick_upload"
                )
                GoldOutlinedButton(
                    text = "Enquiries ($newEnquiries)",
                    onClick = onOpenEnquiries,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            GoldOutlinedButton(
                text = "Open SEO & Companion Web Suite",
                onClick = onOpenSeoSuite,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("MOST-VIEWED DESIGNS", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
        }

        items(topDesigns, key = { it.id }) { design ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(design.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
                        Text("${design.viewCount} views", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (design.viewCount.toFloat() / maxViews.toFloat()).coerceIn(0.05f, 1f) },
                        color = GoldMetallic,
                        trackColor = ElevatedCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineLarge, color = GoldHighlight)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDesignsAndCategoriesTab(
    state: StudioUiState,
    openCreateImmediately: Boolean,
    onConsumedOpenCreate: () -> Unit,
    onSaveDesign: (DesignEntity, () -> Unit) -> Unit,
    onDeleteDesign: (DesignEntity) -> Unit,
    onTogglePublish: (DesignEntity) -> Unit,
    onToggleFeatured: (DesignEntity) -> Unit,
    onTogglePinned: (DesignEntity) -> Unit,
    onSaveCategory: (CategoryEntity, () -> Unit) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    var editingDesign by remember { mutableStateOf<DesignEntity?>(null) }
    var isEditorOpen by remember { mutableStateOf(false) }
    var previewDesign by remember { mutableStateOf<DesignEntity?>(null) }
    var showCategoriesDialog by remember { mutableStateOf(false) }

    if (openCreateImmediately && !isEditorOpen) {
        editingDesign = null
        isEditorOpen = true
        onConsumedOpenCreate()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Portfolio Management",
                title = "Designs & Categories",
                subtitle = "Upload JPEG, PNG, WebP or PDF files, save drafts, or publish live."
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "+ Upload Design",
                    testTag = "admin_add_design_button",
                    onClick = {
                        editingDesign = null
                        isEditorOpen = true
                    },
                    modifier = Modifier.weight(1f)
                )
                GoldOutlinedButton(
                    text = "Categories (${state.categories.size})",
                    onClick = { showCategoriesDialog = true }
                )
            }
        }

        items(state.allDesigns, key = { it.id }) { design ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudioImage(
                            uri = design.imageList().firstOrNull() ?: "drawable://img_hero_studio",
                            contentDescription = design.title,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(design.title, style = MaterialTheme.typography.titleLarge, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(design.categoryName, style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    label = if (design.isPublished) "Published" else "Draft",
                                    containerColor = if (design.isPublished) EmeraldSuccess.copy(alpha = 0.16f) else AmberDraft.copy(alpha = 0.16f),
                                    contentColor = if (design.isPublished) EmeraldSuccess else AmberDraft
                                )
                                if (design.isPinned) StatusBadge("Pinned")
                                if (design.isFeatured) StatusBadge("Featured")
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(onClick = { previewDesign = design }) {
                                Icon(Icons.Filled.Preview, contentDescription = "Preview", tint = GoldHighlight)
                            }
                            IconButton(onClick = { onTogglePinned(design) }) {
                                Icon(
                                    Icons.Filled.PushPin,
                                    contentDescription = "Pin",
                                    tint = if (design.isPinned) GoldHighlight else MutedSlate
                                )
                            }
                            IconButton(onClick = { onToggleFeatured(design) }) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "Feature",
                                    tint = if (design.isFeatured) GoldHighlight else MutedSlate
                                )
                            }
                            IconButton(onClick = {
                                editingDesign = design
                                isEditorOpen = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = PureWhite)
                            }
                            IconButton(onClick = { onDeleteDesign(design) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonError)
                            }
                        }
                        TextButton(onClick = { onTogglePublish(design) }) {
                            Text(
                                if (design.isPublished) "Move to Draft" else "Publish Live",
                                color = if (design.isPublished) AmberDraft else EmeraldSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (isEditorOpen) {
        ModalBottomSheet(
            onDismissRequest = { isEditorOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CharcoalSurface
        ) {
            AdminDesignEditorSheet(
                initial = editingDesign,
                categories = state.categories,
                onAddQuickCategory = { catName ->
                    onSaveCategory(
                        CategoryEntity(name = catName, slug = SeedData.slugify(catName), sortOrder = state.categories.size + 1)
                    ) {}
                },
                onPreview = { draft -> previewDesign = draft },
                onSave = { entity ->
                    onSaveDesign(entity) { isEditorOpen = false }
                },
                onDismiss = { isEditorOpen = false }
            )
        }
    }

    previewDesign?.let { design ->
        AlertDialog(
            onDismissRequest = { previewDesign = null },
            confirmButton = {
                TextButton(onClick = { previewDesign = null }) { Text("Close Preview", color = GoldHighlight) }
            },
            containerColor = ObsidianBlack,
            title = { Text("Pre-Publish Preview", color = PureWhite) },
            text = {
                Box(modifier = Modifier.height(480.dp)) {
                    DesignDetailScreen(
                        design = design,
                        profile = state.profile,
                        relatedDesigns = emptyList(),
                        onBack = { previewDesign = null },
                        onOpenRelated = {}
                    )
                }
            }
        )
    }

    if (showCategoriesDialog) {
        CategoriesManagerDialog(
            categories = state.categories,
            onSaveCategory = onSaveCategory,
            onDeleteCategory = onDeleteCategory,
            onDismiss = { showCategoriesDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDesignEditorSheet(
    initial: DesignEntity?,
    categories: List<CategoryEntity>,
    onAddQuickCategory: (String) -> Unit,
    onPreview: (DesignEntity) -> Unit,
    onSave: (DesignEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            categories.find { it.name == initial?.categoryName } ?: categories.firstOrNull()
        )
    }
    var collectionName by remember { mutableStateOf(initial?.collectionName ?: "") }
    var clientName by remember { mutableStateOf(initial?.clientName ?: "") }
    var completionDate by remember { mutableStateOf(initial?.completionDate ?: "2026-12") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var imageList by remember { mutableStateOf(initial?.imageList() ?: emptyList()) }
    var pdfUri by remember { mutableStateOf(initial?.pdfFileUri) }
    var pdfName by remember { mutableStateOf(initial?.pdfFileName) }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: false) }
    var isPinned by remember { mutableStateOf(initial?.isPinned ?: false) }
    var seoTitle by remember { mutableStateOf(initial?.seoTitle ?: "") }
    var seoDescription by remember { mutableStateOf(initial?.seoDescription ?: "") }
    var altText by remember { mutableStateOf(initial?.altText ?: "") }
    var catExpanded by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val copied = mutableListOf<String>()
                for (uri in uris) {
                    MediaStorageHelper.copyUriToInternalStorage(context, uri, "design").onSuccess { (path, _) ->
                        copied.add(path)
                    }
                }
                imageList = imageList + copied
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null && file.exists()) {
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, Uri.fromFile(file), "cam").onSuccess { (path, _) ->
                    imageList = imageList + path
                }
            }
        }
    }

    val fileOrPdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: ""
            scope.launch {
                MediaStorageHelper.copyUriToInternalStorage(context, uri, "doc").onSuccess { (path, name) ->
                    if (mime.contains("pdf") || name.endsWith(".pdf", ignoreCase = true)) {
                        pdfUri = path
                        pdfName = name
                    } else {
                        imageList = imageList + path
                    }
                }
            }
        }
    }

    fun buildEntity(publish: Boolean): DesignEntity {
        val cat = selectedCategory
        return DesignEntity(
            id = initial?.id ?: 0,
            title = title.trim(),
            slug = SeedData.slugify(title),
            categoryId = cat?.id ?: 1L,
            categoryName = cat?.name ?: "Other Creative Projects",
            collectionName = collectionName.trim(),
            description = description.trim(),
            clientName = clientName.trim(),
            completionDate = completionDate.trim(),
            imageUris = imageList.joinToString("|"),
            pdfFileUri = pdfUri,
            pdfFileName = pdfName,
            isFeatured = isFeatured,
            isPinned = isPinned,
            isPublished = publish,
            viewCount = initial?.viewCount ?: 0L,
            seoTitle = seoTitle.trim(),
            seoDescription = seoDescription.trim(),
            altText = altText.trim(),
            createdAt = initial?.createdAt ?: System.currentTimeMillis()
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldMetallic,
        unfocusedBorderColor = BorderHairline,
        focusedContainerColor = ObsidianBlack,
        unfocusedContainerColor = ObsidianBlack
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (initial == null) "Upload New Design" else "Edit Design",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoldOutlinedButton(
                text = "Gallery",
                icon = Icons.Filled.PhotoLibrary,
                onClick = {
                    multiImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f)
            )
            GoldOutlinedButton(
                text = "Camera",
                icon = Icons.Filled.CameraAlt,
                onClick = {
                    val (uri, file) = MediaStorageHelper.createCameraPhotoUri(context)
                    pendingCameraFile = file
                    cameraLauncher.launch(uri)
                },
                modifier = Modifier.weight(1f)
            )
            GoldOutlinedButton(
                text = "PDF / File",
                icon = Icons.Filled.PictureAsPdf,
                onClick = {
                    fileOrPdfPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp"))
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (imageList.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(imageList) { uri ->
                    Box(modifier = Modifier.size(84.dp)) {
                        StudioImage(
                            uri = uri,
                            contentDescription = "Selected design preview",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                        )
                        IconButton(
                            onClick = { imageList = imageList.filterNot { it == uri } },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(ObsidianBlack.copy(alpha = 0.8f), RoundedCornerShape(50))
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove", tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        if (!pdfName.isNullOrBlank()) {
            StatusBadge("Attached PDF: $pdfName")
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Design Title *") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("editor_design_title")
        )

        ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
            OutlinedTextField(
                value = selectedCategory?.name ?: "Select Category",
                onValueChange = {},
                readOnly = true,
                label = { Text("Design Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            selectedCategory = cat
                            catExpanded = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = collectionName,
                onValueChange = { collectionName = it },
                label = { Text("Collection") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = completionDate,
                onValueChange = { completionDate = it },
                label = { Text("Completion Date") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text("Client / Organization (Optional)") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Project Description *") },
            minLines = 3,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("editor_design_desc")
        )

        OutlinedTextField(
            value = altText,
            onValueChange = { altText = it },
            label = { Text("SEO Image Alt Text") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = seoTitle,
            onValueChange = { seoTitle = it },
            label = { Text("Custom SEO Page Title") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Feature on Homepage", color = PureWhite)
            Switch(
                checked = isFeatured,
                onCheckedChange = { isFeatured = it },
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = GoldMetallic)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pin to Top of Portfolio", color = PureWhite)
            Switch(
                checked = isPinned,
                onCheckedChange = { isPinned = it },
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = GoldMetallic)
            )
        }

        GoldOutlinedButton(
            text = "Preview Before Publishing",
            icon = Icons.Filled.Preview,
            onClick = { onPreview(buildEntity(false)) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldOutlinedButton(
                text = "Save as Draft",
                onClick = {
                    if (title.isBlank() || description.isBlank()) {
                        Toast.makeText(context, "Title and description are required.", Toast.LENGTH_SHORT).show()
                        return@GoldOutlinedButton
                    }
                    onSave(buildEntity(publish = false))
                },
                modifier = Modifier.weight(1f)
            )
            GoldPrimaryButton(
                text = "Publish Publicly",
                testTag = "editor_publish_design_button",
                onClick = {
                    if (title.isBlank() || description.isBlank()) {
                        Toast.makeText(context, "Title and description are required.", Toast.LENGTH_SHORT).show()
                        return@GoldPrimaryButton
                    }
                    onSave(buildEntity(publish = true))
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CategoriesManagerDialog(
    categories: List<CategoryEntity>,
    onSaveCategory: (CategoryEntity, () -> Unit) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryDesc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Manage Design Categories", color = PureWhite) },
        text = {
            Column(
                modifier = Modifier
                    .height(380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("New Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newCategoryDesc,
                    onValueChange = { newCategoryDesc = it },
                    label = { Text("Short Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                GoldPrimaryButton(
                    text = "Add Category",
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            onSaveCategory(
                                CategoryEntity(
                                    name = newCategoryName.trim(),
                                    slug = SeedData.slugify(newCategoryName),
                                    description = newCategoryDesc.trim(),
                                    sortOrder = categories.size + 1,
                                    isDefault = false
                                )
                            ) {
                                newCategoryName = ""
                                newCategoryDesc = ""
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                categories.forEach { cat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianBlack, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cat.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite, modifier = Modifier.weight(1f))
                        if (!cat.isDefault) {
                            IconButton(onClick = { onDeleteCategory(cat) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete category", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = GoldHighlight) }
        }
    )
}
