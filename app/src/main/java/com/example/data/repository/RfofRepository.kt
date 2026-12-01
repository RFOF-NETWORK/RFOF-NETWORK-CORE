package com.example.data.repository

import com.example.data.dao.RfofDao
import com.example.data.entity.AccountEntity
import com.example.data.entity.MarketplaceListingEntity
import com.example.data.entity.NecCertificateEntity
import com.example.data.entity.NetworkStateEntity
import com.example.data.entity.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID

class RfofRepository(private val dao: RfofDao) {

    val accounts: Flow<List<AccountEntity>> = dao.getAllAccounts()
    val networkState: Flow<NetworkStateEntity?> = dao.getNetworkState()
    val allCertificates: Flow<List<NecCertificateEntity>> = dao.getAllCertificates()
    val allListings: Flow<List<MarketplaceListingEntity>> = dao.getAllListings()
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val state = dao.getNetworkStateDirect()
        if (state == null) {
            dao.setNetworkState(
                NetworkStateEntity(
                    id = 1,
                    adminAddress = null,
                    totalMtkSupply = 1_000_000.0,
                    usdtLiquidityPool = 50_000.0,
                    totalP2PVolume = 0.0,
                    protocolFeeAccumulated = 0.0,
                    catBoxTargetTemp = 21.0f,
                    catBoxCurrentTemp = 21.4f,
                    catBoxCoolingMode = true,
                    catBoxFanSpeed = 2,
                    catBoxVibrationMode = "Eco-Glide",
                    catBoxSafetyLock = true,
                    catBoxWhiteNoise = true
                )
            )
        }

        // Update official default RFOF components catalog
        val existingAdmin = dao.getAdminAccountDirect()
        val defaultAdminAddr = existingAdmin?.address ?: "0xRFOF98234B3642D0E6Ac8F9B18D3b5bF2026Ad01"

        dao.clearDefaultListings()

