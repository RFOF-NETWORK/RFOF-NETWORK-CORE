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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun DocumentationScreen(
    viewModel: RfofViewModel,
    modifier: Modifier = Modifier
) {
    val activeAccount by viewModel.activeAccount.collectAsState()
    var selectedSection by remember { mutableStateOf("ALL") }

    val sections = listOf(
        "ALL" to "Gesamt-Übersicht",
        "BAGS" to "Die 3 Taschen",
        "TRIKE" to "Tandem & Heckbox",
        "CAT" to "2-Katzen-Käfig",
        "MARKET" to "Modulares Kaufen",
        "ACCOUNT" to "Account & Wallet",
        "NEC" to "Krypto & Urheberschaft"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Header
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(CyanNeonPrimary, GoldAdmin, EmeraldAccent)),
                        RoundedCornerShape(18.dp)
                    ),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark950)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = GoldAdmin,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "RFOF-DOKUMENTATION",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = TextPrimary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Offizieller Leitfaden für Gäste & Mitglieder",
                                    fontSize = 11.sp,
                                    color = CyanNeonLight
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(GoldAdmin.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                .border(1.dp, GoldAdmin.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "v2.6 DOCS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAdmin
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Dieses Dokument richtet sich an alle Interessenten: Besucher ohne Vorkenntnisse oder Account sowie registrierte Mitglieder mit aktiver Wallet. Es erklärt das modulare Gesamtsystem aus 3 Zelt-Taschen, Tandem-Dreirad mit 250L Heckbox, 2-Katzen-Luxuskäfig und die faire P2P-Ökonomie.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Account State Banner
                    if (activeAccount != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateDark900, RoundedCornerShape(12.dp))
                                .border(1.dp, EmeraldAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Eingeloggt als @${activeAccount?.username}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Rolle: ${activeAccount?.role} • Berechtigt zum Kaufen & Verkaufen",
                                            fontSize = 10.sp,
                                            color = EmeraldAccent
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { viewModel.selectTab(2) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeonPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyanNeonPrimary)
                                ) {
                                    Text("Markt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateDark900, RoundedCornerShape(12.dp))
                                .border(1.dp, GoldAdmin.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = null,
                                        tint = GoldAdmin,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Gastmodus: Kein Account erforderlich zum Lesen!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAdmin
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Du kannst alle Konstruktionen, Spezifikationen und Produkte frei einsehen. Wenn du etwas kaufen, eigene Module prägen oder verkaufen möchtest, kannst du mit 1 Klick deine dezentrale Wallet erstellen – ohne E-Mail, ohne KYC!",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.selectTab(0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Jetzt mit 1 Klick Wallet erstellen (Tab Wallet)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Horizontal Filter Categories
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { (key, label) ->
                    val isSelected = selectedSection == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSection = key },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanNeonPrimary,
                            selectedLabelColor = SlateDark950,
                            containerColor = SlateDark900,
                            labelColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) CyanNeonPrimary else CardBorder,
                            borderWidth = 1.dp
                        )
                    )
                }
            }
        }

        // 3. KAPITEL 1: Die 3 Taschen & Das Zelt-Haus
        if (selectedSection == "ALL" || selectedSection == "BAGS") {
            item {
                DocChapterCard(
                    chapterNum = "01",
                    title = "DIE 3 ZELT-TASCHEN (CORDURA 1000D)",
                    icon = Icons.Default.Build,
                    accentColor = GoldAdmin
                ) {
                    Text(
                        text = "Das Zelt-Haus (3.00 x 3.00 x 2.60m mit 1.00m Giebel) wurde physikalisch und ergonomisch auf exakt drei Duffle-Bags (je 65 x 30 x 35 cm) aufgeteilt. Jede Tasche wiegt unter 14.5 kg und lässt sich von einer einzelnen Person mühelos heben:",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "🎒 TASCHE 1: NUR AUSSENHAUT ZELT-HAUS (14.5 kg)",
                        subtitle = "Material: Cordura 1000D Duffle • 340g TenCate Baumwoll-Canvas",
                        color = GoldAdmin,
                        content = "Beinhaltet ausschließlich die wetterfeste Außenhaut: 56 m² schwerer TenCate Baumwoll-Canvas (340g/m²) für Dach, Wände und Giebel. Atmungsaktiv, verhindert Kondenswasserbildung und bietet mit 480 N Scherfestigkeit absoluten Schutz gegen Katzenkrallen. Enthält zudem den 550g/m² PVC-Wannenboden mit 15cm Stehwasserkante, die 3-türige Katzen-Sicherheitsschleuse mit Edelstahl-Mikronetz, den feuerfesten Ofenrohr-Durchlass und YKK-10 Trenn-Reißverschlüsse."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "🎒 TASCHE 2: AUFBLASBARES EXOSKELETT (13.8 kg)",
                        subtitle = "Material: Cordura 1000D Duffle • Drop-Stitch TPU-Hochdruckträger",
                        color = CyanNeonPrimary,
                        content = "Das aufblasbare Trägerskelett des Zelt-Hauses. Drop-Stitch Luftkammern (0.75 bar Nenndruck) ermöglichen einen werkzeuglosen Schnellaufbau in nur 4.5 Minuten ohne eine einzige Metallstange. Inklusive Hochdruck-Doppelhubpumpe mit analogem Manometer, Überdruck-Sicherheitsventil und TPU-Vulkanisier-Reparaturset."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "🎒 TASCHE 3: STANGEN-GESTÄNGE (ALTERNATIV-MODELL) (14.2 kg)",
                        subtitle = "Material: Cordura 1000D mit integrierter PE-HD Bodenplatte",
                        color = EmeraldAccent,
                        content = "Alternatives, starres 30mm Aluminium-Teleskopgestänge (7075-T6 Luftfahrt-Alu, Segmente max. 65cm) mit Massivstahl-Gussfittings (T-Verbinder und Firstkreuze) sowie 12 geschmiedeten Felsboden-T-Heringen. Gedacht für alle, die das aufblasbare Exoskelett-Modell NICHT NUTZEN ODER NICHT KAUFEN MÖCHTEN (oder als mechanischen Orkanschild bis 115+ km/h). Die integrierte PE-HD Bodenplatte verhindert das Durchscheuern der Tasche durch spitze Metallrohre."
                    )
                }
            }
        }

        // 4. KAPITEL 2: Tandem-Dreirad & 250L Heckbox
        if (selectedSection == "ALL" || selectedSection == "TRIKE") {
            item {
                DocChapterCard(
                    chapterNum = "02",
                    title = "TANDEM-DREIRAD MIT 250L HECKBOX",
                    icon = Icons.Default.Speed,
                    accentColor = CyanNeonPrimary
                ) {
                    Text(
                        text = "Das Expeditions-Fahrzeug ist ein maßgeschneidertes Pärchen-Dreirad (Tandem-Trike) mit seriellem Hybrid-Antrieb. Es löst das typische Platz- und Lastenproblem von Reiserädern:",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "🚲 DIE 250-LITER-HECKBOX ZWISCHEN DEN RÄDERN",
                        subtitle = "Exakte Maße: 90 cm Breite x 65 cm Tiefe x 45 cm Höhe (263 L Brutto)",
                        color = CyanNeonPrimary,
                        content = "Die Heckbox sitzt passgenau auf der breiten 98cm Hinterachse zwischen den beiden Laufrädern. Die drei Taschen (je 30cm Breite) liegen NEBENEINANDER in der Box (3 x 30cm = 90cm Breite). Das Netto-Packvolumen der drei Taschen beträgt 205 Liter. Es verbleiben ca. 50 Liter Restvolumen für Schlafsäcke, Decken und Verpflegung."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "⚡ SERIELLER HYBRIDANTRIEB & ENERGIE",
                        subtitle = "Rohloff Generator (Front) • Pinion MGU (Heck) • 48V LiFePO4 Akkus",
                        color = EmeraldAccent,
                        content = "Keine anfällige lange Kette zwischen den Fahrern: Beide Fahrer treten in unabhängige Generatoren. Der Strom fließt in die zentrale 48V LiFePO4 Batteriebank und treibt den Hinterachs-Motor an. Auf dem Zeltdach installierte flexible 120W Solarpanels laden die Akkus im Standautarkie-Betrieb."
                    )
                }
            }
        }

        // 5. KAPITEL 3: Der Luxus-Katzenkäfig (für 2 Katzen)
        if (selectedSection == "ALL" || selectedSection == "CAT") {
            item {
                DocChapterCard(
                    chapterNum = "03",
                    title = "LUXUS-KATZENBOXEN-KÄFIG (FÜR 2 KATZEN)",
                    icon = Icons.Default.Pets,
                    accentColor = EmeraldAccent
                ) {
                    Text(
                        text = "Katzen sind hochempfindlich gegenüber Vibrationen, Zugluft und Hitzestau. Daher ist die Katzenbox kein billiger Korb, sondern ein aktives Umwelt- und Komfortmodul:",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "🐱 4-FACHE LUFTFEDERUNG ÜBER DER HECKBOX",
                        subtitle = "Montage: Direkt über der 250L Heckbox zwischen den zwei Rädern",
                        color = EmeraldAccent,
                        content = "Die Katzenbox schwebt auf vier einstellbaren Luftstoßdämpfern direkt über der Gepäckbox zwischen den Hinterrädern. Fahrbahnstöße und Kopfsteinpflaster-Vibrationen werden auf unter ±0.045 G gedämpft, sodass die beiden Katzen stressfrei schlafen können."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "❄️ AKTIVE CAN-BUS KLIMATISIERUNG & SICHT",
                        subtitle = "Peltier-Kühlung • Flüsterlüfter • UV-Makrolon-Panoramafenster",
                        color = CyanNeonPrimary,
                        content = "Gesteuert über den Fahrzeug-CAN-Bus: Sensoren überwachen Temperatur (Ziel: 21.5°C), Luftfeuchtigkeit und CO2-Gehalt. Bei Hitze kühlt ein Peltier-Element, bei Kälte heizt ein PTC-Wärmer. Akustisch entkoppelte Flüsterlüfter (24 dB) sorgen für Frischluft. Getöntes UV-Makrolon-Sicherheitsglas bietet Panoramasicht ohne Sonnenbrandgefahr."
                    )
                }
            }
        }

        // 6. KAPITEL 4: Modulares Kaufen & 90/10 Fair-Split
        if (selectedSection == "ALL" || selectedSection == "MARKET") {
            item {
                DocChapterCard(
                    chapterNum = "04",
                    title = "MODULARES KAUFSYSTEM & P2P-MARKTPLATZ",
                    icon = Icons.Default.Storefront,
                    accentColor = GoldAdmin
                ) {
                    Text(
                        text = "Niemand muss ein teures Komplettsystem kaufen! Unser System ist radikal modular aufgebaut – du kaufst exakt das, was du benötigst:",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "🛒 WAS KANN MAN KAUFEN?",
                        subtitle = "Volle Flexibilität im Marktplatz (Tab 'Markt')",
                        color = GoldAdmin,
                        content = "1. Nur die 3 Taschen (oder einzeln: nur Tasche 1, nur Tasche 2 oder nur Tasche 3)\n2. Nur das Tandem-Dreirad mit 250L Heckbox\n3. Nur den Luxus-Katzenboxen-Käfig (für 2 Katzen)\n4. Den Inhalt der Taschen separat als Ersatzteile (z.B. nur die Canvas-Membran, nur den PVC-Boden, nur die Pumpe oder nur die Alu-Stangen)\n5. Das schlüsselfertige Komplett-Expeditionspaket (Fahrzeug + Heckbox + Katzenkäfig + 3 Taschen)"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "⚖️ DER 90/10 FAIR-SPLIT",
                        subtitle = "90% an den Hersteller/Verkäufer • 10% in den Liquiditätspool",
                        color = CyanNeonPrimary,
                        content = "Im Gegensatz zu zentralen Plattformen, die bis zu 30-50% Provision abziehen, fließen 90% des USDT-Kaufpreises sofort und ohne Treuhänder-Verzug an die Wallet des Herstellers/Sellers. 10% fließen unwiderruflich in den dezentralen Liquiditätspool des MTK/RFOF Tokens, wovon die gesamte Community profitiert."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.selectTab(2) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAdmin, contentColor = SlateDark950),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Jetzt den P2P-Marktplatz öffnen", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 7. KAPITEL 5: Account-Leitfaden (Gäste vs. Eingeloggte)
        if (selectedSection == "ALL" || selectedSection == "ACCOUNT") {
            item {
                DocChapterCard(
                    chapterNum = "05",
                    title = "ACCOUNT- & WALLET-LEITFADEN",
                    icon = Icons.Default.AccountCircle,
                    accentColor = CyanNeonPrimary
                ) {
                    Text(
                        text = "Wie funktioniert die Nutzung mit und ohne Account? Hier ist die genaue Gegenüberstellung:",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "👤 FÜR BESUCHER OHNE ACCOUNT (GASTMODUS)",
                        subtitle = "Sofort lesbar, 100% transparent, kein Login-Zwang",
                        color = TextPrimary,
                        content = "• Du kannst alle Zelt-Konstruktionen, Statik-Berechnungen und Materialspezifikationen frei ansehen.\n• Du kannst alle Produkte und Preise im Marktplatz studieren.\n• Du kannst die CAN-Bus Telemetrie der Katzenbox testen.\n• Du benötigst KEINE E-Mail, KEIN Passwort und musst KEINE persönlichen Daten preisgeben."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "🔑 EINE DEZENTRALE WALLET ERSTELLEN (IN 5 SEKUNDEN)",
                        subtitle = "Tab 'Wallet' öffnen • Benutzernamen eingeben • 'Neue Wallet Erstellen'",
                        color = CyanNeonPrimary,
                        content = "Mit einem Klick erzeugt die App lokal auf deinem Gerät ein kryptografisches Schlüsselpaar (secp256k1). Du erhältst deine persönliche 0x-Adresse und ein Startguthaben für Testtransaktionen. Du bist sofort startklar zum Kaufen, Verkaufen und Prägen von Urheberschafts-Zertifikaten."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "👑 FÜR REGISTRIERTE MITGLIEDER (EINGELOGGT)",
                        subtitle = "Voller Funktionsumfang der dezentralen Co-Creation",
                        color = EmeraldAccent,
                        content = "• Produkte direkt im Marktplatz mit USDT oder RFOF kaufen.\n• Eigene Angebote einstellen und 90% Erlös erhalten.\n• Token peer-to-peer an andere Mitglieder transferieren.\n• Im Konstruktor eigene Module entwerfen und als unveränderbares Soulbound-Zertifikat (NEC) auf deine Wallet prägen."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.selectTab(0) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeonPrimary, contentColor = SlateDark950),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Zur Wallet-Verwaltung wechseln", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 8. KAPITEL 6: Krypto & NEC Soulbound Urheberschaft
        if (selectedSection == "ALL" || selectedSection == "NEC") {
            item {
                DocChapterCard(
                    chapterNum = "06",
                    title = "KRYPTO-URHEBERSCHAFT & NEC-TOKEN",
                    icon = Icons.Default.Security,
                    accentColor = GoldAdmin
                ) {
                    Text(
                        text = "Wie schützt das RFOF-Netzwerk Erfinder und Konstrukteure vor Plagiaten und Konzern-Diebstahl?",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DocItemBox(
                        title = "🛡️ WAS IST EIN NEC SOULBOUND TOKEN?",
                        subtitle = "Non-Exchangeable Certificate (Unübertragbarer Eigentumsnachweis)",
                        color = GoldAdmin,
                        content = "Wenn du im Konstruktor (Tab 2) ein Zelt- oder Fahrzeugmodul konfigurierst und auf 'NEC Soulbound Token Jetzt Prägen' klickst, wird ein kryptografischer Hash deiner Konfiguration untrennbar an deine Wallet-Adresse gebunden. Dieses Zertifikat kann nicht weiterverkauft oder gestohlen werden – es belegt für immer deine Urheberschaft."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DocItemBox(
                        title = "📜 DIE PEER-SHIELD-LIZENZ (PPS-1.0)",
                        subtitle = "Schutz vor zentraler Verwertung und Patenttrollen",
                        color = CyanNeonLight,
                        content = "Alle Pläne und Konstruktionen unterliegen der proprietären PPS-1.0 Lizenz. Sie erlaubt allen Mitgliedern des Netzwerks die freie private Nutzung und den Bau für eigene Expeditionen, untersagt jedoch zentralen Intermediären und Konzernen die kommerzielle Monopolisierung."
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DocChapterCard(
    chapterNum: String,
    title: String,
    icon: ImageVector,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(accentColor.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, accentColor.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = chapterNum,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = accentColor.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun DocItemBox(
    title: String,
    subtitle: String,
    color: Color,
    content: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateDark900, RoundedCornerShape(10.dp))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = color
        )
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = content,
            fontSize = 11.sp,
            color = TextSecondary,
            lineHeight = 16.sp
        )
    }
}
