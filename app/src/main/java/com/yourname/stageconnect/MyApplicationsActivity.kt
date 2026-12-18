package com.yourname.stageconnect

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.yourname.stageconnect.data.AppDatabase
import com.yourname.stageconnect.databinding.ActivityMyApplicationsBinding
import kotlinx.coroutines.launch

class MyApplicationsActivity : AppCompatActivity() {
    private lateinit var b: ActivityMyApplicationsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMyApplicationsBinding.inflate(layoutInflater)
        setContentView(b.root)

        val adapter = ApplicationAdapter()
        b.rvApplications.layoutManager = LinearLayoutManager(this)
        b.rvApplications.adapter = adapter
        b.btnBack.setOnClickListener { finish() }

        val session = SessionManager(this)
        val db = AppDatabase.get(this)

        lifecycleScope.launch {
            val applications = db.applicationDao()
                .getByStudent(session.userId)
                .sortedByDescending { it.appliedAt }

            val items = applications.map { a ->
                val subject = db.subjectDao().findById(a.subjectId)
                val creator = subject?.let { db.userDao().findById(it.creatorId) }
                val creatorName = when {
                    creator == null -> "—"
                    creator.companyName.isNotBlank() -> creator.companyName
                    else -> "${creator.firstName} ${creator.lastName}".trim()
                }
                ApplicationItem(
                    application = a,
                    subjectTitle = subject?.title ?: "Sujet supprimé",
                    domain = subject?.domain ?: "—",
                    creatorName = creatorName
                )
            }

            adapter.submitList(items)
            b.tvCount.text = "${items.size} candidature${if (items.size > 1) "s" else ""}"
            b.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}