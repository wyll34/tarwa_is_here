package com.ouailal.moneytrack.domain.model

/**
 * Represents a wallet/account where money is stored.
 */
data class Wallet(
    val id: Long = 0,
    val name: String,
    val type: WalletType,
    val balance: Double = 0.0
)

enum class WalletType {
    CASH,
    BANK_ACCOUNT,
    CREDIT_CARD,
    PERSON
}
