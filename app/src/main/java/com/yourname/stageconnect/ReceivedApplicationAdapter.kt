package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourname.stageconnect.data.ApplicationEntity
import com.yourname.stageconnect.databinding.ItemReceivedApplicationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReceivedItem(
    val application: ApplicationEntity,
    val subjectTitle: String,
    val studentName: String,
    val email: String,
    val skills: String
)

private object ReceivedDiff : DiffUtil.ItemCallback<ReceivedItem>() {
    override fun areItemsTheSame(a: ReceivedItem, b: ReceivedItem) =
        a.application.id == b.application.id
    override fun areContentsTheSame(a: ReceivedItem, b: ReceivedItem) = a == b
}

class ReceivedApplicationAdapter(
    private val onAccept: (ReceivedItem) -> Unit,
    private val onReject: (ReceivedItem) -> Unit
) : ListAdapter<ReceivedItem, ReceivedApplicationAdapter.VH>(ReceivedDiff) {

    class VH(val b: ItemReceivedApplicationBinding) : RecyclerView.ViewHolder(b.root)

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemReceivedApplicationBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val a = item.application
        val b = holder.b

        b.tvSubject.text = "📚 ${item.subjectTitle}"
        b.tvStudent.text = item.studentName
        b.tvEmail.text = item.email
        b.tvSkills.visibility = if (item.skills.isBlank()) View.GONE else View.VISIBLE
        b.tvSkills.text = "🔧 ${item.skills}"
        b.tvMotivation.text = "« ${a.motivation} »"
        b.tvDate.text = "Postulé le ${dateFormat.format(Date(a.appliedAt))}"

        val (label, bg, fg) = when (a.status) {
            "accepted" -> Triple("✅ Acceptée", "#D1FAE5", "#065F46")
            "rejected" -> Triple("❌ Refusée", "#FEE2E2", "#991B1B")
            else -> Triple("⏳ En attente", "#FEF3C7", "#92400E")
        }
        b.tvStatus.text = label
        b.tvStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bg))
        b.tvStatus.setTextColor(Color.parseColor(fg))

        // Comme sur le web : boutons seulement si la candidature est en attente
        b.layoutActions.visibility = if (a.status == "pending") View.VISIBLE else View.GONE
        b.btnAccept.setOnClickListener { onAccept(item) }
        b.btnReject.setOnClickListener { onReject(item) }
    }
}