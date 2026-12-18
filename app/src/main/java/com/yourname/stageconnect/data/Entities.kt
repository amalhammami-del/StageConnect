package com.yourname.stageconnect.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String,              // student | professor | company | admin
    val firstName: String,
    val lastName: String,
    val email: String,
    val passwordHash: String,
    val skills: String = "",
    val university: String = "",
    val department: String = "",
    val companyName: String = "",
    val companySector: String = "",
    val isActive: Boolean = true
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val domain: String,
    val requiredSkills: String,
    val deadline: String,
    val status: String = "pending",  // pending | approved | rejected
    val creatorId: Int,
    val creatorType: String          // professor | company
)

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val subjectId: Int,
    val motivation: String,
    val status: String = "pending",  // pending | accepted | rejected
    val appliedAt: Long = System.currentTimeMillis()
)