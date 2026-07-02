package com.ouailal.moneytrack.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.ouailal.moneytrack.domain.model.WalletType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Maps icon name strings to Material Icons.
 */
fun getIconForName(iconName: String): ImageVector {
    return when (iconName) {
        "restaurant" -> Icons.Filled.Restaurant
        "directions_car" -> Icons.Filled.DirectionsCar
        "shopping_bag" -> Icons.Filled.ShoppingBag
        "bolt" -> Icons.Filled.Bolt
        "movie" -> Icons.Filled.Movie
        "local_hospital" -> Icons.Filled.LocalHospital
        "school" -> Icons.Filled.School
        "payments" -> Icons.Filled.Payments
        "work" -> Icons.Filled.Work
        "card_giftcard" -> Icons.Filled.CardGiftcard
        "flight" -> Icons.Filled.Flight
        "swap_horiz" -> Icons.Filled.SwapHoriz
        "more_horiz" -> Icons.Filled.MoreHoriz
        "credit_card" -> Icons.Filled.CreditCard
        "account_balance" -> Icons.Filled.AccountBalance
        "wallet" -> Icons.Filled.Wallet
        else -> Icons.Filled.AttachMoney
    }
}

/**
 * Returns appropriate icon for wallet type.
 */
fun getWalletIcon(type: WalletType): ImageVector {
    return when (type) {
        WalletType.CASH -> Icons.Filled.Wallet
        WalletType.BANK_ACCOUNT -> Icons.Filled.AccountBalance
        WalletType.CREDIT_CARD -> Icons.Filled.CreditCard
        WalletType.PERSON -> Icons.Filled.AccountBalance // Using a generic icon for Person
    }
}

/**
 * Formats amount in Moroccan Dirhams.
 */
fun formatAmount(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.FRANCE).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "${formatter.format(amount)} DH"
}

/**
 * Formats timestamp to readable date string.
 */
fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Formats timestamp to readable date with time.
 */
fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Formats timestamp to day header format.
 */
fun formatDateHeader(timestamp: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Returns a friendly wallet type label.
 */
fun WalletType.displayName(): String = when (this) {
    WalletType.CASH -> "Cash"
    WalletType.BANK_ACCOUNT -> "Bank Account"
    WalletType.CREDIT_CARD -> "Credit Card"
    WalletType.PERSON -> "Person"
}
