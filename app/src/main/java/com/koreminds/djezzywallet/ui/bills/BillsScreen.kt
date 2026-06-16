package com.koreminds.djezzywallet.ui.bills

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.BillEntity
import com.koreminds.djezzywallet.data.repository.BillRepository
import com.koreminds.djezzywallet.data.repository.WalletRepository
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillsViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val walletRepository: WalletRepository
) : ViewModel() {
    val bills: StateFlow<List<BillEntity>> = billRepository.observePending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun loadById(id: String): BillEntity? = billRepository.byId(id)

    suspend fun pay(bill: BillEntity): String {
        val ref = walletRepository.payBill(bill.providerName, bill.customerRef, bill.amount).reference.orEmpty()
        billRepository.markPaid(bill.id)
        return ref
    }
}

@Composable
fun BillsScreen(nav: NavController, vm: BillsViewModel = hiltViewModel()) {
    val bills by vm.bills.collectAsStateWithLifecycle()
    ScreenScaffold(title = "Factures", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            SectionTitle("Factures à payer (${bills.size})")
            Spacer(Modifier.height(8.dp))
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    bills.forEachIndexed { i, b ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        BillRow(b) { nav.navigate(Screen.BillDetail.create(b.id)) }
                    }
                    if (bills.isEmpty()) {
                        Text("Aucune facture en attente.", fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(bill: BillEntity, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickableNoIndication(onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(Color(bill.accentColor).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) { Text(bill.emoji, fontSize = 18.sp) }
        Column(Modifier.weight(1f)) {
            Text(bill.providerName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("${bill.category} · Échéance ${bill.dueDate}", fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(Money.dzd(bill.amount), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BillDetailScreen(nav: NavController, billId: String, vm: BillsViewModel = hiltViewModel()) {
    var bill by remember { mutableStateOf<BillEntity?>(null) }
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }
    LaunchedEffect(billId) { bill = vm.loadById(billId) }

    ScreenScaffold(
        title = bill?.providerName ?: "Facture",
        onBack = { nav.popBackStack() },
        bottomBar = {
            PrimaryButton(
                text = if (submitting) "Paiement…" else "Payer ${bill?.let { Money.dzd(it.amount) } ?: ""}",
                enabled = bill != null && !submitting,
                onClick = {
                    val b = bill ?: return@PrimaryButton
                    submitting = true
                    scope.launch {
                        val ref = vm.pay(b)
                        nav.navigate(Screen.BillSuccess.create(ref)) { popUpTo(Screen.Home.route) }
                    }
                }
            )
        }
    ) { _ ->
        val b = bill ?: return@ScreenScaffold
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape).background(Color(b.accentColor).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) { Text(b.emoji, fontSize = 32.sp) }
                Spacer(Modifier.height(16.dp))
                Text(b.providerName, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(b.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Text(Money.amount(b.amount), fontSize = 40.sp, fontWeight = FontWeight.Bold)
                Text("DZD · ${b.period}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    DetailRow("Référence client", b.customerRef)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Période", b.period)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Échéance", b.dueDate)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Frais Djezzy.pay", "Gratuit")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BillSuccessScreen(nav: NavController, ref: String) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(80.dp))
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Check, null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(20.dp))
        Text("Facture payée", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Le reçu a été enregistré dans votre historique.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text("Réf · $ref", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        PrimaryButton("Terminé", onClick = { nav.popBackStack(Screen.Home.route, false) })
        Spacer(Modifier.height(16.dp))
    }
}
