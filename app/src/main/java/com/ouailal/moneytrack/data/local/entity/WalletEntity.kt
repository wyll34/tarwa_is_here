package com.ouailal.moneytrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ouailal.moneytrack.domain.model.WalletType

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: WalletType,
    val balance: Double = 0.0
)
