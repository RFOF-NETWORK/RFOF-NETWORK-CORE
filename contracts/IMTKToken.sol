// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

interface IMTKToken {
    function updateLiquidityAndAdjustPrice(uint256 liquidityAmount) external;
    function getMtkPrice() external view returns (uint256);
    function balanceOf(address account) external view returns (uint256);
}
