package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AdminAuthManager
import com.example.data.local.CategoryEntity
import com.example.data.local.ClientEntity
import com.example.data.local.DesignEntity
import com.example.data.local.EnquiryEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RateCardItemEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.StudioProfileEntity
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudioUiState(
    val isReady: Boolean = false,
    val profile: StudioProfileEntity = StudioProfileEntity(),
    val publishedDesigns: List<DesignEntity> = emptyList(),
    val allDesigns: List<DesignEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val activeRateCard: List<RateCardItemEntity> = emptyList(),
    val allRateCard: List<RateCardItemEntity> = emptyList(),
    val activeServices: List<ServiceEntity> = emptyList(),
    val allServices: List<ServiceEntity> = emptyList(),
    val clients: List<ClientEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val enquiries: List<EnquiryEntity> = emptyList(),
    val isAdminAuthenticated: Boolean = false,
    val hasAdminPasscode: Boolean = false,
    val adminRecoveryHint: String = ""
)

class StudioViewModel(
    private val repository: StudioRepository,
    private val authManager: AdminAuthManager
) : ViewModel() {

    private val coreStreams = combine(
        repository.studioProfile,
        repository.publishedDesigns,
        repository.allDesigns,
        repository.categories,
        repository.activeRateCard
    ) { profile, pubDesigns, allDesigns, categories, activeRates ->
        CoreTuple(profile, pubDesigns, allDesigns, categories, activeRates)
    }

    private val businessStreams = combine(
        repository.allRateCard,
        repository.activeServices,
        repository.allServices,
        repository.clients,
        repository.projects
    ) { allRates, activeServices, allServices, clients, projects ->
        BusinessTuple(allRates, activeServices, allServices, clients, projects)
    }

    private val adminStreams = combine(
        repository.enquiries,
        authManager.isAuthenticated,
        authManager.hasPasscodeConfigured,
        authManager.recoveryHint
    ) { enquiries, isAuth, hasPasscode, hint ->
        AdminTuple(enquiries, isAuth, hasPasscode, hint)
    }

    val uiState: StateFlow<StudioUiState> = combine(
        coreStreams,
        businessStreams,
        adminStreams
    ) { core, biz, admin ->
        StudioUiState(
            isReady = true,
            profile = core.profile,
            publishedDesigns = core.pubDesigns,
            allDesigns = core.allDesigns,
            categories = core.categories,
            activeRateCard = core.activeRates,
            allRateCard = biz.allRates,
            activeServices = biz.activeServices,
            allServices = biz.allServices,
            clients = biz.clients,
            projects = biz.projects,
            enquiries = admin.enquiries,
            isAdminAuthenticated = admin.isAuth,
            hasAdminPasscode = admin.hasPasscode,
            adminRecoveryHint = admin.hint
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudioUiState()
    )

    init {
        viewModelScope.launch {
            repository.initialize()
            repository.recordSiteVisit()
        }
    }

    // --- PUBLIC ANALYTICS & ENQUIRIES ---
    fun recordDesignView(designId: Long) {
        viewModelScope.launch { repository.recordDesignView(designId) }
    }

    fun submitEnquiry(
        name: String,
        email: String,
        phone: String,
        serviceInterest: String,
        budgetKes: String,
        message: String,
        source: String = "Contact Form",
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.submitEnquiry(
                EnquiryEntity(
                    senderName = name.trim(),
                    senderEmail = email.trim(),
                    senderPhone = phone.trim(),
                    serviceInterest = serviceInterest.trim(),
                    budgetKes = budgetKes.trim(),
                    message = message.trim(),
                    source = source
                )
            )
            onComplete()
        }
    }

    // --- ADMIN AUTH ---
    fun setupAdminPasscode(passcode: String, hint: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch { onResult(authManager.setupPasscode(passcode, hint)) }
    }

    fun verifyAdminPasscode(passcode: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(authManager.verifyPasscode(passcode)) }
    }

    fun changeAdminPasscode(current: String, next: String, hint: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch { onResult(authManager.changePasscode(current, next, hint)) }
    }

    fun lockAdmin() = authManager.lockAdmin()

    // --- ADMIN CRUD ---
    fun saveDesign(design: DesignEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveDesign(design)
            onDone()
        }
    }

    fun deleteDesign(design: DesignEntity) {
        viewModelScope.launch { repository.deleteDesign(design) }
    }

    fun toggleDesignPublished(design: DesignEntity) {
        viewModelScope.launch { repository.saveDesign(design.copy(isPublished = !design.isPublished)) }
    }

    fun toggleDesignFeatured(design: DesignEntity) {
        viewModelScope.launch { repository.saveDesign(design.copy(isFeatured = !design.isFeatured)) }
    }

    fun toggleDesignPinned(design: DesignEntity) {
        viewModelScope.launch { repository.saveDesign(design.copy(isPinned = !design.isPinned)) }
    }

    fun saveCategory(category: CategoryEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCategory(category)
            onDone()
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }

    fun saveRateCardItem(item: RateCardItemEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveRateCardItem(item)
            onDone()
        }
    }

    fun deleteRateCardItem(item: RateCardItemEntity) {
        viewModelScope.launch { repository.deleteRateCardItem(item) }
    }

    fun saveService(service: ServiceEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveService(service)
            onDone()
        }
    }

    fun deleteService(service: ServiceEntity) {
        viewModelScope.launch { repository.deleteService(service) }
    }

    fun saveClient(client: ClientEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveClient(client)
            onDone()
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch { repository.deleteClient(client) }
    }

    fun saveProject(project: ProjectEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProject(project)
            onDone()
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch { repository.deleteProject(project) }
    }

    fun updateEnquiryStatus(enquiry: EnquiryEntity, status: String) {
        viewModelScope.launch { repository.updateEnquiry(enquiry.copy(status = status)) }
    }

    fun deleteEnquiry(enquiry: EnquiryEntity) {
        viewModelScope.launch { repository.deleteEnquiry(enquiry) }
    }

    fun saveProfile(profile: StudioProfileEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            onDone()
        }
    }

    private data class CoreTuple(
        val profile: StudioProfileEntity,
        val pubDesigns: List<DesignEntity>,
        val allDesigns: List<DesignEntity>,
        val categories: List<CategoryEntity>,
        val activeRates: List<RateCardItemEntity>
    )

    private data class BusinessTuple(
        val allRates: List<RateCardItemEntity>,
        val activeServices: List<ServiceEntity>,
        val allServices: List<ServiceEntity>,
        val clients: List<ClientEntity>,
        val projects: List<ProjectEntity>
    )

    private data class AdminTuple(
        val enquiries: List<EnquiryEntity>,
        val isAuth: Boolean,
        val hasPasscode: Boolean,
        val hint: String
    )

    class Factory(
        private val repository: StudioRepository,
        private val authManager: AdminAuthManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(repository, authManager) as T
        }
    }
}
