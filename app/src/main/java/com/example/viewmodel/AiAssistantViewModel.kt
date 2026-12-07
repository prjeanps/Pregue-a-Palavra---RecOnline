package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiApiClient
import com.example.model.AiTopicCategory
import com.example.model.ChatMessage
import com.example.model.ChatSender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("reconline_ai_prefs", Context.MODE_PRIVATE)
    private val PREF_CUSTOM_API_KEY = "custom_gemini_api_key"

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _customApiKey = MutableStateFlow(prefs.getString(PREF_CUSTOM_API_KEY, "") ?: "")
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _selectedCategory = MutableStateFlow<AiTopicCategory?>(null)
    val selectedCategory: StateFlow<AiTopicCategory?> = _selectedCategory.asStateFlow()

    val topicCategories = listOf(
        AiTopicCategory(
            id = "vozes",
            title = "Separação de Voz",
            subtitle = "Soprano, Contralto, Tenor e Baixo",
            iconType = "mic",
            prompts = listOf(
                "Como fazer separação de vozes para Soprano, Contralto e Tenor?",
                "Como harmonizar em terças e sextas sem desafinar?",
                "Exercícios práticos de aquecimento vocal para grupo de louvor",
                "Como ajudar contraltos que perdem a segunda voz para a melodia?"
            )
        ),
        AiTopicCategory(
            id = "biblia",
            title = "Louvor & Adoração",
            subtitle = "Fundamento Bíblico e Salmos",
            iconType = "bible",
            prompts = listOf(
                "Qual a diferença bíblica entre louvor e adoração?",
                "O que a Bíblia ensina sobre ordem e reverência no culto (1 Co 14)?",
                "Passagens bíblicas sobre a harpa de Davi e cânticos de libertação",
                "Como os levitas serviam no Tabernáculo e no Templo?"
            )
        ),
        AiTopicCategory(
            id = "banda",
            title = "Banda & Louvor",
            subtitle = "Bateria, Baixo, Teclado e Violão",
            iconType = "band",
            prompts = listOf(
                "Como sincronizar o bumbo da bateria com o contrabaixo no louvor?",
                "Dicas de timbres e pads de teclado para momentos de oração",
                "Como fazer transição suave entre músicas sem pausas bruscas?",
                "Como conduzir ensaios de banda rápidos e produtivos na igreja?"
            )
        ),
        AiTopicCategory(
            id = "coral",
            title = "Coral & Regência",
            subtitle = "Divisão de Naipes e Dicção",
            iconType = "choir",
            prompts = listOf(
                "Como posicionar os naipes do coral no altar para melhor acústica?",
                "Padrões básicos de regência para compassos 4/4 e 3/4",
                "Como exercitar a dicção e corte de consoantes em coro coletivo?",
                "Como iniciar um coral de jovens ou irmãs na igreja?"
            )
        ),
        AiTopicCategory(
            id = "instrumentos",
            title = "Instrumentos & Cifras",
            subtitle = "Campos Harmônicos e Acordes",
            iconType = "guitar",
            prompts = listOf(
                "Como montar e usar o campo harmônico maior no louvor?",
                "Como usar o capotraste no violão para timbres de adoração?",
                "Voicings abertos e acordes com nona (add9) no piano",
                "Como modular meio tom ou um tom de forma elegante?"
            )
        ),
        AiTopicCategory(
            id = "hinos",
            title = "Hinos & Harpa",
            subtitle = "Histórias e Rearmonizações",
            iconType = "hymn",
            prompts = listOf(
                "Qual a história por trás do hino 'Porque Ele Vive' da Harpa?",
                "História emocionante do hino 'Sou Feliz com Jesus' de Horatio Spafford",
                "Como tocar hinos tradicionais da Harpa Cristã com arranjo moderno?"
            )
        ),
        AiTopicCategory(
            id = "secular_biblico",
            title = "Secular vs Bíblico",
            subtitle = "Teoria Musical & Consagração",
            iconType = "theory",
            prompts = listOf(
                "Como aplicar teoria musical secular no louvor cristão com discernimento?",
                "Qual a diferença entre performance secular e ministração de adoração?",
                "O que significa cantar salmos, hinos e cânticos espirituais (Ef 5:19)?"
            )
        )
    )

    init {
        // Mensagem inicial acolhedora da RecOnLine IA
        val welcomeMsg = ChatMessage(
            sender = ChatSender.AI,
            text = """
            Graça e Paz! Sou a **RecOnLine IA**, seu agente inteligente e conselheiro ministerial da Rádio RecOnLine! 🎵✨

            Estou aqui para abençoar seu ministério, seus estudos musicais e sua caminhada com orientações sobre:
            • **Separação de Vozes & Corais** (Soprano, Contralto, Tenor e Baixo)
            • **Louvor & Adoração Bíblica** (Fundamentos das Escrituras e Salmos)
            • **Banda de Louvor & Instrumentos** (Bateria, Baixo, Teclado, Violão, Guitarra)
            • **Hinos Tradicionais da Fé** (Histórias da Harpa Cristã e arranjos)
            • **Perspectiva Secular & Teoria Musical** (Técnica unida à reverência ao Senhor)

            Escolha uma das sugestões abaixo ou digite qualquer pergunta!
            """.trimIndent(),
            categoryBadge = "RecOnLine IA",
            suggestedFollowUps = listOf(
                "Como separar vozes para Soprano e Contralto?",
                "Diferença bíblica entre louvor e adoração",
                "Como entrosar bateria e contrabaixo na igreja",
                "Como posicionar os naipes do coral no altar?"
            )
        )
        _messages.value = listOf(welcomeMsg)
    }

    fun selectCategory(category: AiTopicCategory?) {
        _selectedCategory.value = if (_selectedCategory.value?.id == category?.id) null else category
    }

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isLoading.value) return

        val userMessage = ChatMessage(
            sender = ChatSender.USER,
            text = trimmed
        )

        val updatedList = _messages.value + userMessage
        _messages.value = updatedList
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Monta histórico de conversação
                val history = updatedList.takeLast(6).map {
                    (if (it.sender == ChatSender.USER) "user" else "model") to it.text
                }

                val result = GeminiApiClient.generateResponse(
                    prompt = trimmed,
                    customKey = _customApiKey.value,
                    conversationHistory = history
                )

                val aiMessage = ChatMessage(
                    sender = ChatSender.AI,
                    text = result.text,
                    categoryBadge = result.categoryBadge,
                    suggestedFollowUps = result.suggestedFollowUps
                )

                _messages.value = _messages.value + aiMessage
            } catch (e: Exception) {
                val fallbackMsg = ChatMessage(
                    sender = ChatSender.AI,
                    text = "Irmão(ã), ocorreu uma instabilidade na consulta, mas lembre-se: no louvor congregacional, a simplicidade de coração e a consagração valem mais que qualquer complexidade. Tente perguntar novamente em instantes!",
                    categoryBadge = "RecOnLine IA",
                    suggestedFollowUps = listOf(
                        "Como separar vozes para Soprano, Contralto e Tenor?",
                        "Versículos bíblicos sobre louvor e adoração"
                    )
                )
                _messages.value = _messages.value + fallbackMsg
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearChat() {
        val welcomeMsg = ChatMessage(
            sender = ChatSender.AI,
            text = "Conversa reiniciada. Em que posso auxiliá-lo agora sobre música gospel, vozes, banda, coral ou Bíblia? 🎵✨",
            categoryBadge = "RecOnLine IA",
            suggestedFollowUps = listOf(
                "Como fazer separação de vozes?",
                "Qual a diferença bíblica entre louvor e adoração?",
                "Como entrosar a banda de louvor?"
            )
        )
        _messages.value = listOf(welcomeMsg)
    }

    fun setCustomApiKey(key: String) {
        val trimmed = key.trim()
        _customApiKey.value = trimmed
        prefs.edit().putString(PREF_CUSTOM_API_KEY, trimmed).apply()
        _showSettingsDialog.value = false
    }

    fun setShowSettingsDialog(show: Boolean) {
        _showSettingsDialog.value = show
    }

    fun isCloudConnected(): Boolean {
        return GeminiApiClient.isKeyConfigured(_customApiKey.value)
    }
}
