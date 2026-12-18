package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourname.stageconnect.data.SubjectEntity
import com.yourname.stageconnect.databinding.ItemMySubjectBinding

private object MySubjectDiff : DiffUtil.ItemCallback<SubjectEntity>() {
    override fun areItemsTheSame(a: SubjectEntity, b: SubjectEntity) = a.id == b.id
    override fun areContentsTheSame(a: SubjectEntity, b: SubjectEntity) = a == b
}

class MySubjectAdapter(
    private val onEdit: (SubjectEntity) -> Unit,
    private val onDelete: (SubjectEntity) -> Unit
) : ListAdapter<SubjectEntity, MySubjectAdapter.VH>(MySubjectDiff) {

    class VH(val b: ItemMySubjectBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMySubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = getItem(position)
        val b = holder.b

        b.tvDomain.text = s.domain.ifBlank { "—" }
        b.tvTitle.text = s.title
        b.tvMeta.text = "📅 ${s.deadline.ifBlank { "—" }}"
        b.tvSkills.text = "🔧 ${s.requiredSkills.ifBlank { "—" }}"
        b.tvDescription.text = s.description

        val (label, bg, fg) = when (s.status) {
            "approved" -> Triple("✅ Approuvé", "#D1FAE5", "#065F46")
            "rejected" -> Triple("❌ Rejeté", "#FEE2E2", "#991B1B")
            else -> Triple("⏳ En attente", "#FEF3C7", "#92400E")
        }
        b.tvStatus.text = label
        b.tvStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bg))
        b.tvStatus.setTextColor(Color.parseColor(fg))

        b.btnEdit.setOnClickListener { onEdit(s) }
        b.btnDelete.setOnClickListener { onDelete(s) }
    }
}