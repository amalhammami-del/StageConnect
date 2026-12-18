package com.yourname.stageconnect

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.data.SubjectEntity
import com.yourname.stageconnect.databinding.ActivitySubjectFormBinding
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class SubjectFormActivity : AppCompatActivity() {
    private lateinit var b: ActivitySubjectFormBinding
    private lateinit var db: AppDatabase
    private lateinit var session: SessionManager
    private var editing: SubjectEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySubjectFormBinding.inflate(layoutInflater)
        setContentView(b.root)

        session = SessionManager(this)
        db = AppDatabase.get(this)

        b.btnBack.setOnClickListener { finish() }
        b.etDeadline.setOnClickListener { pickDate() }
        b.btnSave.setOnClickListener { save() }

        val subjectId = intent.getIntExtra("subjectId", -1)
        if (subjectId != -1) {
            b.tvFormTitle.text = "Modifier le sujet"
            b.btnSave.text = "Enregistrer"
            lifecycleScope.launch {
                val s = db.subjectDao().findById(subjectId)
                // On ne modifie que ses propres sujets
                if (s == null || s.creatorId != session.userId) {
                    finish()
                    return@launch
                }
                editing = s
                b.etTitle.setText(s.title)
                b.etDescription.setText(s.description)
                b.etDomain.setText(s.domain)
                b.etSkills.setText(s.requiredSkills)
                b.etDeadline.setText(s.deadline)
            }
        }
    }

    private fun pickDate() {
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                b.etDeadline.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", d, m + 1, y))
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun save() {
        val title = b.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            Snackbar.make(b.root, "Le titre est obligatoire.", Snackbar.LENGTH_LONG).show()
            return
        }
        val description = b.etDescription.text.toString().trim()
        val domain = b.etDomain.text.toString().trim()
        val skills = b.etSkills.text.toString().trim()
        val deadline = b.etDeadline.text.toString().trim()

        lifecycleScope.launch {
            val existing = editing
            if (existing == null) {
                db.subjectDao().insert(
                    SubjectEntity(
                        title = title,
                        description = description,
                        domain = domain,
                        requiredSkills = skills,
                        deadline = deadline,
                        status = "approved",
                        creatorId = session.userId,
                        creatorType = session.role
                    )
                )
                Toast.makeText(this@SubjectFormActivity, "Sujet publié ✅", Toast.LENGTH_LONG).show()
            } else {
                db.subjectDao().update(
                    existing.copy(
                        title = title,
                        description = description,
                        domain = domain,
                        requiredSkills = skills,
                        deadline = deadline
                    )
                )
                Toast.makeText(this@SubjectFormActivity, "Sujet mis à jour.", Toast.LENGTH_LONG).show()
            }
            finish()
        }
    }
}