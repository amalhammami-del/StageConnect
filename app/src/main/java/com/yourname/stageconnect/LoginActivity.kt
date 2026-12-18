package com.yourname.stageconnect

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.data.sha256
import com.yourname.stageconnect.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        val session = SessionManager(this)
        val db = AppDatabase.get(this)

        if (session.isLoggedIn) {
            openDashboard(session.role)
            return
        }

        lifecycleScope.launch { db.seedIfEmpty() }

        b.btnLogin.setOnClickListener {
            val email = b.etEmail.text.toString().trim()
            val pwd = b.etPassword.text.toString()
            if (email.isEmpty() || pwd.isEmpty()) {
                Snackbar.make(b.root, "Remplissez tous les champs", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                db.seedIfEmpty()
                val user = db.userDao().findByEmail(email)
                if (user == null || user.passwordHash != pwd.sha256() || !user.isActive) {
                    Snackbar.make(b.root, "Email ou mot de passe incorrect", Snackbar.LENGTH_LONG).show()
                    return@launch
                }
                session.save(user.id, "${user.firstName} ${user.lastName}".trim(), user.role)
                openDashboard(user.role)
            }
        }

        b.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun openDashboard(role: String) {
        val target = when (role) {
            "student" -> StudentDashboardActivity::class.java
            "professor" -> ProfessorDashboardActivity::class.java
            "company" -> CompanyDashboardActivity::class.java
            else -> AdminDashboardActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }
}