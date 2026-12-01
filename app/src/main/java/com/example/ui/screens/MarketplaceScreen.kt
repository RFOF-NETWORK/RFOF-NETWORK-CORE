package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.MarketplaceListingEntity
import com.example.data.entity.TransactionEntity
import com.example.ui.components.TxReceiptDialog
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceVariant
import com.example.ui.theme.CyanNeonLight
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAdmin
import com.example.ui.theme.SlateDark800
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RfofViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarketplaceScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val listings by viewModel.listings.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val activeAccount by viewModel.activeAccount.collectAsState()
    val certificates by viewModel.certificates.collectAsState()

    var selectedCategory by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedTxReceipt by remember { mutableStateOf<TransactionEntity?>(null) }
    var viewMode by remember { mutableStateOf(0) } // 0 = Angebote, 1 = Transaktionen

    // Create listing form states
    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("CANVAS_MODULE") }
    var selectedNecTokenId by remember { mutableStateOf<String?>(null) }

    val filteredListings = listings.filter {
        selectedCategory == "ALL" || it.category == selectedCategory
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Sub-nav: Store vs Transaction History
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateDark950, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (viewMode == 0) CyanNeonPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewMode = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Storefront,
                            contentDescription = null,
                            tint = if (viewMode == 0) SlateDark950 else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "P2P Angebote",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (viewMode == 0) SlateDark950 else TextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (viewMode == 1) EmeraldAccent else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewMode = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = if (viewMode == 1) SlateDark950 else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Transaktionen (${transactions.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (viewMode == 1) SlateDark950 else TextSecondary
                        )
                    }
                }
            }
        }

        if (viewMode == 0) {
            // Explanatory Protocol Split Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark900)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Shield,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AUTOMATISCHER 90% / 10% DIRECT-SPLIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "90% des USDT-Preises fließen sofort an den Verkäufer. 10% gehen direkt in den MTK-Liquiditätspool. Reiner P2P-Handel ohne Zwischenverwahrung (BaFin/Finma-konform).",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Modular Ecosystem Highlight Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldAdmin.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark950)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = GoldAdmin,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MODULARES KAUF-ÖKOSYSTEM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldAdmin,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Vollkommen modular: Kaufe nur die 3 Taschen, nur das Tandem-Dreirad mit 250L Heckbox zwischen den zwei Rädern, nur den Luxus-Katzenboxen-Käfig (für 2 Katzen) oder den Inhalt der Taschen einzeln!",
                            fontSize = 11.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Category Filter Chips & Create Listing Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILTER & KATEGORIEN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Inserieren", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf(
                        "ALL" to "Alle Produkte",
                        "BAGS" to "Die 3 Taschen",
                        "TANDEM_TRIKE" to "Tandem & Heckbox",
                        "CAT_LUXURY" to "Katzen-Käfig (2 Katzen)",
                        "BAG_CONTENTS" to "Inhalt & Zubehör",
                        "EXPEDITION_SET" to "Komplett-Sets"
                    )
                    items(categories) { (key, label) ->
                        val isSelected = selectedCategory == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = key },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanNeonPrimary,
                                selectedLabelColor = SlateDark950,
                                containerColor = CardSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) CyanNeonPrimary else CardBorder
                            )
                        )
                    }
                }
            }

            // Product Listings Cards
            items(filteredListings) { item ->
                val sellerCut = item.priceUsdt * 0.90
                val protocolCut = item.priceUsdt * 0.10
                val isOwnListing = item.sellerAddress == activeAccount?.address

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(SlateDark950, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = item.category.replace("_", " "),
                                    color = CyanNeonLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "Bestand: ${item.stock} Stk",
                                color = if (item.stock > 0) EmeraldAccent else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.description,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Seller & Provenance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Verkäufer: @${item.sellerUsername} (${item.sellerAddress.take(6)}...)",
                                fontSize = 10.sp,
                                color = TextMuted,
                                fontFamily = FontFamily.Monospace
                            )
                            if (item.necTokenId != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("NEC-Blueprint", color = EmeraldAccent, fontSize = 10.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Split Preview Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateDark950, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Preis:", color = TextSecondary, fontSize = 12.sp)
                                Text("${"%.2f".format(item.priceUsdt)} USDT", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("├─ 90% Verkäufer:", color = TextMuted, fontSize = 10.sp)
                                Text("${"%.2f".format(sellerCut)} USDT", color = EmeraldAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("└─ 10% MTK-Liquidität:", color = TextMuted, fontSize = 10.sp)
                                Text("+${"%.2f".format(protocolCut)} USDT", color = GoldAdmin, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.buyMarketplaceItem(item) },
                            enabled = !item.isSoldOut && item.stock > 0 && !isOwnListing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanNeonPrimary,
                                contentColor = SlateDark950,
                                disabledContainerColor = SlateDark800,
                                disabledContentColor = TextMuted
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isOwnListing -> "Eigenes Angebot"
                                    item.isSoldOut -> "Ausverkauft"
                                    else -> "Treuhandlos Kaufen (${"%.2f".format(item.priceUsdt)} USDT)"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            // View Completed Transactions History
            if (transactions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Noch keine Transaktionen im Netzwerk", fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Kaufen Sie eine Komponente im Marktplatz, um den Smart Contract 90/10 Split live zu testen.", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(transactions) { tx ->
                    val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(tx.timestamp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTxReceipt = tx }
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tx.listingTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${"%.2f".format(tx.totalUsdt)} USDT",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = EmeraldAccent
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Käufer: @${tx.buyerUsername} → Verkäufer: @${tx.sellerUsername}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Text(dateStr, fontSize = 10.sp, color = TextMuted)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SlateDark950, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("90%: +${"%.2f".format(tx.sellerCutUsdt)} USDT", color = EmeraldAccent, fontSize = 10.sp)
                                Text("10% LP: +${"%.2f".format(tx.liquidityCutUsdt)} USDT", color = GoldAdmin, fontSize = 10.sp)
                                Text("Details anzeigen ›", color = CyanNeonPrimary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Receipt Dialog
    if (selectedTxReceipt != null) {
        TxReceiptDialog(
            tx = selectedTxReceipt!!,
            onDismiss = { selectedTxReceipt = null }
        )
    }

    // Modal Create Listing Dialog
    if (showCreateDialog) {
        val userOwnedCerts = certificates.filter { it.ownerAddress == activeAccount?.address }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = CardSurface,
            title = {
                Text(
                    text = "P2P Angebot einstellen",
                    color = CyanNeonPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Titel der Komponente") },
                        placeholder = { Text("z.B. Maßgeschneiderte Planen-Tasche") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanNeonPrimary, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newDescription,
                        onValueChange = { newDescription = it },
                        label = { Text("Beschreibung & Technische Daten") },
                        placeholder = { Text("z.B. Genähte Segeltuchtasche mit YKK-Reißverschluss") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanNeonPrimary, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("Preis in USDT") },
                        placeholder = { Text("z.B. 150") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanNeonPrimary, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Optional attach NEC blueprint
                    if (userOwnedCerts.isNotEmpty()) {
                        Text("Eigenes NEC-Zertifikat als Blueprint verknüpfen (Optional):", color = TextSecondary, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(userOwnedCerts) { cert ->
                                val isSelected = selectedNecTokenId == cert.id
                                Box(
                                    modifier = Modifier
                                        .background(if (isSelected) CyanNeonPrimary else SlateDark950, RoundedCornerShape(6.dp))
                                        .clickable {
                                            selectedNecTokenId = if (isSelected) null else cert.id
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = cert.title.take(20) + "...",
                                        fontSize = 10.sp,
                                        color = if (isSelected) SlateDark950 else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedPrice = newPrice.toDoubleOrNull() ?: 100.0
                        if (newTitle.isNotBlank()) {
                            viewModel.createMarketplaceListing(
                                title = newTitle,
                                description = newDescription.ifBlank { "Hochwertige P2P-Modulkomponente" },
                                category = newCategory,
                                priceUsdt = parsedPrice,
                                stock = 5,
                                necTokenId = selectedNecTokenId
                            )
                            showCreateDialog = false
                            newTitle = ""
                            newDescription = ""
                            newPrice = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950)
                ) {
                    Text("Jetzt Inserieren", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Abbrechen", color = TextMuted)
                }
            }
        )
    }
}
