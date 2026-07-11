package com.example.data

import android.util.Log
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenAiMessage(
    val role: String,
    val content: String
)

@JsonClass(generateAdapter = true)
data class OpenAiRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<OpenAiMessage>,
    val temperature: Float = 0.5f
)

@JsonClass(generateAdapter = true)
data class OpenAiChoice(
    val message: OpenAiMessage
)

@JsonClass(generateAdapter = true)
data class OpenAiResponse(
    val choices: List<OpenAiChoice>? = null
)

interface OpenAiApi {
    @POST("v1/chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: OpenAiRequest
    ): OpenAiResponse
}

object OpenAiService {
    private const val TAG = "OpenAiService"
    private const val BASE_URL = "https://api.openai.com/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    private val api: OpenAiApi by lazy {
        retrofit.create(OpenAiApi::class.java)
    }

    // Predefined knowledge base with local expert FAQ answers for the bidding domain (Lei 14.133/21)
    val predefinedFAQ = listOf(
        FAQItem(
            question = "O que é Dispensa Eletrônica e qual o seu limite?",
            answer = "A dispensa eletrônica é uma contratação direta e simplificada realizada por meio de portal eletrônico. De acordo com os valores atualizados sob a Lei 14.133/2021 (Nova Lei de Licitações), os limites anuais são de até R$ 119.813,12 para obras, serviços de engenharia e manutenção de veículos; e de até R$ 59.906,56 para compras de bens e demais serviços gerais."
        ),
        FAQItem(
            question = "Quais certidões são indispensáveis para habilitação fiscal e trabalhista?",
            answer = "Para comprovar regularidade fiscal e trabalhista na fase de habilitação, são indispensáveis: 1) Certidão Conjunta da Receita Federal e PGFN (tributos federais e previdenciários); 2) Certificado de Regularidade do FGTS (CRF emitido pela Caixa); 3) Certidão Negativa de Débitos Trabalhistas (CNDT emitida pelo TST); 4) Certidão Negativa de Débitos Estaduais e Municipais relativas à sede da empresa."
        ),
        FAQItem(
            question = "Como funciona o benefício do empate ficto para Micro e Pequenas Empresas (MPE)?",
            answer = "Em certames presenciais ou eletrônicos (como o Pregão), as Microempresas (ME) e Empresas de Pequeno Porte (EPP) têm o direito de preferência. Considera-se empate ficto quando as propostas apresentadas por MPEs forem até 5% (no pregão eletrônico) ou até 10% (nas demais modalidades) superiores à proposta mais bem classificada de uma empresa de grande porte. A MPE empatada é convocada para ofertar um lance de desempate, sagrando-se vencedora caso seu novo lance seja inferior ao da grande empresa."
        ),
        FAQItem(
            question = "O que é o Sistema de Registro de Preços (SRP) e qual a sua vantagem?",
            answer = "O SRP é um conjunto de procedimentos para o registro formal de preços relativos à prestação de serviços ou fornecimento de bens para futuras contratações. Sua maior vantagem é a flexibilidade: o órgão formaliza a Ata de Registro de Preços (válida por até 1 ano) sem a obrigação de adquirir todo o quantitativo licitado, permitindo compras parciais conforme a necessidade orçamentária."
        ),
        FAQItem(
            question = "O que acontece se a empresa vencedora se recusar a assinar o contrato?",
            answer = "A recusa injustificada em assinar o contrato ou aceitar o instrumento equivalente dentro do prazo fixado gera consequências graves. O órgão público poderá aplicar penalidades administrativas como multa compensatória e o impedimento de licitar e contratar com a Administração Pública por até 3 anos (art. 156, III, Lei 14.133/21). Além disso, a administração convocará os licitantes remanescentes na ordem de classificação."
        )
    )

    /**
     * Answers a bidding question dynamically.
     * Uses OpenAI API if a key is provided.
     * Otherwise, fallback to local rule-based searching in knowledge base, or Gemini if configured.
     */
    suspend fun answerBiddingQuestion(
        question: String,
        openaiKey: String,
        geminiFallbackEnabled: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val trimmedKey = openaiKey.trim()
        val isApiKeyPresent = trimmedKey.isNotEmpty() && trimmedKey.length > 10

        if (isApiKeyPresent) {
            try {
                Log.d(TAG, "Querying OpenAI GPT-4o-mini...")
                val systemContext = """
                    Você é o assistente inteligente especialista em licitações públicas brasileiras do aplicativo LICITA IA PRO.
                    Seu objetivo é sanar dúvidas de fornecedores de forma didática, precisa e em português do Brasil.
                    Utilize a seguinte base de conhecimento pré-definida para guiar e enriquecer sua resposta se a dúvida for relacionada a estes tópicos:
                    
                    ${predefinedFAQ.joinToString("\n\n") { "P: ${it.question}\nR: ${it.answer}" }}
                    
                    Responda à dúvida do usuário de forma formal, profissional, porém concisa e direta ao ponto. Cite leis importantes quando aplicável (especialmente a Lei 14.133/21 - Nova Lei de Licitações).
                """.trimIndent()

                val request = OpenAiRequest(
                    model = "gpt-4o-mini",
                    messages = listOf(
                        OpenAiMessage(role = "system", content = systemContext),
                        OpenAiMessage(role = "user", content = question)
                    ),
                    temperature = 0.5f
                )

                val response = api.getChatCompletion(
                    authorization = "Bearer $trimmedKey",
                    request = request
                )

                val result = response.choices?.firstOrNull()?.message?.content
                if (!result.isNullOrBlank()) {
                    return@withContext result
                }
            } catch (e: Exception) {
                Log.e(TAG, "OpenAI API request failed: ${e.message}. Trying Fallback.", e)
            }
        }

        // Gemini Fallback if OpenAI failed or is not configured
        if (geminiFallbackEnabled && GeminiService.isKeyConfigured()) {
            try {
                Log.d(TAG, "Falling back to Gemini API...")
                val geminiPrompt = """
                    Você é o assistente inteligente especialista em licitações públicas brasileiras do aplicativo LICITA IA PRO.
                    Seu objetivo é sanar dúvidas de fornecedores de forma didática, precisa e em português do Brasil.
                    
                    Utilize a seguinte base de conhecimento pré-definida para enriquecer sua resposta:
                    ${predefinedFAQ.joinToString("\n\n") { "P: ${it.question}\nR: ${it.answer}" }}
                    
                    Responda à seguinte dúvida: $question
                """.trimIndent()

                val geminiResult = GeminiService.generateChatResponse(geminiPrompt)
                if (geminiResult.isNotBlank()) {
                    return@withContext geminiResult
                }
            } catch (ex: Exception) {
                Log.e(TAG, "Gemini fallback failed: ${ex.message}")
            }
        }

        // Pure Local Rule-Based & Vector-like Fallback
        Log.d(TAG, "No API key configured or connection failed. Using local FAQ engine.")
        val matchedItem = predefinedFAQ.firstOrNull { item ->
            val words = item.question.lowercase().split(" ", "?", ",", ".").filter { it.length > 4 }
            val qLower = question.lowercase()
            words.any { qLower.contains(it) }
        }

        if (matchedItem != null) {
            return@withContext "🤖 [Resposta da Base de Conhecimento Local]\n\n" + matchedItem.answer + 
                    "\n\n*Nota: Configure sua chave de API nas configurações desta aba para obter respostas mais profundas e dinâmicas via OpenAI/Gemini.*"
        }

        return@withContext "Desculpe, não conseguimos encontrar uma resposta específica na base de dados de FAQ para sua pergunta.\n\n" +
                "Tente perguntar algo sobre: **Dispensa Eletrônica, Certidões Obrigatórias, Empate Ficto, Sistema de Registro de Preços (SRP) ou Recusa de Contrato**.\n\n" +
                "💡 *Dica:* Para respostas profundas geradas por Inteligência Artificial sobre qualquer termo, insira sua chave da API da OpenAI ou ative o Gemini em suas configurações."
    }
}

data class FAQItem(
    val question: String,
    val answer: String
)
