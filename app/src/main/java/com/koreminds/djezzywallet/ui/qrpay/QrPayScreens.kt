package com.koreminds.djezzywallet.ui.qrpay

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.LoanEntity
import com.koreminds.djezzywallet.data.repository.LoanRepository
import com.koreminds.djezzywallet.data.repository.WalletRepository
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SecondaryButton
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.Amber
import com.koreminds.djezzywallet.ui.theme.AmberSoft
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.DjezzyRedSoft
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// Mock merchant from QR
object MockMerchant {
    const val NAME = "Café Tontonville"
    const val LOCATION = "Alger Centre"
    const val AMOUNT = 1850L
}

@HiltViewModel
class QrPayViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val loanRepository: LoanRepository
) : ViewModel() {
    suspend fun payNow(): String =
        walletRepository.payMerchant(MockMerchant.NAME, MockMerchant.AMOUNT).reference.orEmpty()

    suspend fun payLater(): String {
        val installment = (MockMerchant.AMOUNT + 2) / 3
        loanRepository.create(
            LoanEntity(
                merchantName = MockMerchant.NAME,
                totalAmount = MockMerchant.AMOUNT,
                installmentCount = 3,
                installmentAmount = installment,
                nextDueDate = "15 juillet 2026",
                paidInstallments = 0
            )
        )
        return "BNPL-${(10_000..99_999).random()}"
    }
}

@Composable
fun QrScanScreen(nav: NavController) {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1800)
        ready = true
    }
    val transition = rememberInfiniteTransition(label = "scan")
    val lineY by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "lineY"
    )

    Box(Modifier.fillMaxSize().background(Color(0xFF0A0A0A))) {
        // Top
        Column(Modifier.fillMaxWidth().padding(top = 48.dp, start = 20.dp, end = 20.dp)) {
            Text("Scannez un QR code marchand", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        // Frame
        Box(
            Modifier.fillMaxSize().padding(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(260.dp).clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            ) {
                Box(
                    Modifier.fillMaxWidth().padding(top = (220 * lineY).dp).height(2.dp).background(DjezzyRed)
                )
                if (ready) {
                    Icon(
                        Icons.Rounded.QrCodeScanner, null, tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(72.dp).align(Alignment.Center)
                    )
                }
            }
        }
        // Bottom
        Column(
            Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (ready) {
                PrimaryButton("Simuler un scan réussi", onClick = { nav.navigate(Screen.PayChoice.route) })
            } else {
                Text("Recherche d'un QR code…", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Annuler", onClick = { nav.popBackStack() })
        }
    }
}

@Composable
fun PayChoiceScreen(nav: NavController, vm: QrPayViewModel = hiltViewModel()) {
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }

    ScreenScaffold(title = "Paiement marchand", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(DjezzyRedSoft),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Storefront, null, tint = DjezzyRed) }
                    Column(Modifier.weight(1f)) {
                        Text(MockMerchant.NAME, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(MockMerchant.LOCATION, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(Money.dzd(MockMerchant.AMOUNT), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(20.dp))
            // Pay now
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(2.dp, DjezzyRed, RoundedCornerShape(16.dp))
                    .clickableNoIndication {
                        if (submitting) return@clickableNoIndication
                        submitting = true
                        scope.launch {
                            val ref = vm.payNow()
                            nav.navigate(Screen.PaySuccess.create(MockMerchant.NAME, MockMerchant.AMOUNT)) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(DjezzyRedSoft),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Bolt, null, tint = DjezzyRed) }
                    Column(Modifier.weight(1f)) {
                        Text("Payer maintenant", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Débit immédiat de votre portefeuille", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // Pay later
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .clickableNoIndication { nav.navigate(Screen.BnplPlan.route) }
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(AmberSoft),
                            contentAlignment = Alignment.Center
                        ) { Text("3×", fontWeight = FontWeight.Bold, color = Amber, fontSize = 14.sp) }
                        Column(Modifier.weight(1f)) {
                            Text("Payer en 3 fois", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("3 × ${Money.dzd((MockMerchant.AMOUNT + 2) / 3)} · sans frais",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaySuccessScreen(nav: NavController, merchant: String, amount: Long) {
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
        Text("Paiement effectué", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(merchant, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(Money.dzd(amount), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = DjezzyRed)
        Spacer(Modifier.weight(1f))
        PrimaryButton("Retour à l'accueil", onClick = { nav.popBackStack(Screen.Home.route, false) })
        Spacer(Modifier.height(16.dp))
    }
}
