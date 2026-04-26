package uk.ncc.wellfitness.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import uk.ncc.wellfitness.data.local.dao.ActivityLogDao
import uk.ncc.wellfitness.data.local.entity.ActivityLogEntity

@Database(
    entities = [ActivityLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WellFitnessDatabase : RoomDatabase() {
    abstract fun activityLogDao(): ActivityLogDao
}
