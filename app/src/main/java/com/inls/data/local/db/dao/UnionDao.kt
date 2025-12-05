package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.UnionEntity

/**
 * Data Access Object for Union entity
 */
@Dao
interface UnionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnion(union: UnionEntity)
    
    @Query("SELECT * FROM inls_unions")
    suspend fun getAllUnions(): List<UnionEntity>
    
    @Query("SELECT * FROM inls_unions WHERE unionId = :id")
    suspend fun getUnionById(id: String): UnionEntity?
    
    @Query("SELECT * FROM inls_unions WHERE status = :status")
    suspend fun getUnionsByStatus(status: String): List<UnionEntity>
    
    @Query("SELECT * FROM inls_unions WHERE name LIKE '%' || :query || '%' OR registrationId LIKE '%' || :query || '%'")
    suspend fun searchUnions(query: String): List<UnionEntity>
    
    @Query("UPDATE inls_unions SET status = :status, updatedAt = :timestamp WHERE unionId = :unionId")
    suspend fun updateUnionStatus(unionId: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_unions SET isActive = :isActive, updatedAt = :timestamp WHERE unionId = :unionId")
    suspend fun updateUnionActiveStatus(unionId: String, isActive: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_unions SET memberCount = memberCount + 1, updatedAt = :timestamp WHERE unionId = :unionId")
    suspend fun incrementMemberCount(unionId: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_unions SET memberCount = memberCount - 1, updatedAt = :timestamp WHERE unionId = :unionId")
    suspend fun decrementMemberCount(unionId: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("DELETE FROM inls_unions WHERE unionId = :unionId")
    suspend fun deleteUnion(unionId: String)
    
    @Query("SELECT COUNT(*) FROM inls_unions")
    suspend fun getUnionCount(): Int
    
    @Query("SELECT COUNT(*) FROM inls_unions WHERE status = :status")
    suspend fun getUnionCountByStatus(status: String): Int
}