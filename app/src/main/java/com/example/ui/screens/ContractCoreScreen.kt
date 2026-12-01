package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.contracts.RfofContractSource
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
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
fun ContractCoreScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val contracts = remember { RfofContractSource.contracts }
    var selectedFileIndex by remember { mutableStateOf(0) }
    val currentFile = contracts[selectedFileIndex]

    val networkState by viewModel.networkState.collectAsState()
    val activeAccount by viewModel.activeAccount.collectAsState()

    var simulatedVolume by remember { mutableStateOf(50_000f) }
    var copyStatus by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val currentPool = networkState?.usdtLiquidityPool ?: 50_000.0
    val totalMtk = networkState?.totalMtkSupply ?: 1_000_000.0
    val currentPrice = currentPool / totalMtk

    // Simulated impact
    val simulatedLpGain = simulatedVolume * 0.10
    val projectedPool = currentPool + simulatedLpGain
    val projectedPrice = projectedPool / totalMtk

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Header Banner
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
                            Icon(Icons.Default.AccountTree, contentDescription = null, tint = CyanNeonPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "REPOSITORY & SMART CONTRACT CORE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = CyanNeonLight,
                                letterSpacing = 1.sp
                            )
                        }

                        Text("IPFS / EVM", fontSize = 10.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Vollständige, direkt kompilierbare Solidity-Smart-Contracts und Konfigurationsdateien aus dem Repository /rfof-network-core.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // File Selector Tabs
        item {
            Text("DATEIEN IM REPO (/rfof-network-core):", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(contracts.indices.toList()) { idx ->
                    val file = contracts[idx]
                    val isSelected = selectedFileIndex == idx
                    Box(
                        modifier = Modifier
                            .background(if (isSelected) CyanNeonPrimary else SlateDark900, RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSelected) CyanNeonPrimary else CardBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedFileIndex = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (file.language == "Solidity") Icons.Default.Code else Icons.Default.Description,
                                contentDescription = null,
                                tint = if (isSelected) SlateDark950 else CyanNeonLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = file.fileName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SlateDark950 else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // File Viewer Box with Copy Action
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark950)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(currentFile.path, fontSize = 11.sp, color = CyanNeonPrimary, fontFamily = FontFamily.Monospace)
                            Text(currentFile.summary, fontSize = 11.sp, color = TextMuted)
                        }

                        Button(
                            onClick = {
                                clipboardManager.setPrimaryClip(ClipData.newPlainText(currentFile.fileName, currentFile.code))
                                copyStatus = "Code kopiert!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateDark800, contentColor = CyanNeonLight),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(copyStatus ?: "Kopieren", fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Code box with horizontal scrolling
                    val hScroll = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF060911), RoundedCornerShape(8.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                            .horizontalScroll(hScroll)
                    ) {
                        Text(
                            text = currentFile.code,
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Tokenomics & Liquidity Bonding Curve Simulator
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, GoldAdmin, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MTK ALGORITHMISCHE PREISBINDUNG",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GoldAdmin,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "P = LiquidityPool / TotalSupply",
                            fontSize = 10.sp,
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Simulieren Sie zukünftiges P2P-Handelsvolumen, um die Wertsteigerung von MTK durch den 10%-Steuer-Schutz-Zufluss zu berechnen:",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Simuliertes Handelsvolumen:", fontSize = 11.sp, color = TextMuted)
                        Text("${"%.0f".format(simulatedVolume)} USDT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Slider(
                        value = simulatedVolume,
                        onValueChange = { simulatedVolume = it },
                        valueRange = 0f..500_000f,
                        steps = 50,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldAdmin,
                            activeTrackColor = GoldAdmin,
                            inactiveTrackColor = SlateDark800
                        )
                    )

                    // Results Comparison
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(SlateDark950, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("10% LP-Zufluss", color = TextMuted, fontSize = 10.sp)
                            Text("+${"%.1f".format(simulatedLpGain)} USDT", color = EmeraldAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(SlateDark950, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("Prognostizierter Pool", color = TextMuted, fontSize = 10.sp)
                            Text("${"%.1f".format(projectedPool)} USDT", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(SlateDark950, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("MTK-Kurs", color = TextMuted, fontSize = 10.sp)
                            Text("${"%.5f".format(projectedPrice)} USDT", color = GoldAdmin, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Deployment Guidance for Arbitrum / Base / Ethereum
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark900)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = CyanNeonPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BLOCKCHAIN DEPLOYMENT INFRASTRUKTUR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CyanNeonPrimary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Empfohlenes Netzwerk: Arbitrum One oder Base L2 für minimale Gas-Kosten (< $0.01 pro Swap).\n" +
                                "• Bereitstellungsschritt 1: Deploy 'RFOFNetworkGuard.sol'\n" +
                                "• Bereitstellungsschritt 2: Deploy 'MTKToken.sol' (Initial Admin = First-In)\n" +
                                "• Bereitstellungsschritt 3: Deploy 'NECToken.sol' (Soulbound SBT)\n" +
                                "• Bereitstellungsschritt 4: Deploy 'Marketplace.sol' mit 90/10 Parametern.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
