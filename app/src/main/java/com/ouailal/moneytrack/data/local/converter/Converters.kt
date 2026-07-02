package com.ouailal.moneytrack.data.local.converter

import androidx.room.TypeConverter

import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.model.WalletType

class Converters {

    @TypeConverter
    fun fromWalletType(value: WalletType): String = value.name

    @TypeConverter
    fun toWalletType(value: String): WalletType = WalletType.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

}
