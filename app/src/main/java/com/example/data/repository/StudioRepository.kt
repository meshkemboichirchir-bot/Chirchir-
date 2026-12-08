package com.example.data.repository

import com.example.data.local.CategoryEntity
import com.example.data.local.ClientEntity
import com.example.data.local.DesignEntity
import com.example.data.local.EnquiryEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RateCardItemEntity
import com.example.data.local.SeedData
import com.example.data.local.ServiceEntity
import com.example.data.local.StudioDao
import com.example.data.local.StudioProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudioRepository(private val dao: StudioDao) {

    val publishedDesigns: Flow<List<DesignEntity>> = dao.observePublishedDesigns()
    val allDesigns: Flow<List<DesignEntity>> = dao.observeAllDesigns()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val activeRateCard: Flow<List<RateCardItemEntity>> = dao.observeActiveRateCard()
    val allRateCard: Flow<List<RateCardItemEntity>> = dao.observeAllRateCard()
    val activeServices: Flow<List<ServiceEntity>> = dao.observeActiveServices()
    val allServices: Flow<List<ServiceEntity>> = dao.observeAllServices()
    val clients: Flow<List<ClientEntity>> = dao.observeClients()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val enquiries: Flow<List<EnquiryEntity>> = dao.observeEnquiries()
    val studioProfile: Flow<StudioProfileEntity> =
        dao.observeStudioProfile().map { it ?: StudioProfileEntity() }

    suspend fun initialize() {
        SeedData.ensureSeeded(dao)
    }

    suspend fun recordSiteVisit() {
        dao.incrementSiteVisits()
    }

    suspend fun recordDesignView(designId: Long) {
        dao.incrementDesignViewCount(designId)
    }

    suspend fun saveDesign(design: DesignEntity): Long {
        val cleanSlug = SeedData.slugify(design.slug.ifBlank { design.title })
        return dao.upsertDesign(
            design.copy(
                slug = cleanSlug,
                seoTitle = design.seoTitle.ifBlank { "${design.title} | CREATIVE EMPIRE STUDIOS" },
                seoDescription = design.seoDescription.ifBlank { design.description.take(155) },
                altText = design.altText.ifBlank { "${design.title} - ${design.categoryName} by Creative Empire Studios" },
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteDesign(design: DesignEntity) = dao.deleteDesign(design)

    suspend fun saveCategory(category: CategoryEntity): Long =
        dao.upsertCategory(category.copy(slug = SeedData.slugify(category.name)))

    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    suspend fun saveRateCardItem(item: RateCardItemEntity): Long = dao.upsertRateCardItem(item)
    suspend fun deleteRateCardItem(item: RateCardItemEntity) = dao.deleteRateCardItem(item)

    suspend fun saveService(service: ServiceEntity): Long = dao.upsertService(service)
    suspend fun deleteService(service: ServiceEntity) = dao.deleteService(service)

    suspend fun saveClient(client: ClientEntity): Long = dao.upsertClient(client)
    suspend fun deleteClient(client: ClientEntity) = dao.deleteClient(client)

    suspend fun saveProject(project: ProjectEntity): Long =
        dao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteProject(project: ProjectEntity) = dao.deleteProject(project)

    suspend fun submitEnquiry(enquiry: EnquiryEntity): Long = dao.insertEnquiry(enquiry)
    suspend fun updateEnquiry(enquiry: EnquiryEntity) = dao.updateEnquiry(enquiry)
    suspend fun deleteEnquiry(enquiry: EnquiryEntity) = dao.deleteEnquiry(enquiry)

    suspend fun saveProfile(profile: StudioProfileEntity) = dao.upsertStudioProfile(profile)
}
