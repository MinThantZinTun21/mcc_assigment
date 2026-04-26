package uk.ncc.wellfitness.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import uk.ncc.wellfitness.data.local.dao.ActivityLogDao
import uk.ncc.wellfitness.data.local.db.WellFitnessDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDb(@ApplicationContext context: Context): WellFitnessDatabase =
        Room.databaseBuilder(context, WellFitnessDatabase::class.java, "well_fitness.db").build()

    @Provides
    fun provideActivityDao(db: WellFitnessDatabase): ActivityLogDao = db.activityLogDao()
}
