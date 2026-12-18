package com.yourname.stageconnect

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.data.SubjectEntity
import com.yourname.stageconnect.databinding.ActivityCreatorDashboardBinding
import kotlinx.coroutines.launch

abstract class CreatorDashboardActivity : AppCompatActivity() {
    protected abstract val subtitle: String
    protected abstract val newLabel: String
    protected abstract val colorStart: String
    protected abstract val colorEnd: String

    private lateinit var b: ActivityCreatorDashboardBinding
    private lateinit var db: AppDatabase
    private lateinit var session: SessionManager
    private lateinit var adapter: MySubjectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCreatorDashboardBinding.inflate(layoutInflater)
        setContentView(b.root)

        session = SessionManager(this)
        db = AppDatabase.get(this)

        val start = Color.parseColor(colorStart)
        val end = Color.parseColor(colorEnd)
        b.heroCard.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR, intArrayOf(start, end)
        ).apply { cornerRadius = 24f * resources.displayMetrics.density }
        b.btnNew.backgroundTintList = ColorStateList.valueOf(start)
        b.btnReceived.setTextColor(start)
        b.btnReceived.strokeColor = ColorStateList.valueOf(start)
        listOf(b.tvStatTotal, b.tvStatApproved, b.tvStatPending, b.tvStatRejected)
            .forEach { it.setTextColor(start) }

        val parts = session.userName.trim().split(" ").filter { it.isNotEmpty() }
        b.tvWelcome.text = "Bonjour, ${session.userName} 👋"
        b.tvAvatar.text = parts.take(2).joinToString("") { it.first().uppercase() }
        b.tvSubtitle.text = subtitle
        b.btnNew.text = newLabel

        adapter = MySubjectAdapter(
            onEdit = { subject ->
                startActivity(
                    Intent(this, SubjectFormActivity::class.java)
                        .putExtra("subjectId", subject.id)
                )
            },
            onDelete = { subject -> confirmDelete(subject) }
        )
        b.rvMySubjects.layoutManager = LinearLayoutManager(this)
        b.rvMySubjects.adapter = adapter

        b.btnNew.setOnClickListener {
            startActivity(Intent(this, SubjectFormActivity::class.java))
        }

        b.btnReceived.setOnClickListener {
            startActivity(Intent(this, ReceivedApplicationsActivity::class.java))
        }

        b.btnLogout.setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val subjects = db.subjectDao().getByCreator(session.userId)
            val pending = db.applicationDao()
                .getForCreator(session.userId)
                .count { it.status == "pending" }

            b.tvStatTotal.text = subjects.size.toString()
            b.tvStatApproved.text = subjects.count { it.status == "approved" }.toString()
            b.tvStatPending.text = subjects.count { it.status == "pending" }.toString()
            b.tvStatRejected.text = subjects.count { it.status == "rejected" }.toString()

            b.btnReceived.text =
                if (pending > 0) "📋 Candidatures ($pending)" else "📋 Candidatures"

            adapter.submitList(subjects)
            b.tvCount.text = "${subjects.size} sujet${if (subjects.size > 1) "s" else ""}"
            b.tvEmpty.visibility = if (subjects.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun confirmDelete(subject: SubjectEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer ce sujet ?")
            .setMessage(subject.title)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                lifecycleScope.launch {
                    db.subjectDao().delete(subject)
                    Snackbar.make(b.root, "Sujet supprimé", Snackbar.LENGTH_LONG).show()
                    loadData()
                }
            }
            .show()
    }
}