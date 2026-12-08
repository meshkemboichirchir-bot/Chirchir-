package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DesignEntity
import com.example.ui.admin.AdminAuthScreen
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.GoldDivider
import com.example.ui.components.StudioLogoMark
import com.example.ui.publicsite.DesignDetailScreen
import com.example.ui.publicsite.PublicAboutPage
import com.example.ui.publicsite.PublicCategoriesPage
import com.example.ui.publicsite.PublicClientsPage
import com.example.ui.publicsite.PublicContactPage
import com.example.ui.publicsite.PublicHomePage
import com.example.ui.publicsite.PublicPortfolioPage
import com.example.ui.publicsite.PublicRateCardPage
import com.example.ui.publicsite.PublicSection
import com.example.ui.publicsite.PublicServicesPage
import com.example.ui.publicsite.PublicTestimonialsPage
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.GoldSubtle
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreativeEmpireApp(viewModel: StudioViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }
    var isAdminMode by remember { mutableStateOf(false) }
    var currentSection by remember { mutableStateOf(PublicSection.HOME) }
    var selectedDesign by remember { mutableStateOf<DesignEntity?>(null) }
    var portfolioCategoryFilter by remember { mutableStateOf<String?>(null) }
    var preselectedContactService by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        if (isAdminMode) {
            BackHandler { isAdminMode = false }
            if (!state.isAdminAuthenticated) {
                AdminAuthScreen(
                    hasPasscode = state.hasAdminPasscode,
                    recoveryHint = state.adminRecoveryHint,
                    onSetupPasscode = { p, h, cb -> viewModel.setupAdminPasscode(p, h, cb) },
                    onVerifyPasscode = { p, cb -> viewModel.verifyAdminPasscode(p, cb) },
                    onBackToPublic = { isAdminMode = false }
                )
            } else {
                AdminDashboardScreen(
                    state = state,
                    viewModel = viewModel,
                    onSwitchToPublic = { isAdminMode = false }
                )
            }
        } else {
            val activeDesign = selectedDesign
            if (activeDesign != null) {
                BackHandler { selectedDesign = null }
                val related = remember(activeDesign, state.publishedDesigns) {
                    state.publishedDesigns
                        .filter { it.id != activeDesign.id && it.categoryName == activeDesign.categoryName }
                        .ifEmpty { state.publishedDesigns.filter { it.id != activeDesign.id } }
                        .take(4)
                }
                Scaffold(
                    containerColor = ObsidianBlack,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        DesignDetailScreen(
                            design = activeDesign,
                            profile = state.profile,
                            relatedDesigns = related,
                            onBack = { selectedDesign = null },
                            onOpenRelated = { next ->
                                viewModel.recordDesignView(next.id)
                                selectedDesign = next
                            }
                        )
                    }
                }
            } else {
                if (currentSection != PublicSection.HOME) {
                    BackHandler { currentSection = PublicSection.HOME }
                }

                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = CharcoalSurface,
                            drawerContentColor = PureWhite
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                StudioLogoMark(size = 52.dp)
                                Spacer(Modifier.height(10.dp))
                                Text(state.profile.studioName, style = MaterialTheme.typography.titleLarge, color = GoldHighlight)
                                Text(state.profile.tagline, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                            GoldDivider()
                            Spacer(Modifier.height(8.dp))
                            PublicSection.entries.forEach { section ->
                                NavigationDrawerItem(
                                    label = { Text(section.title) },
                                    icon = { Icon(sectionIcon(section), contentDescription = null) },
                                    selected = currentSection == section,
                                    onClick = {
                                        currentSection = section
                                        scope.launch { drawerState.close() }
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = GoldSubtle,
                                        selectedIconColor = GoldHighlight,
                                        selectedTextColor = GoldHighlight,
                                        unselectedIconColor = WarmIvory,
                                        unselectedTextColor = WarmIvory
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            GoldDivider()
                            NavigationDrawerItem(
                                label = { Text("Admin Studio Login") },
                                icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    isAdminMode = true
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    unselectedIconColor = GoldMetallic,
                                    unselectedTextColor = GoldMetallic
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWide = maxWidth >= 600.dp
                        val primaryTabs = listOf(
                            PublicSection.HOME,
                            PublicSection.PORTFOLIO,
                            PublicSection.RATE_CARD,
                            PublicSection.SERVICES,
                            PublicSection.CONTACT
                        )

                        Scaffold(
                            containerColor = ObsidianBlack,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = ObsidianBlack,
                                        titleContentColor = PureWhite
                                    ),
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("open_menu_drawer")
                                        ) {
                                            Icon(Icons.Filled.Menu, contentDescription = "Navigation Menu", tint = GoldHighlight)
                                        }
                                    },
                                    title = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable { currentSection = PublicSection.HOME }
                                        ) {
                                            StudioLogoMark(size = 30.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = if (currentSection == PublicSection.HOME) state.profile.studioName else currentSection.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PureWhite
                                            )
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { isAdminMode = true },
                                            modifier = Modifier.testTag("open_admin_mode_button")
                                        ) {
                                            Icon(
                                                Icons.Filled.AdminPanelSettings,
                                                contentDescription = "Admin Dashboard",
                                                tint = GoldMetallic
                                            )
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                if (!isWide) {
                                    NavigationBar(
                                        containerColor = CharcoalSurface,
                                        tonalElevation = 0.dp,
                                        modifier = Modifier.navigationBarsPadding()
                                    ) {
                                        primaryTabs.forEach { tab ->
                                            NavigationBarItem(
                                                selected = currentSection == tab,
                                                onClick = { currentSection = tab },
                                                icon = { Icon(sectionIcon(tab), contentDescription = tab.title) },
                                                label = { Text(shortLabel(tab), maxLines = 1) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = ObsidianBlack,
                                                    selectedTextColor = GoldHighlight,
                                                    indicatorColor = GoldMetallic,
                                                    unselectedIconColor = MutedSlate,
                                                    unselectedTextColor = MutedSlate
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (isWide) {
                                    NavigationRail(
                                        containerColor = CharcoalSurface,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        primaryTabs.forEach { tab ->
                                            NavigationRailItem(
                                                selected = currentSection == tab,
                                                onClick = { currentSection = tab },
                                                icon = { Icon(sectionIcon(tab), contentDescription = tab.title) },
                                                label = { Text(shortLabel(tab)) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = ObsidianBlack,
                                                    selectedTextColor = GoldHighlight,
                                                    indicatorColor = GoldMetallic,
                                                    unselectedIconColor = MutedSlate,
                                                    unselectedTextColor = MutedSlate
                                                )
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    when (currentSection) {
                                        PublicSection.HOME -> PublicHomePage(
                                            state = state,
                                            onHireMe = { currentSection = PublicSection.CONTACT },
                                            onExplorePortfolio = { currentSection = PublicSection.PORTFOLIO },
                                            onOpenDesign = { d ->
                                                viewModel.recordDesignView(d.id)
                                                selectedDesign = d
                                            },
                                            onNavigateSection = { currentSection = it }
                                        )
                                        PublicSection.PORTFOLIO -> PublicPortfolioPage(
                                            state = state,
                                            initialCategoryFilter = portfolioCategoryFilter,
                                            onClearInitialFilter = { portfolioCategoryFilter = null },
                                            onOpenDesign = { d ->
                                                viewModel.recordDesignView(d.id)
                                                selectedDesign = d
                                            }
                                        )
                                        PublicSection.CATEGORIES -> PublicCategoriesPage(
                                            state = state,
                                            onSelectCategory = { cat ->
                                                portfolioCategoryFilter = cat
                                                currentSection = PublicSection.PORTFOLIO
                                            }
                                        )
                                        PublicSection.SERVICES -> PublicServicesPage(
                                            state = state,
                                            onHireForService = { svcTitle ->
                                                preselectedContactService = svcTitle
                                                currentSection = PublicSection.CONTACT
                                            }
                                        )
                                        PublicSection.RATE_CARD -> PublicRateCardPage(state = state)
                                        PublicSection.CLIENTS -> PublicClientsPage(state = state)
                                        PublicSection.TESTIMONIALS -> PublicTestimonialsPage(state = state)
                                        PublicSection.ABOUT -> PublicAboutPage(
                                            state = state,
                                            onContactClick = { currentSection = PublicSection.CONTACT }
                                        )
                                        PublicSection.CONTACT -> PublicContactPage(
                                            state = state,
                                            preselectedService = preselectedContactService,
                                            onSubmitEnquiry = { n, e, p, s, b, m, done ->
                                                viewModel.submitEnquiry(n, e, p, s, b, m, "Contact Form", done)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Branded Splash Overlay
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(450))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(32.dp)
                ) {
                    StudioLogoMark(size = 96.dp)
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "CREATIVE EMPIRE STUDIOS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = GoldHighlight
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "GRAPHIC DESIGN • BRANDING • CREATIVE MEDIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory
                    )
                }
            }
        }
    }
}

private fun sectionIcon(section: PublicSection): ImageVector = when (section) {
    PublicSection.HOME -> Icons.Filled.Home
    PublicSection.PORTFOLIO -> Icons.Filled.Collections
    PublicSection.CATEGORIES -> Icons.Filled.Category
    PublicSection.SERVICES -> Icons.Filled.DesignServices
    PublicSection.RATE_CARD -> Icons.Filled.ReceiptLong
    PublicSection.CLIENTS -> Icons.Filled.Business
    PublicSection.TESTIMONIALS -> Icons.Filled.FormatQuote
    PublicSection.ABOUT -> Icons.Filled.Info
    PublicSection.CONTACT -> Icons.Filled.Phone
}

private fun shortLabel(section: PublicSection): String = when (section) {
    PublicSection.HOME -> "Home"
    PublicSection.PORTFOLIO -> "Portfolio"
    PublicSection.RATE_CARD -> "Rates"
    PublicSection.SERVICES -> "Services"
    PublicSection.CONTACT -> "Contact"
    else -> section.title
}
