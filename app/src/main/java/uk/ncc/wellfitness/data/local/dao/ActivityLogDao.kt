package uk.ncc.wellfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import uk.ncc.wellfitness.data.local.entity.ActivityLogEntity

@Dao
interface ActivityLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity)

    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY id DESC")
    fun observeLogsByUser(userId: Int): Flow<List<ActivityLogEntity>>
}
