# MoneyTrack

MoneyTrack is a modern, beautifully designed Android application to track your personal finances, built entirely with modern Android development standards. Keep a close eye on your wallets, track daily expenses, manage subscriptions, and understand your real net worth through intuitive analytics.

## ✨ Features

- **Dashboard**: A comprehensive overview of your financial health, including Liquid Balance, Pure Net Worth, and a Balanced Wallet metric.
- **Wallets Management**: Keep track of multiple wallets, including Cash, Bank Accounts, Credit Cards, and even "Person" wallets to track money you owe or are owed.
- **Transactions Tracking**: Add Incomes, Expenses, and Wallet-to-Wallet Transfers seamlessly.
- **Analytics**: Visualize your spending habits over the month with beautiful charts.
- **Upcoming Subscriptions**: Track recurring expenses (like Spotify or Netflix) directly on the dashboard.

## 🛠 Tech Stack & Architecture

This project is built using the recommended modern Android tech stack, following the Clean Architecture pattern (Domain, Data, and UI layers):

- **Kotlin**: The primary language for the project.
- **Jetpack Compose**: For a fully declarative, beautiful, and fluid UI.
- **Material 3**: Utilizing modern Material Design guidelines, complete with dynamic colors, glassmorphism, and custom UI components.
- **Room Database**: For robust local data persistence and offline-first capabilities.
- **Hilt**: For Dependency Injection, keeping the codebase decoupled and testable.
- **Coroutines & Flow**: Used extensively for asynchronous tasks and reactive, real-time UI updates.
- **Vico Charts**: For rendering elegant pie charts and donut charts in the Analytics section.
- **Navigation Compose**: Type-safe navigation across different app screens.

## 🧮 Financial Calculations Explained

MoneyTrack uses three distinct metrics to give you a complete picture of your financial health. These are calculated on the main Dashboard:

### 1. Available (Liquid) Balance
This is the money you actually have on hand right now. 
- **The Math**: It calculates the sum of all your standard wallets (`CASH`, `BANK_ACCOUNT`, `CREDIT_CARD`).
- **Excludes**: It deliberately excludes `PERSON` wallets (debts/loans), giving you a real-world figure of your spendable cash.

### 2. Pure Net Worth
This is your absolute net worth, factoring in everything you have, everything you owe, and everything owed to you.
- **The Math**: The sum of **all** wallets combined (`SUM(balance) FROM wallets`).
- **Includes**: If your friend owes you $50 (positive `PERSON` wallet balance), it adds to your net worth. If you owe the bank $100 (negative balance), it reduces your net worth. 

### 3. Balanced Wallet
The Balanced Wallet is a custom metric designed to give you a conservative, highly secure estimate of your balance by heavily penalizing debts.
- **The Math**: `Pure Net Worth - Total Borrowed`.
- **How it works**: It takes your `Pure Net Worth` and specifically subtracts any negative balances from `PERSON` wallets again (`wallets.filter { it.type == PERSON && it.balance < 0 }`). 
- **The Choice**: This calculation forces the user to prioritize paying off debts. By double-deducting borrowed money from the overall net worth, it psychologically encourages you to clear debts to see your "Balanced Wallet" return to normal levels. 

## 📂 Project Structure

- `data/`: Contains Room Database entities, DAOs, and repository implementations. Handles local data sources.
- `domain/`: Contains core business logic, including Repositories interfaces and domain models (`Wallet`, `Transaction`, `Category`).
- `ui/`: The Jetpack Compose UI layer.
  - `ui/dashboard`: The main hub showing your balances, wallets carousel, and recent activities.
  - `ui/analytics`: In-depth breakdown of expenses by category.
  - `ui/components`: Reusable, styled Compose components (like the `GlassmorphismCard` and `AnimatedCounter`).

## 🚀 Getting Started

To run this project locally:
1. Open the project in **Android Studio** (Koala or newer recommended).
2. Sync the project with Gradle files.
3. Run the `app` module on an emulator or physical device running Android 8.0 (API 26) or higher.
