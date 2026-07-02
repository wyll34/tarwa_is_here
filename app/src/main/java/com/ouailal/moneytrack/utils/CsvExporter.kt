package com.ouailal.moneytrack.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.Wallet
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun exportTransactionsAndShare(
        context: Context,
        transactions: List<Transaction>,
        categories: List<Category>,
        wallets: List<Wallet>
    ) {
        try {
            val file = File(context.cacheDir, "transactions_export.csv")
            val writer = FileWriter(file)

            // Write header
            writer.append("Date,Type,Amount,Category,Wallet,Note\n")

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            transactions.forEach { tx ->
                val dateStr = dateFormat.format(Date(tx.timestamp))
                val typeStr = tx.type.name
                val amountStr = tx.amount.toString()
                val categoryName = categories.find { it.id == tx.categoryId }?.name ?: "Unknown"
                val walletName = wallets.find { it.id == tx.fromWalletId }?.name ?: "Unknown"
                val note = tx.note?.replace(",", " ") ?: ""

                writer.append("$dateStr,$typeStr,$amountStr,$categoryName,$walletName,$note\n")
            }

            writer.flush()
            writer.close()

            // Share file via FileProvider
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Export Transactions"))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
