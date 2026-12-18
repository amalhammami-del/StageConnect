package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourname.stageconnect.databinding.ItemMessageBinding

data class ChatMessage(val id: Long, val text: String, val fromUser: Boolean)

private object MessageDiff : DiffUtil.ItemCallback<ChatMessage>() {
    override fun areItemsTheSame(a: ChatMessage, b: ChatMessage) = a.id == b.id
    override fun areContentsTheSame(a: ChatMessage, b: ChatMessage) = a == b
}

class MessageAdapter : ListAdapter<ChatMessage, MessageAdapter.VH>(MessageDiff) {

    class VH(val b: ItemMessageBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = getItem(position)
        val tv = holder.b.tvMessage

        tv.text = m.text
        tv.backgroundTintList = ColorStateList.valueOf(
            Color.parseColor(if (m.fromUser) "#059669" else "#E2E8F0")
        )
        tv.setTextColor(Color.parseColor(if (m.fromUser) "#FFFFFF" else "#0F172A"))

        val lp = tv.layoutParams as LinearLayout.LayoutParams
        lp.gravity = if (m.fromUser) Gravity.END else Gravity.START
        tv.layoutParams = lp
    }
}