package com.koreminds.djezzywallet.ui.ussd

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.theme.DjezzyRed

private data class UssdStep(val title: String, val body: String, val placeholder: String? = null)

@Composable
fun UssdScreen(nav: NavController) {
    val flow = listOf(
        UssdStep("Djezzy Wallet", "1. Solde\n2. Envoyer\n3. Flexy\n4. Mini-relevé\n0. Quitter", "1-4"),
        UssdStep("Envoyer de l'argent", "Entrez le numéro du destinataire", "06 xx xx xx xx"),
        UssdStep("Montant", "Entrez le montant (DZD)", "5000"),
        UssdStep("Confirmation", "Envoyer 5 000 DZD à\n0661 23 45 67 ?\n\n1. Confirmer\n2. Annuler", "1-2"),
        UssdStep("Réussi", "Transfert effectué\nNouveau solde: 142 500 DZD\nRéf: DJZ-841273", null)
    )
    var step by remember { mutableStateOf(0) }
    var input by remember { mutableStateOf("") }
    val current = flow[step]

    ScreenScaffold(title = "USSD *123#", onBack = { nav.popBackStack() }) { _ ->
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Feature phone screen
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1B5E20))
                    .padding(20.dp)
            ) {
                Column {
                    Text(current.title.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFE0F2E1), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(current.body,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White, fontSize = 14.sp, lineHeight = 22.sp)
                    if (current.placeholder != null) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF0A3D11))
                                .border(1.dp, Color(0xFFE0F2E1), RoundedCornerShape(4.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                if (input.isEmpty()) "_" else input,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White, fontSize = 14.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("ex: ${current.placeholder}",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFE0F2E1).copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            // Numpad
            val keys = listOf("1","2","3","4","5","6","7","8","9","*","0","#")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keys.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { k ->
                            Box(
                                Modifier.size(72.dp).clip(RoundedCornerShape(36.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(36.dp))
                                    .clickableNoIndication { input += k },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(k, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.width(110.dp).height(48.dp).clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickableNoIndication { input = "" },
                    contentAlignment = Alignment.Center
                ) { Text("Effacer", fontWeight = FontWeight.SemiBold) }
                Box(
                    Modifier.width(110.dp).height(48.dp).clip(RoundedCornerShape(24.dp)).background(DjezzyRed)
                        .clickableNoIndication {
                            if (step < flow.size - 1) {
                                step += 1
                                input = ""
                            } else {
                                nav.popBackStack()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (step < flow.size - 1) "Envoyer" else "Fermer",
                        color = Color.White, fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
