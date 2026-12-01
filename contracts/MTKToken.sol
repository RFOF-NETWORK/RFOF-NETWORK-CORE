// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "./IMTKToken.sol";

/**
 * @title MTKToken (Montalkanio)
 * @notice Liquiditätsgestützte Systemwährung des RFOF-Netzwerks.
 * Kein Fiat-Stablecoin! 100% des Initial Supplies werden beim Deployment
 * an den Admin gemintet. Der Preis steigt algorithmisch mit jedem 10%-Split
 * aus dem P2P-Marktplatz über updateLiquidityAndAdjustPrice().
 */
contract MTKToken is IMTKToken {
    string public name = "Montalkanio";
    string public symbol = "MTK";
    uint8 public decimals = 18;
    uint256 public totalSupply;

    address public admin;
    address public marketplace;
    uint256 public totalLiquidityUSDT;

    mapping(address => uint256) public override balanceOf;
    mapping(address => mapping(address => uint256)) public allowance;

    event Transfer(address indexed from, address indexed to, uint256 value);
    event Approval(address indexed owner, address indexed spender, uint256 value);
    event LiquidityPoolAdjusted(uint256 addedUSDT, uint256 totalPoolUSDT, uint256 newMtkPriceUSDT);

    modifier onlyAdmin() {
        require(msg.sender == admin, "Nur Admin");
        _;
    }

    modifier onlyMarketplace() {
        require(msg.sender == marketplace || msg.sender == admin, "Nur autorisierter Marketplace/Admin");
        _;
    }

    constructor(address _admin, uint256 _initialSupplyTokens) {
        require(_admin != address(0), "Ungueltige Admin-Adresse");
        admin = _admin;
        totalSupply = _initialSupplyTokens * 10**decimals;
        balanceOf[_admin] = totalSupply;
        emit Transfer(address(0), _admin, totalSupply);
    }

    function setMarketplace(address _marketplace) external onlyAdmin {
        marketplace = _marketplace;
    }

    /**
     * @notice Vom Marketplace getriggert beim 90/10 Split
     */
    function updateLiquidityAndAdjustPrice(uint256 liquidityAmount) external override onlyMarketplace {
        totalLiquidityUSDT += liquidityAmount;
        emit LiquidityPoolAdjusted(liquidityAmount, totalLiquidityUSDT, getMtkPrice());
    }

    /**
     * @notice Algorithmischer Preis in USDT mit 18 Dezimalstellen
     * Berechnet als (totalLiquidityUSDT * 1e18) / circulatingSupply
     */
    function getMtkPrice() public view override returns (uint256) {
        if (totalSupply == 0) return 0;
        return (totalLiquidityUSDT * 1e18) / (totalSupply / 1e18);
    }

    function transfer(address to, uint256 amount) external returns (bool) {
        require(balanceOf[msg.sender] >= amount, "Saldo unzureichend");
        balanceOf[msg.sender] -= amount;
        balanceOf[to] += amount;
        emit Transfer(msg.sender, to, amount);
        return true;
    }

    function approve(address spender, uint256 amount) external returns (bool) {
        allowance[msg.sender][spender] = amount;
        emit Approval(msg.sender, spender, amount);
        return true;
    }

    function transferFrom(address from, address to, uint256 amount) external returns (bool) {
        require(balanceOf[from] >= amount, "Saldo unzureichend");
        require(allowance[from][msg.sender] >= amount, "Allowance ueberschritten");
        allowance[from][msg.sender] -= amount;
        balanceOf[from] -= amount;
        balanceOf[to] += amount;
        emit Transfer(from, to, amount);
        return true;
    }
}
