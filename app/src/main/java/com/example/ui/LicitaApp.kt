package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.Intent
import android.content.Context

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicitaAppContent(viewModel: LicitaViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedOpp by viewModel.selectedOpportunity.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.tertiary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.Center)
                            )
                        }
                        Column {
                            Text(
                                "LICITA IA PRO",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Smart Bidding Intelligence",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("LICITA IA PRO v1.0 • Assinatura Premium Ativa")
                            }
                        },
                        modifier = Modifier.testTag("vip_badge")
                    ) {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = "Premium Status",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Busca") },
                    label = { Text("Busca", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_search")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = "Propostas") },
                    label = { Text("Calculadora", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_calculator")
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Fornecedores") },
                    label = { Text("Fornecedores", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_suppliers")
                )
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { viewModel.selectTab(4) },
                    icon = { Icon(Icons.Default.School, contentDescription = "VIP") },
                    label = { Text("Área VIP", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_vip")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> DashboardScreenContent(viewModel, snackbarHostState)
                1 -> BuscaInteligenteScreenContent(viewModel)
                2 -> CalculadoraPropostaScreenContent(viewModel, snackbarHostState)
                3 -> FornecedoresScreenContent(viewModel, snackbarHostState)
                4 -> VipScreenContent(viewModel, snackbarHostState)
            }

            // Slide-up dialog/screen for AI analysis when selectedOpportunity is not null
            selectedOpp?.let { opp ->
                OpportunityDetailDialog(
                    opp = opp,
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectOpportunity(null) }
                )
            }
        }
    }
}

// --- TAB 1: DASHBOARD ---
enum class DashboardFilter {
    ALL,
    ENDS_SOON,
    LOW_COMPETITION
}

@Composable
fun DashboardScreenContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState? = null) {
    val opps by viewModel.opportunities.collectAsStateWithLifecycle()
    val niches by viewModel.niches.collectAsStateWithLifecycle()

    var activeFilter by rememberSaveable { mutableStateOf(DashboardFilter.ALL) }
    var activeGlossaryKey by remember { mutableStateOf<String?>(null) }

    val totalValue = remember(opps) { opps.sumOf { it.value } }
    val openToday = opps.size // all displayed are simulated current open bids
    val endsSoon = remember(opps) { opps.count { it.dateEnd.contains("Hoje") || it.dateEnd.contains("Amanhã") } }
    val lowComp = remember(opps) { opps.count { it.isLowCompetition } }

    val filteredOpps = remember(opps, activeFilter) {
        when (activeFilter) {
            DashboardFilter.ALL -> opps
            DashboardFilter.ENDS_SOON -> opps.filter { it.dateEnd.contains("Hoje") || it.dateEnd.contains("Amanhã") }
            DashboardFilter.LOW_COMPETITION -> opps.filter { it.isLowCompetition }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Column {
                Text(
                    "Painel Geral",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Oportunidades em tempo real para vencer editais",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Metrics Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Abertas Hoje",
                        value = "$openToday",
                        icon = Icons.Default.TrendingUp,
                        iconColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        isSelected = activeFilter == DashboardFilter.ALL,
                        onClick = { activeFilter = DashboardFilter.ALL },
                        onInfoClick = { activeGlossaryKey = "abertas_hoje" }
                    )
                    MetricCard(
                        title = "Valor Disponível",
                        value = "R$ " + String.format("%,.0f", totalValue),
                        icon = Icons.Default.MonetizationOn,
                        iconColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1.5f),
                        isSelected = false,
                        onClick = null,
                        onInfoClick = { activeGlossaryKey = "valor_disponivel" }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Encerram < 24h",
                        value = "$endsSoon",
                        icon = Icons.Default.HourglassBottom,
                        iconColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                        isSelected = activeFilter == DashboardFilter.ENDS_SOON,
                        onClick = { activeFilter = DashboardFilter.ENDS_SOON },
                        onInfoClick = { activeGlossaryKey = "encerram_breve" }
                    )
                    MetricCard(
                        title = "Baixa Concorrência",
                        value = "$lowComp Alertas",
                        icon = Icons.Default.CheckCircle,
                        iconColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1.2f),
                        isSelected = activeFilter == DashboardFilter.LOW_COMPETITION,
                        onClick = { activeFilter = DashboardFilter.LOW_COMPETITION },
                        onInfoClick = { activeGlossaryKey = "baixa_concorrencia" }
                    )
                }
            }
        }

        // Active niches info chip row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Seus Nichos Cadastrados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Ver explicação sobre Nichos Cadastrados",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { activeGlossaryKey = "nicho_mercado" }
                            .testTag("help_icon_nicho_mercado")
                    )
                }
                if (niches.isEmpty()) {
                    Text(
                        "Nenhum nicho cadastrado. Vá na aba Busca para cadastrar.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(niches) { niche ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        niche.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Warning banner for urgent deadlines
        if (endsSoon > 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeFilter = DashboardFilter.ENDS_SOON }
                        .testTag("warning_banner_24h"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Aviso Urgente",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Atenção: $endsSoon editais urgentes encerram em menos de 24h!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Filtre agora para focar nos editais de prazo curto e gerar propostas comerciais automáticas.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Filtrar",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Opportunities List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = when (activeFilter) {
                            DashboardFilter.ALL -> "Oportunidades Recomendadas"
                            DashboardFilter.ENDS_SOON -> "Urgentíssimo (Encerram < 24h)"
                            DashboardFilter.LOW_COMPETITION -> "Alvo Fácil (Baixa Concorrência)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (activeFilter) {
                            DashboardFilter.ALL -> "Lista completa baseada nos seus nichos"
                            DashboardFilter.ENDS_SOON -> "Envie propostas nestes editais hoje mesmo"
                            DashboardFilter.LOW_COMPETITION -> "Menor número de licitantes concorrendo"
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (activeFilter != DashboardFilter.ALL) {
                    TextButton(
                        onClick = { activeFilter = DashboardFilter.ALL },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Ver todas", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Text(
                        "Total: ${filteredOpps.size}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // List of Bids
        if (filteredOpps.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (activeFilter) {
                            DashboardFilter.ALL -> "Procurando novas licitações..."
                            DashboardFilter.ENDS_SOON -> "Nenhum edital do seu nicho encerra nas próximas 24 horas!"
                            DashboardFilter.LOW_COMPETITION -> "Nenhum edital classificado como Baixa Concorrência no momento."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            items(filteredOpps) { opp ->
                BiddingOpportunityCard(
                    opp = opp,
                    onToggleSave = { viewModel.toggleSaveOpportunity(opp) },
                    onClick = { viewModel.selectOpportunity(opp) },
                    onWhatsappNotify = { viewModel.sendWhatsappNotification(opp) },
                    onInfoClick = { key -> activeGlossaryKey = key }
                )
            }
        }

        // Historical insights section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            InteractiveWinnersHistorySection(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onHelpClick = { activeGlossaryKey = "historico_vencedores" }
            )
        }
    }

    activeGlossaryKey?.let { key ->
        BiddingGlossaryDialog(termKey = key, onDismiss = { activeGlossaryKey = null })
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (onInfoClick != null) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = "Ver explicação técnica de $title",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onInfoClick() }
                                .testTag("help_icon_${title.lowercase().replace(" ", "_").replace("<", "under")}")
                        )
                    }
                }
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BiddingOpportunityCard(
    opp: BidOpportunityEntity,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    onWhatsappNotify: () -> Unit,
    onInfoClick: ((String) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("bid_card_${opp.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (opp.isLowCompetition) MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Portal and Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .then(if (onInfoClick != null) Modifier.clickable { onInfoClick("portal_compras") } else Modifier)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            opp.portal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (opp.isLowCompetition) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                .then(if (onInfoClick != null) Modifier.clickable { onInfoClick("baixa_concorrencia") } else Modifier)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "BAIXA CONCORRÊNCIA",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = if (opp.dateEnd.contains("Hoje")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        opp.dateEnd,
                        fontSize = 11.sp,
                        color = if (opp.dateEnd.contains("Hoje")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                opp.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Organ
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.then(if (onInfoClick != null) Modifier.clickable { onInfoClick("orgao_publico") } else Modifier)
            ) {
                Icon(Icons.Default.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                Text(
                    opp.organ,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (onInfoClick != null) {
                    Icon(
                        Icons.Default.HelpOutline,
                        contentDescription = "O que é Órgão Público?",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Value and Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.then(if (onInfoClick != null) Modifier.clickable { onInfoClick("valor_estimado") } else Modifier)
                    ) {
                        Text(
                            "VALOR ESTIMADO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        if (onInfoClick != null) {
                            Icon(
                                Icons.Default.HelpOutline,
                                contentDescription = "O que é Valor Estimado?",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Text(
                        "R$ " + String.format("%,.2f", opp.value),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onWhatsappNotify,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("whatsapp_button_${opp.id}")
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Notificar WhatsApp",
                            tint = Color(0xFF25D366)
                        )
                    }

                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("save_button_${opp.id}")
                    ) {
                        Icon(
                            if (opp.isSaved) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favoritar",
                            tint = if (opp.isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onClick)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Analisar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Icon(
                                Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRow(niche: String, winner: String, value: String, organ: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "$niche • $organ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                winner,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

// --- TAB 2: BUSCA INTELIGENTE (NICHOS E PORTAIS) ---
@Composable
fun BuscaInteligenteScreenContent(viewModel: LicitaViewModel) {
    val niches by viewModel.niches.collectAsStateWithLifecycle()
    val opps by viewModel.opportunities.collectAsStateWithLifecycle()
    var newNicheText by remember { mutableStateOf("") }
    var isScanning by remember { mutableStateOf(false) }
    var searchCount by remember { mutableStateOf(0) }
    var scanCompletedMessage by remember { mutableStateOf<String?>(null) }
    var activeGlossaryKey by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val whatsappNumber by viewModel.whatsappNumber.collectAsStateWithLifecycle()
    val whatsappApiUrl by viewModel.whatsappApiUrl.collectAsStateWithLifecycle()
    val whatsappApiToken by viewModel.whatsappApiToken.collectAsStateWithLifecycle()
    val whatsappEnabled by viewModel.whatsappEnabled.collectAsStateWithLifecycle()
    val whatsappLogs by viewModel.whatsappLogs.collectAsStateWithLifecycle()

    // Portals simulation list
    val portalsList = remember {
        listOf(
            "Compras.gov.br" to true,
            "PNCP (Plataforma Nacional)" to true,
            "BEC-SP (Bolsa Eletrônica)" to true,
            "Portais Estaduais e Municipais" to true
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    "Busca Automatizada",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Cadastre seus nichos e ative a varredura inteligente por IA nos maiores portais do Brasil.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Add Niche Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Cadastrar Novo Nicho de Atuação",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newNicheText,
                            onValueChange = { newNicheText = it },
                            placeholder = { Text("Ex: Marmitex, Tecidos, Móveis") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("niche_input_field"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Button(
                            onClick = {
                                if (newNicheText.isNotBlank()) {
                                    viewModel.addNiche(newNicheText)
                                    newNicheText = ""
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("add_niche_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Registered Niches list
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Seus Nichos Cadastrados (${niches.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (niches.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cadastre nichos acima para iniciar a busca automatizada.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        niches.forEach { niche ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        niche.name,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteNiche(niche.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected portals simulation card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Portais Sincronizados para Varredura",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    portalsList.forEach { (portal, isChecked) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(portal, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Radar Scan Button and simulation
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    scope.launch {
                        isScanning = true
                        scanCompletedMessage = null
                        searchCount = 0
                        while (searchCount < 100) {
                            delay(30)
                            searchCount += 2
                        }
                        delay(200)
                        viewModel.scanForNewOpportunities()
                        isScanning = false
                        scanCompletedMessage = "Varredura Inteligente Concluída! Novas licitações correspondentes foram identificadas via IA nos portais e adicionadas à sua busca!"
                    }
                },
                enabled = !isScanning && niches.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("scan_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Varrendo portais... $searchCount%", fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Icon(Icons.Default.Radar, contentDescription = "Scanner", tint = Color.White)
                        Text("INICIAR VARREDURA DA IA", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Status or scan completion alert
        scanCompletedMessage?.let { msg ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.OfflineBolt, contentDescription = "Alerta", tint = MaterialTheme.colorScheme.secondary)
                        Text(msg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // Display results matching registered niches
        if (niches.isNotEmpty()) {
            item {
                Text(
                    "Oportunidades Filtradas por Nicho",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            val filteredOpps = opps.filter { opp ->
                niches.any { niche -> opp.niche.lowercase().contains(niche.name.lowercase()) || niche.name.lowercase().contains(opp.niche.lowercase()) }
            }

            if (filteredOpps.isEmpty()) {
                item {
                    Text(
                        "Nenhuma oportunidade correspondente direta encontrada nos lances padrão. Cadastre nichos como 'Camisetas', 'Marmitex', 'Informática' para ver correspondências instantâneas.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(filteredOpps) { opp ->
                    BiddingOpportunityCard(
                        opp = opp,
                        onToggleSave = { viewModel.toggleSaveOpportunity(opp) },
                        onClick = { viewModel.selectOpportunity(opp) },
                        onWhatsappNotify = { viewModel.sendWhatsappNotification(opp) },
                        onInfoClick = { key -> activeGlossaryKey = key }
                    )
                }
            }
        }

        // --- WHATSAPP API ALERTS SECTION ---
        item {
            var inputNumber by remember(whatsappNumber) { mutableStateOf(whatsappNumber) }
            var inputUrl by remember(whatsappApiUrl) { mutableStateOf(whatsappApiUrl) }
            var inputToken by remember(whatsappApiToken) { mutableStateOf(whatsappApiToken) }
            var isEditingSettings by remember { mutableStateOf(false) }
            var isSendingTest by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "WhatsApp",
                                tint = Color(0xFF25D366),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    "Notificações WhatsApp API",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Envio de licitações diretamente via API",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        Switch(
                            checked = whatsappEnabled,
                            onCheckedChange = { isChecked ->
                                viewModel.updateWhatsappSettings(whatsappNumber, whatsappApiUrl, whatsappApiToken, isChecked)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!isEditingSettings) {
                        // View Mode
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("WhatsApp Cadastrado:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (whatsappNumber.isBlank()) "Não configurado" else whatsappNumber, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("API Endpoint:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(whatsappApiUrl.take(24) + (if (whatsappApiUrl.length > 24) "..." else ""), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Token de Autenticação:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (whatsappApiToken.isBlank()) "Não configurado" else "••••••••", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { isEditingSettings = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text("Configurar", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        if (whatsappNumber.isBlank()) {
                                            viewModel.addWhatsappLog("Mensagem de Teste", false, "Número de WhatsApp vazio")
                                            return@Button
                                        }
                                        isSendingTest = true
                                        viewModel.sendWhatsappNotification(
                                            opp = BidOpportunityEntity(
                                                title = "Licitação de Teste do Sistema",
                                                organ = "Ministério da Tecnologia",
                                                niche = "Tecnologia",
                                                value = 50000.00,
                                                dateEnd = "Hoje",
                                                isLowCompetition = true,
                                                portal = "Compras.gov.br",
                                                description = "Esta é uma mensagem de teste para confirmar que a API de WhatsApp foi integrada e respondeu com sucesso."
                                            )
                                        ) { success, msg ->
                                            isSendingTest = false
                                        }
                                    },
                                    enabled = !isSendingTest,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    if (isSendingTest) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp)
                                    } else {
                                        Text("Testar Envio", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // Edit Mode
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = inputNumber,
                                onValueChange = { inputNumber = it },
                                label = { Text("Número WhatsApp (DDI + DDD + Número)", fontSize = 12.sp) },
                                placeholder = { Text("Ex: 5511999999999") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = inputUrl,
                                onValueChange = { inputUrl = it },
                                label = { Text("URL da API (Evolution API / Z-API)", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = inputToken,
                                onValueChange = { inputToken = it },
                                label = { Text("Token / API Key", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        inputNumber = whatsappNumber
                                        inputUrl = whatsappApiUrl
                                        inputToken = whatsappApiToken
                                        isEditingSettings = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Cancelar", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        viewModel.updateWhatsappSettings(inputNumber, inputUrl, inputToken, whatsappEnabled)
                                        isEditingSettings = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Salvar", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Logs of sent messages
                    if (whatsappLogs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Log de Envios Recentes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            whatsappLogs.forEach { log ->
                                val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                                val timeStr = sdf.format(java.util.Date(log.timestamp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (log.isSuccess) Color(0xFF25D366) else MaterialTheme.colorScheme.error)
                                            )
                                            Text(log.bidTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(log.logDetails, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(timeStr, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeGlossaryKey?.let { key ->
        BiddingGlossaryDialog(termKey = key, onDismiss = { activeGlossaryKey = null })
    }
}


// --- TAB 3: CALCULADORA DE LUCRO E PROPOSTA AUTOMÁTICA ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraPropostaScreenContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    var subTab by rememberSaveable { mutableStateOf(0) } // 0 = Calculadora, 1 = Propostas
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab switcher
        TabRow(
            selectedTabIndex = subTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Calculadora de Lucro", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Calculate, contentDescription = null) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Gerador de Propostas", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Description, contentDescription = null) }
            )
        }

        if (subTab == 0) {
            CalculadoraContent(viewModel, snackbarHostState)
        } else {
            PropostaAutomatorContent(viewModel, snackbarHostState)
        }
    }
}

@Composable
fun CalculadoraContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    val savedCalcs by viewModel.calculations.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            InteractiveProfitCalculator(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Saved calculations list
        if (savedCalcs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Simulações Salvas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    
                    val context = LocalContext.current
                    val clipboardManager = LocalClipboardManager.current
                    val scope = rememberCoroutineScope()
                    
                    TextButton(
                        onClick = {
                            val csvData = viewModel.getCalculationsCsv()
                            if (csvData.trim().lines().size <= 1) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Não há simulações de cálculo para exportar.")
                                }
                            } else {
                                try {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, csvData)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Exportar Simulações de Lucro CSV")
                                    context.startActivity(shareIntent)
                                } catch (e: Exception) {
                                    clipboardManager.setText(AnnotatedString(csvData))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Copiado para a área de transferência!")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("export_calculations_csv_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Exportar CSV",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exportar CSV", fontSize = 12.sp)
                    }
                }
            }

            items(savedCalcs) { calc ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(calc.bidTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "Custo: R$ ${String.format("%.2f", calc.productCost)} | Margem: ${calc.profitMarginPercent}%",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "R$ " + String.format("%,.2f", calc.suggestedPrice),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontSize = 15.sp
                            )
                            IconButton(
                                onClick = { viewModel.deleteCalculation(calc.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PropostaAutomatorContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    val opps by viewModel.opportunities.collectAsStateWithLifecycle()
    val isDrafting by viewModel.isDrafting.collectAsStateWithLifecycle()
    val generatedProposalText by viewModel.generatedProposalText.collectAsStateWithLifecycle()
    val historicalProposals by viewModel.proposals.collectAsStateWithLifecycle()
    val selectedOppFromVm by viewModel.selectedOpportunity.collectAsStateWithLifecycle()

    var companyName by remember { mutableStateOf("Sua Empresa Ltda") }
    var cnpj by remember { mutableStateOf("00.000.000/0001-00") }
    var representative by remember { mutableStateOf("Seu Representante") }
    var proposedPriceStr by remember { mutableStateOf("") }

    var activeTooltipTitle by remember { mutableStateOf<String?>(null) }
    var activeTooltipText by remember { mutableStateOf<String?>(null) }

    var expandedDropdown by remember { mutableStateOf(false) }
    var selectedOppTitle by remember { mutableStateOf("Selecione uma Licitação") }
    var selectedOppValue by remember { mutableStateOf(0.0) }
    var selectedOppOrgan by remember { mutableStateOf("") }
    var selectedOppEntity by remember { mutableStateOf<BidOpportunityEntity?>(null) }

    // Auto-prefill from selected opportunity in ViewModel if present
    LaunchedEffect(selectedOppFromVm) {
        selectedOppFromVm?.let { o ->
            selectedOppEntity = o
            selectedOppTitle = o.title
            selectedOppValue = o.value
            selectedOppOrgan = o.organ
            proposedPriceStr = String.format("%.2f", o.value).replace(",", ".")
        }
    }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    "Automação de Proposta Comercial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Gere a carta de apresentação, planilha e declarações completas para envio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Form Inputs
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Dados do Fornecedor Licitante", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Razão Social da Empresa") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("proposal_company_field"),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    activeTooltipTitle = "Habilitação Jurídica: Razão Social"
                                    activeTooltipText = "Para comprovar que sua empresa existe legalmente e está apta a participar, você deve anexar o Contrato Social consolidado ou Estatuto Social com a ata de eleição dos diretores vigentes registrados na Junta Comercial."
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Help,
                                    contentDescription = "Ver documento obrigatório",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = cnpj,
                            onValueChange = { cnpj = it },
                            label = { Text("CNPJ") },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("proposal_cnpj_field"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        activeTooltipTitle = "Regularidade Fiscal: CNPJ"
                                        activeTooltipText = "É obrigatório apresentar o comprovante de CNPJ ativo emitido pela Receita Federal, além das certidões negativas de débitos (CND) federais, estaduais, municipais, trabalhistas (CNDT) e FGTS (CRF)."
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Help,
                                        contentDescription = "Ver documento obrigatório",
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        )
                        OutlinedTextField(
                            value = representative,
                            onValueChange = { representative = it },
                            label = { Text("Representante Legal") },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("proposal_rep_field"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        activeTooltipTitle = "Representação Legal: Procurador ou Sócio"
                                        activeTooltipText = "Para assinar propostas e dar lances, o representante precisa de poderes comprovados por Contrato Social (sócio-administrador) ou por Procuração (pública ou particular com firma reconhecida) junto ao Documento de Identidade oficial (RG/CNH)."
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Help,
                                        contentDescription = "Ver documento obrigatório",
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Selecione o Edital Alvo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        IconButton(
                            onClick = {
                                activeTooltipTitle = "Credenciamento no Portal do Edital"
                                activeTooltipText = "Para enviar sua proposta a este edital, sua empresa precisa estar pré-cadastrada no respectivo portal de compras. No Compras.gov.br, exige-se o cadastro ativo no SICAF (níveis I ao VI). No BEC-SP, exige-se o CAUFESP ativo."
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Help,
                                contentDescription = "Ver documento obrigatório",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Simple Custom Dropdown Selector
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .clickable { expandedDropdown = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                selectedOppTitle,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    }

                    if (expandedDropdown) {
                        Dialog(onDismissRequest = { expandedDropdown = false }) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 300.dp)
                                        .padding(8.dp)
                                ) {
                                    item {
                                        Text(
                                            "Selecione uma Oportunidade",
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(12.dp),
                                            fontSize = 15.sp
                                        )
                                        Divider()
                                    }
                                    items(opps) { o ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedOppEntity = o
                                                    selectedOppTitle = o.title
                                                    selectedOppValue = o.value
                                                    selectedOppOrgan = o.organ
                                                    proposedPriceStr = String.format("%.2f", o.value).replace(",", ".")
                                                    expandedDropdown = false
                                                }
                                                .padding(12.dp)
                                        ) {
                                            Text(o.title, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = proposedPriceStr,
                        onValueChange = { proposedPriceStr = it },
                        label = { Text("Seu Preço de Lance Proposto (R$)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("proposal_price_field"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    activeTooltipTitle = "Proposta Financeira: Planilha de Custos"
                                    activeTooltipText = "O valor ofertado deve estar amparado por uma Planilha de Custos e Formação de Preços detalhada se solicitado no edital. Também é obrigatório apresentar a Declaração de Elaboração de Proposta Independente."
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Help,
                                    contentDescription = "Ver documento obrigatório",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (companyName.isBlank() || cnpj.isBlank() || representative.isBlank() || proposedPriceStr.isBlank() || selectedOppOrgan.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Por favor, preencha todos os campos do formulário.") }
                                return@Button
                            }
                            viewModel.generateProposal(
                                title = selectedOppTitle,
                                organ = selectedOppOrgan,
                                value = selectedOppValue,
                                companyName = companyName,
                                cnpj = cnpj,
                                representative = representative,
                                proposedPrice = proposedPriceStr.toDoubleOrNull() ?: 0.0,
                                itemsJson = "[]"
                            )
                        },
                        enabled = !isDrafting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_proposal_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isDrafting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Rascunhando Proposta pela IA...", color = Color.White)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GERAR DOCUMENTAÇÃO E PROPOSTA IA", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (companyName.isBlank() || cnpj.isBlank() || representative.isBlank() || proposedPriceStr.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Por favor, preencha todos os campos do formulário.") }
                                return@OutlinedButton
                            }
                            val opp = selectedOppEntity ?: opps.find { it.title == selectedOppTitle }
                            if (opp == null) {
                                scope.launch { snackbarHostState.showSnackbar("Selecione um edital alvo válido para gerar o template.") }
                                return@OutlinedButton
                            }
                            viewModel.generateQuickProposalTemplate(
                                opp = opp,
                                companyName = companyName,
                                cnpj = cnpj,
                                representative = representative,
                                proposedPrice = proposedPriceStr.toDoubleOrNull() ?: opp.value
                            )
                        },
                        enabled = !isDrafting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_quick_proposal_btn"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = "Quick Template", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GERAR PROPOSTA EM TEXTO (MÉTODO RÁPIDO)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Generated Result Showcase
        generatedProposalText?.let { text ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Verified, contentDescription = "Concluído", tint = MaterialTheme.colorScheme.secondary)
                                Text("Documentos Gerados", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(text))
                                        scope.launch { snackbarHostState.showSnackbar("Proposta copiada para a área de transferência!") }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Text("COPIAR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                Button(
                                    onClick = {
                                        val uri = PdfGenerator.generateProposalPdf(context, selectedOppTitle, text)
                                        if (uri != null) {
                                            scope.launch { snackbarHostState.showSnackbar("PDF salvo com sucesso nos Downloads!") }
                                        } else {
                                            scope.launch { snackbarHostState.showSnackbar("Erro ao gerar PDF da proposta.") }
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Scrollable Letter Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 250.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(12.dp)
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                item {
                                    Text(
                                        text,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary documents notification row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Anexos Inclusos no Pacote ZIP:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("• Planilha de Preços Globais / • Declaração de Enquadramento ME / • Declaração de Menor Trabalho", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Historic proposals list
        if (historicalProposals.isNotEmpty()) {
            item {
                Text(
                    "Histórico de Propostas Rascunhadas",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(historicalProposals) { prop ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prop.bidTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "Empresa: ${prop.companyName} | Representante: ${prop.representative}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteProposal(prop.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "CNPJ: ${prop.cnpj}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                        .clickable {
                                            clipboardManager.setText(AnnotatedString(prop.letterText))
                                            scope.launch { snackbarHostState.showSnackbar("Texto da proposta copiado!") }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                        Text("Copiar", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                        .clickable {
                                            val uri = PdfGenerator.generateProposalPdf(context, prop.bidTitle, prop.letterText)
                                            if (uri != null) {
                                                scope.launch { snackbarHostState.showSnackbar("PDF salvo nos Downloads!") }
                                            } else {
                                                scope.launch { snackbarHostState.showSnackbar("Erro ao gerar o PDF.") }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                                        Text("PDF", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- TOOLTIP / DICA DE DOCUMENTO OBRIGATÓRIO DIALOG ---
    if (activeTooltipText != null && activeTooltipTitle != null) {
        AlertDialog(
            onDismissRequest = {
                activeTooltipText = null
                activeTooltipTitle = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Ajuda",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = activeTooltipTitle!!,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = activeTooltipText!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Atenção",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Atenção: A falta deste documento na proposta ou habilitação pode causar a desclassificação imediata no portal.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        activeTooltipText = null
                        activeTooltipTitle = null
                    }
                ) {
                    Text("Entendi", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}


// --- TAB 4: CADASTRO DE FORNECEDORES ---
@Composable
fun FornecedoresScreenContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    val suppliers by viewModel.suppliers.collectAsStateWithLifecycle()
    var selectedCategoryFilter by remember { mutableStateOf("Todos") }

    var showAddDialog by remember { mutableStateOf(false) }
    var supName by remember { mutableStateOf("") }
    var supCat by remember { mutableStateOf("Malharias") }
    var supContact by remember { mutableStateOf("") }
    var supLocation by remember { mutableStateOf("") }

    val categories = remember {
        listOf("Todos", "Fábricas de tecido", "Malharias", "Estamparias", "Costureiras", "Distribuidores")
    }

    val dropdownCategories = remember {
        listOf("Fábricas de tecido", "Malharias", "Estamparias", "Costureiras", "Distribuidores")
    }

    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Cadastro de Fornecedores",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Encontre malharias, estamparias e parceiros de insumos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.size(48.dp).testTag("add_supplier_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar Parceiro", tint = Color.White)
                }
            }
        }

        // Category filter chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategoryFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { selectedCategoryFilter = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            cat,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // List Grid of Suppliers
        val filteredSuppliers = if (selectedCategoryFilter == "Todos") {
            suppliers
        } else {
            suppliers.filter { it.category.lowercase().contains(selectedCategoryFilter.lowercase()) || selectedCategoryFilter.lowercase().contains(it.category.lowercase()) }
        }

        if (filteredSuppliers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum parceiro cadastrado nesta categoria.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(filteredSuppliers) { sup ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    sup.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                sup.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = "Telefone", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                Text(sup.contact, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Place, contentDescription = "Localização", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                Text(sup.location, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteSupplier(sup.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }

    // Add supplier modal dialog
    if (showAddDialog) {
        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Cadastrar Fornecedor Parceiro", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = supName,
                        onValueChange = { supName = it },
                        label = { Text("Nome Fantasia / Empresa") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Simple category option list
                    Column {
                        Text("Selecione a Categoria", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            items(dropdownCategories) { cat ->
                                val isSelected = supCat == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.background
                                        )
                                        .clickable { supCat = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        cat,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = supContact,
                        onValueChange = { supContact = it },
                        label = { Text("Contato (Celular/Email)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = supLocation,
                        onValueChange = { supLocation = it },
                        label = { Text("Cidade - UF") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                if (supName.isNotBlank() && supContact.isNotBlank() && supLocation.isNotBlank()) {
                                    viewModel.addSupplier(supName, supCat, supContact, supLocation)
                                    showAddDialog = false
                                    supName = ""
                                    supContact = ""
                                    supLocation = ""
                                    scope.launch { snackbarHostState.showSnackbar("Fornecedor cadastrado!") }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Salvar")
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 5: ÁREA VIP & CHAT COM IA ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipScreenContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    var vipTabState by rememberSaveable { mutableStateOf(0) } // 0 = Aulas, 1 = Documentos, 2 = Chat IA Specialist, 3 = FAQ Dinâmico

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab header
        TabRow(
            selectedTabIndex = vipTabState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = vipTabState == 0,
                onClick = { vipTabState = 0 },
                text = { Text("Aulas", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.PlayCircle, contentDescription = null) }
            )
            Tab(
                selected = vipTabState == 1,
                onClick = { vipTabState = 1 },
                text = { Text("Documentos", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) }
            )
            Tab(
                selected = vipTabState == 2,
                onClick = { vipTabState = 2 },
                text = { Text("Chat com Dr. IA", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.Psychology, contentDescription = null) }
            )
            Tab(
                selected = vipTabState == 3,
                onClick = { vipTabState = 3 },
                text = { Text("FAQ Dinâmico", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.Help, contentDescription = null) }
            )
        }

        when (vipTabState) {
            0 -> VipLessonsContent()
            1 -> VipDocumentsContent(viewModel, snackbarHostState)
            2 -> VipChatAiContent(viewModel)
            3 -> VipFaqContent(viewModel)
        }
    }
}

@Composable
fun VipLessonsContent() {
    val lessons = remember {
        listOf(
            "Aula 1: Introdução ao Mercado de Compras Governamentais" to "Aprenda como a nova Lei 14.133/21 revolucionou as oportunidades para pequenas empresas no Brasil.",
            "Aula 2: Dominando a Dispensa Eletrônica Passo a Passo" to "Como dar lances rápidos de até 60 mil reais em compras diretas sem licitação presencial.",
            "Aula 3: Documentação Exigida: Como Nunca ser Desclassificado" to "Balanço patrimonial, certidões federais e atestados. Organize sua pasta de habilitação.",
            "Aula 4: Formação de Preço de Lances Competitivos" to "Como calcular lucro, impostos (Simples Nacional) e precificar para vencer sem perder dinheiro."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Curso Completo de Licitações (VIP)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(lessons) { (title, desc) ->
            var isPlaying by remember { mutableStateOf(false) }
            var videoProgress by remember { mutableStateOf(0.0f) }
            val scope = rememberCoroutineScope()

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                isPlaying = !isPlaying
                                if (isPlaying) {
                                    scope.launch {
                                        while (videoProgress < 1.0f && isPlaying) {
                                            delay(500)
                                            videoProgress += 0.05f
                                        }
                                        if (videoProgress >= 1.0f) {
                                            isPlaying = false
                                            videoProgress = 1.0f
                                        }
                                    }
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (isPlaying) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (isPlaying || videoProgress > 0f) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { videoProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.background
                            )
                            Text(
                                "${(videoProgress * 100).toInt()}% assistido",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VipDocumentsContent(viewModel: LicitaViewModel, snackbarHostState: SnackbarHostState) {
    val portfolioDocs by viewModel.portfolioDocuments.collectAsStateWithLifecycle()
    val possessedDocs by viewModel.possessedDocuments.collectAsStateWithLifecycle()

    var docTabState by rememberSaveable { mutableStateOf(0) } // 0 = Pasta de Habilitação, 1 = Modelos Prontos
    var newDocName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val docs = remember {
        listOf(
            "Modelo de Recurso Administrativo por Inabilitação Injusta",
            "Declaração de Enquadramento ME / EPP (LC 123/06)",
            "Modelo de Atestado de Capacidade Técnica para Fornecimento",
            "Planilha Padrão de Preços Unitários e Composições de BDI"
        )
    }

    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isChecklist = docTabState == 0
            Button(
                onClick = { docTabState = 0 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isChecklist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isChecklist) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f).testTag("tab_doc_checklist")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pasta de Habilitação", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            val isTemplates = docTabState == 1
            Button(
                onClick = { docTabState = 1 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTemplates) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isTemplates) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f).testTag("tab_doc_templates")
            ) {
                Icon(Icons.Default.FileCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Modelos Úteis", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (docTabState == 0) {
            // Checklist view
            // 1. Preparation banner
            val totalDocs = portfolioDocs.size
            val readyDocs = portfolioDocs.count { possessedDocs.contains(it) }
            val pct = if (totalDocs > 0) (readyDocs.toFloat() / totalDocs.toFloat()) else 0f

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Prontidão para Licitar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        "Mantenha seus documentos em dia. A IA valida essa pasta automaticamente ao analisar editais recomendados.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "$readyDocs de $totalDocs documentos prontos",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            String.format("%.0f%%", pct * 100f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    LinearProgressIndicator(
                        progress = pct,
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // List of portfolio documents
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Add a new custom document field
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newDocName,
                                onValueChange = { newDocName = it },
                                placeholder = { Text("Adicionar documento customizado (ex: Alvará)", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("custom_doc_input"),
                                textStyle = TextStyle(fontSize = 12.sp),
                                maxLines = 1,
                                singleLine = true
                            )
                            IconButton(
                                onClick = {
                                    if (newDocName.isNotBlank()) {
                                        viewModel.addCustomPortfolioDocument(newDocName.trim())
                                        newDocName = ""
                                        scope.launch { snackbarHostState.showSnackbar("Documento adicionado à pasta!") }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .testTag("add_custom_doc_btn")
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Adicionar",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Document items
                items(portfolioDocs) { docName ->
                    val isChecked = possessedDocs.contains(docName)
                    val explanation = when {
                        docName.contains("Federal") -> "Comprova a regularidade de impostos com a União e INSS."
                        docName.contains("FGTS") -> "Obrigatório para atestar situação regular junto ao FGTS."
                        docName.contains("Trabalhistas") -> "Declara inexistência de débitos na Justiça do Trabalho."
                        docName.contains("Estaduais") -> "Regularidade de tributos estaduais (como ICMS)."
                        docName.contains("Municipais") -> "Regularidade de impostos municipais (como ISS)."
                        docName.contains("Balanço") -> "Balanço patrimonial homologado para habilitação financeira."
                        docName.contains("Contrato Social") -> "Contrato de constituição da empresa com devidas alterações."
                        docName.contains("Atestado") -> "Atestado emitido por cliente comprovando capacidade técnica."
                        docName.contains("Infantil") -> "Declaração exigida pela Constituição Federal, Art. 7º, XXXIII."
                        else -> "Documento customizado adicionado pelo usuário."
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChecked) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isChecked) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.toggleDocumentPossession(docName)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { viewModel.toggleDocumentPossession(docName) },
                                    modifier = Modifier.testTag("doc_checkbox_${docName.lowercase().replace(" ", "_")}")
                                )
                                Column {
                                    Text(
                                        text = docName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = explanation,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 14.sp
                                    )
                                }
                            }

                            // Trash icon to remove document
                            IconButton(
                                onClick = {
                                    viewModel.removePortfolioDocument(docName)
                                    scope.launch { snackbarHostState.showSnackbar("Documento removido da pasta.") }
                                },
                                modifier = Modifier.size(24.dp).testTag("delete_doc_${docName.lowercase().replace(" ", "_")}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Excluir documento",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Modelos prontos view
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "Modelos Prontos de Editais e Recursos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(docs) { doc ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(Icons.Default.FileCopy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(doc, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString("[CONTEÚDO MODELO INTEGRAL DO DOCUMENTO: $doc]"))
                                    scope.launch { snackbarHostState.showSnackbar("Modelo copiado com sucesso!") }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Copiar", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VipChatAiContent(viewModel: LicitaViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    var chatInputText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat history
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                reverseLayout = false
            ) {
                items(messages) { msg ->
                    ChatBubble(message = msg)
                }

                if (isLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            Text("Dr. Licita está escrevendo...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Input row
        Card(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInputText,
                    onValueChange = { chatInputText = it },
                    placeholder = { Text("Pergunte ao Dr. Licita IA...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vip_chat_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable {
                            if (chatInputText.isNotBlank()) {
                                viewModel.sendChatMessage(chatInputText)
                                chatInputText = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: LicitaViewModel.ChatMessage) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isUser) 12.dp else 0.dp,
                        bottomEnd = if (isUser) 0.dp else 12.dp
                    )
                )
                .background(
                    if (isUser) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface
                )
                .padding(12.dp)
        ) {
            Text(
                message.text,
                fontSize = 13.sp,
                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


fun isRequiredDocumentPossessed(requiredDocName: String, possessedDocs: Set<String>): Boolean {
    val reqNormalized = requiredDocName.lowercase()
    
    // We map common document keywords to their corresponding default/portfolio names
    return possessedDocs.any { possessed ->
        val posNormalized = possessed.lowercase()
        
        // 1. Exact or partial match of names
        if (reqNormalized.contains(posNormalized) || posNormalized.contains(reqNormalized)) {
            return@any true
        }
        
        // 2. Keyword/semantic mappings
        val keywords = when {
            posNormalized.contains("federal") || posNormalized.contains("rfb") || posNormalized.contains("pgfn") -> 
                listOf("federal", "receita federal", "tributos federais", "união", "conjunta")
            posNormalized.contains("fgts") || posNormalized.contains("crf") -> 
                listOf("fgts", "crf", "regularidade do fgts", "fundo de garantia")
            posNormalized.contains("trabalhista") || posNormalized.contains("cndt") -> 
                listOf("trabalhistas", "cndt", "trabalhista", "tst")
            posNormalized.contains("estadual") || posNormalized.contains("icms") -> 
                listOf("estadual", "estaduais", "icms", "fazenda estadual", "secretaria de fazenda")
            posNormalized.contains("municipal") || posNormalized.contains("iss") -> 
                listOf("municipal", "municipais", "iss", "fazenda municipal", "prefeitura")
            posNormalized.contains("balanço") || posNormalized.contains("patrimonial") -> 
                listOf("balanço", "patrimonial", "demonstrações contábeis", "financeiro")
            posNormalized.contains("contrato social") || posNormalized.contains("estatuto") || posNormalized.contains("constitutivo") -> 
                listOf("contrato social", "estatuto", "ato constitutivo", "registro comercial")
            posNormalized.contains("atestado") || posNormalized.contains("capacidade técnica") -> 
                listOf("atestado", "capacidade técnica", "qualificação técnica", "atestados")
            posNormalized.contains("infantil") || posNormalized.contains("trabalho infantil") || posNormalized.contains("menor") -> 
                listOf("infantil", "trabalho infantil", "menor", "artigo 7", "constituição")
            else -> emptyList()
        }
        
        keywords.any { keyword -> reqNormalized.contains(keyword) }
    }
}


// --- DETAIL SHEET: ASSISTENTE DE IA (OPPORTUNITY DETAIL DIALOG) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityDetailDialog(
    opp: BidOpportunityEntity,
    viewModel: LicitaViewModel,
    onDismiss: () -> Unit
) {
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val analysisState by viewModel.activeAnalysis.collectAsStateWithLifecycle()
    val analysis = analysisState
    val portfolioDocs by viewModel.portfolioDocuments.collectAsStateWithLifecycle()
    val possessedDocs by viewModel.possessedDocuments.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showProfitCalculator by remember { mutableStateOf(false) }
    val dialogSnackbarHostState = remember { SnackbarHostState() }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(vertical = 12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                opp.portal.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                opp.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable container
                Box(modifier = Modifier.weight(1f)) {
                    if (isAnalyzing) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                "Analisando edital com IA...",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Calculando lucros e mapeando exigências",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (analysis != null) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 1. Recomendação (Vale a pena?)
                            item {
                                AnalysisBlock(
                                    title = "Vale a pena participar?",
                                    icon = Icons.Default.Recommend,
                                    iconColor = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(analysis.shouldParticipate, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            // 2. Lucro Estimado e Preço Sugerido
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AnalysisBlock(
                                        title = "Lucro Estimado",
                                        icon = Icons.Default.MonetizationOn,
                                        iconColor = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            analysis.estimatedProfit,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    AnalysisBlock(
                                        title = "Lance Sugerido",
                                        icon = Icons.Default.Gavel,
                                        iconColor = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            analysis.suggestedPrice,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }

                            // 2b. Calculadora de Custos e Lucro Dedicada
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showProfitCalculator = true }
                                        .testTag("detail_quick_calc_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Calculate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Calculadora de Lucro Personalizada",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                "Simule seus custos reais (produto, frete e impostos) para verificar a viabilidade.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // 3. Documentação Exigida com Validação Automática Inteligente
                            item {
                                val possessedDocsSet = possessedDocs
                                val totalRequired = analysis.requiredDocuments.size
                                val possessedCount = analysis.requiredDocuments.count { isRequiredDocumentPossessed(it, possessedDocsSet) }
                                
                                AnalysisBlock(
                                    title = "Validação de Documentos ($possessedCount/$totalRequired)",
                                    icon = Icons.Default.CheckCircle,
                                    iconColor = if (possessedCount == totalRequired) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        // Summary checklist bar
                                        if (totalRequired > 0) {
                                            val progressPct = possessedCount.toFloat() / totalRequired.toFloat()
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    if (possessedCount == totalRequired) "🎉 Documentação 100% pronta!" else "Atenção: Existem pendências de habilitação",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (possessedCount == totalRequired) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = progressPct,
                                                color = if (possessedCount == totalRequired) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(CircleShape)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }

                                        analysis.requiredDocuments.forEach { doc ->
                                            val isPossessed = isRequiredDocumentPossessed(doc, possessedDocsSet)
                                            
                                            // Find closest matching portfolio document to toggle
                                            val matchingPortfolioDoc = portfolioDocs.firstOrNull { portfolioDocName ->
                                                val posNormalized = portfolioDocName.lowercase()
                                                val reqNormalized = doc.lowercase()
                                                if (reqNormalized.contains(posNormalized) || posNormalized.contains(reqNormalized)) true
                                                else {
                                                    val keywords = when {
                                                        posNormalized.contains("federal") || posNormalized.contains("rfb") || posNormalized.contains("pgfn") -> listOf("federal", "receita federal", "tributos federais", "união", "conjunta")
                                                        posNormalized.contains("fgts") || posNormalized.contains("crf") -> listOf("fgts", "crf", "regularidade do fgts", "fundo de garantia")
                                                        posNormalized.contains("trabalhista") || posNormalized.contains("cndt") -> listOf("trabalhistas", "cndt", "trabalhista", "tst")
                                                        posNormalized.contains("estadual") || posNormalized.contains("icms") -> listOf("estadual", "estaduais", "icms", "fazenda estadual", "secretaria de fazenda")
                                                        posNormalized.contains("municipal") || posNormalized.contains("iss") -> listOf("municipal", "municipais", "iss", "fazenda municipal", "prefeitura")
                                                        posNormalized.contains("balanço") || posNormalized.contains("patrimonial") -> listOf("balanço", "patrimonial", "demonstrações contábeis", "financeiro")
                                                        posNormalized.contains("contrato social") || posNormalized.contains("estatuto") || posNormalized.contains("constitutivo") -> listOf("contrato social", "estatuto", "ato constitutivo", "registro comercial")
                                                        posNormalized.contains("atestado") || posNormalized.contains("capacidade técnica") -> listOf("atestado", "capacidade técnica", "qualificação técnica", "atestados")
                                                        posNormalized.contains("infantil") || posNormalized.contains("trabalho infantil") || posNormalized.contains("menor") -> listOf("infantil", "trabalho infantil", "menor", "artigo 7", "constituição")
                                                        else -> emptyList()
                                                    }
                                                    keywords.any { keyword -> reqNormalized.contains(keyword) }
                                                }
                                            }

                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isPossessed) Color(0xFFE8F5E9).copy(alpha = 0.5f) else Color(0xFFFFEBEE).copy(alpha = 0.5f)
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (isPossessed) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        matchingPortfolioDoc?.let {
                                                            viewModel.toggleDocumentPossession(it)
                                                        } ?: run {
                                                            viewModel.addCustomPortfolioDocument(doc)
                                                            viewModel.toggleDocumentPossession(doc)
                                                        }
                                                    }
                                                    .testTag("analysis_doc_card_${doc.lowercase().replace(" ", "_")}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isPossessed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                                            contentDescription = if (isPossessed) "Disponível" else "Faltando",
                                                            tint = if (isPossessed) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Column {
                                                            Text(
                                                                text = doc,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isPossessed) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                                            )
                                                            if (matchingPortfolioDoc != null) {
                                                                Text(
                                                                    text = "Mapeado para: ${matchingPortfolioDoc}",
                                                                    fontSize = 10.sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = "Clique para adicionar e marcar como pronto",
                                                                    fontSize = 10.sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                        }
                                                    }
                                                    
                                                    Checkbox(
                                                        checked = isPossessed,
                                                        onCheckedChange = {
                                                            matchingPortfolioDoc?.let {
                                                                viewModel.toggleDocumentPossession(it)
                                                            } ?: run {
                                                                viewModel.addCustomPortfolioDocument(doc)
                                                                viewModel.toggleDocumentPossession(doc)
                                                            }
                                                        },
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Estratégia de Preço e Dicas de Ouro
                            item {
                                AnalysisBlock(
                                    title = "Dicas de Ouro para Vencer",
                                    icon = Icons.Default.Lightbulb,
                                    iconColor = MaterialTheme.colorScheme.tertiary
                                ) {
                                    Text(analysis.winningTips, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    } else {
                        // Error fallback
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Houve um erro ao carregar a análise da IA.", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer CTA
                Button(
                    onClick = {
                        // Go directly to the proposal and calculation tab!
                        viewModel.selectTab(2)
                        viewModel.selectOpportunity(null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = Color.White)
                        Text("IR PARA CALCULADORA E RASCUNHAR PROPOSTA", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            SnackbarHost(
                hostState = dialogSnackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

    if (showProfitCalculator) {
        ProfitCalculatorDialog(
            opp = opp,
            viewModel = viewModel,
            snackbarHostState = dialogSnackbarHostState,
            onDismiss = { showProfitCalculator = false }
        )
    }
}

@Composable
fun AnalysisBlock(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

// --- GLOSSARY & TOOLTIP SYSTEM ---
object BiddingGlossary {
    data class GlossaryTerm(
        val title: String,
        val subtitle: String,
        val description: String,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val tag: String
    )

    private val terms = mapOf(
        "abertas_hoje" to GlossaryTerm(
            title = "Abertas Hoje",
            subtitle = "Sessões e editais publicados na data atual",
            description = "Refere-se aos editais e oportunidades de licitação que foram disponibilizados ou iniciaram sua fase de propostas no dia de hoje. É o momento ideal para analisar o edital, verificar requisitos e preparar a documentação.",
            icon = Icons.Default.TrendingUp,
            tag = "Fase Inicial"
        ),
        "valor_disponivel" to GlossaryTerm(
            title = "Valor Disponível",
            subtitle = "Orçamento total estimado para contratação",
            description = "É a soma de todos os valores máximos estimados (orçados) pelos órgãos públicos nas licitações ativas exibidas. Esse valor é a referência de quanto o governo planeja gastar com esses serviços/bens.",
            icon = Icons.Default.MonetizationOn,
            tag = "Aspecto Financeiro"
        ),
        "encerram_breve" to GlossaryTerm(
            title = "Encerram < 24h",
            subtitle = "Fase de propostas prestes a fechar",
            description = "Licitações que estão no limite do prazo regulamentar para recebimento de propostas ou disputa em menos de 24 horas. Exigem agilidade do licitante para preenchimento dos custos e envio da documentação de habilitação.",
            icon = Icons.Default.HourglassBottom,
            tag = "Urgente"
        ),
        "baixa_concorrencia" to GlossaryTerm(
            title = "Baixa Concorrência (Alvo Fácil)",
            subtitle = "Editais com alta probabilidade de vitória",
            description = "Identificado pelo algoritmo inteligente da IA. São editais com baixa atratividade para grandes concorrentes (por localidade, valor ou exigências específicas), resultando em menor disputa e maiores chances de vitória.",
            icon = Icons.Default.CheckCircle,
            tag = "Inteligência IA"
        ),
        "valor_estimado" to GlossaryTerm(
            title = "Valor Estimado do Edital",
            subtitle = "Preço máximo que a administração pública aceita pagar",
            description = "O valor estimado (ou preço de referência) é o teto orçamentário definido pelo órgão público após pesquisa de mercado prévia. Propostas acima deste valor costumam ser desclassificadas.",
            icon = Icons.Default.Paid,
            tag = "Regra de Edital"
        ),
        "portal_compras" to GlossaryTerm(
            title = "Portal de Compras",
            subtitle = "Plataforma homologada de disputa eletrônica",
            description = "Plataforma virtual oficial onde ocorre a sessão pública de lances eletrônicos (ex: Compras.gov.br, Licitações-e, Portal de Compras Públicas). Cada portal possui regras próprias e exige cadastro prévio.",
            icon = Icons.Default.Computer,
            tag = "Operacional"
        ),
        "orgao_publico" to GlossaryTerm(
            title = "Órgão Público",
            subtitle = "A entidade contratante (Comprador)",
            description = "A instituição da administração pública direta ou indireta (Ministérios, Secretarias, Autarquias, Prefeituras) responsável pela abertura do edital, condução do processo, recebimento dos itens e pagamento pelo contrato.",
            icon = Icons.Default.Business,
            tag = "Participantes"
        ),
        "nicho_mercado" to GlossaryTerm(
            title = "Nicho Cadastrado",
            subtitle = "Áreas de atuação comercial da sua empresa",
            description = "Categorias específicas de produtos ou serviços que sua empresa vende (ex: Marmitex, TI, Limpeza). A IA utiliza esses nichos para filtrar automaticamente apenas os editais que sua empresa pode disputar e vencer.",
            icon = Icons.Default.Category,
            tag = "Filtro Personalizado"
        ),
        "historico_vencedores" to GlossaryTerm(
            title = "Histórico de Vencedores",
            subtitle = "Inteligência competitiva de mercado",
            description = "Compilado de resultados de licitações anteriores no mesmo segmento. Ajuda a identificar os preços praticados pelos principais concorrentes, margem de lucro usual e o comportamento de lances da concorrência.",
            icon = Icons.Default.History,
            tag = "Estatística"
        )
    )

    fun getTerm(key: String): GlossaryTerm? = terms[key]
}

@Composable
fun BiddingGlossaryDialog(
    termKey: String,
    onDismiss: () -> Unit
) {
    val term = remember(termKey) { BiddingGlossary.getTerm(termKey) } ?: return

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("glossary_dialog_${termKey}")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Header row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = term.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = term.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = term.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = term.tag.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description
                Text(
                    text = term.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // CTA Button
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("glossary_close_button")
                ) {
                    Text(
                        "Entendido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// --- INTERACTIVE PROFIT CALCULATOR COMPONENT ---
@Composable
fun InteractiveProfitCalculator(
    viewModel: LicitaViewModel,
    modifier: Modifier = Modifier,
    initialBidTitle: String = "",
    initialEditalValue: Double? = null,
    snackbarHostState: SnackbarHostState? = null,
    onClose: (() -> Unit)? = null
) {
    var bidTitle by remember { mutableStateOf(initialBidTitle) }
    var productCostStr by remember { mutableStateOf("") }
    var taxesPercentStr by remember { mutableStateOf("6.0") } // default starting Simples Nacional tax
    var shippingCostStr by remember { mutableStateOf("") }
    var profitMarginPercentStr by remember { mutableStateOf("15.0") } // default moderate profit margin

    val productCost = productCostStr.toDoubleOrNull() ?: 0.0
    val taxesPercent = taxesPercentStr.toDoubleOrNull() ?: 0.0
    val shippingCost = shippingCostStr.toDoubleOrNull() ?: 0.0
    val profitMarginPercent = profitMarginPercentStr.toDoubleOrNull() ?: 0.0

    // Pricing formula: Suggested = (Product Cost + Shipping) / (1 - (Taxes% + Margin%)/100)
    val totalDirectCost = productCost + shippingCost
    val sumRates = taxesPercent + profitMarginPercent
    val denominator = 1.0 - (sumRates / 100.0)

    val suggestedPrice = if (denominator > 0.05) {
        totalDirectCost / denominator
    } else {
        totalDirectCost * (1.0 + sumRates / 100.0)
    }

    val estimatedProfit = if (suggestedPrice > 0) {
        suggestedPrice * (profitMarginPercent / 100.0)
    } else 0.0

    val scope = rememberCoroutineScope()
    val savedCalcs by viewModel.calculations.collectAsStateWithLifecycle()
    var activeExplanationField by remember { mutableStateOf<String?>(null) }

    val explanations = mapOf(
        "custo" to Pair(
            "Custo do Produto (Custo de Aquisição)",
            "Preço bruto pago ao fabricante ou distribuidor pelo produto ou matéria-prima que você irá entregar. Esse é o custo direto básico da sua proposta."
        ),
        "frete" to Pair(
            "Frete / Logística (Despesas de Entrega)",
            "Custo estimado para transporte, embalagem e logística de entrega dos bens ou deslocamento para prestação do serviço até o local exigido no edital."
        ),
        "impostos" to Pair(
            "Alíquota de Impostos (%)",
            "A alíquota de tributos incidentes sobre a venda. Para empresas do Simples Nacional, use a alíquota correspondente ao seu anexo tributário."
        ),
        "margem" to Pair(
            "Margem de Lucro Desejada (%)",
            "O percentual de lucro líquido líquido real que sua empresa deseja embolsar livremente sobre o valor total do contrato, após pagar todos os custos e tributos."
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Title block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Simulador de Preço de Lance Ideal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Calcule margens saudáveis para evitar prejuízos e vencer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onClose != null) {
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar")
                }
            }
        }

        // Animated / Conditional active help banner
        activeExplanationField?.let { fieldKey ->
            explanations[fieldKey]?.let { (title, desc) ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(
                                onClick = { activeExplanationField = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Fechar ajuda",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Input Fields Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = bidTitle,
                    onValueChange = { bidTitle = it },
                    label = { Text("Nome da Licitação / Item") },
                    placeholder = { Text("Ex: Compra de Computadores Core i5") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_interactive_title"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                // Cost and Shipping Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = productCostStr,
                        onValueChange = { productCostStr = it },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Custo Item (R$)")
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Ajuda Custo",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { activeExplanationField = "custo" },
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_interactive_cost"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = shippingCostStr,
                        onValueChange = { shippingCostStr = it },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Frete/Log. (R$)")
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Ajuda Frete",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { activeExplanationField = "frete" },
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_interactive_shipping"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Taxes and Margin Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = taxesPercentStr,
                        onValueChange = { taxesPercentStr = it },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Impostos (%)")
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Ajuda Impostos",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { activeExplanationField = "impostos" },
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_interactive_taxes"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = profitMarginPercentStr,
                        onValueChange = { profitMarginPercentStr = it },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Margem (%)")
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Ajuda Margem",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { activeExplanationField = "margem" },
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_interactive_margin"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Quick presets for profit margin
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Margem rápida:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(10, 15, 20, 30).forEach { p ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (profitMarginPercentStr == p.toString() + ".0" || profitMarginPercentStr == p.toString())
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else Color.Transparent
                                )
                                .border(
                                    1.dp,
                                    if (profitMarginPercentStr == p.toString() + ".0" || profitMarginPercentStr == p.toString())
                                        MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { profitMarginPercentStr = p.toString() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("$p%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Live calculation results card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Detalhamento de Preço Ideal", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Custos Diretos (Item + Logística):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("R$ " + String.format("%,.2f", totalDirectCost), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Reserva Tributária ($taxesPercent%):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("R$ " + String.format("%,.2f", suggestedPrice * (taxesPercent / 100.0)), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Lucro Líquido Real ($profitMarginPercent%):", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Text("R$ " + String.format("%,.2f", estimatedProfit), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("LANCE RECOMENDADO:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "R$ " + String.format("%,.2f", suggestedPrice),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                // If comparing with reference edital value
                if (initialEditalValue != null && initialEditalValue > 0) {
                    val diffPercent = ((initialEditalValue - suggestedPrice) / initialEditalValue) * 100.0
                    val isViable = suggestedPrice <= initialEditalValue
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isViable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isViable) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isViable) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isViable) "Margem Competitiva Viável" else "Atenção: Excede Edital!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isViable) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                Text(
                                    text = if (isViable) {
                                        "Seu preço está R$ ${String.format("%,.2f", initialEditalValue - suggestedPrice)} (${String.format("%.1f", diffPercent)}%) abaixo do limite do edital."
                                    } else {
                                        "Excede o limite máximo (R$ ${String.format("%,.2f", initialEditalValue)}) em R$ ${String.format("%,.2f", suggestedPrice - initialEditalValue)}."
                                    },
                                    fontSize = 10.sp,
                                    color = if (isViable) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (bidTitle.isBlank()) {
                            scope.launch {
                                snackbarHostState?.showSnackbar("Por favor, digite o nome do item/licitação.")
                            }
                            return@Button
                        }
                        viewModel.saveCalculation(
                            bidTitle = bidTitle,
                            productCost = productCost,
                            taxesPercent = taxesPercent,
                            shippingCost = shippingCost,
                            profitMarginPercent = profitMarginPercent,
                            suggestedPrice = suggestedPrice
                        )
                        scope.launch {
                            snackbarHostState?.showSnackbar("Cálculo de lucro salvo com sucesso!")
                        }
                        if (onClose != null) {
                            onClose()
                        } else {
                            bidTitle = ""
                            productCostStr = ""
                            taxesPercentStr = "6.0"
                            shippingCostStr = ""
                            profitMarginPercentStr = "15.0"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_interactive_calc_btn"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Salvar", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("SALVAR ESTA SIMULAÇÃO", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// --- PROFIT CALCULATOR DIALOG WRAPPER ---
@Composable
fun ProfitCalculatorDialog(
    opp: BidOpportunityEntity,
    viewModel: LicitaViewModel,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .heightIn(max = 640.dp)
                .testTag("profit_calculator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                InteractiveProfitCalculator(
                    viewModel = viewModel,
                    initialBidTitle = opp.title,
                    initialEditalValue = opp.value,
                    snackbarHostState = snackbarHostState,
                    onClose = onDismiss
                )
            }
        }
    }
}

@Composable
fun NicheHistoryFilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun InteractiveWinnersHistorySection(
    viewModel: LicitaViewModel,
    snackbarHostState: SnackbarHostState? = null,
    modifier: Modifier = Modifier,
    onHelpClick: () -> Unit
) {
    val niches by viewModel.niches.collectAsStateWithLifecycle()
    val selectedNiche by viewModel.selectedNicheForHistory.collectAsStateWithLifecycle()
    val historicBids by viewModel.filteredHistoricBids.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header block
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = "Histórico",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "Histórico de Vencedores (por Nicho)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                
                val context = LocalContext.current
                val clipboardManager = LocalClipboardManager.current
                val scope = rememberCoroutineScope()
                
                IconButton(
                    onClick = {
                        val csvData = viewModel.getHistoricBidsCsv()
                        if (csvData.trim().lines().size <= 1) {
                            scope.launch {
                                snackbarHostState?.showSnackbar("Não há dados de histórico para exportar.")
                            }
                        } else {
                            try {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, csvData)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Exportar Histórico de Vencedores CSV")
                                context.startActivity(shareIntent)
                            } catch (e: Exception) {
                                clipboardManager.setText(AnnotatedString(csvData))
                                scope.launch {
                                    snackbarHostState?.showSnackbar("Copiado para a área de transferência!")
                                }
                            }
                        }
                    },
                    modifier = Modifier.size(24.dp).testTag("export_historic_bids_csv_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Exportar Histórico CSV",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(24.dp).testTag("add_historic_bid_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar Histórico",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = "Ver explicação sobre Histórico de Vencedores",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onHelpClick() }
                        .testTag("help_icon_historico_vencedores")
                )
            }
            Text(
                "Consulte dados reais de empresas vencedoras e valores homologados de licitações anteriores.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Niche Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    val isSelected = selectedNiche == "Todos"
                    NicheHistoryFilterChip(
                        text = "Todos",
                        isSelected = isSelected,
                        onClick = { viewModel.selectNicheForHistory("Todos") },
                        modifier = Modifier.testTag("niche_chip_todos")
                    )
                }
                items(niches) { niche ->
                    val isSelected = selectedNiche.equals(niche.name, ignoreCase = true)
                    NicheHistoryFilterChip(
                        text = niche.name,
                        isSelected = isSelected,
                        onClick = { viewModel.selectNicheForHistory(niche.name) },
                        modifier = Modifier.testTag("niche_chip_${niche.name.lowercase()}")
                    )
                }
            }

            // Historical List
            if (historicBids.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Nenhum histórico cadastrado para o nicho \"$selectedNiche\".",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    historicBids.forEachIndexed { index, bid ->
                        if (index > 0) {
                            Divider(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("historic_item_${bid.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${bid.niche.uppercase()} • ${bid.organ} (${bid.portal})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = bid.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "Vencedor",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${bid.winningCompany} (CNPJ: ${bid.cnpjWinner})",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Homologado em ${bid.dateWon}",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 8.dp)) {
                                Text(
                                    text = "R$ " + String.format("%,.2f", bid.winningValue),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                IconButton(
                                    onClick = { viewModel.deleteHistoricBid(bid.id) },
                                    modifier = Modifier.size(20.dp).padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Excluir histórico",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddHistoricBidDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun AddHistoricBidDialog(
    viewModel: LicitaViewModel,
    onDismiss: () -> Unit
) {
    val niches by viewModel.niches.collectAsStateWithLifecycle()
    
    var title by remember { mutableStateOf("") }
    var organ by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf(niches.firstOrNull()?.name ?: "Camisetas") }
    var winningCompany by remember { mutableStateOf("") }
    var cnpjWinner by remember { mutableStateOf("") }
    var winningValueStr by remember { mutableStateOf("") }
    var dateWon by remember { mutableStateOf("23/06/2026") }
    var portal by remember { mutableStateOf("Compras.gov.br") }
    
    var showNicheSelection by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Adicionar ao Histórico",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Objeto/Título") },
                    placeholder = { Text("Ex: Compra de 1200 Camisetas") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = organ,
                    onValueChange = { organ = it },
                    label = { Text("Órgão Público") },
                    placeholder = { Text("Ex: Prefeitura de São Paulo") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_organ"),
                    singleLine = true
                )

                // Custom niche selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .clickable { showNicheSelection = true }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Nicho de Mercado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(niche, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Selecionar Nicho")
                    }
                }

                OutlinedTextField(
                    value = winningCompany,
                    onValueChange = { winningCompany = it },
                    label = { Text("Empresa Vencedora") },
                    placeholder = { Text("Ex: T-Shirt Brasil Eireli") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_winner"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = cnpjWinner,
                    onValueChange = { cnpjWinner = it },
                    label = { Text("CNPJ da Vencedora") },
                    placeholder = { Text("Ex: 12.345.678/0001-99") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_cnpj"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = winningValueStr,
                    onValueChange = { winningValueStr = it },
                    label = { Text("Valor Arrematado (R$)") },
                    placeholder = { Text("Ex: 16500.00") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_value"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dateWon,
                    onValueChange = { dateWon = it },
                    label = { Text("Data da Homologação") },
                    placeholder = { Text("Ex: 15/05/2026") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_date"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = portal,
                    onValueChange = { portal = it },
                    label = { Text("Portal de Licitações") },
                    placeholder = { Text("Ex: Compras.gov.br") },
                    modifier = Modifier.fillMaxWidth().testTag("add_historic_portal"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valueParsed = winningValueStr.replace(",", ".").toDoubleOrNull()
                    if (title.isBlank() || organ.isBlank() || winningCompany.isBlank() || valueParsed == null || valueParsed <= 0) {
                        errorMessage = "Por favor, preencha todos os campos obrigatórios corretamente (Título, Órgão, Vencedor e Valor válido)."
                    } else {
                        viewModel.insertHistoricBid(
                            title = title.trim(),
                            organ = organ.trim(),
                            niche = niche,
                            winningCompany = winningCompany.trim(),
                            cnpjWinner = if (cnpjWinner.isBlank()) "00.000.000/0001-00" else cnpjWinner.trim(),
                            winningValue = valueParsed,
                            dateWon = dateWon.trim(),
                            portal = portal.trim()
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("submit_historic_bid_btn")
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_historic_bid_btn")
            ) {
                Text("Cancelar")
            }
        }
    )

    if (showNicheSelection) {
        Dialog(onDismissRequest = { showNicheSelection = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Selecione o Nicho",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Divider()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        items(niches) { n ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        niche = n.name
                                        showNicheSelection = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(n.name, style = MaterialTheme.typography.bodyMedium)
                                if (niche == n.name) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selecionado",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VipFaqContent(viewModel: LicitaViewModel) {
    val openAiApiKey by viewModel.openAiApiKey.collectAsStateWithLifecycle()
    val faqQuery by viewModel.faqQuery.collectAsStateWithLifecycle()
    val faqAnswer by viewModel.faqAnswer.collectAsStateWithLifecycle()
    val faqLoading by viewModel.faqLoading.collectAsStateWithLifecycle()

    var editingApiKey by remember(openAiApiKey) { mutableStateOf(openAiApiKey) }
    var showSettings by remember { mutableStateOf(false) }
    var customQuestion by remember { mutableStateOf("") }
    
    var expandedPredefinedIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // FAQ Banner
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Base Jurídica & FAQ Inteligente",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Tire dúvidas dinâmicas com IA ou consulte nossa base jurídica local.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showSettings = !showSettings },
                            modifier = Modifier.testTag("faq_settings_btn")
                        ) {
                            Icon(
                                imageVector = if (showSettings) Icons.Default.Close else Icons.Default.Settings,
                                contentDescription = "Configurar API Key",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (showSettings) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Configurar Chave OpenAI API",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editingApiKey,
                            onValueChange = { editingApiKey = it },
                            label = { Text("Chave da API OpenAI (sk-...)") },
                            placeholder = { Text("Cole sua chave privada da OpenAI") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("openai_key_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.updateOpenAiApiKey(editingApiKey)
                                showSettings = false
                            },
                            modifier = Modifier.fillMaxWidth().testTag("save_openai_key_btn")
                        ) {
                            Text("Salvar Chave", fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Nota: Se não configurado, o app usa automaticamente o Gemini nativo do AI Studio ou o motor local.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Predefined FAQ Section
        item {
            Text(
                "Dúvidas Jurídicas Frequentes",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        itemsIndexed(OpenAiService.predefinedFAQ) { index, item ->
            val isExpanded = expandedPredefinedIndex == index
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandedPredefinedIndex = if (isExpanded) null else index
                    }
                    .testTag("predefined_faq_item_$index")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.question,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = if (isExpanded) "Recolher" else "Expandir",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = item.answer,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    customQuestion = ""
                                    viewModel.askFaqQuestion(item.question)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("explain_faq_ia_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aprofundar com IA", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Custom Query Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Faça uma Pergunta Customizada",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Nossa inteligência jurídica responderá com base na Nova Lei de Licitações (14.133/21).",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = customQuestion,
                        onValueChange = { customQuestion = it },
                        placeholder = { Text("Ex: Como posso recorrer de uma multa de atraso na entrega?", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("faq_custom_input"),
                        textStyle = TextStyle(fontSize = 13.sp),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (customQuestion.isNotBlank()) {
                                viewModel.askFaqQuestion(customQuestion)
                            }
                        },
                        enabled = !faqLoading && customQuestion.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("ask_faq_custom_btn")
                    ) {
                        if (faqLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Consultando IA Jurídica...", fontSize = 13.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Perguntar à Inteligência Artificial", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // AI Answer Display Block
        if (faqLoading || faqAnswer != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().testTag("faq_ai_response_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                "Resposta do Dr. Licita IA Pro",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (faqAnswer != null) {
                                IconButton(
                                    onClick = { viewModel.clearFaqAnswer() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fechar resposta",
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        if (faqLoading) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "Consultando acórdãos do TCU, doutrinas e a Lei 14.133...",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            faqAnswer?.let { answer ->
                                Text(
                                    text = "Dúvida: \"$faqQuery\"",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                                    fontStyle = FontStyle.Italic,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Text(
                                    text = answer,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


