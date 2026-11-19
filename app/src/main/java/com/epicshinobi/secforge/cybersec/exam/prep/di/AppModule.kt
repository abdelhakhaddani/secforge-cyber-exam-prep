package com.epicshinobi.secforge.cybersec.exam.prep.di

import android.content.Context
import com.epicshinobi.secforge.cybersec.exam.prep.core.security.AppAccessGate
import com.epicshinobi.secforge.cybersec.exam.prep.core.security.OfflineUnlockedGate
import com.epicshinobi.secforge.cybersec.exam.prep.data.local.SecForgeDao
import com.epicshinobi.secforge.cybersec.exam.prep.data.local.SecForgeDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SecForgeDatabase =
        SecForgeDatabase.build(context)

    @Provides
    fun provideDao(database: SecForgeDatabase): SecForgeDao = database.secForgeDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityGateModule {

    @Binds
    @Singleton
    abstract fun bindAccessGate(impl: OfflineUnlockedGate): AppAccessGate
}
