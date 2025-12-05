package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.KycRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KycDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKyc(kyc: KycRecordEntity)

    @Query("SELECT * FROM inls_kyc_records WHERE userId = :userId")
    fun getKycByUserId(userId: String): Flow<KycRecordEntity?>

    @Query("SELECT * FROM inls_kyc_records WHERE status = 'pending'")
    fun getPendingKycs(): Flow<List<KycRecordEntity>>

    @Update
    suspend fun updateKyc(kyc: KycRecordEntity)
}
