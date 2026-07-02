package com.ouailal.moneytrack.data.local.mapper

import com.ouailal.moneytrack.data.local.entity.CategoryEntity
import com.ouailal.moneytrack.data.local.entity.TransactionEntity
import com.ouailal.moneytrack.data.local.entity.WalletEntity
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.Wallet

// ─── Wallet Mappers ─────────────────────────────────────────────────────────

fun WalletEntity.toDomain(): Wallet = Wallet(
    id = id,
    name = name,
    type = type,
    balance = balance
)

fun Wallet.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name,
    type = type,
    balance = balance
)

// ─── Transaction Mappers ────────────────────────────────────────────────────

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    type = type,
    amount = amount,
    currency = currency,
    fromWalletId = fromWalletId,
    toWalletId = toWalletId,
    categoryId = categoryId,
    note = note,
    dueDate = dueDate,
    timestamp = timestamp
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type,
    amount = amount,
    currency = currency,
    fromWalletId = fromWalletId,
    toWalletId = toWalletId,
    categoryId = categoryId,
    note = note,
    dueDate = dueDate,
    timestamp = timestamp
)

// ─── Category Mappers ───────────────────────────────────────────────────────

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconName = iconName,
    isDefault = isDefault
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconName = iconName,
    isDefault = isDefault
)

