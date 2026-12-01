package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AccountEntity
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceVariant
import com.example.ui.theme.CyanNeonLight
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAdmin
import com.example.ui.theme.PurpleWeb3
import com.example.ui.theme.SlateDark800
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RfofViewModel

@Composable
fun WalletScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val activeAccount by viewModel.activeAccount.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val networkState by viewModel.networkState.collectAsState()
    val certificates by viewModel.certificates.collectAsState()

    var showRegisterDialog by remember { mutableStateOf(false) }
    var desiredUsername by remember { mutableStateOf("") }
    var copyNotice by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val hasAdmin = accounts.any { it.role == "ADMIN" }
    val mtkPrice = if ((networkState?.totalMtkSupply ?: 0.0) > 0) {
        (networkState?.usdtLiquidityPool ?: 0.0) / (networkState?.totalMtkSupply ?: 1.0)
    } else 0.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // Network Node Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateDark900, RoundedCornerShape(24.dp))
                    .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(EmeraldAccent, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RFOF-CORE • P2P NODE AKTIV (IPFS/EVM)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyanNeonLight
                    )
                }

                Text(
                    text = "Arbitrum L2",
                    fontSize = 11.sp,
                    color = TextMuted,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Active Account Card
        item {
            if (activeAccount != null) {
                val acc = activeAccount!!
                val isAdmin = acc.role == "ADMIN"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (isAdmin) Brush.linearGradient(listOf(GoldAdmin, CyanNeonPrimary))
                            else Brush.linearGradient(listOf(CyanNeonPrimary, SlateDark700)),
                            RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(
                                            if (isAdmin) GoldAdmin.copy(alpha = 0.2f) else CyanNeonPrimary.copy(alpha = 0.2f),
                                            CircleShape
                                        )
                                        .border(
                                            1.5.dp,
                                            if (isAdmin) GoldAdmin else CyanNeonPrimary,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isAdmin) Icons.Default.MilitaryTech else Icons.Default.Shield,
                                        contentDescription = "Role Icon",
                                        tint = if (isAdmin) GoldAdmin else CyanNeonPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = acc.username,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (isAdmin) GoldAdmin else SlateDark800,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isAdmin) "👑 ADMIN" else "🛡️ USER",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAdmin) SlateDark950 else TextSecondary
                                            )
                                        }
                                    }

                                    // Address Row with Copy
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            clipboardManager.setPrimaryClip(ClipData.newPlainText("EVM Address", acc.address))
                                            copyNotice = "Adresse kopiert!"
                                        }
                                    ) {
                                        Text(
                                            text = "${acc.address.take(8)}...${acc.address.takeLast(6)}",
                                            fontSize = 11.sp,
                                            color = TextMuted,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = TextMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            // Faucet Button
                            Button(
                                onClick = { viewModel.topUpFaucet() },
                                colors = ButtonDefaults.buttonColors(containerColor = SlateDark800, contentColor = CyanNeonLight),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("+1k USDT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Balances Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // USDT Card
                            BalanceItem(
                                title = "USDT-Guthaben",
                                value = "${"%.2f".format(acc.usdtBalance)} USDT",
                                subtitle = "Handelswährung",
                                color = EmeraldAccent,
                                modifier = Modifier.weight(1f)
                            )

                            // MTK Card
                            val mtkValInUsdt = acc.mtkBalance * mtkPrice
                            BalanceItem(
                                title = "Montalkanio (MTK)",
                                value = "${"%.0f".format(acc.mtkBalance)} MTK",
                                subtitle = "≈ ${"%.2f".format(mtkValInUsdt)} USDT (LP-gestützt)",
                                color = GoldAdmin,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Certificates count
                        val userCerts = certificates.filter { it.ownerAddress == acc.address }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateDark950, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = CyanNeonPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Soulbound NEC-Zertifikate", color = TextSecondary, fontSize = 12.sp)
                            }
                            Text("${userCerts.size} Geprägt", color = CyanNeonLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // First-In Initialization Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, GoldAdmin, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = null,
                            tint = GoldAdmin,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "👑 FIRST-IN ADMIN INITIALISIERUNG",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = GoldAdmin,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Der allererste Account, der sich registriert, wird permanent als ADMIN mit dem exklusiven Namen 'RFOF-NETWORK' verankert und erhält 100% des MTK-Initial-Supplys.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                desiredUsername = "RFOF-NETWORK"
                                showRegisterDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAdmin, contentColor = SlateDark950),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Als RFOF-NETWORK Admin Starten", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Account Switcher & Collision Test Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DEZENTRALE WALLETS (${accounts.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Button(
                    onClick = {
                        desiredUsername = ""
                        showRegisterDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Neuer User", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Accounts list for switching
        items(accounts) { acc ->
            val isCurrent = acc.address == activeAccount?.address
            val isAdmin = acc.role == "ADMIN"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.switchAccount(acc.address) }
                    .border(
                        1.dp,
                        if (isCurrent) CyanNeonPrimary else CardBorder,
                        RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) CardSurfaceVariant else CardSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (isAdmin) GoldAdmin.copy(alpha = 0.2f) else SlateDark800,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isAdmin) "👑" else "👤",
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = acc.username,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                if (isAdmin) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ADMIN",
                                        color = GoldAdmin,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${acc.address.take(10)}...${acc.address.takeLast(6)}",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${"%.2f".format(acc.usdtBalance)} USDT",
                            color = EmeraldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isCurrent) {
                            Text("Aktiv Verbunden", color = CyanNeonPrimary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Protocol Liquidity Pool & Tokenomics Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark900)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = GoldAdmin, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MTK LIQUIDITÄTSPOOL PROTOKOLL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = GoldAdmin,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = "Automatischer 10% Zufluss",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(CardSurface, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("Locked Pool (USDT)", color = TextMuted, fontSize = 10.sp)
                            Text(
                                text = "${"%.2f".format(networkState?.usdtLiquidityPool ?: 0.0)} USDT",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(CardSurface, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("MTK-Kurs (Algorithmus)", color = TextMuted, fontSize = 10.sp)
                            Text(
                                text = "${"%.5f".format(mtkPrice)} USDT",
                                color = CyanNeonPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "⚖️ Kein Fiat-Stablecoin: Der MTK-Wert errechnet sich rein aus dem gesperrten USDT-Pool geteilt durch das Gesamt-Supply. Bei jedem P2P-Verkauf fließen 10% in diesen Pool.",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Registration Dialog with Collision Guard
    if (showRegisterDialog) {
        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            containerColor = CardSurface,
            title = {
                Text(
                    text = if (!hasAdmin) "👑 First-In Admin Registrierung" else "🛡️ Neuer Dezentraler User",
                    color = if (!hasAdmin) GoldAdmin else CyanNeonPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (!hasAdmin) {
                            "Als allererster Nutzer dieses Netzwerks erhalten Sie automatisch den reservierten Admin-Namen 'RFOF-NETWORK' sowie das gesamte initiale MTK-Supply."
                        } else {
                            "Wählen Sie einen einzigartigen Benutzernamen. Der Kollisionsschutz verhindert Dopplungen und verwehrt Nicht-Admins den Namen 'RFOF-NETWORK'."
                        },
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = desiredUsername,
                        onValueChange = { desiredUsername = it },
                        label = { Text("Benutzername") },
                        placeholder = { Text(if (!hasAdmin) "RFOF-NETWORK" else "z.B. ExpeditionExplorer") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeonPrimary,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nameToRegister = if (!hasAdmin) "RFOF-NETWORK" else desiredUsername
                        viewModel.registerAccount(nameToRegister)
                        showRegisterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950)
                ) {
                    Text("Dezentral Registrieren", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegisterDialog = false }) {
                    Text("Abbrechen", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun BalanceItem(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SlateDark950, RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(title, color = TextMuted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, color = TextSecondary, fontSize = 10.sp)
    }
}

private val SlateDark700 = Color(0xFF334155)
