package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.LoginSessionEntity

@Dao
interface LoginSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: LoginSessionEntity)

    @Query("SELECT * FROM inls_login_sessions WHERE userId = :userId")
    suspend fun getSessionByUserId(userId: String): LoginSessionEntity?

    @Query("DELETE FROM inls_login_sessions WHERE userId = :userId")
    suspend fun clearSession(userId: String)

    @Query("DELETE FROM inls_login_sessions")
    suspend fun clearAllSessions()
}
