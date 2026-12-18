package com.yourname.stageconnect

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.databinding.ActivityReceivedApplicationsBinding
import kotlinx.coroutines.launch

class ReceivedApplicationsActivity : AppCompatActivity() {
    private lateinit var b: ActivityReceivedApplicationsBinding
    private lateinit var db: AppDatabase
    private lateinit var session: SessionManager
    private lateinit var adapter: ReceivedApplicationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityReceivedApplicationsBinding.inflate(layoutInflater)
        setContentView(b.root)

        session = SessionManager(this)
        db = AppDatabase.get(this)

        adapter = ReceivedApplicationAdapter(
            onAccept = { confirm(it, "accepted") },
            onReject = { confirm(it, "rejected") }
        )
        b.rvReceived.layoutManager = LinearLayoutManager(this)
        b.rvReceived.adapter = adapter
        b.btnBack.setOnClickListener { finish() }

        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            // Uniquement les candidatures sur les sujets du créateur connecté
            val applications = db.applicationDao().getForCreator(session.userId)

            val items = applications.map { a ->
                val subject = db.subjectDao().findById(a.subjectId)
                val student = db.userDao().findById(a.studentId)
                ReceivedItem(
                    application = a,
                    subjectTitle = subject?.title ?: "Sujet supprimé",
                    studentName = student?.let { "${it.firstName} ${it.lastName}".trim() } ?: "Étudiant",
                    email = student?.email.orEmpty(),
                    skills = student?.skills.orEmpty()
                )
            }.sortedWith(
                compareBy<ReceivedItem>(
                    { it.application.status != "pending" },
                    { -it.application.appliedAt }
                )
            )

            adapter.submitList(items)
            b.tvCount.text = "${items.size} candidature${if (items.size > 1) "s" else ""}"
            b.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun confirm(item: ReceivedItem, status: String) {
        val accept = status == "accepted"
        MaterialAlertDialogBuilder(this)
            .setTitle(if (accept) "Accepter la candidature ?" else "Refuser la candidature ?")
            .setMessage("${item.studentName} — ${item.subjectTitle}")
            .setNegativeButton("Annuler", null)
            .setPositiveButton(if (accept) "Accepter" else "Refuser") { _, _ ->
                lifecycleScope.launch {
                    db.applicationDao().setStatus(item.application.id, status)
                    Snackbar.make(b.root, "Statut mis à jour.", Snackbar.LENGTH_LONG).show()
                    loadData()
                }
            }
            .show()
    }
}