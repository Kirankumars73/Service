package com.kiran.upitracker.data.db

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity

object SeedData {

    val defaultCategories: List<CategoryEntity> = listOf(
        CategoryEntity(id = 1, name = "Food", iconKey = "restaurant", colorKey = "food", isDefault = true),
        CategoryEntity(id = 2, name = "Transport", iconKey = "directions_car", colorKey = "transport", isDefault = true),
        CategoryEntity(id = 3, name = "Shopping", iconKey = "shopping_bag", colorKey = "shopping", isDefault = true),
        CategoryEntity(id = 4, name = "Bills", iconKey = "receipt_long", colorKey = "bills", isDefault = true),
        CategoryEntity(id = 5, name = "Entertainment", iconKey = "movie", colorKey = "entertainment", isDefault = true),
        CategoryEntity(id = 6, name = "Health", iconKey = "favorite", colorKey = "health", isDefault = true),
        CategoryEntity(id = 7, name = "Groceries", iconKey = "shopping_cart", colorKey = "groceries", isDefault = true),
        CategoryEntity(id = 8, name = "Other", iconKey = "category", colorKey = "other", isDefault = true),
    )

    val builtInKeywordMap: List<Pair<String, Long>> = listOf(
        // Food (1)
        "swiggy" to 1L,
        "zomato" to 1L,
        "chaipoint" to 1L,
        "chai point" to 1L,
        "eatsure" to 1L,
        "dominos" to 1L,
        "mcdonald" to 1L,
        "kfc" to 1L,
        "starbucks" to 1L,
        "haldiram" to 1L,
        "biryani" to 1L,
        "bakery" to 1L,
        "cafe" to 1L,
        "restaurant" to 1L,
        // Transport (2)
        "uber" to 2L,
        "ola" to 2L,
        "rapido" to 2L,
        "irctc" to 2L,
        "redbus" to 2L,
        "metro" to 2L,
        "namma yatri" to 2L,
        "petrol" to 2L,
        "fuel" to 2L,
        "indianoil" to 2L,
        "bpcl" to 2L,
        "hpcl" to 2L,
        // Shopping (3)
        "amazon" to 3L,
        "flipkart" to 3L,
        "myntra" to 3L,
        "ajio" to 3L,
        "meesho" to 3L,
        "nykaa" to 3L,
        "decathlon" to 3L,
        "croma" to 3L,
        "reliance digital" to 3L,
        "tatacliq" to 3L,
        // Bills (4)
        "electricity" to 4L,
        "bescom" to 4L,
        "tatapower" to 4L,
        "recharge" to 4L,
        "jio" to 4L,
        "airtel" to 4L,
        "vodafone" to 4L,
        "bsnl" to 4L,
        "broadband" to 4L,
        "act fibernet" to 4L,
        "fastag" to 4L,
        "tataplay" to 4L,
        // Entertainment (5)
        "netflix" to 5L,
        "spotify" to 5L,
        "bookmyshow" to 5L,
        "pvr" to 5L,
        "inox" to 5L,
        "hotstar" to 5L,
        "prime video" to 5L,
        "youtube" to 5L,
        "steam" to 5L,
        // Health (6)
        "apollo" to 6L,
        "pharmeasy" to 6L,
        "onemg" to 6L,
        "netmeds" to 6L,
        "medplus" to 6L,
        "pharmacy" to 6L,
        "hospital" to 6L,
        "clinic" to 6L,
        "practo" to 6L,
        // Groceries (7)
        "blinkit" to 7L,
        "zepto" to 7L,
        "instamart" to 7L,
        "bigbasket" to 7L,
        "dmart" to 7L,
        "jiomart" to 7L,
        "supermarket" to 7L,
        "kirana" to 7L,
    )

    val defaultBankSenders: List<BankSenderEntity> = listOf(
        BankSenderEntity("HDFCBK", "HDFC Bank", true),
        BankSenderEntity("SBIUPI", "SBI UPI", true),
        BankSenderEntity("SBIINB", "State Bank of India", true),
        BankSenderEntity("SBIPSG", "SBI Payments", true),
        BankSenderEntity("ICICIB", "ICICI Bank", true),
        BankSenderEntity("AXISBK", "Axis Bank", true),
        BankSenderEntity("KOTAKB", "Kotak Mahindra Bank", true),
        BankSenderEntity("YESBNK", "Yes Bank", true),
        BankSenderEntity("INDUSB", "IndusInd Bank", true),
        BankSenderEntity("IDFCFB", "IDFC First Bank", true),
        BankSenderEntity("PNBSMS", "Punjab National Bank", true),
        BankSenderEntity("BOBSMS", "Bank of Baroda", true),
        BankSenderEntity("CANBNK", "Canara Bank", true),
        BankSenderEntity("FEDBNK", "Federal Bank", true),
        BankSenderEntity("BOIIND", "Bank of India", true),
        BankSenderEntity("PAYTMB", "Paytm Payments Bank", true),
        BankSenderEntity("AIRBNK", "Airtel Payments Bank", true),
        BankSenderEntity("JIOPAY", "Jio Payments Bank", true),
    )

    fun seedDatabase(db: SupportSQLiteDatabase) {
        db.beginTransaction()
        try {
            defaultCategories.forEach { cat ->
                val cv = ContentValues().apply {
                    put("id", cat.id)
                    put("name", cat.name)
                    put("iconKey", cat.iconKey)
                    put("colorKey", cat.colorKey)
                    put("isDefault", if (cat.isDefault) 1 else 0)
                }
                db.insert("categories", SQLiteDatabase.CONFLICT_IGNORE, cv)
            }
            builtInKeywordMap.forEachIndexed { index, (pattern, categoryId) ->
                val cv = ContentValues().apply {
                    put("pattern", pattern)
                    put("categoryId", categoryId)
                    put("priority", 100 - index.coerceAtMost(99))
                    put("isUserRule", 0)
                }
                db.insert("merchant_rules", SQLiteDatabase.CONFLICT_IGNORE, cv)
            }
            defaultBankSenders.forEach { bank ->
                val cv = ContentValues().apply {
                    put("code", bank.code)
                    put("displayName", bank.displayName)
                    put("enabled", if (bank.enabled) 1 else 0)
                }
                db.insert("bank_senders", SQLiteDatabase.CONFLICT_IGNORE, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
