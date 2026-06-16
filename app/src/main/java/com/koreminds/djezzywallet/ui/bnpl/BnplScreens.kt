package com.koreminds.djezzywallet.ui.bnpl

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.LoanEntity
import com.koreminds.djezzywallet.data.repository.LoanRepository
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.qrpay.MockMerchant
import com.koreminds.djezzywallet.ui.qrpay.QrPayViewModel
import com.koreminds.djezzywallet.ui.theme.Amber
import com.koreminds.djezzywallet.ui.theme.AmberSoft
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BnplViewModel @Inject constructor(loanRepository: LoanRepository) : ViewModel() {
    val loans: StateFlow<List<LoanEntity>> = loanRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun BnplPlanScreen(nav: NavController, vm: QrPayViewModel = hiltViewModel()) {
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }
    val installment = (MockMerchant.AMOUNT + 2) / 3
    val dates = listOf("Aujourd'hui", "15 août 2026", "15 sept. 2026")

    ScreenScaffold(
        title = "Payer en 3 fois",
        onBack = { nav.popBackStack() },
        bottomBar = {
            PrimaryButton(
                text = if (submitting) "Activation…" else "Confirmer le plan",
                enabled = !submitting,
                onClick = {
                    submitting = true
                    scope.launch {
                        vm.payLater()
                        nav.navigate(Screen.PaySuccess.create(MockMerchant.NAME, installment)) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                }
            )
        }
    ) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                Text("ACHAT TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Money.dzd(MockMerchant.AMOUNT), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("chez ${MockMerchant.NAME}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    dates.forEachIndexed { i, d ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        InstallmentRow(i + 1, d, installment, paid = i == 0)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(AmberSoft).padding(12.dp)
            ) {
                Text(
                    "Cet achat construit votre historique de crédit. Plus vous remboursez à temps, plus votre limite augmente.",
                    fontSize = 11.sp, color = Amber, fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun InstallmentRow(index: Int, date: String, amount: Long, paid: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape)
                .background(if (paid) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (paid) Icon(Icons.Rounded.Check, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(18.dp))
            else Text("$index", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
        Column(Modifier.weight(1f)) {
            Text("Versement $index", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(Money.dzd(amount), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BnplLoansScreen(nav: NavController, vm: BnplViewModel = hiltViewModel()) {
    val loans by vm.loans.collectAsStateWithLifecycle()
    ScreenScaffold(title = "Mes paiements échelonnés", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            SectionTitle("ACTIFS · ${loans.size}")
            Spacer(Modifier.height(8.dp))
            if (loans.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("Aucun paiement échelonné en cours.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                loans.forEach { loan ->
                    Spacer(Modifier.height(8.dp))
                    SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(loan.merchantName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(Money.dzd(loan.totalAmount), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { loan.progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = Amber
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${loan.paidInstallments}/${loan.installmentCount} versements",
                                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Prochain · ${loan.nextDueDate}",
                                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
