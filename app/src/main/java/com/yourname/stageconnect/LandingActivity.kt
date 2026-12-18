package com.yourname.stageconnect

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.databinding.ActivityLandingBinding
import kotlinx.coroutines.launch

class LandingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Déjà connecté : on ouvre directement le bon tableau de bord
        val session = SessionManager(this)
        if (session.isLoggedIn) {
            val target = when (session.role) {
                "student" -> StudentDashboardActivity::class.java
                "professor" -> ProfessorDashboardActivity::class.java
                "company" -> CompanyDashboardActivity::class.java
                else -> AdminDashboardActivity::class.java
            }
            startActivity(Intent(this, target))
            finish()
            return
        }

        val b = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Prépare les comptes de test dès le premier lancement
        lifecycleScope.launch { AppDatabase.get(this@LandingActivity).seedIfEmpty() }

        b.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        b.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}