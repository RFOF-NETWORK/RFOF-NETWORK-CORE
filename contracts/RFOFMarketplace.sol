// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

interface IERC20 {
    function transferFrom(address sender, address recipient, uint256 amount) external returns (bool);
    function transfer(address recipient, uint256 amount) external returns (bool);
}

interface IMTKToken {
    function updateLiquidityAndAdjustPrice(uint256 liquidityAmount) external;
}

/**
 * @title RFOFMarketplace
 * @notice Treuhandloser P2P-Marktplatz ohne zentrale Verwahrung (BaFin/Finma-konform).
 * Erzwingt den 90/10 Split direkt auf Protokollebene:
 * - 90% Direktüberweisung an das Verkäufer-Wallet
 * - 10% Direktüberweisung in den MTK-Liquiditätspool zur Preisanpassung
 */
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
