package com.example.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

data class BuyBreakdown(
    val orderAmount: Double,
    val commissionPercent: Double,
    val percentageCommission: Double,
    val fixedBonus: Double,
    val totalCommission: Double,
    val totalSettlementCredit: Double
)

object CommissionCalculator {

    fun roundCurrency(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    fun calculateBuyBreakdown(
        orderAmount: Double,
        commissionPercent: Double,
        fixedBonus: Double
    ): BuyBreakdown {
        val pctAmount = roundCurrency(orderAmount * (commissionPercent / 100.0))
        val fixed = roundCurrency(fixedBonus)
        val totalComm = roundCurrency(pctAmount + fixed)
        val totalCredit = roundCurrency(orderAmount + totalComm)
        return BuyBreakdown(
            orderAmount = roundCurrency(orderAmount),
            commissionPercent = commissionPercent,
            percentageCommission = pctAmount,
            fixedBonus = fixed,
            totalCommission = totalComm,
            totalSettlementCredit = totalCredit
        )
    }

    fun calculateTeamCommission(amount: Double, teamRatePercent: Double): Double {
        if (amount <= 0.0 || teamRatePercent <= 0.0) return 0.0
        return roundCurrency(amount * (teamRatePercent / 100.0))
    }

    fun maskAccountNumber(accountNumber: String): String {
        val clean = accountNumber.trim().replace(" ", "")
        if (clean.length <= 4) return "XXXX $clean"
        val last4 = clean.takeLast(4)
        return "XXXX XXXX $last4"
    }

    fun isValidIfsc(ifsc: String): Boolean {
        val normalized = ifsc.trim().uppercase(Locale.US)
        return Regex("^[A-Z]{4}0[A-Z0-9]{6}$").matches(normalized)
    }

    fun isValidUpi(upi: String): Boolean {
        val normalized = upi.trim()
        return Regex("^[a-zA-Z0-9._-]{2,}@[a-zA-Z]{2,}$").matches(normalized)
    }

    fun generateTransactionId(prefix: String): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val randomPart = (100000..999999).random()
        return "$prefix-$datePart-$randomPart"
    }

    fun generateReferralCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..6).map { chars.random() }.joinToString("")
        return "TL-$suffix"
    }

    fun formatInr(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        return formatter.format(amount)
    }
}
