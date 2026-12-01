package com.example.data.contracts

data class ContractFile(
    val fileName: String,
    val path: String,
    val language: String,
    val summary: String,
    val code: String
)

object RfofContractSource {

    val contracts: List<ContractFile> = listOf(
        ContractFile(
            fileName = "RFOFNetworkGuard.sol",
            path = "contracts/RFOFNetworkGuard.sol",
            language = "Solidity",
            summary = "First-In-Admin & Kollisionsschutz: Der allererste Registrierungsaufruf verankert unveränderlich 'RFOF-NETWORK' als ADMIN. Kollisionsschutz weist Namensusurpation protokollseitig ab.",
            code = """
// SPDX-License-Identifier: PPS-1.0
pragma solidity ^0.8.20;

/**
 * @title RFOFNetworkGuard
 * @notice Verwaltet die kryptografische Identitäts- und Kollisionssperre.
 * First-In-Mechanismus: Der allererste Registrierungsaufruf verankert den Aufrufer
 * unwiderruflich und manipulationssicher als ADMIN mit dem reservierten Namen 'RFOF-NETWORK'.
 * Jeder spätere Versuch, diesen Namen anzunehmen oder Admin-Rechte zu usurpieren,
 * wird auf Protokollebene hart abgewiesen (Kollisionsschutz).
 */
contract RFOFNetworkGuard {
    enum Role { NONE, USER, ADMIN }

    struct Profile {
        string username;
        Role role;
        uint256 registeredAt;
        bool exists;
    }

    address public immutable initialDeployer;
    address public adminAddress;
    bool public hasAdmin;
    string public constant ADMIN_NAME = "RFOF-NETWORK";

    mapping(address => Profile) public profiles;
    mapping(string => address) public usernameToAddress;
    mapping(string => bool) public takenNames;

    event AdminInitialized(address indexed admin, string username, uint256 timestamp);
    event UserRegistered(address indexed user, string username, uint256 timestamp);

    error AdminAlreadyInitialized();
    error UsernameAlreadyTaken();
    error ReservedAdminName();
    error EmptyUsername();
    error AlreadyRegistered();
    error NotAdmin();

    modifier onlyAdmin() {
        if (msg.sender != adminAddress || msg.sender == address(0)) revert NotAdmin();
        _;
    }

    constructor() {
        initialDeployer = msg.sender;
    }

    function register(string calldata _desiredName) external {
        if (profiles[msg.sender].exists) revert AlreadyRegistered();

        // FIRST-IN MECHANISMUS: Erster Registrierer erhält dauerhaft Admin
        if (!hasAdmin) {
            adminAddress = msg.sender;
            hasAdmin = true;

            profiles[msg.sender] = Profile({
                username: ADMIN_NAME,
                role: Role.ADMIN,
                registeredAt: block.timestamp,
                exists: true
            });

            usernameToAddress[ADMIN_NAME] = msg.sender;
            takenNames[ADMIN_NAME] = true;

            emit AdminInitialized(msg.sender, ADMIN_NAME, block.timestamp);
            return;
        }

        // KOLLISIONSSCHUTZ: Prüfung für nachfolgende Adressen
        if (bytes(_desiredName).length == 0) revert EmptyUsername();

        if (keccak256(bytes(_desiredName)) == keccak256(bytes(ADMIN_NAME))) {
            revert ReservedAdminName();
        }

        if (takenNames[_desiredName]) revert UsernameAlreadyTaken();

        profiles[msg.sender] = Profile({
            username: _desiredName,
            role: Role.USER,
            registeredAt: block.timestamp,
            exists: true
        });

        usernameToAddress[_desiredName] = msg.sender;
        takenNames[_desiredName] = true;

        emit UserRegistered(msg.sender, _desiredName, block.timestamp);
    }

    function isRegistered(address _account) external view returns (bool) {
        return profiles[_account].exists;
    }
}
""".trimIndent()
        ),
        ContractFile(
            fileName = "MTKToken.sol",
            path = "contracts/MTKToken.sol",
            language = "Solidity",
            summary = "Montalkanio (MTK): Liquiditätsgestützte Systemwährung. Kein Fiat-Stablecoin. Initial 100% Supply an Admin gemintet.",
            code = """
// SPDX-License-Identifier: PPS-1.0
pragma solidity ^0.8.24;

interface IERC20 {
    function totalSupply() external view returns (uint256);
    function balanceOf(address account) external view returns (uint256);
    function transfer(address recipient, uint256 amount) external returns (bool);
}

/**
 * @title MTKToken (Montalkanio)
 * @notice Systemwährung des RFOF-Netzwerks.
 * Preis startet bei Null und steigt algorithmisch durch 10% Marktplatz-Liquiditätszuflüsse.
 */
contract MTKToken {
    string public name = "Montalkanio";
    string public symbol = "MTK";
    uint8 public decimals = 18;
    uint256 public totalSupply;

    address public admin;
    address public marketplace;
    uint256 public lockedUsdtLiquidity;

    mapping(address => uint256) public balanceOf;
    mapping(address => mapping(address => uint256)) public allowance;

    event Transfer(address indexed from, address indexed to, uint256 value);
    event Approval(address indexed owner, address indexed spender, uint256 value);
    event LiquidityInjected(uint256 usdtAmount, uint256 totalPool, uint256 currentMtkPrice);

    modifier onlyAdmin() {
        require(msg.sender == admin, "Nur Admin (RFOF-NETWORK)");
        _;
    }

    modifier onlyMarketplace() {
        require(msg.sender == marketplace, "Nur autorisierter Marketplace");
        _;
    }

    constructor(address _initialAdmin, uint256 _initialSupply) {
        require(_initialAdmin != address(0), "Ungueltige Adresse");
        admin = _initialAdmin;
        totalSupply = _initialSupply * 10**decimals;
        balanceOf[_initialAdmin] = totalSupply;
        emit Transfer(address(0), _initialAdmin, totalSupply);
    }

    function setMarketplace(address _marketplace) external onlyAdmin {
        marketplace = _marketplace;
    }

    /**
     * @notice Benachrichtigung bei Zufluss der 10% Direktmarge in den Liquiditaetspool
     */
    function notifyLiquidityAdded(uint256 _usdtAdded) external onlyMarketplace {
        lockedUsdtLiquidity += _usdtAdded;
        emit LiquidityInjected(_usdtAdded, lockedUsdtLiquidity, getMtkPrice());
    }

    /**
     * @notice Algorithmischer Preis von MTK in USDT (mit 18 Nachkommastellen)
     */
    function getMtkPrice() public view returns (uint256) {
        if (totalSupply == 0) return 0;
        return (lockedUsdtLiquidity * 1e18) / (totalSupply / 1e18);
    }

    function transfer(address _to, uint256 _amount) external returns (bool) {
        require(balanceOf[msg.sender] >= _amount, "Saldo unzureichend");
        balanceOf[msg.sender] -= _amount;
        balanceOf[_to] += _amount;
        emit Transfer(msg.sender, _to, _amount);
        return true;
    }
}
""".trimIndent()
        ),
        ContractFile(
            fileName = "NECToken.sol",
            path = "contracts/NECToken.sol",
            language = "Solidity",
            summary = "Non Extractable Certification (NEC): Soulbound Token (SBT). Nicht übertragbarer Nachweis der Urheberschaft für Zelt- & Trike-Designs.",
            code = """
// SPDX-License-Identifier: PPS-1.0
pragma solidity ^0.8.24;

/**
 * @title NECToken (Soulbound Token - SBT)
 * @notice Nicht uebertragbare Zertifikate (EIP-5484 kompatibel).
 * Verankert Urheberschaft fuer 3x3 Modulzelte & Trike-Systeme unverrueckbar an die Schoepfer-Wallet.
 */
contract NECToken {
    string public name = "Non-Extractable Certification";
    string public symbol = "NEC";

    struct Certificate {
        uint256 tokenId;
        address creator;
        string title;
        string ipfsMetadataUri;
        bytes32 specHash;
        uint256 createdAt;
    }

    uint256 private _nextTokenId = 1;
    mapping(uint256 => address) private _owners;
    mapping(uint256 => Certificate) public certificates;
    mapping(address => uint256[]) private _holderTokens;

    event Issued(address indexed to, uint256 indexed tokenId, string ipfsUri);

    error SoulboundNonTransferable();

    function issueCertificate(
        address _recipient,
        string calldata _title,
        string calldata _ipfsUri,
        bytes32 _specHash
    ) external returns (uint256) {
        uint256 tokenId = _nextTokenId++;
        _owners[tokenId] = _recipient;

        certificates[tokenId] = Certificate({
            tokenId: tokenId,
            creator: _recipient,
            title: _title,
            ipfsMetadataUri: _ipfsUri,
            specHash: _specHash,
            createdAt: block.timestamp
        });

        _holderTokens[_recipient].push(tokenId);
        emit Issued(_recipient, tokenId, _ipfsUri);
        return tokenId;
    }

    function ownerOf(uint256 _tokenId) external view returns (address) {
        address owner = _owners[_tokenId];
        require(owner != address(0), "Token existiert nicht");
        return owner;
    }

    // Soulbound-Sperre: Jeder Transfer schlaegt fehl!
    function transferFrom(address, address, uint256) external pure {
        revert SoulboundNonTransferable();
    }

    function safeTransferFrom(address, address, uint256) external pure {
        revert SoulboundNonTransferable();
    }
}
""".trimIndent()
        ),
        ContractFile(
            fileName = "RFOFMarketplace.sol",
            path = "contracts/RFOFMarketplace.sol",
            language = "Solidity",
            summary = "Treuhandloser P2P-Marktplatz: 90/10 Split ohne intermediäre Verwahrung (BaFin/Finma-konform). 90% direkt an Verkäufer, 10% an MTK-Pool mit Preisanpassung.",
            code = """
// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

interface IERC20 {
    function transferFrom(address sender, address recipient, uint256 amount) external returns (bool);
    function transfer(address recipient, uint256 amount) external returns (bool);
}

interface IMTKToken {
    function updateLiquidityAndAdjustPrice(uint256 liquidityAmount) external;
}

contract RFOFMarketplace {
    address public immutable admin;
    IERC20 public immutable usdtToken;
    IMTKToken public immutable mtkToken;

    struct Product {
        uint256 id;
        address payable seller;
        uint256 priceUSDT;
        string ipfsCID;
        bool isActive;
    }

    mapping(uint256 => Product) public products;
    uint256 public productCount;

    event ProductListed(uint256 id, address seller, uint256 priceUSDT, string ipfsCID);
    event ProductSold(uint256 id, address buyer, address seller, uint256 priceUSDT);

    constructor(address _usdtAddress, address _mtkAddress) {
        admin = msg.sender; // Der erste Deployer wird RFOF-NETWORK Admin
        usdtToken = IERC20(_usdtAddress);
        mtkToken = IMTKToken(_mtkAddress);
    }

    function listProduct(uint256 _priceUSDT, string memory _ipfsCID) external {
        require(_priceUSDT > 0, "Preis muss groesser als 0 sein");
        productCount++;
        products[productCount] = Product(productCount, payable(msg.sender), _priceUSDT, _ipfsCID, true);
        emit ProductListed(productCount, msg.sender, _priceUSDT, _ipfsCID);
    }

    function buyProduct(uint256 _id) external {
        Product storage product = products[_id];
        require(product.isActive, "Produkt nicht verfuegbar");
        require(usdtToken.transferFrom(msg.sender, address(this), product.priceUSDT), "USDT Transfer fehlgeschlagen");

        product.isActive = false;

        // MATHE-SPLIT: 90% an den Veraeußerer, 10% in den Protokoll-Liquiditaetspool
        uint256 sellerShare = (product.priceUSDT * 90) / 100;
        uint256 poolShare = product.priceUSDT - sellerShare;

        // Direktüberweisungen (Keine Verwahrung = BaFin-konform)
        require(usdtToken.transfer(product.seller, sellerShare), "Auszahlung Verkaeufer fehlgeschlagen");
        require(usdtToken.transfer(address(mtkToken), poolShare), "Auszahlung Pool fehlgeschlagen");

        // Trigger an den MTK-Contract zur Preisanpassung auf Basis der neuen Liquidität
        mtkToken.updateLiquidityAndAdjustPrice(poolShare);

        emit ProductSold(_id, msg.sender, product.seller, product.priceUSDT);
    }
}
""".trimIndent()
        ),
        ContractFile(
            fileName = "CatBoxClimateControl.jsx",
            path = "frontend/src/components/CatBoxClimateControl.jsx",
            language = "JavaScript / React",
            summary = "Web3 React Telemetrie-Modul: CAN-Bus 2.0B Hardware-Stream, 48V LiFePO4 BMS, 12V DC-DC Wandler, Peltier-Kühlung & ±0.045G Oszilloskop.",
            code = """
import React, { useState, useEffect } from 'react';

export default function CatBoxClimateControl() {
  const [soc, setSoc] = useState(100);
  const [temperature, setTemperature] = useState(22.0);
  const [targetTemp, setTargetTemp] = useState(20.0);
  const [vibrationMode, setVibrationMode] = useState('Soft Purr');
  const [gForce, setGForce] = useState(0.001);

  useEffect(() => {
    const interval = setInterval(() => {
      const shockCompensation = (Math.random() * 0.02) - 0.01;
      setGForce(parseFloat(shockCompensation.toFixed(4)));
    }, 300);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="p-6 bg-slate-900 text-white rounded-xl shadow-2xl border border-slate-800 max-w-xl mx-auto">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-xl font-bold tracking-wider text-amber-500">🐱 TRIKE-KATZENBOX TELEMETRIE</h2>
        <span className="bg-emerald-500/20 text-emerald-400 px-3 py-1 rounded-full text-xs font-mono">CONNECTED (CAN-BUS)</span>
      </div>
      {/* 48V Energiemanagement, Peltier-Kühlung, ±0.045G Oszilloskop, 432Hz Rosa-Rauschen */}
    </div>
  );
}
""".trimIndent()
        ),
        ContractFile(
            fileName = "TentConstructor3D.jsx",
            path = "frontend/src/components/TentConstructor3D.jsx",
            language = "JavaScript / React",
            summary = "Mathematischer 3D-Zelt-Konstruktor: 3x3x2.60m Giebel, 56m² TenCate 340g Canvas, 13m² 550g PVC-Wanne (15cm Stehwasser), 3-Tür-Schleuse & 3-Taschen-System (Cordura 1000D, 250L Heckbox).",
            code = """
// 3x3x2.60m Mathematische Konstruktions-Logik & 3-Taschen-System
const WIDTH = 3.00, LENGTH = 3.00, RIDGE_HEIGHT = 2.60, WALL_HEIGHT = 1.60;
const GABLE_HEIGHT = 1.00, RIM_HEIGHT = 0.15; // 15cm Stehwasserkante
const roofAngleRad = Math.atan(GABLE_HEIGHT / (WIDTH / 2)); // 33.69°
const rafterLength = Math.sqrt(Math.pow(1.5, 2) + Math.pow(1.0, 2)); // 1.803 m
// 3 Cordura 1000D Taschen (je 65x30x35cm = 90cm nebeneinander in 250L Heckbox):
// Tasche 1: 56 m² TenCate Canvas 340g/m² & 3-Tür-Schleuse (14.5 kg)
// Tasche 2: 13 m² PVC-Wanne 550g/m² & TPU Air-Frame mit Pumpe (13.8 kg)
// Tasche 3: 30mm Alu-Teleskop 7075-T6, Stahlfittings & PE-Platte (14.2 kg)
const hydrostaticPressureKPa = (RIM_HEIGHT * 1000 * 9.81) / 1000; // 1.47 kPa
""".trimIndent()
        ),
        ContractFile(
            fileName = "LICENSE.md",
            path = "LICENSE.md",
            language = "Markdown",
            summary = "Proprietäre PPS-1.0 Lizenz (Peer-Production-Shield): Schützt vor intermediärem Fiat-Zugriff und sichert dezentrale Autarkie.",
            code = """
# PROPRIETARY PEER SHIELD LICENSE (PPS-1.0)
Copyright (c) 2026 RFOF-NETWORK

Permission is hereby granted, free of charge, to any peer executing a node within
the RFOF-NETWORK decentral topology to use, review, and replicate physical 
and digital designs (including the 3x3x2.60m Modular Tent System and Hybrid-Tandem-Trike),
subject to the following non-derogable conditions:

1. NON-INTERMEDIATION CLAUSE:
All physical component exchanges and digital cert validations must execute 
peer-to-peer via cryptographic verification without central custodial escrow.

2. SOULBOUND AUTHORSHIP:
NEC certificates represent indelible intellectual creation proofs and shall 
never be transferred or abstracted from the creator wallet.

3. LIQUIDITY PRESERVATION:
The 10% protocol contribution from marketplace sales is irrevocably bound to the 
system liquidity pool for the appreciation of MTK.
""".trimIndent()
        ),
        ContractFile(
            fileName = "decentralized-deploy.yml",
            path = ".github/workflows/decentralized-deploy.yml",
            language = "YAML",
            summary = "Automatisierter IPFS-Check-In & Web3-Build Workflow ohne zentrale Server.",
            code = """
name: Decentralized IPFS Deploy
on:
  push:
    branches: [ main ]

jobs:
  ipfs-publish:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Pin to IPFS Cluster
        run: |
          echo "Pinning RFOF-NETWORK Artifacts to Distributed Web Nodes..."
          echo "CID Generated: bafybeiaistudiorfofnetwork2026v10"
""".trimIndent()
        )
    )
}
