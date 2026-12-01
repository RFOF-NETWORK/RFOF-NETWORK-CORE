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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VibrationCanvasView
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanNeonLight
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAdmin
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateDark800
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RfofViewModel

@Composable
fun CatBoxScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val networkState by viewModel.networkState.collectAsState()
    val waveform by viewModel.vibrationWaveform.collectAsState()
    val gForce by viewModel.currentGForce.collectAsState()
    val batterySoc by viewModel.batterySoc.collectAsState()
    val batteryVolts by viewModel.batteryVoltage.collectAsState()
    val powerWatts by viewModel.currentPowerWatts.collectAsState()

    val currentTemp = networkState?.catBoxCurrentTemp ?: 21.4f
    val targetTemp = networkState?.catBoxTargetTemp ?: 21.5f
    val isCooling = networkState?.catBoxCoolingMode ?: true
    val fanSpeed = networkState?.catBoxFanSpeed ?: 2
    val vibrationMode = networkState?.catBoxVibrationMode ?: "Eco-Glide"
    val isLocked = networkState?.catBoxSafetyLock ?: true
    val whiteNoise = networkState?.catBoxWhiteNoise ?: true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Cat Comfort Status Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, EmeraldAccent, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark900)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(EmeraldAccent.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, EmeraldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Pets, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LUXUS-KATZENBOXEN-KÄFIG (FÜR 2 KATZEN)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = EmeraldAccent,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "2 Katzen anwesend • Wohlbefinden: 99%",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "Auf 4 Luftstoßdämpfern direkt über der 250L Heckbox zwischen den Rädern",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(if (isLocked) EmeraldAccent else RoseAlert, RoundedCornerShape(8.dp))
                            .clickable { viewModel.toggleSafetyLock(!isLocked) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = SlateDark950,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isLocked) "VERRIEGELT" else "ENTRIEGELT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateDark950
                            )
                        }
                    }
                }
            }
        }

        // 1. 48V LiFePO4 Main Power Telemetry Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = GoldAdmin, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "48V LiFePO4 ENERGIE-TELEMETRIE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GoldAdmin,
                                letterSpacing = 1.sp
                            )
                        }

                        Text(
                            text = "16S Smart-BMS",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Battery Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kapazität: $batterySoc%", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        Text("${"%.1f".format(powerWatts)} W Entladung", color = CyanNeonLight, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { batterySoc / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (batterySoc > 20) EmeraldAccent else RoseAlert,
                        trackColor = SlateDark800
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 48V -> 12V Step-Down converter metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryMiniCard(
                            label = "Hauptpack",
                            value = "${"%.2f".format(batteryVolts)} V",
                            sub = "48V Nominal",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMiniCard(
                            label = "12V Wandler",
                            value = "12.4 V / 8.5 A",
                            sub = "96.4% Effizienz",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMiniCard(
                            label = "Solar-Puffer",
                            value = "120 W Roof",
                            sub = "+2.4 A Input",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Dual-Zone 12V Climate Control
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Thermostat, contentDescription = null, tint = CyanNeonPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "12V KLIMATISIERUNG (PELTIER / PTC)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CyanNeonPrimary,
                                letterSpacing = 1.sp
                            )
                        }

                        // Mode Selector (Cooling vs Heating)
                        Row(
                            modifier = Modifier
                                .background(SlateDark950, RoundedCornerShape(8.dp))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isCooling) CyanNeonPrimary else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { viewModel.toggleCoolingMode(true) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Default.AcUnit,
                                    contentDescription = "Cooling",
                                    tint = if (isCooling) SlateDark950 else TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (!isCooling) GoldAdmin else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { viewModel.toggleCoolingMode(false) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Default.WbSunny,
                                    contentDescription = "Heating",
                                    tint = if (!isCooling) SlateDark950 else TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Temp Readout HUD
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Innen-Temperatur", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = "${"%.1f".format(currentTemp)} °C",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Ziel-Sollwert", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = "${"%.1f".format(targetTemp)} °C",
                                color = if (isCooling) CyanNeonPrimary else GoldAdmin,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = targetTemp,
                        onValueChange = { viewModel.updateCatBoxTargetTemp(it) },
                        valueRange = 16.0f..28.0f,
                        steps = 23,
                        colors = SliderDefaults.colors(
                            thumbColor = if (isCooling) CyanNeonPrimary else GoldAdmin,
                            activeTrackColor = if (isCooling) CyanNeonPrimary else GoldAdmin,
                            inactiveTrackColor = SlateDark800
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Fan Speed Selector & Filter Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Air, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lüfterstufe: ", color = TextSecondary, fontSize = 12.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(0 to "Aus", 1 to "Leise", 2 to "Medium", 3 to "Max").forEach { (spd, label) ->
                                val isSelected = fanSpeed == spd
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) CyanNeonPrimary else SlateDark950,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { viewModel.setFanSpeed(spd) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) SlateDark950 else TextMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Luftfilter: HEPA H13 + Aktivkohle • Luftfeuchte: 48% RH", color = TextMuted, fontSize = 10.sp)
                }
            }
        }

        // 3. Active Vibration Damping & Oscilloscope
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Vibration, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AKTIVE VIBRATIONSDÄMPFUNG",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = EmeraldAccent,
                                letterSpacing = 1.sp
                            )
                        }

                        Text(
                            text = "Trike-Fahrwerk",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Oscilloscope Canvas View
                    VibrationCanvasView(
                        waveform = waveform,
                        currentGForce = gForce,
                        vibrationMode = vibrationMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Dämpfungs-Algorithmus:", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    // Suspension mode buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Soft Purr", "Eco-Glide", "Gravel", "Off-Road").forEach { mode ->
                            val isSelected = vibrationMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) EmeraldAccent else SlateDark950,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) EmeraldAccent else CardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setVibrationMode(mode) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) SlateDark950 else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Acoustic Comfort & Calming White-Noise
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Hearing, contentDescription = null, tint = CyanNeonLight, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Katzengerechte Akustik (Frequenz-Maskierung)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                            Text("Unterdrückt Fahrbahngeräusche via 432Hz Rosa-Rauschen", fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    Switch(
                        checked = whiteNoise,
                        onCheckedChange = { viewModel.toggleWhiteNoise(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SlateDark950,
                            checkedTrackColor = CyanNeonPrimary,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SlateDark800
                        )
                    )
                }
            }
        }

        // 5. Serieller Hybrid-Antrieb: 14-Gang Rohloff Generator & 12-Gang Pinion MGU
        item {
            val cadence by viewModel.cadenceRpm.collectAsState()
            val rohloffGear by viewModel.rohloffGear.collectAsState()
            val pinionGear by viewModel.pinionGear.collectAsState()
            val genWatts by viewModel.generatorWatts.collectAsState()
            val torqueNm by viewModel.motorTorqueNm.collectAsState()
            val trikeSpeed by viewModel.trikeSpeedKmh.collectAsState()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = GoldAdmin, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SERIELLER HYBRID-ANTRIEB",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GoldAdmin,
                                letterSpacing = 1.sp
                            )
                        }
                        Text("CAN: 0x32A / 0x11B", fontSize = 10.sp, color = CyanNeonPrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tretlager-Generator entkoppelt • Rein elektrischer Hinterrad-Vortrieb (48V LiFePO4)",
                        fontSize = 10.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Rohloff Generator Box
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(SlateDark950, RoundedCornerShape(12.dp))
                                .border(1.dp, GoldAdmin.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text("14-GANG ROHLOFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAdmin)
                            Text("Generator-Tretlager", fontSize = 9.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("$cadence U/min", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("+${"%.0f".format(genWatts)} W Input", fontSize = 11.sp, color = EmeraldAccent, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Gang: $rohloffGear", fontSize = 10.sp, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(SlateDark800, CircleShape)
                                            .clickable { viewModel.setRohloffGear(rohloffGear - 1) },
                                        contentAlignment = Alignment.Center
                                    ) { Text("-", color = TextPrimary, fontSize = 12.sp) }
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(GoldAdmin, CircleShape)
                                            .clickable { viewModel.setRohloffGear(rohloffGear + 1) },
                                        contentAlignment = Alignment.Center
                                    ) { Text("+", color = SlateDark950, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }

                        // Pinion MGU Box
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(SlateDark950, RoundedCornerShape(12.dp))
                                .border(1.dp, CyanNeonPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text("12-GANG PINION MGU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanNeonLight)
                            Text("Hinterrad-Motor", fontSize = 9.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${"%.1f".format(trikeSpeed)} km/h", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${"%.1f".format(torqueNm)} Nm Schub", fontSize = 11.sp, color = CyanNeonLight, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Gang: $pinionGear", fontSize = 10.sp, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(SlateDark800, CircleShape)
                                            .clickable { viewModel.setPinionGear(pinionGear - 1) },
                                        contentAlignment = Alignment.Center
                                    ) { Text("-", color = TextPrimary, fontSize = 12.sp) }
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(CyanNeonPrimary, CircleShape)
                                            .clickable { viewModel.setPinionGear(pinionGear + 1) },
                                        contentAlignment = Alignment.Center
                                    ) { Text("+", color = SlateDark950, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TelemetryMiniCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SlateDark950, RoundedCornerShape(10.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Text(label, color = TextMuted, fontSize = 9.sp)
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(sub, color = TextSecondary, fontSize = 9.sp)
    }
}
