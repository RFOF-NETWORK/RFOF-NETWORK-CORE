package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.CatBoxScreen
import com.example.ui.screens.ConstructorScreen
import com.example.ui.screens.ContractCoreScreen
import com.example.ui.screens.DocumentationScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanNeonLight
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAdmin
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SlateDark800
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RfofViewModel
import com.example.viewmodel.UiEvent

class MainActivity : ComponentActivity() {

    private val viewModel: RfofViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val selectedTab by viewModel.selectedTab.collectAsState()
                val activeAccount by viewModel.activeAccount.collectAsState()

                LaunchedEffect(Unit) {
                    viewModel.eventFlow.collect { event ->
                        when (event) {
                            is UiEvent.ShowToast -> {
                                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                            }
                            is UiEvent.TxSuccess -> {
                                Toast.makeText(context, "Erfolg: Tx #${event.tx.txHash.take(8)}", Toast.LENGTH_SHORT).show()
                            }
                            is UiEvent.NecMinted -> {
                                Toast.makeText(context, "NEC #${event.cert.id} erfolgreich geprägt!", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = SlateDark950,
                    topBar = {
                        RfofTopBar(
                            activeUsername = activeAccount?.username ?: "Keine Wallet",
                            isAdmin = activeAccount?.role == "ADMIN",
                            onProfileClick = { viewModel.selectTab(0) }
                        )
                    },
                    bottomBar = {
                        RfofBottomBar(
                            selectedTab = selectedTab,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> WalletScreen(viewModel = viewModel)
                            1 -> ConstructorScreen(viewModel = viewModel)
                            2 -> MarketplaceScreen(viewModel = viewModel)
                            3 -> CatBoxScreen(viewModel = viewModel)
                            4 -> DocumentationScreen(viewModel = viewModel)
                            5 -> ContractCoreScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RfofTopBar(
    activeUsername: String,
    isAdmin: Boolean,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(SlateDark950)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Identity Brand
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(SlateDark900, RoundedCornerShape(10.dp))
                    .border(1.dp, CyanNeonPrimary, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RF",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = CyanNeonPrimary,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "RFOF-NETWORK",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Dezentrale Co-Creation",
                    fontSize = 10.sp,
                    color = CyanNeonLight
                )
            }
        }

        // Active Identity Pill
        Box(
            modifier = Modifier
                .background(SlateDark900, RoundedCornerShape(20.dp))
                .border(
                    1.dp,
                    if (isAdmin) GoldAdmin else CardBorder,
                    RoundedCornerShape(20.dp)
                )
                .clickable(onClick = onProfileClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(if (isAdmin) GoldAdmin else EmeraldAccent, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isAdmin) "👑 $activeUsername" else "@$activeUsername",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAdmin) GoldAdmin else TextPrimary
                )
            }
        }
    }
}

@Composable
fun RfofBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        containerColor = SlateDark950,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(0, "Wallet", Icons.Default.AccountBalanceWallet),
            Triple(1, "Konstruktor", Icons.Default.Build),
            Triple(2, "Markt", Icons.Default.Storefront),
            Triple(3, "Katzenbox", Icons.Default.Pets),
            Triple(4, "Dokumentation", Icons.Default.MenuBook),
            Triple(5, "Codebasis", Icons.Default.Code)
        )

        items.forEach { (index, label, icon) ->
            val isSelected = selectedTab == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(19.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SlateDark950,
                    selectedTextColor = CyanNeonPrimary,
                    indicatorColor = CyanNeonPrimary,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}
