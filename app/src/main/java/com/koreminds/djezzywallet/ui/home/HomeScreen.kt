package com.koreminds.djezzywallet.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.KycLevel
import com.koreminds.djezzywallet.ui.components.QuickActionButton
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.TransactionRow
import com.koreminds.djezzywallet.ui.components.WalletCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.NavyBlue

@Composable
fun HomeScreen(
    navController: NavController,
    vm: HomeViewModel = hiltViewModel()
) {
    val wallet by vm.wallet.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val balance = wallet?.balance ?: 0L
    val kyc = wallet?.kyc ?: KycLevel.LEVEL_1
    val firstName = wallet?.userName?.substringBefore(' ') ?: ""

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(NavyBlue),
                    contentAlignment = Alignment.Center
                ) { Text("KB", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
                Column {
                    Text("Bonjour", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(firstName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    Icons.Rounded.Notifications, null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp).align(Alignment.Center)
                )
                Box(
                    Modifier.size(8.dp).clip(CircleShape).background(DjezzyRed)
                        .align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        WalletCard(
            balance = balance,
            kyc = kyc,
            onUpgradeClick = { navController.navigate(Screen.KycOverview.route) },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(20.dp))

        // Quick actions
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(Icons.Rounded.Send, "Envoyer", { navController.navigate(Screen.SendContacts.route) }, Modifier.weight(1f))
            QuickActionButton(Icons.Rounded.Bolt, "Flexy", { navController.navigate(Screen.Recharge.route) }, Modifier.weight(1f))
            QuickActionButton(Icons.Rounded.Receipt, "Factures", { navController.navigate(Screen.Bills.route) }, Modifier.weight(1f))
            QuickActionButton(Icons.Rounded.QrCodeScanner, "Scanner", { navController.navigate(Screen.QrScan.route) }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // Remittance card
        Box(
            Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NavyBlue)
                .clickableNoIndication { navController.navigate(Screen.Remittance.route) }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) { Text("🇫🇷", fontSize = 18.sp) }
                Column(Modifier.weight(1f)) {
                    Text("Reçu de Paris", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text("+ 14 800 DZD", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Fatima Boudiaf · €100", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Recent activity
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("Activité récente")
            Text(
                "Tout voir",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DjezzyRed,
                modifier = Modifier.clickableNoIndication { navController.navigate(Screen.Transactions.route) }
            )
        }
        Spacer(Modifier.height(8.dp))
        SurfaceCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            Column {
                recent.forEachIndexed { i, tx ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    TransactionRow(tx)
                }
                if (recent.isEmpty()) {
                    Text(
                        "Aucune transaction pour l'instant.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(40.dp))
    }
}
