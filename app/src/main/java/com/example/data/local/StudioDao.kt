package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {

    // --- DESIGNS ---
    @Query("SELECT * FROM designs WHERE isPublished = 1 ORDER BY isPinned DESC, isFeatured DESC, updatedAt DESC")
    fun observePublishedDesigns(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAllDesigns(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id LIMIT 1")
    suspend fun getDesignById(id: Long): DesignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDesign(design: DesignEntity): Long

    @Delete
    suspend fun deleteDesign(design: DesignEntity)

    @Query("UPDATE designs SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementDesignViewCount(id: Long)

    @Query("SELECT COUNT(*) FROM designs")
    suspend fun getDesignCount(): Int

    // --- CATEGORIES ---
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    // --- RATE CARD ---
    @Query("SELECT * FROM rate_card_items WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveRateCard(): Flow<List<RateCardItemEntity>>

    @Query("SELECT * FROM rate_card_items ORDER BY sortOrder ASC, id ASC")
    fun observeAllRateCard(): Flow<List<RateCardItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRateCardItem(item: RateCardItemEntity): Long

    @Delete
    suspend fun deleteRateCardItem(item: RateCardItemEntity)

    @Query("SELECT COUNT(*) FROM rate_card_items")
    suspend fun getRateCardCount(): Int

    // --- SERVICES ---
    @Query("SELECT * FROM services WHERE isActive = 1 ORDER BY isPopular DESC, id ASC")
    fun observeActiveServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services ORDER BY isPopular DESC, id ASC")
    fun observeAllServices(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertService(service: ServiceEntity): Long

    @Delete
    suspend fun deleteService(service: ServiceEntity)

    @Query("SELECT COUNT(*) FROM services")
    suspend fun getServiceCount(): Int

    // --- CLIENTS & TESTIMONIALS (Strictly user-entered, no fake data seeded) ---
    @Query("SELECT * FROM clients ORDER BY isFeatured DESC, createdAt DESC")
    fun observeClients(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClient(client: ClientEntity): Long

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    // --- PROJECTS ---
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity): Long

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    // --- ENQUIRIES ---
    @Query("SELECT * FROM enquiries ORDER BY createdAt DESC")
    fun observeEnquiries(): Flow<List<EnquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: EnquiryEntity): Long

    @Update
    suspend fun updateEnquiry(enquiry: EnquiryEntity)

    @Delete
    suspend fun deleteEnquiry(enquiry: EnquiryEntity)

    // --- STUDIO PROFILE ---
    @Query("SELECT * FROM studio_profile WHERE id = 1 LIMIT 1")
    fun observeStudioProfile(): Flow<StudioProfileEntity?>

    @Query("SELECT * FROM studio_profile WHERE id = 1 LIMIT 1")
    suspend fun getStudioProfile(): StudioProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudioProfile(profile: StudioProfileEntity)

    @Query("UPDATE studio_profile SET totalSiteVisits = totalSiteVisits + 1 WHERE id = 1")
    suspend fun incrementSiteVisits()
}
