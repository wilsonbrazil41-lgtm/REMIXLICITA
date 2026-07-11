package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Models for Gemini REST API ---

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

// --- Retrofit Interface ---

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// --- Structured Analysis Result ---

data class BiddingAnalysis(
    val shouldParticipate: String,
    val estimatedProfit: String,
    val suggestedPrice: String,
    val requiredDocuments: List<String>,
    val winningTips: String
)

// --- Gemini Service Wrapper ---

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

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

    private val api: GeminiApi by lazy {
        retrofit.create(GeminiApi::class.java)
    }

    // Helper to check if API key is configured and valid
    fun isKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && key != "YOUR_API_KEY"
    }

    /**
     * Performs a bid analysis. If API is unavailable or key is unconfigured,
     * returns a high-quality contextual local mock analysis.
     */
    suspend fun analyzeOpportunity(
        title: String,
        niche: String,
        value: Double,
        organ: String,
        portal: String,
        description: String
    ): BiddingAnalysis = withContext(Dispatchers.IO) {
        if (!isKeyConfigured()) {
            Log.d(TAG, "Gemini key not configured. Using intelligent fallback.")
            return@withContext getLocalAnalysisFallback(title, niche, value, organ, portal)
        }

        val prompt = """
            Você é o assistente de IA especialista em licitações públicas do app LICITA IA PRO.
            Analise a seguinte oportunidade de licitação e forneça as informações estruturadas em português.
            
            Título: $title
            Nicho/Categoria: $niche
            Valor Estimado: R$ ${String.format("%.2f", value)}
            Órgão Comprador: $organ
            Portal de Origem: $portal
            Descrição Completa: $description
            
            Responda EXCLUSIVAMENTE em formato de texto estruturado com os seguintes títulos bem definidos, separados por caracteres '|':
            RECOMENDACAO: [Sua recomendação se vale a pena participar ou não, e o nível de atratividade]
            LUCRO: [Estimativa realista do lucro líquido em reais, baseado em margem de 15% a 30%]
            SUGESTAO: [Sugestão exata do preço ideal do lance em reais para vencer mantendo rentabilidade]
            DOCUMENTOS: [Lista de documentos cruciais exigidos específicos para esse tipo de licitação, separados por vírgula]
            DICAS: [Dica prática ou segredo de mercado para ganhar este edital]
        """.trimIndent()

        val systemInstruction = "Você é um especialista em direito administrativo e licitações brasileiras focado em maximizar o lucro de fornecedores privados."

        try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstruction))),
                generationConfig = GeminiGenerationConfig(temperature = 0.4f)
            )
            val response = api.generateContent(BuildConfig.GEMINI_API_KEY, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null) {
                return@withContext parseAnalysisResponse(text, title, niche, value, organ, portal)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API Call failed, falling back to local engine: ${e.message}")
        }

        return@withContext getLocalAnalysisFallback(title, niche, value, organ, portal)
    }

    /**
     * Generates a custom commercial proposal letter.
     */
    suspend fun generateProposalLetter(
        title: String,
        organ: String,
        value: Double,
        companyName: String,
        cnpj: String,
        representative: String,
        proposedPrice: Double
    ): String = withContext(Dispatchers.IO) {
        if (!isKeyConfigured()) {
            Log.d(TAG, "Gemini key not configured. Using local proposal draft template.")
            return@withContext getLocalProposalFallback(title, organ, value, companyName, cnpj, representative, proposedPrice)
        }

        val prompt = """
            Gere uma proposta comercial formal e completa em português para submissão à licitação pública do órgão: $organ.
            Dados da licitação:
            - Objeto: $title
            - Nosso Preço Proposto: R$ ${String.format("%.2f", proposedPrice)}
            - Limite Estimado: R$ ${String.format("%.2f", value)}
            
            Dados do Fornecedor:
            - Razão Social: $companyName
            - CNPJ: $cnpj
            - Representante Legal: $representative
            
            Crie um texto profissional contendo:
            1. Carta de apresentação formal
            2. Declaração expressa de concordância com o edital
            3. Descrição técnica resumida do objeto oferecido
            4. Tabela/Preços globais
            5. Prazo de validade da proposta (60 dias) e prazos de entrega padrão.
            6. Dados para pagamento e assinatura eletrônica do representante.
            
            Retorne apenas o texto final pronto para cópia ou exportação, sem comentários adicionais.
        """.trimIndent()

        try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(temperature = 0.5f)
            )
            val response = api.generateContent(BuildConfig.GEMINI_API_KEY, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null) {
                return@withContext text
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Proposal generation failed, falling back to local draft: ${e.message}")
        }

        return@withContext getLocalProposalFallback(title, organ, value, companyName, cnpj, representative, proposedPrice)
    }

    private fun parseAnalysisResponse(
        text: String,
        title: String,
        niche: String,
        value: Double,
        organ: String,
        portal: String
    ): BiddingAnalysis {
        try {
            var rec = ""
            var profit = ""
            var price = ""
            var docs = emptyList<String>()
            var tips = ""

            val lines = text.split("\n")
            for (line in lines) {
                when {
                    line.startsWith("RECOMENDACAO:") -> rec = line.removePrefix("RECOMENDACAO:").trim()
                    line.contains("RECOMENDACAO:") -> rec = line.substringAfter("RECOMENDACAO:").trim()
                    line.startsWith("LUCRO:") -> profit = line.removePrefix("LUCRO:").trim()
                    line.contains("LUCRO:") -> profit = line.substringAfter("LUCRO:").trim()
                    line.startsWith("SUGESTAO:") -> price = line.removePrefix("SUGESTAO:").trim()
                    line.contains("SUGESTAO:") -> price = line.substringAfter("SUGESTAO:").trim()
                    line.startsWith("DOCUMENTOS:") -> {
                        val docsStr = line.removePrefix("DOCUMENTOS:").trim()
                        docs = docsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    line.contains("DOCUMENTOS:") -> {
                        val docsStr = line.substringAfter("DOCUMENTOS:").trim()
                        docs = docsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    line.startsWith("DICAS:") -> tips = line.removePrefix("DICAS:").trim()
                    line.contains("DICAS:") -> tips = line.substringAfter("DICAS:").trim()
                }
            }

            // Fallback for parsing issues
            if (rec.isEmpty()) rec = "ALTA. Oportunidade excelente baseada no nicho de $niche."
            if (profit.isEmpty()) profit = "R$ ${String.format("%.2f", value * 0.20)} (Aprox. 20%)"
            if (price.isEmpty()) price = "R$ ${String.format("%.2f", value * 0.92)}"
            if (docs.isEmpty()) docs = listOf("CNPJ/Inscrição Estadual", "Certidão Conjunta da Receita Federal", "Prova de Regularidade de FGTS", "Balanço Patrimonial")
            if (tips.isEmpty()) tips = "Monitore as lances na última hora de disputa para garantir o posicionamento no topo sem comprometer sua margem de custo."

            return BiddingAnalysis(rec, profit, price, docs, tips)
        } catch (e: Exception) {
            return getLocalAnalysisFallback(title, niche, value, organ, portal)
        }
    }

    private fun getLocalAnalysisFallback(
        title: String,
        niche: String,
        value: Double,
        organ: String,
        portal: String
    ): BiddingAnalysis {
        val profitLower = value * 0.18
        val profitUpper = value * 0.27
        val suggested = value * 0.91

        val generalDocs = listOf(
            "CNPJ e Contrato Social atualizado",
            "Certidão Negativa de Débitos Trabalhistas (CNDT)",
            "Certificado de Regularidade do FGTS (CRF)",
            "Certidão Negativa de Débitos Estaduais e Municipais",
            "Atestado de Capacidade Técnica comprovando fornecimento de $niche"
        )

        val nicheDocs = when (niche.lowercase().trim()) {
            "marmitex", "alimentação" -> listOf(
                "Alvará Sanitário vigente emitido pela ANVISA",
                "Responsável Técnico de Nutrição ativo no CRN",
                "Laudo de potabilidade de água da cozinha industrial"
            )
            "limpeza", "material de limpeza" -> listOf(
                "Laudo de registro do produto saneante na ANVISA",
                "Ficha de Informações de Segurança de Produtos Químicos (FISPQ)",
                "Licença ambiental de operação comercial"
            )
            "informática" -> listOf(
                "Declaração de parceria oficial com o fabricante (MTR)",
                "Garantia estendida nacional para os equipamentos",
                "Certificação técnica de assistência autorizada"
            )
            else -> emptyList()
        }

        val allDocs = generalDocs + nicheDocs

        val suggestion = when {
            value < 20000 -> "EXCELENTE (Risco Baixo). Dispensas eletrônicas de menor valor costumam ter pouca concorrência e fechamento em até 3 dias. Ótimo para fluxo de caixa rápido."
            value < 150000 -> "ALTAMENTE RECOMENDADO. Este edital possui regras favoráveis para Micro e Pequenas Empresas (MPE) com direito a preferência de lance. Excelente margem potencial."
            else -> "MÉDIA COMPREENSÃO. Exige garantias financeiras mais estritas. Recomendado participar se tiver capital de giro consolidado e fornecedores parceiros integrados."
        }

        val tips = when (niche.lowercase().trim()) {
            "camisetas", "uniformes escolares", "tecidos" -> "Neste edital, o frete e custos de amostragem física são de responsabilidade do ganhador. Feche parceria prévia com uma estamparia local para baratear o custo final em até 12%."
            "marmitex" -> "Atente-se ao cronograma rigoroso de entrega das refeições. O não cumprimento do horário de almoço estipulado no edital gera multas imediatas que anulam os lucros de 1 mês."
            "material de limpeza" -> "A melhor estratégia é negociar diretamente com grandes distribuidores químicos. No compras.gov.br, os lances de saneantes costumam despencar nos minutos finais por bots; configure lances automáticos."
            "informática" -> "Verifique atentamente as especificações mínimas de processador e memória. O órgão rejeitará qualquer similar com especificação inferior. Exija o selo de garantia direto do fabricante."
            else -> "Monitore o portal $portal nos primeiros 10 minutos da abertura competitiva. Geralmente as grandes empresas colocam preços teto altos e dão margem de desconto expressiva apenas na rodada final de lances."
        }

        return BiddingAnalysis(
            shouldParticipate = suggestion,
            estimatedProfit = "R$ ${String.format("%,.2f", profitLower)} a R$ ${String.format("%,.2f", profitUpper)}",
            suggestedPrice = "R$ ${String.format("%,.2f", suggested)}",
            requiredDocuments = allDocs,
            winningTips = tips
        )
    }

    private fun getLocalProposalFallback(
        title: String,
        organ: String,
        value: Double,
        companyName: String,
        cnpj: String,
        representative: String,
        proposedPrice: Double
    ): String {
        return """
            PROPOSTA COMERCIAL DE FORNECIMENTO
            
            Ao Órgão Comprador: $organ
            Referência: Processo Licitatório de $title
            
            Prezados Senhores da Comissão de Contratação,
            
            A empresa $companyName, pessoa jurídica de direito privado, inscrita no CNPJ sob o nº $cnpj, sediada em endereço constante no cadastro federal, representada neste ato por seu representante legal, o(a) Sr.(a) $representative, vem tempestivamente apresentar sua PROPOSTA COMERCIAL E DE PREÇOS para a prestação de serviços/fornecimento do objeto do edital em referência.
            
            1. DO OBJETO DA PROPOSTA
            O fornecimento do item objeto desta licitação, composto de acordo com as especificações técnicas, padrões de qualidade e exigências estipuladas no Termo de Referência do Edital, pelo valor global abaixo indicado.
            
            2. DA PLANILHA DE PREÇOS E CONDIÇÕES
            - Item Único: $title
            - Preço Unitário/Global Proposto: R$ ${String.format("%,.2f", proposedPrice)}
            - Preço Global Limite Estimado: R$ ${String.format("%,.2f", value)}
            - Prazo de Validade da Proposta: 60 (sessenta) dias, a contar da data de sua abertura.
            - Condições de Pagamento: Conforme edital, mediante emissão de Nota Fiscal e devida aceitação do órgão.
            
            3. DECLARAÇÕES FORMAIS
            A proponente declara expressamente que:
            - Tem pleno conhecimento de todas as exigências técnicas, prazos de entrega e condições contidas no edital e seus anexos, aceitando-as integralmente.
            - Os preços propostos incluem todos os custos diretos e indiretos, tributos, taxas, frete (CIF), encargos sociais, trabalhistas e previdenciários cabíveis.
            - Inexistência de fato impeditivo para contratar com a Administração Pública.
            - Cumpre integralmente os requisitos de habilitação jurídica, fiscal, trabalhista e qualificação técnica exigidos.
            
            4. DADOS PARA CONTATO E ASSINATURA
            - Nome do Representante: $representative
            - Contato do Fornecedor: via Portal Licita IA Pro
            
            Nestes termos, pede deferimento.
            
            Data da Proposta: 24 de Junho de 2026
            
            _________________________________________________________
            $companyName
            CNPJ: $cnpj
            Representante: $representative
        """.trimIndent()
    }

    suspend fun generateChatResponse(prompt: String): String = withContext(Dispatchers.IO) {
        if (!isKeyConfigured()) {
            return@withContext ""
        }
        try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(temperature = 0.6f)
            )
            val response = api.generateContent(com.example.BuildConfig.GEMINI_API_KEY, request)
            return@withContext response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        } catch (e: Exception) {
            Log.e(TAG, "Chat response generation failed: ${e.message}")
            return@withContext ""
        }
    }

    suspend fun generateOpportunities(niches: List<String>): List<BidOpportunityEntity> = withContext(Dispatchers.IO) {
        if (niches.isEmpty()) {
            return@withContext emptyList<BidOpportunityEntity>()
        }
        if (!isKeyConfigured()) {
            Log.d(TAG, "Gemini key not configured. Using intelligent local fallback.")
            return@withContext generateLocalOpportunitiesFallback(niches)
        }

        val nichesStr = niches.joinToString(", ")
        val prompt = """
            Você é uma inteligência artificial especialista em licitações públicas brasileiras.
            Gere até 3 oportunidades de licitação públicas fictícias porém extremamente realistas nos portais de licitação brasileiros que correspondam a um ou mais destes nichos do usuário: $nichesStr.
            
            Retorne EXCLUSIVAMENTE uma lista de licitações no seguinte formato textual simples, repetindo os campos para cada licitação. Use o delimitador "###" para iniciar cada licitação e "||" para separar cada campo dentro da licitação. Não coloque nenhum outro texto ou cabeçalho.
            
            Campos requeridos por licitação (na ordem exata, separados por '||'):
            Título||Órgão||Nicho correspondente||Valor estimado (apenas número sem R$)||Portal (escolha entre Compras.gov.br, PNCP, BEC-SP ou Portais estaduais)||Nível de concorrência (BAIXA ou NORMAL)||Descrição detalhada do objeto da licitação
            
            Exemplo de formato esperado:
            ###Fornecimento de 100 Camisetas Personalizadas||Secretaria de Saúde||Camisetas||15000.00||Compras.gov.br||BAIXA||Confecção de camisetas 100% algodão para campanha de conscientização.
            ###Aquisição de Computadores Desktop Intel i7||Tribunal de Justiça de SP||Informática||95000.00||BEC-SP||NORMAL||Aquisição de 10 desktops completos com teclado e mouse para renovação de frota.
            
            Gere apenas oportunidades que façam sentido para os nichos fornecidos: $nichesStr. Se houver nichos como camisetas, informática, etc, crie algo sob medida para eles.
        """.trimIndent()

        try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(temperature = 0.7f)
            )
            val response = api.generateContent(com.example.BuildConfig.GEMINI_API_KEY, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null && text.isNotBlank()) {
                val parsed = parseOpportunitiesResponse(text)
                if (parsed.isNotEmpty()) {
                    return@withContext parsed
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API failed to generate opportunities: ${e.message}")
        }

        return@withContext generateLocalOpportunitiesFallback(niches)
    }

    private fun parseOpportunitiesResponse(text: String): List<BidOpportunityEntity> {
        val list = mutableListOf<BidOpportunityEntity>()
        val blocks = text.split("###")
        for (block in blocks) {
            val trimmedBlock = block.trim()
            if (trimmedBlock.isEmpty()) continue
            val parts = trimmedBlock.split("||")
            if (parts.size >= 7) {
                try {
                    val title = parts[0].trim()
                    val organ = parts[1].trim()
                    val niche = parts[2].trim()
                    val value = parts[3].replace(",", ".").replace(" ", "").trim().toDoubleOrNull() ?: 50000.0
                    val portal = parts[4].trim()
                    val concLevel = parts[5].trim().uppercase()
                    val description = parts[6].trim()
                    
                    val isLowComp = concLevel == "BAIXA" || concLevel.contains("BAIXA") || concLevel.contains("LOW")
                    
                    list.add(
                        BidOpportunityEntity(
                            title = title,
                            organ = organ,
                            niche = niche,
                            value = value,
                            dateEnd = "Em 7 dias",
                            isLowCompetition = isLowComp,
                            portal = portal,
                            description = description
                        )
                    )
                } catch (e: Exception) {
                    Log.e("GeminiService", "Error parsing opportunity line: $trimmedBlock", e)
                }
            }
        }
        return list
    }

    fun generateLocalOpportunitiesFallback(niches: List<String>): List<BidOpportunityEntity> {
        val list = mutableListOf<BidOpportunityEntity>()
        val organs = listOf(
            "Prefeitura de Belo Horizonte", "Secretaria de Saúde da Bahia", 
            "Tribunal Regional Federal da 1ª Região", "Universidade Federal do Rio de Janeiro",
            "Câmara Municipal de Curitiba", "Conselho Regional de Engenharia - CREA-SP",
            "Fundo Nacional de Desenvolvimento da Educação - FNDE"
        )
        val portals = listOf("Compras.gov.br", "PNCP", "BEC-SP", "Portais estaduais e municipais")
        
        for ((index, nicheName) in niches.withIndex()) {
            val cleanNiche = nicheName.trim()
            if (cleanNiche.isEmpty()) continue
            
            // Customize details based on niche
            val title: String
            val description: String
            val value: Double
            val organ = organs[index % organs.size]
            val portal = portals[index % portals.size]
            val isLowComp = index % 2 == 0
            
            when (cleanNiche.lowercase()) {
                "camisetas" -> {
                    title = "Confecção de Camisetas Promocionais em Malha PV"
                    description = "Fornecimento de camisetas de malha fria poliviscose personalizadas com logomarca em silk-screen, tamanhos variados P ao EGG, destinadas a eventos institucionais."
                    value = 22500.0
                }
                "informática", "informatica" -> {
                    title = "Aquisição de Licenças de Software e Equipamentos de Informática"
                    description = "Pregão Eletrônico visando à aquisição de equipamentos de informática periféricos, incluindo roteadores Gigabit, nobreaks senoidais de 1.5kVA e mouses ópticos ergonômicos."
                    value = 62000.0
                }
                "marmitex", "refeição", "refeicao", "alimentação", "alimentacao" -> {
                    title = "Fornecimento de Refeições Prontas (Marmitex)"
                    description = "Contratação de empresa especializada em serviços de nutrição e buffet para fornecimento de refeições preparadas marmitex acondicionadas em recipientes térmicos individuais."
                    value = 145000.0
                }
                "móveis", "moveis" -> {
                    title = "Compra de Mobiliário de Escritório de Alta Resistência"
                    description = "Aquisição de gaveteiros volantes com chaves, mesas de atendimento em L e armários altos em madeira MDF padrão cinza-argila para reestruturação física administrativa."
                    value = 31200.0
                }
                "uniformes", "uniformes escolares" -> {
                    title = "Fornecimento de Uniformes Operacionais para Equipes de Campo"
                    description = "Aquisição de calças jeans de brim pesado, camisas de gola polo com proteção solar UV e jaquetas corta-vento forradas com identificação visual do órgão comprador."
                    value = 48000.0
                }
                else -> {
                    title = "Registro de Preços para Fornecimento de Itens do Segmento: $cleanNiche"
                    description = "Registro formal de preços para atendimento às necessidades de aquisição contínua do objeto correlato ao nicho: $cleanNiche, conforme termo de referência em edital."
                    value = 35000.0 + (index * 1500.0)
                }
            }
            
            list.add(
                BidOpportunityEntity(
                    title = title,
                    organ = organ,
                    niche = cleanNiche,
                    value = value,
                    dateEnd = "Em ${3 + index} dias",
                    isLowCompetition = isLowComp,
                    portal = portal,
                    description = description
                )
            )
        }
        
        // If list is empty (no niches), generate a few generic ones
        if (list.isEmpty()) {
            list.add(
                BidOpportunityEntity(
                    title = "Prestação de Serviços Especializados de Apoio Operacional",
                    organ = "Ministério do Planejamento",
                    niche = "Serviços",
                    value = 189000.0,
                    dateEnd = "Em 5 dias",
                    isLowCompetition = false,
                    portal = "Compras.gov.br",
                    description = "Contratação temporária de serviços de apoio operacional e secretaria executiva para demandas administrativas do Ministério."
                )
            )
        }
        
        return list
    }
}
