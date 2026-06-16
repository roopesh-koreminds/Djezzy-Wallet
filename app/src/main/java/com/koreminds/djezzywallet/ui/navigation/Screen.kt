package com.koreminds.djezzywallet.ui.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")

    // Bottom nav roots
    data object Home : Screen("home")
    data object Cards : Screen("cards")
    data object Transactions : Screen("transactions")
    data object Profile : Screen("profile")

    // P2P flow
    data object SendContacts : Screen("send/contacts")
    data object SendAmount : Screen("send/amount/{contactId}") {
        fun create(contactId: Long) = "send/amount/$contactId"
    }
    data object SendReview : Screen("send/review/{contactId}/{amount}") {
        fun create(contactId: Long, amount: Long) = "send/review/$contactId/$amount"
    }
    data object SendSuccess : Screen("send/success/{txRef}/{escrow}") {
        fun create(ref: String, escrow: Boolean) = "send/success/$ref/$escrow"
    }

    // Recharge
    data object Recharge : Screen("recharge")
    data object RechargeSuccess : Screen("recharge/success/{ref}/{amount}") {
        fun create(ref: String, amount: Long) = "recharge/success/$ref/$amount"
    }

    // Bills
    data object Bills : Screen("bills")
    data object BillDetail : Screen("bills/{billId}") {
        fun create(id: String) = "bills/$id"
    }
    data object BillSuccess : Screen("bills/success/{ref}") {
        fun create(ref: String) = "bills/success/$ref"
    }

    // QR + BNPL
    data object QrScan : Screen("qr/scan")
    data object PayChoice : Screen("qr/choice")
    data object BnplPlan : Screen("qr/bnpl")
    data object PaySuccess : Screen("qr/success/{merchant}/{amount}") {
        fun create(merchant: String, amount: Long) = "qr/success/$merchant/$amount"
    }

    // KYC
    data object KycOverview : Screen("kyc")
    data object KycCnibe : Screen("kyc/cnibe")
    data object KycVideo : Screen("kyc/video")
    data object KycSuccess : Screen("kyc/success/{level}") {
        fun create(level: Int) = "kyc/success/$level"
    }

    // Remittance
    data object Remittance : Screen("remittance")

    // USSD
    data object Ussd : Screen("ussd")

    // BNPL active loans
    data object BnplLoans : Screen("bnpl/loans")
}
