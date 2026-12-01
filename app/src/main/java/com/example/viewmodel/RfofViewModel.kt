package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.RfofDatabase
import com.example.data.entity.AccountEntity
import com.example.data.entity.MarketplaceListingEntity
import com.example.data.entity.NecCertificateEntity
import com.example.data.entity.NetworkStateEntity
import com.example.data.entity.TransactionEntity
import com.example.data.repository.RfofRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BagSpec(
    val bagNumber: Int,
    val title: String,
    val subtitle: String,
    val material: String = "Cordura 1000D Duffle (Logo-Stick)",
    val dimensionsCm: String = "65 x 30 x 35 cm",
    val volumeLiters: Int = 68,
    val weightKg: Float,
    val items: List<String>
)

data class TentConfig(
    val canvasType: CanvasType = CanvasType.CANVAS_340G_NATUR,
    val frameType: FrameType = FrameType.AIR_FRAME_BAG_2,
    val hasCatAirlock3Doors: Boolean = true,
    val hasSolarRoof120W: Boolean = true,
    val hasStoveJack: Boolean = false,
    val hasPvcTubFloor15cm: Boolean = true
) {
    enum class CanvasType(val label: String, val weightGsm: Int, val waterColumn: Int, val weightKg: Float, val tearProofN: Int) {
        CANVAS_340G_NATUR("340g/m² Heavy-Duty Baumwoll-Canvas (Natur-Imprägnierung)", 340, 5000, 14.5f, 480),
        CANVAS_340G_OLIVE("340g/m² Heavy-Duty Baumwoll-Canvas (Olive Drab)", 340, 5000, 14.5f, 480),
        CANVAS_380G_MILSPEC("380g/m² Schwerst-Canvas (Mil-Spec / Kratzsicher)", 380, 6000, 16.2f, 540)
    }

    enum class FrameType(val label: String, val bagLabel: String, val pitchTimeMin: Float, val weightKg: Float, val windMaxKmh: Int) {
        AIR_FRAME_BAG_2("Tasche 2: Aufblasbares Exoskelett (Drop-Stitch TPU)", "Tasche 2 (Exoskelett)", 4.5f, 13.8f, 115),
        ALU_POLES_BAG_3("Tasche 3: Stangen-Gestänge 7075-T6 (Alternativ-Modell)", "Tasche 3 (Stangen)", 12.0f, 14.2f, 100)
    }

    // Die drei maßgeschneiderten Cordura 1000D Marken-Taschen (Passen exakt in die Trike-Heckbox zwischen den Rädern)
    val bags: List<BagSpec>
        get() = listOf(
            BagSpec(
                bagNumber = 1,
                title = "Tasche 1: Außenhaut Zelt-Haus",
                subtitle = "Nur Außenhaut (340g Canvas, Bodenwanne & 3-Tür-Schleuse)",
                weightKg = 14.5f,
                items = listOf(
                    "Reine Außenhaut des Zelt-Hauses (340g/m² TenCate Baumwoll-Canvas)",
                    "Integrierter 550g/m² PVC-Wannenboden mit 15cm Stehwasserkante",
                    "3-türige Sicherheitsschleuse mit Edelstahl-Mikronetz gegen Katzenflucht",
                    "YKK Stärke 10 Reißverschluss-Kupplungssystem"
                )
            ),
            BagSpec(
                bagNumber = 2,
                title = "Tasche 2: Aufblasbares Exoskelett",
                subtitle = "Drop-Stitch TPU-Exoskelett für werkzeuglosen Schnellaufbau",
                weightKg = 13.8f,
                items = listOf(
                    "Aufblasbares Exoskelett des Zelt-Hauses (Drop-Stitch Hochdruck-Träger)",
                    "Autarker Aufbau in 4.5 Minuten ohne Metallstangen",
                    "Hochdruck-Doppelhubpumpe mit Manometer (0.75 bar)",
                    "Schnellreparatur-Kit und Entlastungsventile"
                )
            ),
            BagSpec(
                bagNumber = 3,
                title = "Tasche 3: Stangen-Gestänge",
                subtitle = "Alternatives Gestänge (falls man kein aufblasbares Modell möchte)",
                weightKg = 14.2f,
                items = listOf(
                    "30mm dickwandige Aluminium-Teleskopstangen (7075-T6 Luftfahrt-Aluminium)",
                    "Alternatives starres Skelett (falls man das aufblasbare Exoskelett nicht nutzen möchte)",
                    "Massivstahl-Gussfittings für orkanfestes Rahmenskelett",
                    "Integrierte PE-HD-Bodenplatte (verhindert Durchscheuern der Tasche)"
                )
            )
        )

    val totalWeightKg: Float
        get() = bags.sumOf { it.weightKg.toDouble() }.toFloat() +
                (if (hasSolarRoof120W) 1.8f else 0f)

    val packSizeDescription: String
        get() = "3x Cordura 1000D Taschen (je 65x30x35cm = 3x68L) -> Passen exakt nebeneinander in 250L Heckbox (90x65x35cm)"

    val windRatingBeaufort: Int
        get() = 11

    val pitchTimeMinutes: Float
        get() = 4.5f
}

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    data class TxSuccess(val tx: TransactionEntity) : UiEvent()
    data class NecMinted(val cert: NecCertificateEntity) : UiEvent()
}

class RfofViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RfofRepository
    val accounts: StateFlow<List<AccountEntity>>
    val networkState: StateFlow<NetworkStateEntity?>
    val certificates: StateFlow<List<NecCertificateEntity>>
    val listings: StateFlow<List<MarketplaceListingEntity>>
    val transactions: StateFlow<List<TransactionEntity>>

    private val _currentAccountAddress = MutableStateFlow<String?>(null)
    val currentAccountAddress: StateFlow<String?> = _currentAccountAddress.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _tentConfig = MutableStateFlow(TentConfig())
    val tentConfig: StateFlow<TentConfig> = _tentConfig.asStateFlow()

    // Telemetry dynamic properties
    private val _vibrationWaveform = MutableStateFlow<List<Float>>(List(30) { 0f })
    val vibrationWaveform: StateFlow<List<Float>> = _vibrationWaveform.asStateFlow()

    private val _currentGForce = MutableStateFlow(0.04f)
    val currentGForce: StateFlow<Float> = _currentGForce.asStateFlow()

    private val _batterySoc = MutableStateFlow(89)
    val batterySoc: StateFlow<Int> = _batterySoc.asStateFlow()

    private val _batteryVoltage = MutableStateFlow(53.2f)
    val batteryVoltage: StateFlow<Float> = _batteryVoltage.asStateFlow()

    private val _currentPowerWatts = MutableStateFlow(138.4f)
    val currentPowerWatts: StateFlow<Float> = _currentPowerWatts.asStateFlow()

    // Serieller Hybrid-Antrieb: 14-Gang Rohloff Generator & 12-Gang Pinion MGU
    private val _cadenceRpm = MutableStateFlow(78)
    val cadenceRpm: StateFlow<Int> = _cadenceRpm.asStateFlow()

    private val _rohloffGear = MutableStateFlow(8)
    val rohloffGear: StateFlow<Int> = _rohloffGear.asStateFlow()

    private val _pinionGear = MutableStateFlow(7)
    val pinionGear: StateFlow<Int> = _pinionGear.asStateFlow()

    private val _generatorWatts = MutableStateFlow(165f)
    val generatorWatts: StateFlow<Float> = _generatorWatts.asStateFlow()

    private val _motorTorqueNm = MutableStateFlow(62.5f)
    val motorTorqueNm: StateFlow<Float> = _motorTorqueNm.asStateFlow()

    private val _trikeSpeedKmh = MutableStateFlow(21.4f)
    val trikeSpeedKmh: StateFlow<Float> = _trikeSpeedKmh.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow: SharedFlow<UiEvent> = _eventFlow.asSharedFlow()

    // Active Account Flow
    val activeAccount: StateFlow<AccountEntity?>

    init {
        val database = RfofDatabase.getDatabase(application)
        repository = RfofRepository(database.rfofDao())

        accounts = repository.accounts.stateIn(
            viewModelScope, SharingStarted.Eagerly, emptyList()
        )
        networkState = repository.networkState.stateIn(
            viewModelScope, SharingStarted.Eagerly, null
        )
        certificates = repository.allCertificates.stateIn(
            viewModelScope, SharingStarted.Eagerly, emptyList()
        )
        listings = repository.allListings.stateIn(
            viewModelScope, SharingStarted.Eagerly, emptyList()
        )
        transactions = repository.allTransactions.stateIn(
            viewModelScope, SharingStarted.Eagerly, emptyList()
        )

        activeAccount = combine(accounts, _currentAccountAddress) { accList, activeAddr ->
            if (activeAddr != null) {
                accList.find { it.address == activeAddr }
            } else {
                accList.firstOrNull()
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

        viewModelScope.launch {
            repository.initializeIfEmpty()
        }

        // Start live CatBox telemetry sensor loop
        startTelemetrySimulation()
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun switchAccount(address: String) {
        _currentAccountAddress.value = address
    }

    fun registerAccount(desiredUsername: String) {
        viewModelScope.launch {
            val result = repository.registerAccount(desiredUsername)
            result.onSuccess { newAccount ->
                _currentAccountAddress.value = newAccount.address
                val msg = if (newAccount.role == "ADMIN") {
                    "👑 Erfolgreich als ADMIN ('${newAccount.username}') initialisiert!"
                } else {
                    "🛡️ Dezentraler USER '${newAccount.username}' registriert!"
                }
                _eventFlow.emit(UiEvent.ShowToast(msg))
            }.onFailure { error ->
                _eventFlow.emit(UiEvent.ShowToast("Fehler: ${error.message}"))
            }
        }
    }

    fun mintNecSbt(title: String, category: String) {
        val account = activeAccount.value
        if (account == null) {
            viewModelScope.launch {
                _eventFlow.emit(UiEvent.ShowToast("Bitte zuerst eine Wallet verbinden oder registrieren!"))
            }
            return
        }

        val config = _tentConfig.value
        val canvasSpec = config.canvasType.label
        val frameSpec = config.frameType.label
        val airlockSpec = if (config.hasCatAirlock3Doors) "3-türige Sicherheitsschleuse mit Mikronetz" else "Standard Magnet-Schleuse"
        val extras = buildList {
            if (config.hasSolarRoof120W) add("120W Solar-Dach")
            if (config.hasStoveJack) add("Ofenrohr-Durchlass")
            if (config.hasPvcTubFloor15cm) add("550g/m² PVC-Wannenboden (15cm Stehwasserkante)")
        }.joinToString(", ")

        viewModelScope.launch {
            val result = repository.mintNecCertificate(
                ownerAddress = account.address,
                creatorUsername = account.username,
                title = title,
                category = category,
                canvasSpec = canvasSpec,
                frameSpec = frameSpec,
                airlockSpec = airlockSpec,
                extras = extras
            )
            result.onSuccess { cert ->
                _eventFlow.emit(UiEvent.NecMinted(cert))
                _eventFlow.emit(UiEvent.ShowToast("💎 Soulbound Token (NEC) unveränderlich geprägt!"))
            }.onFailure { error ->
                _eventFlow.emit(UiEvent.ShowToast("Prägung fehlgeschlagen: ${error.message}"))
            }
        }
    }

    fun buyMarketplaceItem(listing: MarketplaceListingEntity) {
        val account = activeAccount.value
        if (account == null) {
            viewModelScope.launch {
                _eventFlow.emit(UiEvent.ShowToast("Keine aktive Wallet verbunden."))
            }
            return
        }

        if (account.address == listing.sellerAddress) {
            viewModelScope.launch {
                _eventFlow.emit(UiEvent.ShowToast("Sie können Ihr eigenes Inserat nicht kaufen."))
            }
            return
        }

        viewModelScope.launch {
            val result = repository.executeP2PPurchase(account.address, listing.id)
            result.onSuccess { tx ->
                _eventFlow.emit(UiEvent.TxSuccess(tx))
                _eventFlow.emit(UiEvent.ShowToast("Kauf abgeschlossen! 90% an Verkäufer, 10% in LP."))
            }.onFailure { error ->
                _eventFlow.emit(UiEvent.ShowToast("Transaktionsfehler: ${error.message}"))
            }
        }
    }

    fun createMarketplaceListing(
        title: String,
        description: String,
        category: String,
        priceUsdt: Double,
        stock: Int,
        necTokenId: String? = null
    ) {
        val account = activeAccount.value
        if (account == null) {
            viewModelScope.launch {
                _eventFlow.emit(UiEvent.ShowToast("Kein Wallet verbunden."))
            }
            return
        }

        viewModelScope.launch {
            val result = repository.createMarketplaceListing(
                sellerAddress = account.address,
                sellerUsername = account.username,
                title = title,
                description = description,
                category = category,
                priceUsdt = priceUsdt,
                stock = stock,
                necTokenId = necTokenId
            )
            result.onSuccess {
                _eventFlow.emit(UiEvent.ShowToast("Angebot auf P2P-Marktplatz gelistet!"))
            }.onFailure { error ->
                _eventFlow.emit(UiEvent.ShowToast("Listing-Fehler: ${error.message}"))
            }
        }
    }

    fun topUpFaucet() {
        val account = activeAccount.value ?: return
        viewModelScope.launch {
            repository.topUpUsdtFaucet(account.address, 1000.0)
            _eventFlow.emit(UiEvent.ShowToast("+1.000 USDT Test-Guthaben erhalten!"))
        }
    }

    fun updateTentCanvas(canvasType: TentConfig.CanvasType) {
        _tentConfig.value = _tentConfig.value.copy(canvasType = canvasType)
    }

    fun updateTentFrame(frameType: TentConfig.FrameType) {
        _tentConfig.value = _tentConfig.value.copy(frameType = frameType)
    }

    fun toggleCatAirlock(enabled: Boolean) {
        _tentConfig.value = _tentConfig.value.copy(hasCatAirlock3Doors = enabled)
    }

    fun toggleSolarRoof(enabled: Boolean) {
        _tentConfig.value = _tentConfig.value.copy(hasSolarRoof120W = enabled)
    }

    fun toggleStoveJack(enabled: Boolean) {
        _tentConfig.value = _tentConfig.value.copy(hasStoveJack = enabled)
    }

    fun togglePvcTubFloor(enabled: Boolean) {
        _tentConfig.value = _tentConfig.value.copy(hasPvcTubFloor15cm = enabled)
    }

    fun setRohloffGear(gear: Int) {
        _rohloffGear.value = gear.coerceIn(1, 14)
    }

    fun setPinionGear(gear: Int) {
        _pinionGear.value = gear.coerceIn(1, 12)
    }

    fun updateCatBoxTargetTemp(target: Float) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = target,
                coolingMode = state.catBoxCoolingMode,
                fanSpeed = state.catBoxFanSpeed,
                vibrationMode = state.catBoxVibrationMode,
                safetyLock = state.catBoxSafetyLock,
                whiteNoise = state.catBoxWhiteNoise
            )
        }
    }

    fun toggleCoolingMode(isCooling: Boolean) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = state.catBoxTargetTemp,
                coolingMode = isCooling,
                fanSpeed = state.catBoxFanSpeed,
                vibrationMode = state.catBoxVibrationMode,
                safetyLock = state.catBoxSafetyLock,
                whiteNoise = state.catBoxWhiteNoise
            )
        }
    }

    fun setFanSpeed(speed: Int) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = state.catBoxTargetTemp,
                coolingMode = state.catBoxCoolingMode,
                fanSpeed = speed,
                vibrationMode = state.catBoxVibrationMode,
                safetyLock = state.catBoxSafetyLock,
                whiteNoise = state.catBoxWhiteNoise
            )
        }
    }

    fun setVibrationMode(mode: String) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = state.catBoxTargetTemp,
                coolingMode = state.catBoxCoolingMode,
                fanSpeed = state.catBoxFanSpeed,
                vibrationMode = mode,
                safetyLock = state.catBoxSafetyLock,
                whiteNoise = state.catBoxWhiteNoise
            )
            _eventFlow.emit(UiEvent.ShowToast("Dämpfungsmodus aktiviert: $mode"))
        }
    }

    fun toggleSafetyLock(locked: Boolean) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = state.catBoxTargetTemp,
                coolingMode = state.catBoxCoolingMode,
                fanSpeed = state.catBoxFanSpeed,
                vibrationMode = state.catBoxVibrationMode,
                safetyLock = locked,
                whiteNoise = state.catBoxWhiteNoise
            )
            _eventFlow.emit(UiEvent.ShowToast(if (locked) "🔒 Katzenbox Elektronik verriegelt" else "🔓 Katzenbox entriegelt"))
        }
    }

    fun toggleWhiteNoise(enabled: Boolean) {
        val state = networkState.value ?: return
        viewModelScope.launch {
            repository.updateCatBoxTelemetry(
                currentTemp = state.catBoxCurrentTemp,
                targetTemp = state.catBoxTargetTemp,
                coolingMode = state.catBoxCoolingMode,
                fanSpeed = state.catBoxFanSpeed,
                vibrationMode = state.catBoxVibrationMode,
                safetyLock = state.catBoxSafetyLock,
                whiteNoise = enabled
            )
        }
    }

    private fun startTelemetrySimulation() {
        viewModelScope.launch {
            var step = 0
            while (isActive) {
                delay(800)
                step++
                val state = networkState.value ?: continue

                // Simulate ambient temperature regulation convergence
                val diff = state.catBoxTargetTemp - state.catBoxCurrentTemp
                val newTemp = if (kotlin.math.abs(diff) > 0.05f) {
                    state.catBoxCurrentTemp + (diff * 0.15f)
                } else {
                    state.catBoxTargetTemp + (kotlin.random.Random.nextFloat() * 0.1f - 0.05f)
                }

                // Simulate dynamic vibration g-forces based on suspension mode
                val amp = when (state.catBoxVibrationMode) {
                    "Soft Purr" -> 0.02f
                    "Eco-Glide" -> 0.05f
                    "Gravel" -> 0.12f
                    "Off-Road" -> 0.25f
                    else -> 0.05f
                }
                val gForce = amp + (kotlin.random.Random.nextFloat() * amp * 0.5f)
                _currentGForce.value = gForce

                // Shift waveform
                val currentWave = _vibrationWaveform.value.toMutableList()
                if (currentWave.size >= 30) currentWave.removeAt(0)
                val noise = (kotlin.random.Random.nextFloat() * 2f - 1f) * amp
                currentWave.add(noise)
                _vibrationWaveform.value = currentWave

                // Power fluctuations
                val basePower = if (state.catBoxCoolingMode) 120f else 85f
                val fanPower = state.catBoxFanSpeed * 15f
                _currentPowerWatts.value = basePower + fanPower + (kotlin.random.Random.nextFloat() * 4f - 2f)

                // Serial Hybrid: Rohloff Generator (Input) & Pinion MGU (Output)
                val dCadence = kotlin.random.Random.nextInt(-2, 3)
                val newCadence = (_cadenceRpm.value + dCadence).coerceIn(55, 100)
                _cadenceRpm.value = newCadence
                val genW = newCadence * (1.6f + (_rohloffGear.value * 0.075f))
                _generatorWatts.value = genW

                _trikeSpeedKmh.value = 21.0f + (kotlin.random.Random.nextFloat() * 2.2f - 1.1f)
                _motorTorqueNm.value = 58.0f + (kotlin.random.Random.nextFloat() * 8.0f)

                // Battery slowly simulated
                _batteryVoltage.value = 53.2f - (step * 0.001f)
            }
        }
    }
}
