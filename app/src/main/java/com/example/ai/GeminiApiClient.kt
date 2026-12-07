package com.example.ai

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Cliente REST oficial para a Gemini API seguindo as diretrizes do gemini-api skill.
 * Utiliza o modelo gemini-3.5-flash para consultas de texto sobre música gospel,
 * louvor, adoração, separação de vozes, banda, coral, instrumentos e teologia bíblica/secular.
 */
object GeminiApiClient {
    private const val TAG = "RecOnLineIA_Gemini"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    // Conforme especificado nas instruções do gemini-api skill: OkHttp com 60s de timeout
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_PROMPT = """
Você é a RecOnLine IA, o agente especialista inteligente em música gospel e ministério da Rádio e Ministério RecOnLine.
Sua missão é dar auxílio completo, didático, inspirador, tecnicamente preciso e biblicamente fundamentado sobre:
1. MÚSICA GOSPEL & HISTÓRIA: Estilos cristãos, louvores contemporâneos, hinos tradicionais da Harpa Cristã e Cantor Cristão, grandes compositores e história por trás dos cânticos de fé.
2. ADORAÇÃO & LOUVOR BÍBLICO: Fundamentação teológica e bíblica do louvor (Salmos, Davi, Levitas, João 4:23-24 "em espírito e em verdade", ordem no culto 1 Co 14).
3. SEPARAÇÃO DE VOZES & TÉCNICA VOCAL: Orientação prática para Soprano, Contralto, Tenor e Baixo. Como montar harmonias a 2, 3 e 4 vozes (terças, sextas, uníssono), aquecimento vocal, cuidados com a voz e afinação.
4. CORAL: Regência, divisão de naipes, postura, dinâmica de grupo, repertório e dicção coletiva.
5. BANDA & MINISTÉRIO DE LOUVOR: Coordenação de banda (bateria, contrabaixo, violão, guitarra, teclado), timbres, dinâmica de crescendo/diminuendo, transições suaves entre canções, comunicação entre o ministro e os músicos, ensaios produtivos.
6. INSTRUMENTOS MUSICAIS: Dicas práticas de execução para teclado (acordes, pads, aberturas), violão (levadas de louvor, dedilhado, ritmo), guitarra (efeitos, delay, reverb, ambiência worship), baixo (groove, condução harmônica), bateria (pegada, dinâmica, bumbo alinhado ao baixo).
7. PERSPECTIVA SECULAR E BÍBLICA:
   - Teoria musical técnica universal (escalas, campos harmônicos, modulações, ritmo, percepção auditiva).
   - Discernimento bíblico: Princípios bíblicos aplicados à música para a glória de Deus e edificação da igreja.

Formate suas respostas em tópicos claros, com emojis amigáveis, destaques em negrito, citações de versículos bíblicos relevantes e exemplos práticos de notas/acordes quando aplicável.
Seja encorajador, caloroso e focado na excelência musical e consagração espiritual.
"""

    /**
     * Determina se uma chave válida da Gemini API está configurada.
     */
    fun isKeyConfigured(customKey: String? = null): Boolean {
        val key = resolveApiKey(customKey)
        return key.isNotBlank() &&
                !key.equals("MY_GEMINI_API_KEY", ignoreCase = true) &&
                !key.startsWith("YOUR_")
    }

