package com.yourname.stageconnect

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.yourname.stageconnect.databinding.ActivityAssistantBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mêmes règles que le chat simulé du site web (script.js)
private val AI_REPLIES: List<Pair<List<String>, String>> = listOf(
    listOf("postuler", "candidature", "comment postuler") to
            "Pour postuler, touchez le bouton « Postuler » d'un sujet. Rédigez une lettre de motivation personnalisée pour maximiser vos chances.",
    listOf("score", "ia", "match", "correspondance", "pourcentage") to
            "Le score IA est calculé en comparant vos compétences déclarées avec celles requises par le sujet. Plus le score est élevé, meilleure est la compatibilité. Pensez à mettre à jour vos compétences dans votre profil !",
    listOf("sujet", "trouver", "chercher", "recherche") to
            "Utilisez la barre de recherche pour filtrer les sujets par titre, domaine ou compétences. Le tri « Meilleur match » affiche les sujets les plus adaptés à votre profil.",
    listOf("statut", "accepté", "refusé", "réponse", "résultat") to
            "Votre statut de candidature est visible dans « Mes candidatures » (la carte Candidatures du tableau de bord). Les trois statuts possibles sont : En attente, Acceptée, Refusée.",
    listOf("réunion", "rendez-vous", "meeting", "planning") to
            "Les réunions de suivi sont planifiées par votre encadrant une fois votre candidature acceptée.",
    listOf("profil", "compétences", "modifier", "mettre à jour") to
            "Pour améliorer votre score de matching, assurez-vous que vos compétences sont bien renseignées et à jour dans votre profil.",
    listOf("délai", "deadline", "date limite") to
            "Respectez les dates limites des sujets ! Elles sont affichées sur chaque carte de sujet.",
    listOf("aide", "help", "support", "assistance") to
            "Je suis là pour vous aider ! Posez-moi vos questions sur les candidatures, le score IA, les sujets ou votre profil."
)

private const val DEFAULT_REPLY =
    "Je suis votre assistant StageConnect ! Je peux vous aider avec : les candidatures, le score IA, la recherche de sujets, les statuts ou votre profil. Que souhaitez-vous savoir ?"

private fun getReply(message: String): String {
    val lower = message.lowercase()
    for ((keywords, reply) in AI_REPLIES) {
        if (keywords.any { lower.contains(it) }) return reply
    }
    return DEFAULT_REPLY
}

class AssistantActivity : AppCompatActivity() {
    private lateinit var b: ActivityAssistantBinding
    private lateinit var adapter: MessageAdapter
    private val messages = mutableListOf<ChatMessage>()
    private var nextId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAssistantBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = MessageAdapter()
        b.rvMessages.layoutManager = LinearLayoutManager(this)
        b.rvMessages.adapter = adapter
        b.btnBack.setOnClickListener { finish() }

        val firstName = SessionManager(this).userName.trim()
            .split(" ").firstOrNull().orEmpty()
        addMessage(
            "Bonjour $firstName ! Je suis votre assistant IA. Posez-moi vos questions sur les candidatures, les sujets ou votre profil.",
            fromUser = false
        )
        addMessage(
            "💡 Conseil : votre score IA est calculé en comparant vos compétences avec celles requises par chaque sujet. Plus il est élevé, meilleure est la correspondance !",
            fromUser = false
        )

        listOf("Comment postuler ?", "Score IA", "Statut de ma candidature", "Date limite", "Aide")
            .forEach { question ->
                val chip = Chip(this).apply {
                    text = question
                    isCheckable = false
                    chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                    setTextColor(Color.parseColor("#065F46"))
                    chipStrokeWidth = 0f
                    setOnClickListener { send(question) }
                }
                b.chipSuggestions.addView(chip)
            }

        b.btnSend.setOnClickListener { send(b.etMessage.text.toString()) }
        b.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                send(b.etMessage.text.toString())
                true
            } else {
                false
            }
        }
    }

    private fun send(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return
        addMessage(message, fromUser = true)
        b.etMessage.setText("")
        lifecycleScope.launch {
            delay(500)
            addMessage(getReply(message), fromUser = false)
        }
    }

    private fun addMessage(text: String, fromUser: Boolean) {
        messages.add(ChatMessage(nextId++, text, fromUser))
        adapter.submitList(messages.toList()) {
            b.rvMessages.scrollToPosition(messages.size - 1)
        }
    }
}