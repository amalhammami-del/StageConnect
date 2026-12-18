package com.yourname.stageconnect.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {
    @Insert suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): UserEntity?

    @Query("SELECT * FROM users")
    suspend fun getAll(): List<UserEntity>

    @Query("UPDATE users SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Int, active: Boolean)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}

@Dao
interface SubjectDao {
    @Insert suspend fun insert(s: SubjectEntity): Long
    @Update suspend fun update(s: SubjectEntity)
    @Delete suspend fun delete(s: SubjectEntity)

    @Query("SELECT * FROM subjects WHERE status = 'approved'")
    suspend fun getApproved(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE creatorId = :userId")
    suspend fun getByCreator(userId: Int): List<SubjectEntity>

    @Query("SELECT * FROM subjects")
    suspend fun getAll(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): SubjectEntity?

    @Query("UPDATE subjects SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Int, status: String)
}

@Dao
interface ApplicationDao {
    @Insert suspend fun insert(a: ApplicationEntity): Long

    @Query("SELECT * FROM applications WHERE studentId = :studentId")
    suspend fun getByStudent(studentId: Int): List<ApplicationEntity>

    @Query("SELECT * FROM applications WHERE subjectId IN (SELECT id FROM subjects WHERE creatorId = :creatorId)")
    suspend fun getForCreator(creatorId: Int): List<ApplicationEntity>

    @Query("SELECT * FROM applications")
    suspend fun getAll(): List<ApplicationEntity>

    @Query("UPDATE applications SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Int, status: String)
}