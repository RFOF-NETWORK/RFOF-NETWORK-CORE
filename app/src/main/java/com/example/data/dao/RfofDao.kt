package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.AccountEntity
import com.example.data.entity.MarketplaceListingEntity
import com.example.data.entity.NecCertificateEntity
import com.example.data.entity.NetworkStateEntity
import com.example.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RfofDao {

    // Accounts
    @Query("SELECT * FROM accounts ORDER BY registeredAt ASC")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE address = :address LIMIT 1")
    fun getAccountByAddress(address: String): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE address = :address LIMIT 1")
    suspend fun getAccountByAddressDirect(address: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getAccountByUsername(username: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE role = 'ADMIN' LIMIT 1")
    suspend fun getAdminAccountDirect(): AccountEntity?

    @Query("SELECT * FROM accounts WHERE role = 'ADMIN' LIMIT 1")
    fun getAdminAccountFlow(): Flow<AccountEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("UPDATE accounts SET usdtBalance = :usdt, mtkBalance = :mtk WHERE address = :address")
    suspend fun updateAccountBalances(address: String, usdt: Double, mtk: Double)

    // Network State
    @Query("SELECT * FROM network_state WHERE id = 1 LIMIT 1")
    fun getNetworkState(): Flow<NetworkStateEntity?>

    @Query("SELECT * FROM network_state WHERE id = 1 LIMIT 1")
    suspend fun getNetworkStateDirect(): NetworkStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setNetworkState(state: NetworkStateEntity)

    @Query("UPDATE network_state SET usdtLiquidityPool = usdtLiquidityPool + :feeAdded, totalP2PVolume = totalP2PVolume + :volumeAdded, protocolFeeAccumulated = protocolFeeAccumulated + :feeAdded WHERE id = 1")
    suspend fun injectLiquidityFromSale(feeAdded: Double, volumeAdded: Double)

    @Query("""
        UPDATE network_state 
        SET catBoxCurrentTemp = :currentTemp, 
            catBoxTargetTemp = :targetTemp, 
            catBoxCoolingMode = :coolingMode, 
            catBoxFanSpeed = :fanSpeed, 
            catBoxVibrationMode = :vibrationMode, 
            catBoxSafetyLock = :safetyLock, 
            catBoxWhiteNoise = :whiteNoise 
        WHERE id = 1
    """)
    suspend fun updateCatBoxState(
        currentTemp: Float,
        targetTemp: Float,
        coolingMode: Boolean,
        fanSpeed: Int,
        vibrationMode: String,
        safetyLock: Boolean,
        whiteNoise: Boolean
    )

    // NEC Soulbound Certificates
    @Query("SELECT * FROM nec_certificates ORDER BY mintedAt DESC")
    fun getAllCertificates(): Flow<List<NecCertificateEntity>>

    @Query("SELECT * FROM nec_certificates WHERE ownerAddress = :ownerAddress ORDER BY mintedAt DESC")
    fun getCertificatesByOwner(ownerAddress: String): Flow<List<NecCertificateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(cert: NecCertificateEntity)

    // Marketplace Listings
    @Query("DELETE FROM marketplace_listings WHERE id LIKE 'RFOF-%'")
    suspend fun clearDefaultListings()

    @Query("SELECT * FROM marketplace_listings ORDER BY createdAt DESC")
    fun getAllListings(): Flow<List<MarketplaceListingEntity>>

    @Query("SELECT * FROM marketplace_listings WHERE id = :id LIMIT 1")
    suspend fun getListingById(id: String): MarketplaceListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: MarketplaceListingEntity)

    @Update
    suspend fun updateListing(listing: MarketplaceListingEntity)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)
}
