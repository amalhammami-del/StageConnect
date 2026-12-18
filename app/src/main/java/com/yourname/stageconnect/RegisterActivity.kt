package com.yourname.stageconnect

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.data.UserEntity
import com.yourname.stageconnect.data.sha256
import com.yourname.stageconnect.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var b: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.rgRole.addOnButtonCheckedListener { _, id, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            b.layoutStudent.visibility = if (id == R.id.rbStudent) View.VISIBLE else View.GONE
            b.layoutProfessor.visibility = if (id == R.id.rbProfessor) View.VISIBLE else View.GONE
            b.layoutCompany.visibility = if (id == R.id.rbCompany) View.VISIBLE else View.GONE
        }

        b.btnRegister.setOnClickListener { register() }
        b.tvLogin.setOnClickListener { finish() }
    }

    private fun register() {
        val role = when (b.rgRole.checkedButtonId) {
            R.id.rbProfessor -> "professor"
            R.id.rbCompany -> "company"
            else -> "student"
        }
        val first = b.etFirstName.text.toString().trim()
        val last = b.etLastName.text.toString().trim()
        val email = b.etEmail.text.toString().trim().lowercase()
        val pwd = b.etPassword.text.toString()
        val confirm = b.etConfirm.text.toString()

        fun error(msg: String) = Snackbar.make(b.root, msg, Snackbar.LENGTH_LONG).show()

        if (first.isEmpty() || last.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
            return error("Remplissez tous les champs obligatoires")
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return error("Adresse email invalide")
        if (pwd.length < 6) return error("Mot de passe : 6 caractères minimum")
        if (pwd != confirm) return error("Les mots de passe ne correspondent pas")
        if (role == "company" && b.etCompanyName.text.isNullOrBlank()) {
            return error("Indiquez le nom de l'entreprise")
        }

        lifecycleScope.launch {
            val dao = AppDatabase.get(this@RegisterActivity).userDao()
            if (dao.findByEmail(email) != null) {
                error("Cet email est déjà utilisé")
                return@launch
            }
            dao.insert(
                UserEntity(
                    role = role,
                    firstName = first,
                    lastName = last,
                    email = email,
                    passwordHash = pwd.sha256(),
                    skills = b.etSkills.text.toString().trim(),
                    university = b.etUniversity.text.toString().trim(),
                    department = b.etDepartment.text.toString().trim(),
                    companyName = b.etCompanyName.text.toString().trim(),
                    companySector = b.etCompanySector.text.toString().trim()
                )
            )
            Toast.makeText(this@RegisterActivity, "Compte créé ! Connectez-vous.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}