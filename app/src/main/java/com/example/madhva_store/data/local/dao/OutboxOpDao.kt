package com.example.madhva_store.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import com.example.madhva_store.data.local.entity.OutboxOpEntity

@Dao
interface OutboxOpDao {

    @Insert
    suspend fun insert(op: OutboxOpEntity)
}
