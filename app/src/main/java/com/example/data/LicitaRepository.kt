package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class LicitaRepository(context: Context) {
    private val db = LicitaDatabase.getDatabase(context)
    private val nicheDao = db.nicheDao()
    private val opportunityDao = db.bidOpportunityDao()
    private val calculatorDao = db.calculatorDao()
    private val proposalDao = db.proposalDao()
    private val supplierDao = db.supplierDao()
    private val historicBidDao = db.historicBidDao()

    val allNiches: Flow<List<NicheEntity>> = nicheDao.getAllNiches()
    val allOpportunities: Flow<List<BidOpportunityEntity>> = opportunityDao.getAllOpportunities()
    val allCalculations: Flow<List<CalculatorEntity>> = calculatorDao.getAllCalculations()
    val allProposals: Flow<List<ProposalEntity>> = proposalDao.getAllProposals()
    val allSuppliers: Flow<List<SupplierEntity>> = supplierDao.getAllSuppliers()
    val allHistoricBids: Flow<List<HistoricBidEntity>> = historicBidDao.getAllHistoricBids()

    init {
        // Run database initialization on background thread
        CoroutineScope(Dispatchers.IO).launch {
            populateDefaultsIfEmpty()
        }
    }

    private suspend fun populateDefaultsIfEmpty() {
        val currentNiches = allNiches.firstOrNull()
        if (currentNiches.isNullOrEmpty()) {
            // Populate default niches
            val defaultNiches = listOf(
                NicheEntity(name = "Camisetas"),
                NicheEntity(name = "Uniformes escolares"),
                NicheEntity(name = "Tecidos"),
                NicheEntity(name = "Marmitex"),
                NicheEntity(name = "Material de limpeza"),
                NicheEntity(name = "Informática"),
                NicheEntity(name = "Móveis")
            )
            for (n in defaultNiches) {
                nicheDao.insertNiche(n)
            }
        }

        val currentOpps = allOpportunities.firstOrNull()
        if (currentOpps.isNullOrEmpty()) {
            val defaultOpps = listOf(
                BidOpportunityEntity(
                    title = "Confecção de 1.200 Camisetas para Vacinação",
                    organ = "Prefeitura de São Paulo",
                    niche = "Camisetas",
                    value = 18000.0,
                    dateEnd = "Hoje às 17:30",
                    isLowCompetition = true,
                    portal = "Compras.gov.br",
                    description = "Confecção de 1.200 camisetas de algodão fio 30.1 com estampa colorida de silk screen para a campanha municipal de imunização."
                ),
                BidOpportunityEntity(
                    title = "Aquisição de 1.500 Uniformes Escolares Completos",
                    organ = "Secretaria de Educação de Campinas",
                    niche = "Uniformes escolares",
                    value = 85000.0,
                    dateEnd = "Hoje às 15:00",
                    isLowCompetition = true,
                    portal = "PNCP",
                    description = "Fornecimento de conjuntos de uniformes escolares contendo camiseta de manga curta, camiseta polo de manga comprida, calça tática e jaqueta de helanca para rede municipal."
                ),
                BidOpportunityEntity(
                    title = "Fornecimento Diário de 400 Marmitex Tipo G",
                    organ = "Secretaria de Assistência Social - RJ",
                    niche = "Marmitex",
                    value = 112000.0,
                    dateEnd = "Em 5 dias",
                    isLowCompetition = false,
                    portal = "PNCP",
                    description = "Preparação e fornecimento contínuo de refeições prontas (marmitex tamanho G com divisórias, em embalagem selada de alumínio de 850g) para distribuição comunitária."
                ),
                BidOpportunityEntity(
                    title = "Compra de Saneantes e Material de Limpeza Geral",
                    organ = "Tribunal de Justiça de SP (Comarcas)",
                    niche = "Material de limpeza",
                    value = 12800.0,
                    dateEnd = "Amanhã às 10:00",
                    isLowCompetition = false,
                    portal = "BEC-SP",
                    description = "Fornecimento de desinfetante bactericida hospitalar concentrado, álcool em gel antisséptico 70%, detergentes neutros biodegradáveis e sacos plásticos de alta resistência."
                ),
                BidOpportunityEntity(
                    title = "Dispensa Eletrônica de Computadores Laboratoriais",
                    organ = "Instituto Federal de SP (IFSP)",
                    niche = "Informática",
                    value = 78500.0,
                    dateEnd = "Amanhã às 14:00",
                    isLowCompetition = true,
                    portal = "Compras.gov.br",
                    description = "Aquisição de 15 computadores completos para laboratórios didáticos do campus, com processador de 6 núcleos i5 de 12ª geração, 16GB RAM DDR4 e SSD NVMe de 512GB."
                ),
                BidOpportunityEntity(
                    title = "Cadeiras Ergonômicas e Mesas de Escritório",
                    organ = "Câmara Municipal de Santos",
                    niche = "Móveis",
                    value = 34000.0,
                    dateEnd = "Em 3 dias",
                    isLowCompetition = true,
                    portal = "Portais estaduais e municipais",
                    description = "Aquisição de 25 mesas de escritório lineares de MDP 25mm e 25 cadeiras giratórias executivas ergonômicas certificadas pela norma NR-17."
                ),
                BidOpportunityEntity(
                    title = "Aquisição de Lotes de Tecidos em Algodão Cru",
                    organ = "Oficinas do Centro Penitenciário Tremembé",
                    niche = "Tecidos",
                    value = 64200.0,
                    dateEnd = "Em 2 dias",
                    isLowCompetition = true,
                    portal = "BEC-SP",
                    description = "Fornecimento de rolos de tecido de algodão cru 100% e sarja pesada para confecção interna e oficinas laborais de reeducandos do regime fechado."
                )
            )
            opportunityDao.insertOpportunities(defaultOpps)
        }

        val currentSuppliers = allSuppliers.firstOrNull()
        if (currentSuppliers.isNullOrEmpty()) {
            val defaultSuppliers = listOf(
                SupplierEntity(
                    name = "Tecelagem Alvorada Ltda",
                    category = "Fábricas de tecido",
                    contact = "(19) 3471-9988",
                    location = "Americana - SP"
                ),
                SupplierEntity(
                    name = "Malharia Catarinense S.A.",
                    category = "Malharias",
                    contact = "(47) 3255-0011",
                    location = "Brusque - SC"
                ),
                SupplierEntity(
                    name = "SilkExpress Estamparia Digital",
                    category = "Estamparias",
                    contact = "(11) 98111-2233",
                    location = "Brás - São Paulo - SP"
                ),
                SupplierEntity(
                    name = "Cooperativa de Costura Unidas da Região Sul",
                    category = "Costureiras",
                    contact = "(11) 4312-5678",
                    location = "Santo André - SP"
                ),
                SupplierEntity(
                    name = "Distribuidora Química Limpeza Master",
                    category = "Distribuidores",
                    contact = "(21) 2544-7890",
                    location = "Duque de Caxias - RJ"
                ),
                SupplierEntity(
                    name = "TechDistribuidora Computadores Brasil",
                    category = "Distribuidores",
                    contact = "0800 707 5000",
                    location = "Curitiba - PR"
                )
            )
            supplierDao.insertSuppliers(defaultSuppliers)
        }

        val currentHistoric = allHistoricBids.firstOrNull()
        if (currentHistoric.isNullOrEmpty()) {
            val defaultHistoric = listOf(
                HistoricBidEntity(
                    title = "Confecção de Camisetas Culturais do Município",
                    organ = "Pref. São Paulo",
                    niche = "Camisetas",
                    winningCompany = "T-Shirt Brasil Eireli",
                    cnpjWinner = "12.345.678/0001-99",
                    winningValue = 16500.0,
                    dateWon = "15/05/2026",
                    portal = "Compras.gov.br"
                ),
                HistoricBidEntity(
                    title = "Camisetas de Campanha de Saúde Pública",
                    organ = "Sec. Saúde Guarulhos",
                    niche = "Camisetas",
                    winningCompany = "Malharia Textil Fina",
                    cnpjWinner = "98.765.432/0001-11",
                    winningValue = 8900.0,
                    dateWon = "10/04/2026",
                    portal = "PNCP"
                ),
                HistoricBidEntity(
                    title = "Uniformes de Inverno Integrados - EMEI",
                    organ = "Pref. Campinas",
                    niche = "Uniformes escolares",
                    winningCompany = "Uniformes União Ltda",
                    cnpjWinner = "45.678.912/0001-33",
                    winningValue = 92000.0,
                    dateWon = "18/05/2026",
                    portal = "Compras.gov.br"
                ),
                HistoricBidEntity(
                    title = "Kits de Uniformes Escolares Regionais",
                    organ = "Sec. Educação Santos",
                    niche = "Uniformes escolares",
                    winningCompany = "Costura Nobre Eireli",
                    cnpjWinner = "11.222.333/0001-44",
                    winningValue = 42100.0,
                    dateWon = "02/06/2026",
                    portal = "BEC-SP"
                ),
                HistoricBidEntity(
                    title = "Fornecimento de Marmitex Integrada CAPS III",
                    organ = "Sec. Social RJ",
                    niche = "Marmitex",
                    winningCompany = "NutriAlimentos Ltda",
                    cnpjWinner = "23.456.789/0001-00",
                    winningValue = 108000.0,
                    dateWon = "12/05/2026",
                    portal = "PNCP"
                ),
                HistoricBidEntity(
                    title = "Alimentação Pronta Comunitária Emergencial",
                    organ = "Pref. Niterói",
                    niche = "Marmitex",
                    winningCompany = "Sabor Regional Refeições",
                    cnpjWinner = "34.567.890/0001-88",
                    winningValue = 67200.0,
                    dateWon = "28/04/2026",
                    portal = "Portais Estaduais"
                ),
                HistoricBidEntity(
                    title = "Equipamentos de Informática e Monitores",
                    organ = "IFSP Campus Salto",
                    niche = "Informática",
                    winningCompany = "DataSystem Pro",
                    cnpjWinner = "88.999.000/0001-22",
                    winningValue = 76200.0,
                    dateWon = "30/05/2026",
                    portal = "Compras.gov.br"
                ),
                HistoricBidEntity(
                    title = "Computadores de Mesa Core i3 Completos",
                    organ = "Tribunal de Justiça SP",
                    niche = "Informática",
                    winningCompany = "InforTech Soluções Ltda",
                    cnpjWinner = "77.666.555/0001-44",
                    winningValue = 115000.0,
                    dateWon = "22/04/2026",
                    portal = "BEC-SP"
                ),
                HistoricBidEntity(
                    title = "Saneantes, Álcool em Pó e Sabão",
                    organ = "Câmara Municipal de Santos",
                    niche = "Material de limpeza",
                    winningCompany = "LimpaFácil Saneantes",
                    cnpjWinner = "55.444.333/0001-22",
                    winningValue = 14200.0,
                    dateWon = "05/06/2026",
                    portal = "BEC-SP"
                ),
                HistoricBidEntity(
                    title = "Armários de Aço e Gaveteiros Executivos",
                    organ = "Prefeitura de Santos",
                    niche = "Móveis",
                    winningCompany = "Móveis de Aço São José",
                    cnpjWinner = "44.333.222/0001-11",
                    winningValue = 23500.0,
                    dateWon = "11/06/2026",
                    portal = "Compras.gov.br"
                ),
                HistoricBidEntity(
                    title = "Tecidos de Linho e Algodão para Oficinas",
                    organ = "Sebrae SP",
                    niche = "Tecidos",
                    winningCompany = "Tecelagem Alvorada Ltda",
                    cnpjWinner = "33.222.111/0001-00",
                    winningValue = 48900.0,
                    dateWon = "03/05/2026",
                    portal = "PNCP"
                )
            )
            historicBidDao.insertHistoricBids(defaultHistoric)
        }
    }

    // --- Niches Operations ---
    suspend fun insertNiche(name: String) {
        if (name.isNotBlank()) {
            nicheDao.insertNiche(NicheEntity(name = name.trim()))
        }
    }
    suspend fun deleteNiche(id: Int) = nicheDao.deleteNiche(id)

    // --- Bids Operations ---
    suspend fun insertOpportunity(opp: BidOpportunityEntity) = opportunityDao.insertOpportunity(opp)
    suspend fun toggleSaveOpportunity(id: Int, isSaved: Boolean) = opportunityDao.updateSavedStatus(id, isSaved)
    suspend fun deleteOpportunity(id: Int) = opportunityDao.deleteOpportunity(id)

    // --- Calculator Operations ---
    suspend fun insertCalculation(calc: CalculatorEntity) = calculatorDao.insertCalculation(calc)
    suspend fun deleteCalculation(id: Int) = calculatorDao.deleteCalculation(id)

    // --- Proposals Operations ---
    suspend fun insertProposal(proposal: ProposalEntity) = proposalDao.insertProposal(proposal)
    suspend fun deleteProposal(id: Int) = proposalDao.deleteProposal(id)

    // --- Supplier Operations ---
    suspend fun insertSupplier(name: String, category: String, contact: String, location: String) {
        if (name.isNotBlank() && category.isNotBlank()) {
            supplierDao.insertSupplier(
                SupplierEntity(
                    name = name.trim(),
                    category = category.trim(),
                    contact = contact.trim(),
                    location = location.trim()
                )
            )
        }
    }
    suspend fun deleteSupplier(id: Int) = supplierDao.deleteSupplier(id)

    // --- Historic Bids Operations ---
    fun getHistoricBidsByNiche(niche: String): Flow<List<HistoricBidEntity>> = historicBidDao.getHistoricBidsByNiche(niche)
    suspend fun insertHistoricBid(bid: HistoricBidEntity) = historicBidDao.insertHistoricBid(bid)
    suspend fun deleteHistoricBid(id: Int) = historicBidDao.deleteHistoricBid(id)
}
