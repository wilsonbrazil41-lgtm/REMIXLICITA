package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LicitaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LicitaRepository(application)

    // Flows from repository
    val niches: StateFlow<List<NicheEntity>> = repository.allNiches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val opportunities: StateFlow<List<BidOpportunityEntity>> = repository.allOpportunities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calculations: StateFlow<List<CalculatorEntity>> = repository.allCalculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proposals: StateFlow<List<ProposalEntity>> = repository.allProposals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppliers: StateFlow<List<SupplierEntity>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHistoricBids: StateFlow<List<HistoricBidEntity>> = repository.allHistoricBids
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedNicheForHistory = MutableStateFlow("Todos")

    val filteredHistoricBids: StateFlow<List<HistoricBidEntity>> = combine(
        repository.allHistoricBids,
        selectedNicheForHistory
    ) { bids, niche ->
        if (niche.isBlank() || niche == "Todos") {
            bids
        } else {
            bids.filter { it.niche.equals(niche, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectNicheForHistory(niche: String) {
        selectedNicheForHistory.value = niche
    }

    fun insertHistoricBid(
        title: String,
        organ: String,
        niche: String,
        winningCompany: String,
        cnpjWinner: String,
        winningValue: Double,
        dateWon: String,
        portal: String
    ) {
        viewModelScope.launch {
            repository.insertHistoricBid(
                HistoricBidEntity(
                    title = title,
                    organ = organ,
                    niche = niche,
                    winningCompany = winningCompany,
                    cnpjWinner = cnpjWinner,
                    winningValue = winningValue,
                    dateWon = dateWon,
                    portal = portal
                )
            )
        }
    }

    fun deleteHistoricBid(id: Int) {
        viewModelScope.launch {
            repository.deleteHistoricBid(id)
        }
    }

    // WhatsApp settings persistence via SharedPreferences
    private val sharedPrefs = application.getSharedPreferences("licita_whatsapp_prefs", android.content.Context.MODE_PRIVATE)

    val whatsappNumber = MutableStateFlow(sharedPrefs.getString("whatsapp_number", "") ?: "")
    val whatsappApiUrl = MutableStateFlow(sharedPrefs.getString("whatsapp_api_url", "https://api.evolution-api.com/v1/messages/send") ?: "https://api.evolution-api.com/v1/messages/send")
    val whatsappApiToken = MutableStateFlow(sharedPrefs.getString("whatsapp_api_token", "") ?: "")
    val whatsappEnabled = MutableStateFlow(sharedPrefs.getBoolean("whatsapp_enabled", false))

    // OpenAI settings and Dynamic FAQ states
    val openAiApiKey = MutableStateFlow(sharedPrefs.getString("openai_api_key", "") ?: "")
    val faqQuery = MutableStateFlow("")
    val faqAnswer = MutableStateFlow<String?>(null)
    val faqLoading = MutableStateFlow(false)

    fun updateOpenAiApiKey(key: String) {
        sharedPrefs.edit().apply {
            putString("openai_api_key", key)
            apply()
        }
        openAiApiKey.value = key
    }

    fun setFaqQuery(query: String) {
        faqQuery.value = query
    }

    fun clearFaqAnswer() {
        faqAnswer.value = null
    }

    fun askFaqQuestion(question: String) {
        if (question.isBlank()) return
        faqLoading.value = true
        faqAnswer.value = null
        faqQuery.value = question
        viewModelScope.launch {
            try {
                val ans = OpenAiService.answerBiddingQuestion(
                    question = question,
                    openaiKey = openAiApiKey.value,
                    geminiFallbackEnabled = true
                )
                faqAnswer.value = ans
            } catch (e: Exception) {
                faqAnswer.value = "Erro ao obter resposta: ${e.localizedMessage}"
            } finally {
                faqLoading.value = false
            }
        }
    }

    // --- Document Portfolio and Checklist states ---
    private val defaultPortfolioDocs = setOf(
        "Certidão Conjunta de Tributos Federais (RFB/PGFN)",
        "Certidão de Regularidade do FGTS (CRF)",
        "Certidão Negativa de Débitos Trabalhistas (CNDT)",
        "Certidão de Débitos Tributários Estaduais",
        "Certidão de Débitos Tributários Municipais",
        "Balanço Patrimonial (Último Exercício)",
        "Contrato Social / Estatuto Social",
        "Atestado de Capacidade Técnica",
        "Declaração de Inexistência de Trabalho Infantil"
    )

    val portfolioDocuments = MutableStateFlow<List<String>>(
        sharedPrefs.getStringSet("portfolio_documents", defaultPortfolioDocs)?.toList()?.sorted() ?: defaultPortfolioDocs.toList().sorted()
    )

    val possessedDocuments = MutableStateFlow<Set<String>>(
        sharedPrefs.getStringSet("possessed_documents", emptySet()) ?: emptySet()
    )

    fun addCustomPortfolioDocument(docName: String) {
        if (docName.isBlank()) return
        val currentList = portfolioDocuments.value.toMutableList()
        if (!currentList.contains(docName)) {
            currentList.add(docName)
            currentList.sort()
            sharedPrefs.edit().putStringSet("portfolio_documents", currentList.toSet()).apply()
            portfolioDocuments.value = currentList
        }
    }

    fun removePortfolioDocument(docName: String) {
        val currentList = portfolioDocuments.value.toMutableList()
        if (currentList.contains(docName)) {
            currentList.remove(docName)
            sharedPrefs.edit().putStringSet("portfolio_documents", currentList.toSet()).apply()
            portfolioDocuments.value = currentList

            // Also remove from possessed if present
            val currentPossessed = possessedDocuments.value.toMutableSet()
            if (currentPossessed.contains(docName)) {
                currentPossessed.remove(docName)
                sharedPrefs.edit().putStringSet("possessed_documents", currentPossessed).apply()
                possessedDocuments.value = currentPossessed
            }
        }
    }

    fun toggleDocumentPossession(docName: String) {
        val current = possessedDocuments.value.toMutableSet()
        if (current.contains(docName)) {
            current.remove(docName)
        } else {
            current.add(docName)
        }
        sharedPrefs.edit().putStringSet("possessed_documents", current).apply()
        possessedDocuments.value = current
    }

    data class WhatsappLog(
        val id: String = java.util.UUID.randomUUID().toString(),
        val timestamp: Long = System.currentTimeMillis(),
        val bidTitle: String,
        val isSuccess: Boolean,
        val logDetails: String
    )
    
    private val _whatsappLogs = MutableStateFlow<List<WhatsappLog>>(emptyList())
    val whatsappLogs: StateFlow<List<WhatsappLog>> = _whatsappLogs.asStateFlow()

    fun updateWhatsappSettings(number: String, apiUrl: String, apiToken: String, enabled: Boolean) {
        sharedPrefs.edit().apply {
            putString("whatsapp_number", number)
            putString("whatsapp_api_url", apiUrl)
            putString("whatsapp_api_token", apiToken)
            putBoolean("whatsapp_enabled", enabled)
            apply()
        }
        whatsappNumber.value = number
        whatsappApiUrl.value = apiUrl
        whatsappApiToken.value = apiToken
        whatsappEnabled.value = enabled
    }

    fun addWhatsappLog(bidTitle: String, isSuccess: Boolean, logDetails: String) {
        _whatsappLogs.value = listOf(WhatsappLog(bidTitle = bidTitle, isSuccess = isSuccess, logDetails = logDetails)) + _whatsappLogs.value
    }

    fun sendWhatsappNotification(opp: BidOpportunityEntity, onComplete: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            val number = whatsappNumber.value
            val apiUrl = whatsappApiUrl.value
            val apiToken = whatsappApiToken.value
            
            if (number.isBlank()) {
                val errorMsg = "Número de telefone não configurado."
                addWhatsappLog(opp.title, false, errorMsg)
                onComplete?.invoke(false, errorMsg)
                return@launch
            }

            val valueFormatted = String.format("R$ %,.2f", opp.value)
            val messageText = """
                🔔 *NOVA LICITAÇÃO ENCONTRADA!*
                
                📌 *Objeto:* ${opp.title}
                🏢 *Órgão:* ${opp.organ}
                🎯 *Nicho:* ${opp.niche}
                💰 *Valor Estimado:* $valueFormatted
                🌐 *Portal:* ${opp.portal}
                ⚡ *Concorrência:* ${if (opp.isLowCompetition) "🟢 BAIXA (ALVO FÁCIL)" else "🟡 NORMAL"}
                
                📄 *Descrição:*
                ${opp.description.take(150)}...
                
                _Enviado de forma automática por LicitaIA Pro_
            """.trimIndent()

            val result = WhatsAppService.sendNotification(
                apiUrl = apiUrl,
                apiToken = apiToken,
                phoneNumber = number,
                message = messageText
            )

            result.fold(
                onSuccess = { response ->
                    addWhatsappLog(opp.title, true, "Enviado com sucesso! Resposta: $response")
                    onComplete?.invoke(true, "Notificação enviada para o WhatsApp!")
                },
                onFailure = { error ->
                    val errorDetail = error.message ?: "Erro desconhecido"
                    addWhatsappLog(opp.title, false, "Falha: $errorDetail")
                    onComplete?.invoke(false, "Erro ao enviar: $errorDetail")
                }
            )
        }
    }

    // UI state
    private val _currentTab = MutableStateFlow(0)
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    private val _selectedOpportunity = MutableStateFlow<BidOpportunityEntity?>(null)
    val selectedOpportunity: StateFlow<BidOpportunityEntity?> = _selectedOpportunity.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _activeAnalysis = MutableStateFlow<BiddingAnalysis?>(null)
    val activeAnalysis: StateFlow<BiddingAnalysis?> = _activeAnalysis.asStateFlow()

    // Proposal Drafting States
    private val _isDrafting = MutableStateFlow(false)
    val isDrafting: StateFlow<Boolean> = _isDrafting.asStateFlow()

    private val _generatedProposalText = MutableStateFlow<String?>(null)
    val generatedProposalText: StateFlow<String?> = _generatedProposalText.asStateFlow()

    // Chat with AI Specialist in VIP Screen
    data class ChatMessage(val text: String, val isUser: Boolean, val timestamp: Long = System.currentTimeMillis())
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Olá! Sou o Dr. Licita IA, especialista em licitações públicas brasileiras. Como posso te ajudar a vencer o seu próximo edital hoje?", false)
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun selectTab(tab: Int) {
        _currentTab.value = tab
    }

    fun selectOpportunity(opp: BidOpportunityEntity?) {
        _selectedOpportunity.value = opp
        _activeAnalysis.value = null
        if (opp != null) {
            triggerAnalysis(opp)
        }
    }

    private fun triggerAnalysis(opp: BidOpportunityEntity) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = GeminiService.analyzeOpportunity(
                    title = opp.title,
                    niche = opp.niche,
                    value = opp.value,
                    organ = opp.organ,
                    portal = opp.portal,
                    description = opp.description
                )
                _activeAnalysis.value = result
            } catch (e: Exception) {
                _activeAnalysis.value = null
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    // --- Niches Operations ---
    fun addNiche(name: String) {
        viewModelScope.launch {
            repository.insertNiche(name)
        }
    }

    fun deleteNiche(id: Int) {
        viewModelScope.launch {
            repository.deleteNiche(id)
        }
    }

    fun scanForNewOpportunities() {
        viewModelScope.launch {
            val nicheNames = niches.value.map { it.name }
            if (nicheNames.isNotEmpty()) {
                val newOpps = GeminiService.generateOpportunities(nicheNames)
                for (opp in newOpps) {
                    repository.insertOpportunity(opp)
                    if (whatsappEnabled.value) {
                        sendWhatsappNotification(opp)
                    }
                }
            }
        }
    }

    // --- Saved Opportunity toggle ---
    fun toggleSaveOpportunity(opp: BidOpportunityEntity) {
        viewModelScope.launch {
            repository.toggleSaveOpportunity(opp.id, !opp.isSaved)
            // If the selected opp is currently being viewed, update the active select
            if (_selectedOpportunity.value?.id == opp.id) {
                _selectedOpportunity.value = opp.copy(isSaved = !opp.isSaved)
            }
        }
    }

    // --- Proposal Drafting Trigger ---
    fun generateProposal(
        title: String,
        organ: String,
        value: Double,
        companyName: String,
        cnpj: String,
        representative: String,
        proposedPrice: Double,
        itemsJson: String
    ) {
        viewModelScope.launch {
            _isDrafting.value = true
            _generatedProposalText.value = null
            try {
                val responseText = GeminiService.generateProposalLetter(
                    title = title,
                    organ = organ,
                    value = value,
                    companyName = companyName,
                    cnpj = cnpj,
                    representative = representative,
                    proposedPrice = proposedPrice
                )
                _generatedProposalText.value = responseText

                // Save to history list
                repository.insertProposal(
                    ProposalEntity(
                        bidTitle = title,
                        companyName = companyName,
                        cnpj = cnpj,
                        representative = representative,
                        letterText = responseText,
                        itemsJson = itemsJson
                    )
                )
            } catch (e: Exception) {
                _generatedProposalText.value = "Erro ao rascunhar proposta. Verifique a chave ou conexão."
            } finally {
                _isDrafting.value = false
            }
        }
    }

    fun generateQuickProposalTemplate(
        opp: BidOpportunityEntity,
        companyName: String,
        cnpj: String,
        representative: String,
        proposedPrice: Double
    ) {
        viewModelScope.launch {
            _isDrafting.value = true
            _generatedProposalText.value = null
            try {
                val templateText = prepareCommercialProposalTemplate(opp, companyName, cnpj, representative, proposedPrice)
                _generatedProposalText.value = templateText

                // Save to history list
                repository.insertProposal(
                    ProposalEntity(
                        bidTitle = opp.title,
                        companyName = companyName,
                        cnpj = cnpj,
                        representative = representative,
                        letterText = templateText,
                        itemsJson = "template"
                    )
                )
            } catch (e: Exception) {
                _generatedProposalText.value = "Erro ao gerar template de proposta comercial: ${e.message}"
            } finally {
                _isDrafting.value = false
            }
        }
    }

    fun prepareCommercialProposalTemplate(
        opp: BidOpportunityEntity,
        companyName: String,
        cnpj: String,
        representative: String,
        proposedPrice: Double
    ): String {
        val priceFormatted = String.format("R$ %,.2f", proposedPrice)
        val sdf = java.text.SimpleDateFormat("dd 'de' MMMM 'de' yyyy", java.util.Locale("pt", "BR"))
        val dateStr = sdf.format(java.util.Date())

        return """
            ========================================================================
                                    PROPOSTA COMERCIAL
            ========================================================================

            À
            COMISSÃO DE LICITAÇÃO
            ÓRGÃO COMPRADOR: ${opp.organ}
            PORTAL DE LICITAÇÃO: ${opp.portal}
            REFERÊNCIA/OBJETO: ${opp.title}
            NICHO DE ATUAÇÃO: ${opp.niche}

            ------------------------------------------------------------------------
            1. IDENTIFICAÇÃO DO PROPONENTE
            ------------------------------------------------------------------------
            Razão Social: $companyName
            CNPJ: $cnpj
            Representante Legal: $representative

            ------------------------------------------------------------------------
            2. OBJETO E ESPECIFICAÇÃO
            ------------------------------------------------------------------------
            A empresa proponente declara interesse no objeto do edital e propõe o
            fornecimento/prestação dos serviços conforme especificações a seguir:

            Descrição detalhada:
            ${opp.description}

            ------------------------------------------------------------------------
            3. PROPOSTA FINANCEIRA
            ------------------------------------------------------------------------
            Valor Unitário/Global Proposto: $priceFormatted
            Moeda: Real (R$)

            ------------------------------------------------------------------------
            4. DECLARAÇÕES E CONDIÇÕES DA PROPOSTA
            ------------------------------------------------------------------------
            - Prazo de Validade da Proposta: 60 (sessenta) dias a contar desta data.
            - Prazo de Entrega/Execução: Rigorosamente conforme estabelecido no edital.
            - Declaramos que nos preços propostos estão inclusos todos os tributos,
              encargos trabalhistas, previdenciários, fiscais e comerciais, taxas, 
              fretes, seguros e quaisquer outras despesas que incidam ou venham a 
              incidir sobre o objeto desta licitação.
            - Declaramos pleno conhecimento de todas as condições e termos contidos 
              no Edital e seus anexos.

            $dateStr

            Atenciosamente,

            ____________________________________________________
            Assinatura do Representante Legal
            $representative
            $companyName
            ========================================================================
        """.trimIndent()
    }

    fun deleteProposal(id: Int) {
        viewModelScope.launch {
            repository.deleteProposal(id)
        }
    }

    // --- Profit Calculations ---
    fun saveCalculation(
        bidTitle: String,
        productCost: Double,
        taxesPercent: Double,
        shippingCost: Double,
        profitMarginPercent: Double,
        suggestedPrice: Double
    ) {
        viewModelScope.launch {
            repository.insertCalculation(
                CalculatorEntity(
                    bidTitle = bidTitle,
                    productCost = productCost,
                    taxesPercent = taxesPercent,
                    shippingCost = shippingCost,
                    profitMarginPercent = profitMarginPercent,
                    suggestedPrice = suggestedPrice,
                    isSaved = true
                )
            )
        }
    }

    fun deleteCalculation(id: Int) {
        viewModelScope.launch {
            repository.deleteCalculation(id)
        }
    }

    // --- Suppliers CRUD ---
    fun addSupplier(name: String, category: String, contact: String, location: String) {
        viewModelScope.launch {
            repository.insertSupplier(name, category, contact, location)
        }
    }

    fun deleteSupplier(id: Int) {
        viewModelScope.launch {
            repository.deleteSupplier(id)
        }
    }

    // --- VIP Chat with IA Specialist ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(text, true)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isChatLoading.value = true
            try {
                val prompt = """
                    Você é o Dr. Licita IA, um consultor especializado de alto nível em licitações públicas brasileiras (Leis 14.133/21, Pregão Eletrônico, PNCP, dispensas).
                    Responda à seguinte pergunta do fornecedor de forma didática, assertiva e encorajadora.
                    Instrução: Dê dicas acionáveis, explique de maneira simples e cite artigos de lei de forma leve se relevante.
                    
                    Pergunta do Fornecedor: "$text"
                """.trimIndent()

                val systemInstruction = "Você é o Dr. Licita IA, consultor especialista amigável em licitações no Brasil."

                val response = if (GeminiService.isKeyConfigured()) {
                    val apiResponse = GeminiService.generateChatResponse(prompt)
                    if (apiResponse.isNotEmpty()) apiResponse else getLocalChatFallbackAnswer(text)
                } else {
                    getLocalChatFallbackAnswer(text)
                }

                _chatMessages.value = _chatMessages.value + ChatMessage(response, false)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ChatMessage("Desculpe, tive um problema de conexão. Poderia repetir?", false)
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    private fun getLocalChatFallbackAnswer(userQuery: String): String {
        val query = userQuery.lowercase()
        return when {
            query.contains("documento") || query.contains("habilitação") || query.contains("doc") -> {
                "Excelente pergunta! A habilitação em licitações (conforme a nova Lei 14.133/21) é dividida em 4 pilares básicos:\n\n" +
                "1. **Jurídica**: Contrato social registrado na Junta Comercial e RG/CPF dos sócios.\n" +
                "2. **Fiscal, Social e Trabalhista**: Certidão conjunta da Receita Federal, CND Trabalhista, CRF do FGTS e Certidão Municipal/Estadual.\n" +
                "3. **Técnica**: Atestados de Capacidade Técnica (ACT) que comprovam que você já vendeu o item antes.\n" +
                "4. **Econômico-Financeira**: Balanço Patrimonial do último exercício e certidão de falência.\n\n" +
                "Dica PRO: Mantenha sempre seu cadastro atualizado no **SICAF** (sicaf.comprasgovernamentais.gov.br) para desburocratizar 90% das entregas de documentos!"
            }
            query.contains("dispensa") || query.contains("baixa") || query.contains("cotacao") -> {
                "As dispensas eletrônicas são a maior mina de ouro para iniciantes! Sob a nova Lei 14.133/21:\n\n" +
                "- **Limite para Serviços/Obras**: até R$ 119.813,12 por ano.\n" +
                "- **Limite para Bens e Compras Comuns**: até R$ 59.906,56.\n\n" +
                "Por que são ótimas? Elas ocorrem de forma 100% eletrônica, o processo de disputa dura poucas horas e o pagamento costuma ser extremamente rápido (geralmente em menos de 15 dias após a entrega). Recomendo focar no Compras.gov.br e PNCP diariamente!"
            }
            query.contains("empresa") || query.contains("me ") || query.contains("mep") || query.contains("simples") -> {
                "As Microempresas (ME) e Empresas de Pequeno Porte (EPP) têm superpoderes nas licitações públicas! A Lei Complementar 123 garante:\n\n" +
                "1. **Exclusividade**: Licitações de até R$ 80.000 são 100% exclusivas para ME/EPP.\n" +
                "2. **Cota Reservada**: Até 25% de lotes de grandes licitações podem ser reservados.\n" +
                "3. **Margem de Preferência (Empate Ficto)**: Se o seu lance final for até 5% maior (no pregão) ou 10% maior (na licitação comum) que a grande empresa, você tem o direito de dar um lance de desempate menor e ganhar o lote!\n\n" +
                "Certifique-se de emitir a Declaração de Enquadramento no ato do cadastro de proposta!"
            }
            else -> {
                "Muito interessante! No mercado de licitações públicas, a regra de ouro é:\n" +
                "1. Planeje seus custos milimetricamente na nossa calculadora (não dê lances no impulso!).\n" +
                "2. Conheça seus fornecedores parceiros (nossa aba de Fornecedores ajuda a cotar preços rapidamente).\n" +
                "3. Use a nossa IA para analisar editais em segundos e rascunhar propostas comerciais formais.\n\n" +
                "O governo brasileiro é o maior comprador da América Latina. Tem alguma outra dúvida específica sobre pregão, recursos ou como cadastrar propostas?"
            }
        }
    }

    fun getHistoricBidsCsv(): String {
        val bids = filteredHistoricBids.value
        val sb = java.lang.StringBuilder()
        sb.append("ID;Título/Objeto;Órgão;Nicho;Empresa Vencedora;CNPJ Vencedor;Valor Homologado (R$);Data;Portal\n")
        bids.forEach { bid ->
            val id = bid.id.toString()
            val title = bid.title.replace(";", " ").replace("\n", " ").trim()
            val organ = bid.organ.replace(";", " ").replace("\n", " ").trim()
            val niche = bid.niche.replace(";", " ").replace("\n", " ").trim()
            val winner = bid.winningCompany.replace(";", " ").replace("\n", " ").trim()
            val cnpj = bid.cnpjWinner.replace(";", " ").replace("\n", " ").trim()
            val valStr = String.format("%.2f", bid.winningValue).replace(".", ",")
            val date = bid.dateWon.replace(";", " ").replace("\n", " ").trim()
            val portal = bid.portal.replace(";", " ").replace("\n", " ").trim()
            
            sb.append("$id;$title;$organ;$niche;$winner;$cnpj;$valStr;$date;$portal\n")
        }
        return sb.toString()
    }

    fun getCalculationsCsv(): String {
        val calcs = calculations.value
        val sb = java.lang.StringBuilder()
        sb.append("ID;Licitação/Título;Custo Produto (R$);Impostos (%);Frete/Logística (R$);Margem Lucro (%);Preço Sugerido (R$)\n")
        calcs.forEach { calc ->
            val id = calc.id.toString()
            val title = calc.bidTitle.replace(";", " ").replace("\n", " ").trim()
            val cost = String.format("%.2f", calc.productCost).replace(".", ",")
            val tax = String.format("%.2f", calc.taxesPercent).replace(".", ",")
            val shipping = String.format("%.2f", calc.shippingCost).replace(".", ",")
            val margin = String.format("%.2f", calc.profitMarginPercent).replace(".", ",")
            val price = String.format("%.2f", calc.suggestedPrice).replace(".", ",")
            
            sb.append("$id;$title;$cost;$tax;$shipping;$margin;$price\n")
        }
        return sb.toString()
    }
}

class LicitaViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LicitaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LicitaViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
