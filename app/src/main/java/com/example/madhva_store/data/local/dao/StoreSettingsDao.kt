package com.example.madhva_store.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.madhva_store.data.local.entity.StoreSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreSettingsDao {

    @Insert
    suspend fun insert(settings: StoreSettingsEntity)

    @Query("SELECT * FROM store_settings WHERE id = 'store'")
    fun observe(): Flow<StoreSettingsEntity?>

    @Query("SELECT COUNT(*) FROM store_settings")
    suspend fun count(): Int
}
