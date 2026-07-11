package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NicheDao {
    @Query("SELECT * FROM niches ORDER BY id ASC")
    fun getAllNiches(): Flow<List<NicheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNiche(niche: NicheEntity)

    @Query("DELETE FROM niches WHERE id = :id")
    suspend fun deleteNiche(id: Int)
}

@Dao
interface BidOpportunityDao {
    @Query("SELECT * FROM bidding_opportunities ORDER BY id DESC")
    fun getAllOpportunities(): Flow<List<BidOpportunityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunities(list: List<BidOpportunityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunity(opportunity: BidOpportunityEntity)

    @Query("UPDATE bidding_opportunities SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Int, isSaved: Boolean)

    @Query("DELETE FROM bidding_opportunities WHERE id = :id")
    suspend fun deleteOpportunity(id: Int)
}

@Dao
interface CalculatorDao {
    @Query("SELECT * FROM profit_calculations ORDER BY id DESC")
    fun getAllCalculations(): Flow<List<CalculatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calc: CalculatorEntity)

    @Query("DELETE FROM profit_calculations WHERE id = :id")
    suspend fun deleteCalculation(id: Int)
}

@Dao
interface ProposalDao {
    @Query("SELECT * FROM proposals ORDER BY createdAt DESC")
    fun getAllProposals(): Flow<List<ProposalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProposal(proposal: ProposalEntity)

    @Query("DELETE FROM proposals WHERE id = :id")
    suspend fun deleteProposal(id: Int)
}

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(list: List<SupplierEntity>)

    @Query("DELETE FROM suppliers WHERE id = :id")
    suspend fun deleteSupplier(id: Int)
}

@Dao
interface HistoricBidDao {
    @Query("SELECT * FROM historic_bids ORDER BY id DESC")
    fun getAllHistoricBids(): Flow<List<HistoricBidEntity>>

    @Query("SELECT * FROM historic_bids WHERE niche = :niche ORDER BY id DESC")
    fun getHistoricBidsByNiche(niche: String): Flow<List<HistoricBidEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoricBids(list: List<HistoricBidEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoricBid(bid: HistoricBidEntity)

    @Query("DELETE FROM historic_bids WHERE id = :id")
    suspend fun deleteHistoricBid(id: Int)
}
