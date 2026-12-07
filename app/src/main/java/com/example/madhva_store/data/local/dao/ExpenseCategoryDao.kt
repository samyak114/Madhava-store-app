package com.example.madhva_store.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.madhva_store.data.local.entity.ExpenseCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseCategoryDao {

    @Insert
    suspend fun insertAll(categories: List<ExpenseCategoryEntity>)

    @Query("SELECT * FROM expense_categories WHERE isActive = 1 ORDER BY name COLLATE NOCASE")
    fun observeActive(): Flow<List<ExpenseCategoryEntity>>
}
