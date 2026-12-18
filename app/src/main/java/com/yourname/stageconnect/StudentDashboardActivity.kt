package com.yourname.stageconnect

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.data.ApplicationEntity
import com.yourname.stageconnect.data.SubjectEntity
import com.yourname.stageconnect.databinding.ActivityStudentDashboardBinding
import kotlinx.coroutines.launch

class StudentDashboardActivity : AppCompatActivity() {
    private lateinit var b: ActivityStudentDashboardBinding
    private lateinit var db: AppDatabase
    private lateinit var session: SessionManager
    private lateinit var adapter: SubjectAdapter

    private var allItems: List<SubjectItem> = emptyList()
    private var sortByMatch = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(b.root)

        session = SessionManager(this)
        db = AppDatabase.get(this)

        val parts = session.userName.trim().split(" ").filter { it.isNotEmpty() }
        b.tvWelcome.text = "Bonjour, ${parts.firstOrNull() ?: ""} 👋"
        b.tvAvatar.text = parts.take(2).joinToString("") { it.first().uppercase() }

        adapter = SubjectAdapter { subject -> showApplyDialog(subject) }
        b.rvSubjects.layoutManager = LinearLayoutManager(this)
        b.rvSubjects.adapter = adapter

        b.btnLogout.setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        b.cardApplications.setOnClickListener {
            startActivity(Intent(this, MyApplicationsActivity::class.java))
        }

        b.etSearch.doAfterTextChanged { applyFilter() }

        b.toggleSort.addOnButtonCheckedListener { _, id, isChecked ->
            if (isChecked) {
                sortByMatch = id == R.id.btnSortMatch
                applyFilter()
            }
        }

        addAssistantButton()
    }

    /** Bouton flottant « Assistant » en bas à droite. */
    private fun addAssistantButton() {
        val density = resources.displayMetrics.density
        val fab = ExtendedFloatingActionButton(this).apply {
            text = "🤖 Assistant"
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                startActivity(Intent(this@StudentDashboardActivity, AssistantActivity::class.java))
            }
        }
        val params = CoordinatorLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            val margin = (16 * density).toInt()
            setMargins(margin, margin, margin, (40 * density).toInt())
        }
        b.root.addView(fab, params)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val skills = db.userDao().findById(session.userId)?.skills.orEmpty()
            val mySkills = skillTokens(skills).toSet()
            val applications = db.applicationDao().getByStudent(session.userId)
            val appliedIds = applications.map { it.subjectId }.toSet()
            val subjects = db.subjectDao().getApproved()

            allItems = subjects.map { s ->
                val creator = db.userDao().findById(s.creatorId)
                val name = when {
                    creator == null -> "—"
                    creator.companyName.isNotBlank() -> creator.companyName
                    else -> "${creator.firstName} ${creator.lastName}".trim()
                }
                SubjectItem(
                    subject = s,
                    creatorName = name,
                    score = calculateMatchScore(skills, s.requiredSkills),
                    applied = s.id in appliedIds,
                    mySkills = mySkills
                )
            }

            b.tvStatAvailable.text = subjects.size.toString()
            b.tvStatApplications.text = applications.size.toString()
            b.tvStatAccepted.text = applications.count { it.status == "accepted" }.toString()
            b.tvStatPending.text = applications.count { it.status == "pending" }.toString()

            applyFilter()
        }
    }

    private fun applyFilter() {
        val q = b.etSearch.text.toString().trim().lowercase()
        val filtered = allItems.filter {
            q.isEmpty() ||
                    it.subject.title.lowercase().contains(q) ||
                    it.subject.domain.lowercase().contains(q) ||
                    it.subject.requiredSkills.lowercase().contains(q)
        }
        val sorted = if (sortByMatch) {
            filtered.sortedByDescending { it.score }
        } else {
            filtered.sortedBy { it.subject.title.lowercase() }
        }
        adapter.submitList(sorted)
        b.tvCount.text = "${sorted.size} sujet${if (sorted.size > 1) "s" else ""}"
        b.tvEmpty.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showApplyDialog(subject: SubjectEntity) {
        val view = layoutInflater.inflate(R.layout.dialog_apply, null)
        view.findViewById<TextView>(R.id.tvDialogSubject).text = subject.title
        val etMotivation = view.findViewById<TextInputEditText>(R.id.etMotivation)

        MaterialAlertDialogBuilder(this)
            .setTitle("Postuler")
            .setView(view)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Envoyer") { _, _ ->
                val motivation = etMotivation.text.toString().trim()
                if (motivation.length < 10) {
                    Snackbar.make(b.root, "Écrivez une courte motivation (10 caractères min.)", Snackbar.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    db.applicationDao().insert(
                        ApplicationEntity(
                            studentId = session.userId,
                            subjectId = subject.id,
                            motivation = motivation
                        )
                    )
                    Snackbar.make(b.root, "Candidature envoyée ✅", Snackbar.LENGTH_LONG).show()
                    loadData()
                }
            }
            .show()
    }
}