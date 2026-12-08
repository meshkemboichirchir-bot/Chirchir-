package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.StudioUiState
import com.example.ui.StudioViewModel
import com.example.ui.components.GoldDivider
import com.example.ui.components.StudioLogoMark
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory

enum class AdminTab(val label: String) {
    OVERVIEW("Overview"),
    DESIGNS("Designs"),
    RATE_CARD("Rate Card"),
    CLIENTS("Clients & Services"),
    PROJECTS_ENQUIRIES("Projects & Inbox"),
    PROFILE_SEO("Profile & SEO")
}

@Composable
fun AdminDashboardScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onSwitchToPublic: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var openCreateDesign by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Surface(color = CharcoalSurface) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioLogoMark(size = 34.dp)
                        Column {
                            Text("ADMIN STUDIO", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                            Text(state.profile.studioName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        }
                    }
                    Row {
                        IconButton(onClick = onSwitchToPublic, modifier = Modifier.testTag("switch_to_public_button")) {
                            Icon(Icons.Filled.Public, contentDescription = "View Public Website", tint = GoldMetallic)
                        }
                        IconButton(onClick = { viewModel.lockAdmin() }, modifier = Modifier.testTag("lock_admin_button")) {
                            Icon(Icons.Filled.Lock, contentDescription = "Lock Admin", tint = PureWhite)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldMetallic,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianBlack,
                                labelColor = WarmIvory
                            )
                        )
                    }
                }
                GoldDivider()
            }
        }

        when (activeTab) {
            AdminTab.OVERVIEW -> AdminOverviewTab(
                state = state,
                onQuickUploadDesign = {
                    openCreateDesign = true
                    activeTab = AdminTab.DESIGNS
                },
                onOpenEnquiries = { activeTab = AdminTab.PROJECTS_ENQUIRIES },
                onOpenSeoSuite = { activeTab = AdminTab.PROFILE_SEO }
            )
            AdminTab.DESIGNS -> AdminDesignsAndCategoriesTab(
                state = state,
                openCreateImmediately = openCreateDesign,
                onConsumedOpenCreate = { openCreateDesign = false },
                onSaveDesign = { d, done -> viewModel.saveDesign(d, done) },
                onDeleteDesign = { viewModel.deleteDesign(it) },
                onTogglePublish = { viewModel.toggleDesignPublished(it) },
                onToggleFeatured = { viewModel.toggleDesignFeatured(it) },
                onTogglePinned = { viewModel.toggleDesignPinned(it) },
                onSaveCategory = { c, done -> viewModel.saveCategory(c, done) },
                onDeleteCategory = { viewModel.deleteCategory(it) }
            )
            AdminTab.RATE_CARD -> AdminRateCardTab(
                state = state,
                onSaveItem = { item, done -> viewModel.saveRateCardItem(item, done) },
                onDeleteItem = { viewModel.deleteRateCardItem(it) }
            )
            AdminTab.CLIENTS -> AdminClientsAndServicesTab(
                state = state,
                onSaveClient = { c, done -> viewModel.saveClient(c, done) },
                onDeleteClient = { viewModel.deleteClient(it) },
                onSaveService = { s, done -> viewModel.saveService(s, done) },
                onDeleteService = { viewModel.deleteService(it) }
            )
            AdminTab.PROJECTS_ENQUIRIES -> AdminProjectsAndEnquiriesTab(
                state = state,
                onSaveProject = { p, done -> viewModel.saveProject(p, done) },
                onDeleteProject = { viewModel.deleteProject(it) },
                onUpdateEnquiryStatus = { enq, st -> viewModel.updateEnquiryStatus(enq, st) },
                onDeleteEnquiry = { viewModel.deleteEnquiry(it) }
            )
            AdminTab.PROFILE_SEO -> AdminProfileAndSeoTab(
                state = state,
                onSaveProfile = { p, done -> viewModel.saveProfile(p, done) },
                onChangePasscode = { cur, next, hint, res -> viewModel.changeAdminPasscode(cur, next, hint, res) },
                onLockAdmin = { viewModel.lockAdmin() }
            )
        }
    }
}
