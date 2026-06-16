package com.koreminds.djezzywallet.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.DjezzyRedSoft
import com.koreminds.djezzywallet.ui.theme.SuccessGreen
import com.koreminds.djezzywallet.ui.theme.SuccessGreenSoft
import kotlinx.coroutines.delay

private enum class Phase { Splash, Welcome, Sim, Otp, Success }

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var phase by remember { mutableStateOf(Phase.Splash) }

    LaunchedEffect(Unit) {
        delay(1200)
        phase = Phase.Welcome
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        AnimatedContent(
            targetState = phase,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "phase"
        ) { p ->
            when (p) {
                Phase.Splash -> SplashContent()
                Phase.Welcome -> WelcomeContent(onContinue = { phase = Phase.Sim })
                Phase.Sim -> SimDetectContent(onContinue = { phase = Phase.Otp })
                Phase.Otp -> OtpContent(onDone = { phase = Phase.Success })
                Phase.Success -> SuccessContent(onDone = onDone)
            }
        }
    }
}

@Composable
private fun SplashContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row {
                Text("djezzy", color = DjezzyRed, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text(".pay", color = MaterialTheme.colorScheme.onBackground, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text("Le portefeuille des Algériens", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
    }
}

@Composable
private fun WelcomeContent(onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(DjezzyRedSoft),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.SimCard, null, tint = DjezzyRed, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(20.dp))
        Text(
            "Ouvrez votre portefeuille en 30 secondes.",
            fontSize = 28.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = 34.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Votre carte SIM Djezzy suffit. Pas de papiers, pas d'agence.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))
        listOf(
            "Plafond 100 000 DZD" to "Activé immédiatement avec votre SIM",
            "500 000 DZD avec CNIBE" to "Photographiez votre carte d'identité",
            "1 000 000 DZD vérifié" to "Selfie vidéo de 10 secondes",
        ).forEachIndexed { i, (title, sub) ->
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("${i + 1}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                Column {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DjezzyRed)
        ) {
            Text("Commencer", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "En continuant, vous acceptez les CGU et la politique de confidentialité.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun SimDetectContent(onContinue: () -> Unit) {
    var detected by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1300)
        detected = true
    }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Confirmer votre numéro", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Nous avons détecté votre carte SIM Djezzy.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier.size(width = 44.dp, height = 32.dp).clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFC957))
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        "NUMÉRO DÉTECTÉ",
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("+213 555 12 34 56", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (detected) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(SuccessGreen))
                            Text("Carte SIM authentifiée", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        } else {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                            Text("Vérification…", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onContinue,
            enabled = detected,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DjezzyRed)
        ) {
            Text("C'est mon numéro", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun OtpContent(onDone: () -> Unit) {
    var code by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val sequence = "7392"
        for (i in sequence.indices) {
            delay(if (i == 0) 600 else 200)
            code = sequence.substring(0, i + 1)
        }
        delay(700)
        onDone()
    }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Code de vérification", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "SMS envoyé au +213 555 12 34 56. Détection automatique…",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(40.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            (0..3).forEach { i ->
                Box(
                    Modifier.size(width = 56.dp, height = 64.dp).clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            if (code.length > i) 2.dp else 1.dp,
                            if (code.length > i) DjezzyRed else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(code.getOrNull(i)?.toString() ?: "", fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.Bolt, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("Lecture automatique du SMS", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SuccessContent(onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Check, null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(20.dp))
        Text("Bienvenue, Karim.", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Votre portefeuille est actif. Plafond 100 000 DZD.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DjezzyRed)
        ) {
            Text("Découvrir mon portefeuille", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
