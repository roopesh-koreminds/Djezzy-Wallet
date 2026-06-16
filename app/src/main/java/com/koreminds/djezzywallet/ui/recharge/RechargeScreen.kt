package com.koreminds.djezzywallet.ui.recharge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.repository.WalletRepository
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.Amber
import com.koreminds.djezzywallet.ui.theme.AmberSoft
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RechargeViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {
    suspend fun recharge(phone: String, amount: Long): String {
        return walletRepository.rechargeFlexy(phone, amount).reference.orEmpty()
    }
}

@Composable
fun RechargeScreen(
    nav: NavController,
    vm: RechargeViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf(1_000L) }
    val phone = "+213 555 12 34 56"
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }
    val presets = listOf(500L, 1_000L, 2_000L, 5_000L, 10_000L)

    ScreenScaffold(
        title = "Recharge Flexy",
        onBack = { nav.popBackStack() },
        bottomBar = {
            PrimaryButton(
                text = if (submitting) "Traitement…" else "Recharger ${Money.dzd(amount)}",
                enabled = !submitting && amount > 0,
                onClick = {
                    submitting = true
                    scope.launch {
                        val ref = vm.recharge(phone, amount)
                        nav.navigate(Screen.RechargeSuccess.create(ref, amount)) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                }
            )
        }
    ) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            // SIM card visual
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF111827))))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        Modifier.size(width = 44.dp, height = 32.dp).clip(RoundedCornerShape(4.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFFC957), Color(0xFFB27812))))
                    )
                    Column(Modifier.weight(1f)) {
                        Text("VOTRE NUMÉRO DJEZZY", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f), letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(phone, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("MONTANT", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Money.amount(amount), fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(6.dp))
                    Text("DZD", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(20.dp))
            // Preset chips, wrap
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { p ->
                            val selected = amount == p
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .clickableNoIndication { amount = p }
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (p >= 1000) "${p / 1000}K DZD" else "$p DZD",
                                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        // pad row to keep equal widths
                        if (row.size < 3) repeat(3 - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
            if (amount >= 2000) {
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(AmberSoft).padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Bolt, null, tint = Amber, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Bonus 500 Mo offerts", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Amber)
                            Text("Pour les recharges ≥ 2 000 DZD", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RechargeSuccessScreen(nav: NavController, ref: String, amount: Long) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Check, null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(20.dp))
        Text("Recharge effectuée", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(Money.dzd(amount), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = DjezzyRed)
        Spacer(Modifier.height(4.dp))
        Text("Réf · $ref", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        PrimaryButton("Retour à l'accueil", onClick = { nav.popBackStack(Screen.Home.route, false) })
        Spacer(Modifier.height(16.dp))
    }
}
