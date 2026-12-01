package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NecCertificateCard
import com.example.ui.components.TentCanvasView
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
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
import com.example.viewmodel.TentConfig

@Composable
fun ConstructorScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val tentConfig by viewModel.tentConfig.collectAsState()
    val activeAccount by viewModel.activeAccount.collectAsState()
    val allCertificates by viewModel.certificates.collectAsState()

    var activeViewTab by remember { mutableStateOf(0) } // 0 = Konfigurator, 1 = Meine NEC Zertifikate

    val userCerts = allCertificates.filter { it.ownerAddress == activeAccount?.address }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Sub-nav: Configurator vs Minted Certificates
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
                            if (activeViewTab == 0) CyanNeonPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeViewTab = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "3D KI-Konstruktor",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (activeViewTab == 0) SlateDark950 else TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (activeViewTab == 1) EmeraldAccent else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeViewTab = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Soulbound NECs (${userCerts.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (activeViewTab == 1) SlateDark950 else TextSecondary
                    )
                }
            }
        }

        if (activeViewTab == 0) {
            // 1. Visual 3D Canvas Rendering
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3x3x2.60m MODULZELT & SYSTEM RENDERING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeonLight,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = "AI-Renderer v2.4",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TentCanvasView(config = tentConfig)
                }
            }

            // 2. Technical Specs HUD
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricBox(
                        title = "Gewicht",
                        value = "${"%.1f".format(tentConfig.totalWeightKg)} kg",
                        icon = Icons.Default.Speed,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricBox(
                        title = "Aufbauzeit",
                        value = "${"%.1f".format(tentConfig.pitchTimeMinutes)} min",
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricBox(
                        title = "Windstabilität",
                        value = "Bft ${tentConfig.windRatingBeaufort}",
                        icon = Icons.Default.Air,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Pack size notice & 250L Heckbox
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark950),
                    border = BorderStroke(1.dp, GoldAdmin.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = GoldAdmin, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DIE 3 MARKEN-TASCHEN (CORDURA 1000D)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = GoldAdmin,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text("250L Heckbox: 90x65x35cm", fontSize = 10.sp, color = CyanNeonPrimary, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Modulares System: Tasche 1 (nur Außenhaut), Tasche 2 (aufblasbares Exoskelett) und Tasche 3 (Stangen, falls man kein aufblasbares Modell möchte). Passen perfekt in die Heckbox des Dreirad-Tandems zwischen den zwei Rädern – darauf der Luxus-Katzenboxen-Käfig!",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        tentConfig.bags.forEach { bag ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(SlateDark900, RoundedCornerShape(10.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bag.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (bag.bagNumber == 1) GoldAdmin else if (bag.bagNumber == 2) CyanNeonPrimary else EmeraldAccent
                                    )
                                    Text(
                                        text = "${bag.weightKg} kg • ${bag.dimensionsCm}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                                Text(text = bag.subtitle, fontSize = 10.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                bag.items.forEach { item ->
                                    Row(modifier = Modifier.padding(vertical = 1.dp)) {
                                        Text("• ", color = CyanNeonPrimary, fontSize = 10.sp)
                                        Text(text = item, fontSize = 10.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.selectTab(2) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAdmin, contentColor = SlateDark950),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Taschen, Dreirad & Katzenkäfig im Markt kaufen", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // 3. Module Selector: Canvas Membrane
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "1. ZELTHAUT (AUSSENMEMBRANE)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CyanNeonPrimary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        TentConfig.CanvasType.values().forEach { canvasOption ->
                            val isSelected = tentConfig.canvasType == canvasOption
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        if (isSelected) SlateDark800 else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) CyanNeonPrimary else CardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.updateTentCanvas(canvasOption) }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = canvasOption.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                    Text(
                                        text = "${canvasOption.weightGsm} g/m² • ${canvasOption.tearProofN}N Reißfestigkeit (Kratzfest) • ${"%.1f".format(canvasOption.weightKg)} kg",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = CyanNeonPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Module Selector: Frame Architecture (Tasche 2 vs Tasche 3)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "2. TRÄGER- & GESTÄNGESYSTEM",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CyanNeonPrimary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        TentConfig.FrameType.values().forEach { frameOption ->
                            val isSelected = tentConfig.frameType == frameOption
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        if (isSelected) SlateDark800 else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) CyanNeonPrimary else CardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.updateTentFrame(frameOption) }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = frameOption.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                    Text(
                                        text = "Aufbau: ${frameOption.pitchTimeMin} min • Windfest bis ${frameOption.windMaxKmh} km/h • ${frameOption.weightKg} kg",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = CyanNeonPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Cat Safety Airlock & Extension Toggles
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "3. KATZEN-SCHLEUSE & TRIKE-EXTRAS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = EmeraldAccent,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Cat Airlock Switch
                        ToggleRow(
                            title = "3-türige Katzen-Sicherheitsschleuse",
                            subtitle = "Ausbruchsichere Schleuse mit Edelstahl-Mikronetz & Magnetverschluss",
                            checked = tentConfig.hasCatAirlock3Doors,
                            onCheckedChange = { viewModel.toggleCatAirlock(it) },
                            icon = Icons.Default.Pets
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Solar Roof Switch
                        ToggleRow(
                            title = "120W Flexible Solar-Dachintegration",
                            subtitle = "Direktladung für den 48V LiFePO4-Akku der Trike-Katzenbox",
                            checked = tentConfig.hasSolarRoof120W,
                            onCheckedChange = { viewModel.toggleSolarRoof(it) },
                            icon = Icons.Default.WbSunny
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 550g/m² PVC-LKW-Plane Wannenboden Switch
                        ToggleRow(
                            title = "550g/m² PVC-LKW-Wannenboden (15cm Stehwasserkante)",
                            subtitle = "Katzensichere Bodenwanne mit 15cm Stehwasserkante (1.47 kPa Hydrostatik)",
                            checked = tentConfig.hasPvcTubFloor15cm,
                            onCheckedChange = { viewModel.togglePvcTubFloor(it) },
                            icon = Icons.Default.Security
                        )
                    }
                }
            }

            // 6. Action Button: Mint Soulbound NEC Certificate
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(CyanNeonPrimary, EmeraldAccent, GoldAdmin)),
                            RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark950)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAdmin)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KRYPTO-URHEBERSCHAFT PRÄGEN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GoldAdmin,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Prägt ein unübertragbares Soulbound-Zertifikat (NEC) auf Ihre Wallet. Dient als dezentraler, fälschungssicherer Nachweis Ihrer Urheberschaft über diese Konfiguration.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val title = "RFOF 3x3 Modul [${tentConfig.canvasType.weightGsm}g + ${tentConfig.frameType.bagLabel}]"
                                viewModel.mintNecSbt(title = title, category = "CANVAS_TENT")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("NEC Soulbound Token Jetzt Prägen", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            // View Minted Soulbound Certificates
            if (userCerts.isEmpty()) {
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
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Noch keine NEC-Zertifikate geprägt",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Konstruieren Sie oben ein Zelt- oder Trike-Modul und klicken Sie auf 'NEC Soulbound Token Prägen'.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(userCerts) { cert ->
                    NecCertificateCard(cert = cert)
                }
            }
        }
    }
}

@Composable
private fun SpecMetricBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SlateDark950, RoundedCornerShape(10.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = CyanNeonPrimary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(title, color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateDark900, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                Text(subtitle, fontSize = 10.sp, color = TextMuted)
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SlateDark950,
                checkedTrackColor = EmeraldAccent,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SlateDark800
            )
        )
    }
}
