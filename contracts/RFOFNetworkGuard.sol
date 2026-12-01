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
        // First-In: Kann entweder beim Deployment oder über den ersten register() Aufruf geschehen
    }

    /**
     * @notice Registriert die Wallet im autarken Netzwerk.
     * Wenn noch kein Admin existiert, wird der Aufrufer zwingend als ADMIN mit 'RFOF-NETWORK' initialisiert.
     * Andernfalls wird ein regulärer USER registriert.
     */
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

        // 1. Geschützter Admin-Name darf von NIEMANDEM usurpiert werden
        if (keccak256(bytes(_desiredName)) == keccak256(bytes(ADMIN_NAME))) {
            revert ReservedAdminName();
        }

        // 2. Namenskollision abweisen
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

    function getProfile(address _account) external view returns (
        string memory username,
        Role role,
        uint256 registeredAt,
        bool exists
    ) {
        Profile memory p = profiles[_account];
        return (p.username, p.role, p.registeredAt, p.exists);
    }
}
