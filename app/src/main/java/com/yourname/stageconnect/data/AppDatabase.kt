package com.yourname.stageconnect.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

fun String.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(toByteArray())
        .joinToString("") { "%02x".format(it) }

@Database(
    entities = [UserEntity::class, SubjectEntity::class, ApplicationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun subjectDao(): SubjectDao
    abstract fun applicationDao(): ApplicationDao

    /** Inserts the test accounts and subjects that are missing. */
    suspend fun seedIfEmpty() {
        seedMutex.withLock {
            val pwd = "password123".sha256()
            val u = userDao()

            suspend fun ensureUser(user: UserEntity): Int =
                u.findByEmail(user.email)?.id ?: u.insert(user).toInt()

            val alice = ensureUser(UserEntity(
                role = "student", firstName = "Alice", lastName = "Dupont",
                email = "etudiant@stageconnect.com", passwordHash = pwd,
                skills = "Python, TensorFlow, SQL, Machine Learning"))
            ensureUser(UserEntity(
                role = "student", firstName = "Bob", lastName = "Moreau",
                email = "etudiant2@stageconnect.com", passwordHash = pwd,
                skills = "PHP, Laravel, Vue.js, MySQL"))
            val prof = ensureUser(UserEntity(
                role = "professor", firstName = "Jean", lastName = "Martin",
                email = "professeur@stageconnect.com", passwordHash = pwd,
                department = "Informatique"))
            val company = ensureUser(UserEntity(
                role = "company", firstName = "Green", lastName = "Start",
                email = "entreprise@stageconnect.com", passwordHash = pwd,
                companyName = "GreenStart", companySector = "GreenTech"))
            ensureUser(UserEntity(
                role = "admin", firstName = "Admin", lastName = "",
                email = "admin@stageconnect.com", passwordHash = pwd))

            val s = subjectDao()
            if (s.getAll().isEmpty()) {
                val s1 = s.insert(SubjectEntity(
                    title = "Application IA pour diagnostic médical",
                    description = "Application mobile utilisant le machine learning pour aider au diagnostic précoce de maladies.",
                    domain = "IA & Santé", requiredSkills = "Python, TensorFlow, SQL, Machine Learning",
                    deadline = "30/06/2027", status = "approved",
                    creatorId = prof, creatorType = "professor")).toInt()
                s.insert(SubjectEntity(
                    title = "Plateforme e-commerce responsable",
                    description = "Marketplace de produits éco-responsables avec système de notation carbone.",
                    domain = "GreenTech", requiredSkills = "PHP, Laravel, MySQL, Vue.js",
                    deadline = "15/07/2027", status = "approved",
                    creatorId = company, creatorType = "company"))
                s.insert(SubjectEntity(
                    title = "Dashboard IoT maintenance industrielle",
                    description = "Tableau de bord temps réel pour la maintenance prédictive d'équipements connectés.",
                    domain = "IoT", requiredSkills = "Python, MQTT, React, InfluxDB",
                    deadline = "30/07/2027", status = "approved",
                    creatorId = company, creatorType = "company"))
                s.insert(SubjectEntity(
                    title = "Blockchain pour la traçabilité alimentaire",
                    description = "Solution blockchain pour tracer l'origine des produits alimentaires.",
                    domain = "Blockchain", requiredSkills = "Solidity, Node.js, React, Hyperledger",
                    deadline = "01/08/2027", status = "pending",
                    creatorId = prof, creatorType = "professor"))

                applicationDao().insert(ApplicationEntity(
                    studentId = alice, subjectId = s1,
                    motivation = "Je suis passionnée par l'IA médicale et souhaite contribuer à des projets à fort impact social.",
                    status = "accepted"))
            }
        }
    }

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        private val seedMutex = Mutex()

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "stageconnect.db"
            ).build().also { INSTANCE = it }
        }
    }
}