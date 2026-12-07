package com.example.madhva_store.di

import android.content.Context
import androidx.room.Room
import com.example.madhva_store.data.local.AppDatabase
import com.example.madhva_store.data.local.dao.AuditEventDao
import com.example.madhva_store.data.local.dao.ExpenseCategoryDao
import com.example.madhva_store.data.local.dao.OutboxOpDao
import com.example.madhva_store.data.local.dao.StaffUserDao
import com.example.madhva_store.data.local.dao.StoreSettingsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // No fallbackToDestructiveMigration. Schema changes need a migration.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "madhva_store.db").build()

    @Provides
    fun provideStoreSettingsDao(db: AppDatabase): StoreSettingsDao = db.storeSettingsDao()

    @Provides
    fun provideStaffUserDao(db: AppDatabase): StaffUserDao = db.staffUserDao()

    @Provides
    fun provideExpenseCategoryDao(db: AppDatabase): ExpenseCategoryDao = db.expenseCategoryDao()

    @Provides
    fun provideOutboxOpDao(db: AppDatabase): OutboxOpDao = db.outboxOpDao()

    @Provides
    fun provideAuditEventDao(db: AppDatabase): AuditEventDao = db.auditEventDao()
}
