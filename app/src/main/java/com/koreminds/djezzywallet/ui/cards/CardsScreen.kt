package com.koreminds.djezzywallet.ui.cards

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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.CardEntity
import com.koreminds.djezzywallet.data.local.entity.CardScheme
import com.koreminds.djezzywallet.data.repository.CardRepository
import com.koreminds.djezzywallet.ui.components.DjezzyTopBar
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.util.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardsViewModel @Inject constructor(
    private val cardRepository: CardRepository
) : ViewModel() {
    val cards: StateFlow<List<CardEntity>> = cardRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleFreeze(card: CardEntity) {
        viewModelScope.launch { cardRepository.update(card.copy(isFrozen = !card.isFrozen)) }
    }
    fun toggleOnline(card: CardEntity) {
        viewModelScope.launch { cardRepository.update(card.copy(onlineEnabled = !card.onlineEnabled)) }
    }
}

@Composable
fun CardsScreen(nav: NavController, vm: CardsViewModel = hiltViewModel()) {
    val cards by vm.cards.collectAsStateWithLifecycle()
    var selectedIndex by remember { mutableStateOf(0) }
    val current = cards.getOrNull(selectedIndex)

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().verticalScroll(rememberScrollState())
    ) {
        DjezzyTopBar("Mes cartes")
        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("Aucune carte pour l'instant.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Column
        }

        // Card chips
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cards.forEachIndexed { i, c ->
                val selected = i == selectedIndex
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                        .background(if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface)
                        .clickableNoIndication { selectedIndex = i }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${c.scheme} ${c.type.lowercase().replaceFirstChar { it.uppercase() }} · ${c.last4}",
                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        current?.let { card ->
            VirtualCardView(card)
            Spacer(Modifier.height(20.dp))
            // Controls
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionTitle("Contrôles")
                Spacer(Modifier.height(8.dp))
                SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        ToggleRow(
                            icon = Icons.Rounded.AcUnit,
                            title = "Geler la carte",
                            subtitle = if (card.isFrozen) "Tous les paiements bloqués" else "Paiements autorisés",
                            checked = card.isFrozen,
                            onChange = { vm.toggleFreeze(card) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        ToggleRow(
                            icon = Icons.Rounded.Public,
                            title = "Paiements en ligne",
                            subtitle = if (card.onlineEnabled) "Autorisés" else "Bloqués",
                            checked = card.onlineEnabled,
                            onChange = { vm.toggleOnline(card) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        SpendRow(card)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        InfoRow(Icons.Rounded.Public, "Géo-restriction", card.geoRestriction)
                    }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun VirtualCardView(card: CardEntity) {
    var revealed by remember(card.id) { mutableStateOf(false) }
    val gradient = when (runCatching { CardScheme.valueOf(card.scheme) }.getOrDefault(CardScheme.VISA)) {
        CardScheme.VISA -> listOf(Color(0xFF1A1F71), Color(0xFF0F4C81))
        CardScheme.MASTERCARD -> listOf(Color(0xFFEB001B), Color(0xFFF79E1B))
    }
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(gradient))
            .padding(20.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("djezzy.pay", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    card.scheme,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(40.dp))
            Text(
                if (revealed) card.pan else "•••• •••• •••• ${card.last4}",
                color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("TITULAIRE", color = Color.White.copy(alpha = 0.7f),
                        fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(card.holder, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("EXP · CVV", color = Color.White.copy(alpha = 0.7f),
                        fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${card.expiry} · ${if (revealed) card.cvv else "•••"}",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f))
                        .clickableNoIndication { revealed = !revealed },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        null, tint = Color.White, modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String, subtitle: String,
    checked: Boolean, onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = DjezzyRed)
        )
    }
}

@Composable
private fun SpendRow(card: CardEntity) {
    val pct = (card.monthlySpent.toFloat() / card.monthlyLimit).coerceIn(0f, 1f)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Speed, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp)) }
        Column(Modifier.weight(1f)) {
            Text("Limite mensuelle", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { pct },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = DjezzyRed
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${Money.dzd(card.monthlySpent)} sur ${Money.dzd(card.monthlyLimit)}",
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
