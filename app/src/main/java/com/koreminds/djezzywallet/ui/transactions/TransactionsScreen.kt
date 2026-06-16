package com.koreminds.djezzywallet.ui.transactions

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.TransactionEntity
import com.koreminds.djezzywallet.data.local.entity.TxType
import com.koreminds.djezzywallet.data.repository.WalletRepository
import com.koreminds.djezzywallet.ui.components.DjezzyTopBar
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.TransactionRow
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    walletRepository: WalletRepository
) : ViewModel() {
    val all: StateFlow<List<TransactionEntity>> = walletRepository.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

private enum class Filter(val label: String) { ALL("Tout"), IN("Entrants"), OUT("Sortants") }

@Composable
fun TransactionsScreen(nav: NavController, vm: TransactionsViewModel = hiltViewModel()) {
    val txs by vm.all.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(Filter.ALL) }

    val filtered = txs.filter {
        when (filter) {
            Filter.ALL -> true
            Filter.IN -> it.amount > 0
            Filter.OUT -> it.amount < 0
        }
    }

    val now = System.currentTimeMillis()
    val day = 24 * 3_600_000L
    val today = filtered.filter { (now - it.timestamp) < day }
    val yesterday = filtered.filter { (now - it.timestamp) in day..2 * day }
    val earlier = filtered.filter { (now - it.timestamp) > 2 * day }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().verticalScroll(rememberScrollState())
    ) {
        DjezzyTopBar("Activité")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Filter.entries.forEach { f ->
                val selected = filter == f
                Box(
                    Modifier.clip(RoundedCornerShape(20.dp))
                        .background(if (selected) DjezzyRed else MaterialTheme.colorScheme.surface)
                        .border(1.dp,
                            if (selected) DjezzyRed else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(20.dp))
                        .clickableNoIndication { filter = f }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        f.label,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Section("Aujourd'hui", today)
        Section("Hier", yesterday)
        Section("Plus tôt", earlier)
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun Section(title: String, items: List<TransactionEntity>) {
    if (items.isEmpty()) return
    Column(Modifier.padding(horizontal = 20.dp)) {
        SectionTitle(title)
        Spacer(Modifier.height(8.dp))
        SurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                items.forEachIndexed { i, tx ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    TransactionRow(tx)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
