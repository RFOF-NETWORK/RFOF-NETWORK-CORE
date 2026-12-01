// SPDX-License-Identifier: PPS-1.0
pragma solidity ^0.8.20;

/**
 * @title NECToken (Soulbound Token - Non Extractable Certification)
 * @notice Urheberschaftsnachweis für 3x3x2.60m Zeltkonstruktionen und Seriellen Hybrid-Trikes.
 * Unübertragbar (Soulbound) und diebstahlsicher: transferFrom und safeTransferFrom reverten immer.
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

    function getTokensOf(address _holder) external view returns (uint256[] memory) {
        return _holderTokens[_holder];
    }

    // Soulbound-Sperre: Jeder Transferversuch wird auf Protokollebene abgewiesen
    function transferFrom(address, address, uint256) external pure {
        revert SoulboundNonTransferable();
    }

    function safeTransferFrom(address, address, uint256) external pure {
        revert SoulboundNonTransferable();
    }

    function safeTransferFrom(address, address, uint256, bytes calldata) external pure {
        revert SoulboundNonTransferable();
    }
}
