package com.example.madhva_store.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.madhva_store.data.local.entity.StaffUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffUserDao {

    @Insert
    suspend fun insert(staff: StaffUserEntity)

    @Update
    suspend fun update(staff: StaffUserEntity)

    @Query("SELECT * FROM staff_users WHERE id = :id")
    suspend fun findById(id: String): StaffUserEntity?

    @Query("SELECT * FROM staff_users ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<StaffUserEntity>>
}
