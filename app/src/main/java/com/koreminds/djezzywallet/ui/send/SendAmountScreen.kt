package com.koreminds.djezzywallet.ui.send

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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.ui.components.PrimaryButton
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SecondaryButton
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.Amber
import com.koreminds.djezzywallet.ui.theme.AmberSoft
import com.koreminds.djezzywallet.ui.theme.DjezzyRedSoft
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import com.koreminds.djezzywallet.util.Money
import kotlinx.coroutines.launch

@Composable
fun SendAmountScreen(
    nav: NavController,
    contactId: Long,
    vm: SendViewModel = hiltViewModel()
) {
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val contact = contacts.firstOrNull { it.id == contactId }
    var amt by remember { mutableStateOf("5000") }
    val parsed = amt.toLongOrNull() ?: 0L
    val presets = listOf(1_000L, 5_000L, 10_000L, 25_000L)

    ScreenScaffold(
        title = "Montant",
        onBack = { nav.popBackStack() },
        bottomBar = {
            PrimaryButton(
                text = "Continuer",
                enabled = parsed > 0 && contact != null,
                onClick = { contact?.let { nav.navigate(Screen.SendReview.create(it.id, parsed)) } }
            )
        }
    ) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            if (contact != null) RecipientCard(contact)
            Spacer(Modifier.height(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("MONTANT À ENVOYER", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Money.amount(parsed), fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(6.dp))
                    Text("DZD", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { p ->
                    val selected = parsed == p
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickableNoIndication { amt = p.toString() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (p >= 1000) "${p / 1000}K" else p.toString(),
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            // Numpad
            Numpad(onKey = { key ->
                amt = when (key) {
                    "⌫" -> amt.dropLast(1).ifEmpty { "0" }
                    "." -> amt
                    else -> if (amt == "0") key else (amt + key).take(8)
                }
            })
        }
    }
}

@Composable
private fun Numpad(onKey: (String) -> Unit) {
    val keys = listOf("1","2","3","4","5","6","7","8","9",".","0","⌫")
    Column {
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { k ->
                    Box(
                        Modifier.weight(1f).padding(2.dp).clickableNoIndication { onKey(k) }.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(k, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipientCard(contact: ContactEntity) {
    SurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(contact.avatarColor)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.name.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" },
                    color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                )
            }
            Column(Modifier.weight(1f)) {
                Text("POUR", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                Text(contact.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(contact.phone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SendReviewScreen(
    nav: NavController,
    contactId: Long,
    amount: Long,
    vm: SendViewModel = hiltViewModel()
) {
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val contact = contacts.firstOrNull { it.id == contactId }
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "Confirmer le transfert",
        onBack = { nav.popBackStack() },
        bottomBar = {
            PrimaryButton(
                text = if (submitting) "Envoi en cours…" else "Glisser pour confirmer →",
                enabled = !submitting && contact != null,
                onClick = {
                    if (contact == null) return@PrimaryButton
                    submitting = true
                    scope.launch {
                        val result = vm.submit(contact.id, amount)
                        nav.navigate(Screen.SendSuccess.create(result.txRef, result.isEscrow)) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                }
            )
        }
    ) { _ ->
        if (contact == null) return@ScreenScaffold
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                Text("VOUS ENVOYEZ", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Money.amount(amount), fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(6.dp))
                    Text("DZD", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).background(Color(contact.avatarColor)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                contact.name.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" },
                                color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Bénéficiaire", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(contact.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(contact.phone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Frais", "Gratuit")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow("Arrivée", "Instantanée")
                }
            }
            if (!contact.isRegistered) {
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(DjezzyRedSoft).padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Shield, null, tint = Amber, modifier = Modifier.size(16.dp))
                        Text(
                            "${contact.name} n'a pas encore activé son portefeuille. Les fonds seront mis en séquestre — il recevra un SMS pour récupérer l'argent.",
                            fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Spacer(Modifier.size(6.dp))
                Text("Authentification biométrique requise", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
fun SendSuccessScreen(nav: NavController, txRef: String, isEscrow: Boolean) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(96.dp).clip(CircleShape)
                .background(if (isEscrow) AmberSoft else SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isEscrow) Icons.Rounded.Shield else Icons.Rounded.Check,
                null,
                tint = if (isEscrow) Amber else SuccessGreen,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            if (isEscrow) "Transfert en séquestre" else "Transfert réussi",
            fontSize = 24.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (isEscrow) "Votre destinataire recevra un SMS pour activer son portefeuille."
            else "L'argent a été crédité instantanément.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text("Réf · $txRef", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        SecondaryButton("Partager le reçu", onClick = { })
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Terminé", onClick = { nav.popBackStack(Screen.Home.route, false) })
        Spacer(Modifier.height(16.dp))
    }
}
