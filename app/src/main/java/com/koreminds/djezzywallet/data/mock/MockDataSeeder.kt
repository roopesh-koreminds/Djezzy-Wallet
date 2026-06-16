package com.koreminds.djezzywallet.data.mock

import com.koreminds.djezzywallet.data.local.AppDatabase
import com.koreminds.djezzywallet.data.local.entity.BillEntity
import com.koreminds.djezzywallet.data.local.entity.CardEntity
import com.koreminds.djezzywallet.data.local.entity.CardScheme
import com.koreminds.djezzywallet.data.local.entity.CardType
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.data.local.entity.TransactionEntity
import com.koreminds.djezzywallet.data.local.entity.TxStatus
import com.koreminds.djezzywallet.data.local.entity.TxType
import com.koreminds.djezzywallet.data.local.entity.WalletEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockDataSeeder @Inject constructor(
    private val db: AppDatabase
) {
    suspend fun seedIfEmpty() {
        if (db.walletDao().get() == null) {
            db.walletDao().upsert(
                WalletEntity(
                    id = 1,
                    userName = "Karim Boudiaf",
                    phoneNumber = "+213 555 12 34 56",
                    balance = 147_500,
                    kycLevel = 0
                )
            )
        }
        if (db.contactDao().count() == 0) {
            db.contactDao().insertAll(seedContacts())
        }
        if (db.transactionDao().count() == 0) {
            db.transactionDao().insertAll(seedTransactions())
        }
        if (db.cardDao().count() == 0) {
            db.cardDao().insertAll(seedCards())
        }
        if (db.billDao().count() == 0) {
            db.billDao().insertAll(seedBills())
        }
    }

    private fun seedContacts() = listOf(
        ContactEntity(name = "Yasmine Hadjeb", phone = "+213 661 23 45 67", isRegistered = true, avatarColor = 0xFFE879A7, lastSeen = "Hier"),
        ContactEntity(name = "Mohamed Bensalah", phone = "+213 770 11 22 33", isRegistered = true, avatarColor = 0xFF5B8DEF, lastSeen = "12 juin"),
        ContactEntity(name = "Amina Cherif", phone = "+213 555 98 76 54", isRegistered = true, avatarColor = 0xFF06A77D, lastSeen = "10 juin"),
        ContactEntity(name = "Sofiane (frère)", phone = "+213 540 33 44 55", isRegistered = false, avatarColor = 0xFFD97706, lastSeen = "8 juin"),
        ContactEntity(name = "Lina Aroua", phone = "+213 696 87 65 43", isRegistered = true, avatarColor = 0xFF7C3AED, lastSeen = "5 juin"),
        ContactEntity(name = "Riad Mansouri", phone = "+213 555 44 55 66", isRegistered = false, avatarColor = 0xFF0891B2, lastSeen = "2 juin"),
    )

    private fun seedTransactions(): List<TransactionEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        return listOf(
            TransactionEntity(
                type = TxType.REMITTANCE.name, status = TxStatus.COMPLETED.name,
                title = "Reçu de Paris", subtitle = "Fatima Boudiaf · €100",
                amount = 14_800, counterparty = "Fatima Boudiaf",
                reference = "DJZ-REM-884221", timestamp = now - 2 * hour
            ),
            TransactionEntity(
                type = TxType.SEND.name, status = TxStatus.COMPLETED.name,
                title = "Yasmine Hadjeb", subtitle = "P2P · 0661 23 45 67",
                amount = -5_000, counterparty = "Yasmine Hadjeb",
                reference = "DJZ-841273", timestamp = now - 18 * hour
            ),
            TransactionEntity(
                type = TxType.MERCHANT.name, status = TxStatus.COMPLETED.name,
                title = "Carrefour Bab Ezzouar", subtitle = "QR · Courses",
                amount = -2_150, reference = "DJZ-MCH-77441",
                timestamp = now - 20 * hour
            ),
            TransactionEntity(
                type = TxType.RECHARGE.name, status = TxStatus.COMPLETED.name,
                title = "Flexy", subtitle = "+213 555 12 34 56",
                amount = -1_000, reference = "DJZ-RCH-99812",
                timestamp = now - 3 * 24 * hour
            ),
            TransactionEntity(
                type = TxType.BILL.name, status = TxStatus.COMPLETED.name,
                title = "Sonelgaz", subtitle = "Facture juin",
                amount = -3_800, reference = "SNL-7741223",
                timestamp = now - 5 * 24 * hour
            ),
            TransactionEntity(
                type = TxType.RECEIVE.name, status = TxStatus.COMPLETED.name,
                title = "Mohamed Bensalah", subtitle = "P2P",
                amount = 2_500, reference = "DJZ-664422",
                timestamp = now - 7 * 24 * hour
            ),
        )
    }

    private fun seedCards() = listOf(
        CardEntity(
            scheme = CardScheme.VISA.name, type = CardType.VIRTUAL.name,
            holder = "KARIM BOUDIAF", last4 = "2967",
            pan = "4571 8821 0044 2967", expiry = "11/29", cvv = "447"
        ),
        CardEntity(
            scheme = CardScheme.MASTERCARD.name, type = CardType.VIRTUAL.name,
            holder = "KARIM BOUDIAF", last4 = "8134",
            pan = "5418 9923 1100 8134", expiry = "07/30", cvv = "302",
            onlineEnabled = false, monthlyLimit = 50_000, monthlySpent = 12_400
        ),
    )

    private fun seedBills() = listOf(
        BillEntity(
            id = "sonelgaz-juin", providerId = "sonelgaz", providerName = "Sonelgaz",
            category = "Électricité & gaz", emoji = "⚡", accentColor = 0xFFFFC107,
            customerRef = "20416-08842", period = "Juin 2026",
            amount = 3_800, dueDate = "22 juin"
        ),
        BillEntity(
            id = "seaal-juin", providerId = "seaal", providerName = "SEAAL",
            category = "Eau · Alger", emoji = "💧", accentColor = 0xFF0891B2,
            customerRef = "7740-2233", period = "Juin 2026",
            amount = 1_200, dueDate = "28 juin"
        ),
        BillEntity(
            id = "at-juin", providerId = "at", providerName = "Algérie Télécom",
            category = "Internet fibre", emoji = "🌐", accentColor = 0xFF6366F1,
            customerRef = "IDOOM-883421", period = "Juin 2026",
            amount = 2_500, dueDate = "30 juin"
        ),
    )
}
