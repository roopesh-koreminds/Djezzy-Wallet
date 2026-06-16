package com.koreminds.djezzywallet.ui.profile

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.koreminds.djezzywallet.ui.components.DjezzyTopBar
import com.koreminds.djezzywallet.ui.components.SectionTitle
import com.koreminds.djezzywallet.ui.components.SurfaceCard
import com.koreminds.djezzywallet.ui.components.clickableNoIndication
import com.koreminds.djezzywallet.ui.home.HomeViewModel
import com.koreminds.djezzywallet.ui.navigation.Screen
import com.koreminds.djezzywallet.ui.theme.DjezzyRed
import com.koreminds.djezzywallet.ui.theme.NavyBlue
import com.koreminds.djezzywallet.util.LanguageManager

@Composable
fun ProfileScreen(
    nav: NavController,
    vm: HomeViewModel = hiltViewModel(),
    langVm: LanguageViewModel = hiltViewModel()
) {
    val wallet by vm.wallet.collectAsStateWithLifecycle()
    val currentLang by langVm.currentLanguage.collectAsStateWithLifecycle()
    var showLanguageDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        DjezzyTopBar("Profile")

        // Header
        SurfaceCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(NavyBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "KB",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        wallet?.userName ?: "—",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        wallet?.phoneNumber ?: "—",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        SectionGroup(
            title = "Security",
            items = listOf(
                ProfileItem(Icons.Rounded.VerifiedUser, "KYC Level", wallet?.kyc?.label ?: "Level 1") {
                    nav.navigate(Screen.KycOverview.route)
                },
                ProfileItem(Icons.Rounded.Lock, "PIN Code", "Change") {},
                ProfileItem(Icons.Rounded.Fingerprint, "Biometrics", "Enabled") {},
                ProfileItem(Icons.Rounded.Notifications, "Notifications", "8 active") {}
            )
        )

        SectionGroup(
            title = "Preferences",
            items = listOf(
                ProfileItem(
                    icon = Icons.Rounded.Translate,
                    title = "Language",
                    value = LanguageManager.displayNameFor(currentLang)
                ) {
                    showLanguageDialog = true
                },
                ProfileItem(Icons.Rounded.Dialpad, "USSD *123#", "For basic phone") {
                    nav.navigate(Screen.Ussd.route)
                }
            )
        )

        SectionGroup(
            title = "Help",
            items = listOf(
                ProfileItem(Icons.Rounded.HelpOutline, "Help Centre", null) {},
                ProfileItem(Icons.Rounded.Logout, "Sign Out", null, tint = DjezzyRed) {}
            )
        )

        Spacer(Modifier.height(40.dp))
    }

    // Language picker dialog
    if (showLanguageDialog) {
        LanguagePickerDialog(
            languages = langVm.supportedLanguages,
            currentCode = currentLang,
            onSelect = { code ->
                langVm.setLanguage(code)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun LanguagePickerDialog(
    languages: List<LanguageManager.AppLanguage>,
    currentCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Language", fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                languages.forEach { lang ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickableNoIndication { onSelect(lang.code) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = lang.code == currentCode,
                            onClick = { onSelect(lang.code) }
                        )
                        Text(lang.displayName, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private data class ProfileItem(
    val icon: ImageVector,
    val title: String,
    val value: String?,
    val tint: Color? = null,
    val onClick: () -> Unit
)

@Composable
private fun SectionGroup(title: String, items: List<ProfileItem>) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        SectionTitle(title)
        Spacer(Modifier.height(8.dp))
        SurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                items.forEachIndexed { i, item ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickableNoIndication { item.onClick() }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            item.icon, null,
                            tint = item.tint ?: MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            item.title,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = item.tint ?: MaterialTheme.colorScheme.onSurface
                        )
                        if (item.value != null) {
                            Text(
                                item.value,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
