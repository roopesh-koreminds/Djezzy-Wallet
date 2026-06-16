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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.ui.components.ScreenScaffold
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.DjezzyRedSoft

@Composable
fun SendContactsScreen(
    nav: NavController,
    vm: SendViewModel = hiltViewModel()
) {
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val filtered = contacts.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query)
    }

    ScreenScaffold(title = "Envoyer de l'argent", onBack = { nav.popBackStack() }) { _ ->
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            // Search field
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    textStyle = TextStyle(fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(DjezzyRed),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("Nom ou numéro de téléphone", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(DjezzyRedSoft),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Phone, null, tint = DjezzyRed, modifier = Modifier.size(20.dp)) }
                Column {
                    Text("Nouveau numéro", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Envoyer à un numéro Djezzy", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionTitle("Récents")
            Spacer(Modifier.height(4.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { contact ->
                    ContactRow(contact) {
                        nav.navigate(Screen.SendAmount.create(contact.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRow(contact: ContactEntity, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickableNoIndication(onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color(contact.avatarColor)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                contact.name.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" },
                color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp
            )
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(contact.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (!contact.isRegistered) {
                    Box(
                        Modifier.clip(RoundedCornerShape(4.dp)).background(DjezzyRedSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) { Text("Pas encore inscrit", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = DjezzyRed) }
                }
            }
            Text(contact.phone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(contact.lastSeen, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
