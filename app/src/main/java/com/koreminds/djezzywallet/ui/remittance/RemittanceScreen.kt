package com.koreminds.djezzywallet.ui.remittance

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.NavyBlue
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.util.Money

@Composable
fun RemittanceScreen(nav: NavController) {
    ScreenScaffold(
        title = "Transfert reçu",
        onBack = { nav.popBackStack() },
        bottomBar = { PrimaryButton("Voir l'historique", onClick = { nav.navigate(Screen.Transactions.route) }) }
    ) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            // Gradient hero
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(NavyBlue, Color(0xFF1B5E91))))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("🇫🇷", fontSize = 22.sp)
                        Text("→", color = Color.White.copy(alpha = 0.6f), fontSize = 18.sp)
                        Text("🇩🇿", fontSize = 22.sp)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("MONTANT REÇU",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("+ ${Money.amount(14_800)}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.size(6.dp))
                        Text("DZD", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("≈ €100.00 EUR · partenaire Wise",
                        color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(NavyBlue),
                            contentAlignment = Alignment.Center
                        ) { Text("FB", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                        Column(Modifier.weight(1f)) {
                            Text("Fatima Boudiaf", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Paris, France", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Mère", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Envoi", "€100.00")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Taux", "1 EUR = 148.00 DZD")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Frais Djezzy.pay", "Gratuit")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Vous recevez", Money.dzd(14_800), boldValue = true)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(SuccessGreen))
                Text("Crédité instantanément · Réf DJZ-REM-884221",
                    fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, boldValue: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.SemiBold)
    }
}
