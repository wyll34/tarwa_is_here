package com.ouailal.moneytrack.data.repository

import com.ouailal.moneytrack.data.local.dao.CategoryDao
import com.ouailal.moneytrack.data.local.entity.CategoryEntity
import com.ouailal.moneytrack.data.local.mapper.toDomain
import com.ouailal.moneytrack.data.local.mapper.toEntity
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCategoryById(id: Long): Flow<Category?> =
        categoryDao.getCategoryById(id).map { it?.toDomain() }

    override fun getDefaultCategories(): Flow<List<Category>> =
        categoryDao.getDefaultCategories().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun insertCategory(category: Category): Long =
        categoryDao.insert(category.toEntity())

    override suspend fun updateCategory(category: Category) =
        categoryDao.update(category.toEntity())

    override suspend fun deleteCategory(category: Category) =
        categoryDao.delete(category.toEntity())

    override suspend fun ensureDefaultCategories() {
        if (categoryDao.getCategoryCount() == 0) {
            categoryDao.insertAll(defaultCategories)
        }
    }

    companion object {
        val defaultCategories = listOf(
            CategoryEntity(name = "Food & Dining", iconName = "restaurant", isDefault = true),
            CategoryEntity(name = "Transport", iconName = "directions_car", isDefault = true),
            CategoryEntity(name = "Shopping", iconName = "shopping_bag", isDefault = true),
            CategoryEntity(name = "Utilities", iconName = "bolt", isDefault = true),
            CategoryEntity(name = "Entertainment", iconName = "movie", isDefault = true),
            CategoryEntity(name = "Health", iconName = "local_hospital", isDefault = true),
            CategoryEntity(name = "Education", iconName = "school", isDefault = true),
            CategoryEntity(name = "Salary", iconName = "payments", isDefault = true),
            CategoryEntity(name = "Freelance", iconName = "work", isDefault = true),
            CategoryEntity(name = "Gift", iconName = "card_giftcard", isDefault = true),
            CategoryEntity(name = "Travel", iconName = "flight", isDefault = true),
            CategoryEntity(name = "Transfer", iconName = "swap_horiz", isDefault = true),
            CategoryEntity(name = "Other", iconName = "more_horiz", isDefault = true),
        )
    }
}