        val defaultListings = listOf(
            // === DIE 3 TASCHEN ===
            MarketplaceListingEntity(
                id = "RFOF-BAG-01",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Tasche 1: Nur Außenhaut Zelt-Haus (340g Canvas)",
                description = "Reine Außenhaut des Zelt-Hauses in Cordura 1000D Tasche: 340g/m² TenCate Natur-Canvas, PVC-Wannenboden mit 15cm Stehwasserkante und 3-türiger Sicherheitsschleuse (14.5 kg).",
                category = "BAGS",
                priceUsdt = 680.0,
                stock = 15,
                createdAt = System.currentTimeMillis() - 86400000L * 4
            ),
            MarketplaceListingEntity(
                id = "RFOF-BAG-02",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Tasche 2: Aufblasbares Exoskelett",
                description = "Aufblasbares Hochdruck Drop-Stitch Exoskelett des Zelt-Hauses für werkzeuglosen 4.5-Minuten-Schnellaufbau. Inkl. Doppelhubpumpe in Cordura 1000D Tasche (13.8 kg).",
                category = "BAGS",
                priceUsdt = 590.0,
                stock = 10,
                createdAt = System.currentTimeMillis() - 86400000L * 3
            ),
            MarketplaceListingEntity(
                id = "RFOF-BAG-03",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Tasche 3: Stangen-Gestänge (Alternativ-Modell)",
                description = "Alternatives 30mm Aluminium-Teleskopgestänge (7075-T6) mit Stahlguss-Fittings in Tasche mit PE-Bodenplatte (14.2 kg) – falls man kein aufblasbares Exoskelett nutzen/kaufen möchte.",
                category = "BAGS",
                priceUsdt = 420.0,
                stock = 12,
                createdAt = System.currentTimeMillis() - 86400000L * 3
            ),
            MarketplaceListingEntity(
                id = "RFOF-BAGS-ALL",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Die 3 Taschen (Komplett-Set: Tasche 1 + 2 + 3)",
                description = "Alle drei modularen Cordura 1000D Taschen: Außenhaut (Tasche 1) + aufblasbares Exoskelett (Tasche 2) + alternatives Stangengerüst (Tasche 3). Passen exakt nebeneinander in die Heckbox.",
                category = "BAGS",
                priceUsdt = 1590.0,
                stock = 8,
                createdAt = System.currentTimeMillis() - 86400000L * 3
            ),

            // === TANDEM-DREIRAD & HECKBOX ===
            MarketplaceListingEntity(
                id = "RFOF-TRIKE-01",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Tandem-Dreirad mit 250L Heckbox",
                description = "Maßgeschneidertes Pärchen-Dreirad mit 250-Liter-Heckbox genau zwischen den zwei Hinterrädern. Serieller Hybridantrieb. Die 3 Taschen passen perfekt nebeneinander hinein.",
                category = "TANDEM_TRIKE",
                priceUsdt = 3850.0,
                stock = 5,
                createdAt = System.currentTimeMillis() - 86400000L * 2
            ),
            MarketplaceListingEntity(
                id = "RFOF-TRIKE-CAT-01",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Tandem-Dreirad + Luxus-Katzenbox (Kombi)",
                description = "Pärchen-Tandem-Dreirad inklusive 250L Heckbox und darauf montiertem, 4-fach luftgefedertem Luxus-Katzenkäfig für zwei Katzen.",
                category = "TANDEM_TRIKE",
                priceUsdt = 4450.0,
                stock = 4,
                createdAt = System.currentTimeMillis() - 86400000L * 2
            ),

            // === LUXUS-KATZENKÄFIG ===
            MarketplaceListingEntity(
                id = "RFOF-CATBOX-01",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Luxus-Katzenboxen-Käfig (für 2 Katzen)",
                description = "High-End-Katzenboxen-Käfig für zwei Katzen. Montiert auf 4 Luftstoßdämpfern direkt über der 250L Heckbox zwischen den Rädern. CAN-Bus Klimatisierung, UV-Makrolon-Fenster & Flüsterlüfter.",
                category = "CAT_LUXURY",
                priceUsdt = 750.0,
                stock = 9,
                createdAt = System.currentTimeMillis() - 86400000L
            ),

            // === INHALT DER TASCHEN SEPARAT ===
            MarketplaceListingEntity(
                id = "RFOF-ITEM-CANVAS",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 1: 340g TenCate Canvas Außenhaut",
                description = "Ausschließlich die Canvas-Außenmembran (Dach, Giebel, Wände) aus kratzfestem 340g/m² TenCate Baumwoll-Segeltuch.",
                category = "BAG_CONTENTS",
                priceUsdt = 450.0,
                stock = 20,
                createdAt = System.currentTimeMillis() - 3600000L * 12
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-FLOOR",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 1: 550g PVC-Wannenboden (15cm Kante)",
                description = "Separater 550g/m² PVC-Wannenboden mit verschweißter 15cm Stehwasserkante (1.47 kPa Hydrostatik) und YKK-10 Reißverschluss.",
                category = "BAG_CONTENTS",
                priceUsdt = 180.0,
                stock = 25,
                createdAt = System.currentTimeMillis() - 3600000L * 10
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-AIRLOCK",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 1: 3-Tür-Sicherheitsschleuse",
                description = "1x1m 3-türiges Ausbruchschutz-Modul mit Edelstahl-Mikronetz gegen Katzenflucht und YKK-10 Schnellkupplung.",
                category = "BAG_CONTENTS",
                priceUsdt = 195.0,
                stock = 18,
                createdAt = System.currentTimeMillis() - 3600000L * 8
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-AIRFRAME",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 2: Drop-Stitch TPU-Exoskelett",
                description = "Ummantelte Hochdruck-Luftschläuche (0.75 bar Drop-Stitch Träger) als autarkes aufblasbares Zelt-Exoskelett.",
                category = "BAG_CONTENTS",
                priceUsdt = 380.0,
                stock = 14,
                createdAt = System.currentTimeMillis() - 3600000L * 6
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-PUMP",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 2: Hochdruck-Doppelhubpumpe",
                description = "Doppelhub-Handpumpe mit analogem Manometer (0.75 bar), Bajonett-Adapter und Überdruck-Entlastung.",
                category = "BAG_CONTENTS",
                priceUsdt = 65.0,
                stock = 30,
                createdAt = System.currentTimeMillis() - 3600000L * 5
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-POLES",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 3: 30mm Alu-Teleskopstangen 7075-T6",
                description = "Set aus 30mm 7075-T6 Luftfahrt-Aluminium-Teleskopstangen (Segmente max. 65cm) und Massivstahl-Gussfittings.",
                category = "BAG_CONTENTS",
                priceUsdt = 290.0,
                stock = 15,
                createdAt = System.currentTimeMillis() - 3600000L * 4
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-PEPLATE",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Inhalt Tasche 3: PE-HD Bodenplatte & Felsanker",
                description = "Verstärkte PE-HD Schutzplatte gegen Durchscheuern von Taschen plus 12 geschmiedete Felsboden-T-Heringe & Hammer.",
                category = "BAG_CONTENTS",
                priceUsdt = 75.0,
                stock = 25,
                createdAt = System.currentTimeMillis() - 3600000L * 3
            ),
            MarketplaceListingEntity(
                id = "RFOF-ITEM-CORDURABAG",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "Cordura 1000D Duffle-Markentasche einzeln",
                description = "Leere Original Cordura 1000D Duffle-Tasche (65x30x35cm) mit aufgesticktem Markenlogo, YKK-Reißverschluss und Kompressionsgurten.",
                category = "BAG_CONTENTS",
                priceUsdt = 85.0,
                stock = 40,
                createdAt = System.currentTimeMillis() - 3600000L * 2
            ),

            // === KOMPLETT-EXPEDITIONSPAKET ===
            MarketplaceListingEntity(
                id = "RFOF-BUNDLE-01",
                sellerAddress = defaultAdminAddr,
                sellerUsername = "RFOF-NETWORK",
                title = "RFOF Komplett-Expeditionspaket",
                description = "Das schlüsselfertige Gesamtsystem: Tandem-Dreirad + 250L Heckbox + Luxus-Katzenbox für 2 Katzen + alle 3 Taschen (Außenhaut, aufblasbares Exoskelett & Stangen-Gestänge).",
                category = "EXPEDITION_SET",
                priceUsdt = 5890.0,
                stock = 3,
                createdAt = System.currentTimeMillis() - 3600000L
            )
        )

