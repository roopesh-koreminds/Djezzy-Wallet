package com.koreminds.djezzywallet.ui.kyc

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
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
import com.koreminds.djezzywallet.data.local.entity.KycLevel
import com.koreminds.djezzywallet.data.repository.WalletRepository
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.DjezzyRedSoft
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {
    suspend fun upgrade(level: KycLevel, cnibe: String? = null) {
        walletRepository.upgradeKyc(level, cnibe)
    }
}

@Composable
fun KycOverviewScreen(nav: NavController) {
    ScreenScaffold(title = "Augmenter mon plafond", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Text("Vérifiez votre identité, débloquez plus.",
                fontSize = 22.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 12.dp))
            LevelCard(
                level = KycLevel.LEVEL_1,
                description = "Activé avec votre SIM Djezzy.",
                current = true, onClick = {}
            )
            Spacer(Modifier.height(12.dp))
            LevelCard(
                level = KycLevel.LEVEL_2,
                description = "Photographiez votre carte CNIBE recto-verso. 60 secondes.",
                current = false, onClick = { nav.navigate(Screen.KycCnibe.route) }
            )
            Spacer(Modifier.height(12.dp))
            LevelCard(
                level = KycLevel.LEVEL_3,
                description = "Selfie vidéo de 10 secondes. Vérification par agent.",
                current = false, onClick = { nav.navigate(Screen.KycVideo.route) }
            )
        }
    }
}

@Composable
private fun LevelCard(level: KycLevel, description: String, current: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                if (current) 2.dp else 1.dp,
                if (current) DjezzyRed else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(20.dp)
            )
            .clickableNoIndication { if (!current) onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(if (current) DjezzyRed else DjezzyRedSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "L${level.ordinal + 1}",
                    color = if (current) Color.White else DjezzyRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(level.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    if (current) {
                        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(SuccessGreenSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text("ACTUEL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                    }
                }
                Text("Plafond ${Money.dzd(level.limit)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun KycCnibeScreen(nav: NavController, vm: KycViewModel = hiltViewModel()) {
    var phase by remember { mutableStateOf(0) } // 0 framing, 1 detected, 2 processing
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        delay(1500); phase = 1
        delay(900); phase = 2
        delay(1400)
        vm.upgrade(KycLevel.LEVEL_2, cnibe = "CNIBE-2026-887412")
        nav.navigate(Screen.KycSuccess.create(KycLevel.LEVEL_2.ordinal)) {
            popUpTo(Screen.Home.route)
        }
    }

    ScreenScaffold(title = "Scan CNIBE", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF111317))
                    .border(2.dp, if (phase >= 1) SuccessGreen else Color.White.copy(alpha = 0.4f),
                        RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(targetState = phase, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "p") { p ->
                    when (p) {
                        0 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.CreditCard, null, tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Placez votre CNIBE dans le cadre",
                                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                        1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Check, null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Carte détectée", color = SuccessGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.height(12.dp))
                            Text("Vérification en cours…",
                                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp))
                Text("Vos données restent chiffrées sur l'appareil.",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun KycVideoScreen(nav: NavController, vm: KycViewModel = hiltViewModel()) {
    var counter by remember { mutableStateOf(10) }
    LaunchedEffect(Unit) {
        while (counter > 0) {
            delay(1000); counter--
        }
        vm.upgrade(KycLevel.LEVEL_3)
        nav.navigate(Screen.KycSuccess.create(KycLevel.LEVEL_3.ordinal)) {
            popUpTo(Screen.Home.route)
        }
    }

    ScreenScaffold(title = "Vérification vidéo", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(220.dp).clip(CircleShape).background(Color(0xFF111317))
                    .border(3.dp, DjezzyRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Videocam, null, tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Regardez la caméra", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Dites votre nom et la date du jour à voix haute.",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(DjezzyRedSoft),
                        contentAlignment = Alignment.Center
                    ) { Text("$counter", color = DjezzyRed, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    Column(Modifier.weight(1f)) {
                        Text("Enregistrement…", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Temps restant", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun KycSuccessScreen(nav: NavController, levelOrdinal: Int) {
    val level = KycLevel.fromOrdinal(levelOrdinal)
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
        Text("Plafond augmenté !", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(level.label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Nouveau plafond ${Money.dzd(level.limit)}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = DjezzyRed)
        Spacer(Modifier.weight(1f))
        PrimaryButton("Terminé", onClick = { nav.popBackStack(Screen.Home.route, false) })
        Spacer(Modifier.height(16.dp))
    }
}
