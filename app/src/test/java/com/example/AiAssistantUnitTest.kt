package com.example

import com.example.ai.GeminiApiClient
import com.example.ai.LocalWorshipKnowledgeEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAssistantUnitTest {

    @Test
    fun testVoiceSeparationKnowledgeResponse() {
        val response = LocalWorshipKnowledgeEngine.findBestResponse("Como fazer separação de vozes para soprano e contralto?")
        assertNotNull(response)
        assertTrue(response.text.contains("Soprano", ignoreCase = true))
        assertTrue(response.text.contains("Contralto", ignoreCase = true))
        assertTrue(response.text.contains("Tenor", ignoreCase = true))
        assertTrue(response.text.contains("Baixo", ignoreCase = true))
    }

    @Test
    fun testBiblicalWorshipKnowledgeResponse() {
        val response = LocalWorshipKnowledgeEngine.findBestResponse("Qual a diferença bíblica entre louvor e adoração?")
        assertNotNull(response)
        assertTrue(response.text.contains("Louvor", ignoreCase = true))
        assertTrue(response.text.contains("Adoração", ignoreCase = true))
        assertTrue(response.text.contains("João 4:23-24") || response.text.contains("Salmos"))
    }

    @Test
    fun testBandKnowledgeResponse() {
        val response = LocalWorshipKnowledgeEngine.findBestResponse("Como entrosar a bateria e o baixo na banda de louvor?")
        assertNotNull(response)
        assertTrue(response.text.contains("bateria", ignoreCase = true))
        assertTrue(response.text.contains("baixo", ignoreCase = true))
    }

    @Test
    fun testChoirKnowledgeResponse() {
        val response = LocalWorshipKnowledgeEngine.findBestResponse("Dicas de regência e coral na igreja")
        assertNotNull(response)
        assertTrue(response.text.contains("coral", ignoreCase = true) || response.text.contains("regência", ignoreCase = true))
    }

    @Test
    fun testPlaceholderApiKeyDetection() {
        // "MY_GEMINI_API_KEY" placeholder should not be considered a configured key
        assertFalse(GeminiApiClient.isKeyConfigured("MY_GEMINI_API_KEY"))
        assertFalse(GeminiApiClient.isKeyConfigured(""))
        // Real or custom key should be recognized
        assertTrue(GeminiApiClient.isKeyConfigured("AIzaSyD-valid-custom-key-123456"))
    }
}