        for (item in defaultListings) {
            dao.insertListing(item)
        }
    }

    suspend fun registerAccount(desiredUsername: String): Result<AccountEntity> = withContext(Dispatchers.IO) {
        val trimmed = desiredUsername.trim()
        val currentAdmin = dao.getAdminAccountDirect()

        // 1. FIRST-IN ADMIN MECHANISM
        if (currentAdmin == null) {
            // First ever registered user becomes permanent ADMIN with reserved name 'RFOF-NETWORK'
            val adminAddress = generateEthAddress()
            val adminKey = "0x" + UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "")
            val adminAccount = AccountEntity(
                address = adminAddress,
                username = "RFOF-NETWORK", // Permanently forced to RFOF-NETWORK
                role = "ADMIN",
                usdtBalance = 10_000.0,
                mtkBalance = 1_000_000.0, // 100% of MTK initial supply minted to Admin
                privateKey = adminKey,
                registeredAt = System.currentTimeMillis()
            )
            dao.insertAccount(adminAccount)

            // Update network state
            val state = dao.getNetworkStateDirect() ?: NetworkStateEntity(id = 1, adminAddress = adminAddress)
            dao.setNetworkState(state.copy(adminAddress = adminAddress))

            return@withContext Result.success(adminAccount)
        }

        // 2. SUBSEQUENT REGISTRATIONS: COLLISION & ROLE CHECKS
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Benutzername darf nicht leer sein."))
        }

        if (trimmed.equals("RFOF-NETWORK", ignoreCase = true)) {
            return@withContext Result.failure(
                IllegalStateException("Der Name 'RFOF-NETWORK' ist exklusiv für den ersten Administrator reserviert!")
            )
        }

        val existingUser = dao.getAccountByUsername(trimmed)
        if (existingUser != null) {
            return@withContext Result.failure(
                IllegalStateException("Der Benutzername '$trimmed' ist bereits vergeben. Kollisionsschutz aktiv!")
            )
        }

        val newAddress = generateEthAddress()
        val newKey = "0x" + UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "")
        val newUser = AccountEntity(
            address = newAddress,
            username = trimmed,
            role = "USER",
            usdtBalance = 3_000.0, // Initial USDT testing faucet
            mtkBalance = 0.0,      // Users cannot mine or mint MTK directly
            privateKey = newKey,
            registeredAt = System.currentTimeMillis()
        )
        dao.insertAccount(newUser)
        Result.success(newUser)
    }

    suspend fun mintNecCertificate(
        ownerAddress: String,
        creatorUsername: String,
        title: String,
        category: String,
        canvasSpec: String,
        frameSpec: String,
        airlockSpec: String,
        extras: String
    ): Result<NecCertificateEntity> = withContext(Dispatchers.IO) {
        val certId = "NEC-" + UUID.randomUUID().toString().take(8).uppercase()
        val timestamp = System.currentTimeMillis()
        val rawData = "$certId:$ownerAddress:$creatorUsername:$title:$canvasSpec:$frameSpec:$airlockSpec:$extras:$timestamp"
        val sha256 = "0x" + MessageDigest.getInstance("SHA-256")
            .digest(rawData.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val ipfsHash = "ipfs://bafybei" + UUID.randomUUID().toString().replace("-", "").take(24)

        val cert = NecCertificateEntity(
            id = certId,
            ownerAddress = ownerAddress, // Permanently bound to owner (Soulbound)
            creatorUsername = creatorUsername,
            title = title,
            category = category,
            canvasSpec = canvasSpec,
            frameSpec = frameSpec,
            airlockSpec = airlockSpec,
            extras = extras,
            ipfsHash = ipfsHash,
            sha256Proof = sha256,
            mintedAt = timestamp,
            isSoulbound = true
        )
        dao.insertCertificate(cert)
        Result.success(cert)
    }

    suspend fun createMarketplaceListing(
        sellerAddress: String,
        sellerUsername: String,
        title: String,
        description: String,
        category: String,
        priceUsdt: Double,
        stock: Int,
        necTokenId: String? = null
    ): Result<MarketplaceListingEntity> = withContext(Dispatchers.IO) {
        val id = "P2P-" + UUID.randomUUID().toString().take(8).uppercase()
        val listing = MarketplaceListingEntity(
            id = id,
            sellerAddress = sellerAddress,
            sellerUsername = sellerUsername,
            title = title,
            description = description,
            category = category,
            priceUsdt = priceUsdt,
            stock = stock,
            isSoldOut = false,
            necTokenId = necTokenId,
            createdAt = System.currentTimeMillis()
        )
        dao.insertListing(listing)
        Result.success(listing)
    }

    suspend fun executeP2PPurchase(
        buyerAddress: String,
        listingId: String
    ): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        val buyer = dao.getAccountByAddressDirect(buyerAddress)
            ?: return@withContext Result.failure(IllegalStateException("Käufer-Konto nicht gefunden."))
        val listing = dao.getListingById(listingId)
            ?: return@withContext Result.failure(IllegalStateException("Produkt nicht gefunden."))

        if (listing.isSoldOut || listing.stock <= 0) {
            return@withContext Result.failure(IllegalStateException("Dieser Artikel ist leider ausverkauft."))
        }

        if (buyer.usdtBalance < listing.priceUsdt) {
            return@withContext Result.failure(
                IllegalStateException("Unzureichendes USDT-Guthaben! Benötigt: ${listing.priceUsdt} USDT, vorhanden: ${buyer.usdtBalance} USDT")
            )
        }

        val seller = dao.getAccountByAddressDirect(listing.sellerAddress)
            ?: return@withContext Result.failure(IllegalStateException("Verkäufer-Konto existiert nicht."))

        // 10% SMART CONTRACT SPLIT:
        // 90% goes directly to the seller
        // 10% is retained by the Smart Contract and injected into the MTK Liquidity Pool
        val totalUsdt = listing.priceUsdt
        val liquidityFee = totalUsdt * 0.10
        val sellerPayout = totalUsdt - liquidityFee

        val stateBefore = dao.getNetworkStateDirect() ?: NetworkStateEntity(id = 1, adminAddress = null)
        val mtkPriceBefore = stateBefore.usdtLiquidityPool / stateBefore.totalMtkSupply

        // Update Buyer balance
        dao.updateAccountBalances(
            buyer.address,
            usdt = buyer.usdtBalance - totalUsdt,
            mtk = buyer.mtkBalance
        )

        // Update Seller balance (+90% payout)
        dao.updateAccountBalances(
            seller.address,
            usdt = seller.usdtBalance + sellerPayout,
            mtk = seller.mtkBalance
        )

        // Update Network Liquidity Pool (+10% liquidity injection)
        dao.injectLiquidityFromSale(feeAdded = liquidityFee, volumeAdded = totalUsdt)

        val updatedState = dao.getNetworkStateDirect() ?: stateBefore
        val mtkPriceAfter = (updatedState.usdtLiquidityPool) / updatedState.totalMtkSupply

        // Update listing stock
        val newStock = listing.stock - 1
        dao.updateListing(listing.copy(stock = newStock, isSoldOut = newStock <= 0))

        // Create cryptographic transaction record
        val txHash = "0x" + UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "")
        val tx = TransactionEntity(
            txHash = txHash,
            buyerAddress = buyer.address,
            buyerUsername = buyer.username,
            sellerAddress = seller.address,
            sellerUsername = seller.username,
            listingTitle = listing.title,
            totalUsdt = totalUsdt,
            sellerCutUsdt = sellerPayout,
            liquidityCutUsdt = liquidityFee,
            mtkPriceBefore = mtkPriceBefore,
            mtkPriceAfter = mtkPriceAfter,
            timestamp = System.currentTimeMillis(),
            blockNumber = 18_940_000L + (System.currentTimeMillis() % 100_000)
        )
        dao.insertTransaction(tx)

        Result.success(tx)
    }

    suspend fun topUpUsdtFaucet(address: String, amount: Double = 1000.0) = withContext(Dispatchers.IO) {
        val account = dao.getAccountByAddressDirect(address) ?: return@withContext
        dao.updateAccountBalances(address, account.usdtBalance + amount, account.mtkBalance)
    }

    suspend fun updateCatBoxTelemetry(
        currentTemp: Float,
        targetTemp: Float,
        coolingMode: Boolean,
        fanSpeed: Int,
        vibrationMode: String,
        safetyLock: Boolean,
        whiteNoise: Boolean
    ) = withContext(Dispatchers.IO) {
        dao.updateCatBoxState(
            currentTemp,
            targetTemp,
            coolingMode,
            fanSpeed,
            vibrationMode,
            safetyLock,
            whiteNoise
        )
    }

    private fun generateEthAddress(): String {
        val hexChars = "0123456789abcdef"
        val randomHex = (1..40).map { hexChars.random() }.joinToString("")
        return "0x$randomHex"
    }
}
