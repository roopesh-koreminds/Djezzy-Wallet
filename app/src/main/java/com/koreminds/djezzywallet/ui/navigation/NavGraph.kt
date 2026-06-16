package com.koreminds.djezzywallet.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.koreminds.djezzywallet.ui.bills.BillDetailScreen
import com.koreminds.djezzywallet.ui.bills.BillSuccessScreen
import com.koreminds.djezzywallet.ui.bills.BillsScreen
import com.koreminds.djezzywallet.ui.bnpl.BnplLoansScreen
import com.koreminds.djezzywallet.ui.bnpl.BnplPlanScreen
import com.koreminds.djezzywallet.ui.cards.CardsScreen
import com.koreminds.djezzywallet.ui.home.HomeScreen
import com.koreminds.djezzywallet.ui.kyc.KycCnibeScreen
import com.koreminds.djezzywallet.ui.kyc.KycOverviewScreen
import com.koreminds.djezzywallet.ui.kyc.KycSuccessScreen
import com.koreminds.djezzywallet.ui.kyc.KycVideoScreen
import com.koreminds.djezzywallet.ui.onboarding.OnboardingScreen
import com.koreminds.djezzywallet.ui.profile.ProfileScreen
import com.koreminds.djezzywallet.ui.qrpay.PayChoiceScreen
import com.koreminds.djezzywallet.ui.qrpay.PaySuccessScreen
import com.koreminds.djezzywallet.ui.qrpay.QrScanScreen
import com.koreminds.djezzywallet.ui.recharge.RechargeScreen
import com.koreminds.djezzywallet.ui.recharge.RechargeSuccessScreen
import com.koreminds.djezzywallet.ui.remittance.RemittanceScreen
import com.koreminds.djezzywallet.ui.send.SendAmountScreen
import com.koreminds.djezzywallet.ui.send.SendContactsScreen
import com.koreminds.djezzywallet.ui.send.SendReviewScreen
import com.koreminds.djezzywallet.ui.send.SendSuccessScreen
import com.koreminds.djezzywallet.ui.transactions.TransactionsScreen
import com.koreminds.djezzywallet.ui.ussd.UssdScreen

@Composable
fun DjezzyNavHost() {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in BottomNavRoutes

    Scaffold(
        bottomBar = { if (showBottomBar) DjezzyBottomBar(nav) }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Screen.Onboarding.route,
            modifier = Modifier.padding(if (showBottomBar) padding else PaddingValues(0.dp))
        ) {
            composable(Screen.Onboarding.route) { OnboardingScreen(onDone = { nav.navigateRoot(Screen.Home.route) }) }

            composable(Screen.Home.route) { HomeScreen(nav) }
            composable(Screen.Cards.route) { CardsScreen(nav) }
            composable(Screen.Transactions.route) { TransactionsScreen(nav) }
            composable(Screen.Profile.route) { ProfileScreen(nav) }

            composable(Screen.SendContacts.route) { SendContactsScreen(nav) }
            composable(
                Screen.SendAmount.route,
                arguments = listOf(navArgument("contactId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("contactId") ?: 0L
                SendAmountScreen(nav, id)
            }
            composable(
                Screen.SendReview.route,
                arguments = listOf(
                    navArgument("contactId") { type = NavType.LongType },
                    navArgument("amount") { type = NavType.LongType }
                )
            ) { entry ->
                val id = entry.arguments?.getLong("contactId") ?: 0L
                val amt = entry.arguments?.getLong("amount") ?: 0L
                SendReviewScreen(nav, id, amt)
            }
            composable(
                Screen.SendSuccess.route,
                arguments = listOf(
                    navArgument("txRef") { type = NavType.StringType },
                    navArgument("escrow") { type = NavType.BoolType }
                )
            ) { entry ->
                val ref = entry.arguments?.getString("txRef") ?: ""
                val escrow = entry.arguments?.getBoolean("escrow") ?: false
                SendSuccessScreen(nav, ref, escrow)
            }

            composable(Screen.Recharge.route) { RechargeScreen(nav) }
            composable(
                Screen.RechargeSuccess.route,
                arguments = listOf(
                    navArgument("ref") { type = NavType.StringType },
                    navArgument("amount") { type = NavType.LongType }
                )
            ) { entry ->
                val ref = entry.arguments?.getString("ref") ?: ""
                val amt = entry.arguments?.getLong("amount") ?: 0L
                RechargeSuccessScreen(nav, ref, amt)
            }

            composable(Screen.Bills.route) { BillsScreen(nav) }
            composable(
                Screen.BillDetail.route,
                arguments = listOf(navArgument("billId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("billId") ?: ""
                BillDetailScreen(nav, id)
            }
            composable(
                Screen.BillSuccess.route,
                arguments = listOf(navArgument("ref") { type = NavType.StringType })
            ) { entry ->
                val ref = entry.arguments?.getString("ref") ?: ""
                BillSuccessScreen(nav, ref)
            }

            composable(Screen.QrScan.route) { QrScanScreen(nav) }
            composable(Screen.PayChoice.route) { PayChoiceScreen(nav) }
            composable(Screen.BnplPlan.route) { BnplPlanScreen(nav) }
            composable(
                Screen.PaySuccess.route,
                arguments = listOf(
                    navArgument("merchant") { type = NavType.StringType },
                    navArgument("amount") { type = NavType.LongType }
                )
            ) { entry ->
                val merchant = entry.arguments?.getString("merchant") ?: ""
                val amt = entry.arguments?.getLong("amount") ?: 0L
                PaySuccessScreen(nav, merchant, amt)
            }
            composable(Screen.BnplLoans.route) { BnplLoansScreen(nav) }

            composable(Screen.KycOverview.route) { KycOverviewScreen(nav) }
            composable(Screen.KycCnibe.route) { KycCnibeScreen(nav) }
            composable(Screen.KycVideo.route) { KycVideoScreen(nav) }
            composable(
                Screen.KycSuccess.route,
                arguments = listOf(navArgument("level") { type = NavType.IntType })
            ) { entry ->
                val level = entry.arguments?.getInt("level") ?: 1
                KycSuccessScreen(nav, level)
            }

            composable(Screen.Remittance.route) { RemittanceScreen(nav) }
            composable(Screen.Ussd.route) { UssdScreen(nav) }
        }
    }
}

fun androidx.navigation.NavController.navigateRoot(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