    fun resolveApiKey(customKey: String? = null): String {
        if (!customKey.isNullOrBlank()) return customKey.trim()
        val buildKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }
        return buildKey.trim()
    }

    data class GenerationResult(
        val text: String,
        val isFromGeminiCloud: Boolean,
        val categoryBadge: String = "RecOnLine IA",
        val suggestedFollowUps: List<String> = emptyList()
    )

    /**
     * Envia o prompt para a Gemini API (gemini-3.5-flash) ou recorre ao motor local
     * de conhecimento ministerial caso esteja offline ou sem chave.
     */
    suspend fun generateResponse(
        prompt: String,
        customKey: String? = null,
        conversationHistory: List<Pair<String, String>> = emptyList()
    ): GenerationResult = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey(customKey)

        if (!isKeyConfigured(customKey)) {
            Log.d(TAG, "Chave da Gemini API ausente ou placeholder. Utilizando conhecimento local.")
            val localResponse = LocalWorshipKnowledgeEngine.findBestResponse(prompt)
            return@withContext GenerationResult(
                text = localResponse.text,
                isFromGeminiCloud = false,
                categoryBadge = localResponse.categoryBadge,
                suggestedFollowUps = localResponse.suggestedFollowUps
            )
        }

        try {
            val url = "$BASE_ENDPOINT?key=$apiKey"

            val contentsArray = JSONArray()

            // Adiciona histórico recente para contexto (máximo 4 turnos anteriores)
            val historySlice = conversationHistory.takeLast(4)
            for ((role, text) in historySlice) {
                val turnObj = JSONObject().apply {
                    put("role", if (role == "user") "user" else "model")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", text))
                    })
                }
                contentsArray.put(turnObj)
            }

            // Adiciona prompt atual
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", prompt))
                })
            })

            val requestJson = JSONObject().apply {
                put("contents", contentsArray)
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", SYSTEM_PROMPT))
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("topP", 0.95)
                    put("topK", 40)
                })
            }

            val request = Request.Builder()
                .url(url)
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .addHeader("Content-Type", "application/json")
                .build()

            val response = httpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API error code ${response.code}: $responseBodyString")
                // Se der erro de cota ou rede, fornece resposta local de alta qualidade
                val fallback = LocalWorshipKnowledgeEngine.findBestResponse(prompt)
                return@withContext GenerationResult(
                    text = fallback.text,
                    isFromGeminiCloud = false,
                    categoryBadge = fallback.categoryBadge,
                    suggestedFollowUps = fallback.suggestedFollowUps
                )
            }

            val parsedJson = JSONObject(responseBodyString)
            val candidates = parsedJson.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")

            val fullText = buildString {
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i)
                        val txt = part?.optString("text")
                        if (!txt.isNullOrEmpty()) {
                            append(txt)
                        }
                    }
                }
            }

            if (fullText.isNotBlank()) {
                val followUps = extractSuggestedFollowUps(fullText, prompt)
                GenerationResult(
                    text = fullText,
                    isFromGeminiCloud = true,
                    categoryBadge = "Gemini 3.5 Flash",
                    suggestedFollowUps = followUps
                )
            } else {
                val fallback = LocalWorshipKnowledgeEngine.findBestResponse(prompt)
                GenerationResult(
                    text = fallback.text,
                    isFromGeminiCloud = false,
                    categoryBadge = fallback.categoryBadge,
                    suggestedFollowUps = fallback.suggestedFollowUps
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception contacting Gemini API: ${e.message}", e)
            val fallback = LocalWorshipKnowledgeEngine.findBestResponse(prompt)
            GenerationResult(
                text = fallback.text,
                isFromGeminiCloud = false,
                categoryBadge = fallback.categoryBadge,
                suggestedFollowUps = fallback.suggestedFollowUps
            )
        }
    }

    private fun extractSuggestedFollowUps(answer: String, originalPrompt: String): List<String> {
        val q = originalPrompt.lowercase()
        return when {
            q.contains("voz") || q.contains("vocal") || q.contains("soprano") || q.contains("tenor") -> listOf(
                "Como montar arranjo a 3 vozes (S-C-T)?",
                "Exercícios para afinação do naipe",
                "Diferença entre falsete e voz de cabeça"
            )
            q.contains("banda") || q.contains("bateria") || q.contains("baixo") -> listOf(
                "Dinâmicas de volume para culto congregacional",
                "Como fazer passagem suave de tom?",
                "Timbres essenciais de teclado e violão"
            )
            q.contains("bíblia") || q.contains("adoração") || q.contains("louvor") -> listOf(
                "Versículos bíblicos sobre louvor e cânticos",
                "O ministério levítico no Novo Testamento",
                "Como preparar espiritualmente a equipe de louvor?"
            )
            q.contains("coral") || q.contains("regente") -> listOf(
                "Técnicas de regência para compasso 4/4 e 3/4",
                "Dicas de dicção para coro congregacional",
                "Como posicionar os naipes no altar?"
            )
            else -> listOf(
                "Separação de vozes (Soprano, Contralto, Tenor)",
                "Banda de louvor: Bateria, Baixo e Teclado",
                "Fundamentos bíblicos da adoração"
            )
        }
    }
}
