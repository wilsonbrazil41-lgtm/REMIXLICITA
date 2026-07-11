package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "niches")
data class NicheEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "bidding_opportunities")
data class BidOpportunityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val organ: String,
    val niche: String,
    val value: Double,
    val dateEnd: String, // format e.g. "2026-06-25T14:00:00"
    val isLowCompetition: Boolean,
    val portal: String,
    val description: String,
    val isSaved: Boolean = false
)

@Entity(tableName = "profit_calculations")
data class CalculatorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bidTitle: String,
    val productCost: Double,
    val taxesPercent: Double,
    val shippingCost: Double,
    val profitMarginPercent: Double,
    val suggestedPrice: Double,
    val isSaved: Boolean = false
)

@Entity(tableName = "proposals")
data class ProposalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bidTitle: String,
    val companyName: String,
    val cnpj: String,
    val representative: String,
    val letterText: String,
    val itemsJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // e.g. "Malharia", "Estamparia", "Móveis", "Limpeza", "Informática"
    val contact: String,
    val location: String
)

@Entity(tableName = "historic_bids")
data class HistoricBidEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val organ: String,
    val niche: String,
    val winningCompany: String,
    val cnpjWinner: String,
    val winningValue: Double,
    val dateWon: String,
    val portal: String
)
