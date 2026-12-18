package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.yourname.stageconnect.data.SubjectEntity
import com.yourname.stageconnect.databinding.ItemSubjectBinding

data class SubjectItem(
    val subject: SubjectEntity,
    val creatorName: String,
    val score: Int,
    val applied: Boolean,
    val mySkills: Set<String>
)

private val SPLITTER = Regex("[\\s,;]+")

fun skillTokens(text: String?): List<String> =
    text.orEmpty().lowercase().trim().split(SPLITTER).filter { it.isNotEmpty() }

/** Same logic as the PHP version: common skills / required skills x 100. */
fun calculateMatchScore(studentSkills: String?, subjectSkills: String?): Int {
    val student = skillTokens(studentSkills).toSet()
    val required = skillTokens(subjectSkills)
    if (student.isEmpty() || required.isEmpty()) return 0
    return Math.round(required.count { it in student } * 100f / required.size)
}

private object SubjectDiff : DiffUtil.ItemCallback<SubjectItem>() {
    override fun areItemsTheSame(a: SubjectItem, b: SubjectItem) = a.subject.id == b.subject.id
    override fun areContentsTheSame(a: SubjectItem, b: SubjectItem) = a == b
}

class SubjectAdapter(
    private val onApply: (SubjectEntity) -> Unit
) : ListAdapter<SubjectItem, SubjectAdapter.VH>(SubjectDiff) {

    class VH(val b: ItemSubjectBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val s = item.subject
        val b = holder.b

        b.tvDomain.text = s.domain
        b.tvApplied.visibility = if (item.applied) View.VISIBLE else View.GONE
        b.tvTitle.text = s.title
        b.tvMeta.text = "👤 ${item.creatorName}  ·  📅 ${s.deadline}"
        b.tvDescription.text = s.description

        // Score IA : badge + barre de progression
        val (bg, fg, icon) = when {
            item.score >= 70 -> Triple("#D1FAE5", "#065F46", "🟢")
            item.score >= 40 -> Triple("#FEF3C7", "#92400E", "🟡")
            else -> Triple("#FEE2E2", "#991B1B", "🔴")
        }
        val bar = when {
            item.score >= 70 -> "#059669"
            item.score >= 40 -> "#D97706"
            else -> "#DC2626"
        }
        b.tvMatch.text = "$icon ${item.score}% match"
        b.tvMatch.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bg))
        b.tvMatch.setTextColor(Color.parseColor(fg))
        b.pbMatch.setIndicatorColor(Color.parseColor(bar))
        b.pbMatch.setProgressCompat(item.score, false)

        // Pastilles de compétences (vertes si l'étudiant les a)
        b.chipSkills.removeAllViews()
        val ctx = b.root.context
        val density = ctx.resources.displayMetrics.density
        s.requiredSkills.split(",", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { skill ->
                val tokens = skillTokens(skill)
                val matched = tokens.isNotEmpty() && tokens.all { it in item.mySkills }
                val chip = Chip(ctx).apply {
                    text = if (matched) "✓ $skill" else skill
                    isClickable = false
                    isCheckable = false
                    textSize = 11f
                    setTextColor(Color.parseColor(if (matched) "#065F46" else "#475569"))
                    chipBackgroundColor = ColorStateList.valueOf(
                        Color.parseColor(if (matched) "#D1FAE5" else "#F1F5F9")
                    )
                    chipStrokeWidth = 0f
                    setEnsureMinTouchTargetSize(false)
                    chipMinHeight = 28f * density
                }
                b.chipSkills.addView(chip)
            }

        b.btnApply.isEnabled = !item.applied
        b.btnApply.text = if (item.applied) "✓ Candidature envoyée" else "📩 Postuler"
        b.btnApply.setOnClickListener { onApply(s) }
    }
}