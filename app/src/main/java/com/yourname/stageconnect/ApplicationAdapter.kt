package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourname.stageconnect.data.ApplicationEntity
import com.yourname.stageconnect.databinding.ItemApplicationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApplicationItem(
    val application: ApplicationEntity,
    val subjectTitle: String,
    val domain: String,
    val creatorName: String
)

private object ApplicationDiff : DiffUtil.ItemCallback<ApplicationItem>() {
    override fun areItemsTheSame(a: ApplicationItem, b: ApplicationItem) =
        a.application.id == b.application.id

    override fun areContentsTheSame(a: ApplicationItem, b: ApplicationItem) = a == b
}

class ApplicationAdapter : ListAdapter<ApplicationItem, ApplicationAdapter.VH>(ApplicationDiff) {

    class VH(val b: ItemApplicationBinding) : RecyclerView.ViewHolder(b.root)

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemApplicationBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val a = item.application
        val b = holder.b

        b.tvDomain.text = item.domain
        b.tvTitle.text = item.subjectTitle
        b.tvMeta.text = "👤 ${item.creatorName}  ·  📅 Postulé le ${dateFormat.format(Date(a.appliedAt))}"
        b.tvMotivation.text = "« ${a.motivation} »"

        val (label, bg, fg) = when (a.status) {
            "accepted" -> Triple("✅ Acceptée", "#D1FAE5", "#065F46")
            "rejected" -> Triple("❌ Refusée", "#FEE2E2", "#991B1B")
            else -> Triple("⏳ En attente", "#FEF3C7", "#92400E")
        }
        b.tvStatus.text = label
        b.tvStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bg))
        b.tvStatus.setTextColor(Color.parseColor(fg))
    }
}