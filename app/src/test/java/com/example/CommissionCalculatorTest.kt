package com.example

import com.example.domain.CommissionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommissionCalculatorTest {

    @Test
    fun `buy commission breakdown computes 4 percent plus 6 rupees`() {
        val breakdown = CommissionCalculator.calculateBuyBreakdown(
            orderAmount = 1000.0,
            commissionPercent = 4.0,
            fixedBonus = 6.0
        )
        assertEquals(1000.0, breakdown.orderAmount, 0.001)
        assertEquals(40.0, breakdown.percentageCommission, 0.001)
        assertEquals(6.0, breakdown.fixedBonus, 0.001)
        assertEquals(46.0, breakdown.totalCommission, 0.001)
        assertEquals(1046.0, breakdown.totalSettlementCredit, 0.001)
    }

    @Test
    fun `team commission computes 0_5 percent accurately`() {
        val commission = CommissionCalculator.calculateTeamCommission(
            amount = 2000.0,
            teamRatePercent = 0.5
        )
        assertEquals(10.0, commission, 0.001)
    }

    @Test
    fun `bank account masking hides leading digits`() {
        assertEquals("XXXX XXXX 7890", CommissionCalculator.maskAccountNumber("1234567890"))
        assertEquals("XXXX XXXX 4321", CommissionCalculator.maskAccountNumber("99887766554321"))
    }

    @Test
    fun `ifsc and upi validators enforce expected formats`() {
        assertTrue(CommissionCalculator.isValidIfsc("HDFC0001234"))
        assertTrue(CommissionCalculator.isValidIfsc("sbin0000123"))
        assertFalse(CommissionCalculator.isValidIfsc("HDFC1001234"))
        assertFalse(CommissionCalculator.isValidIfsc("SHORT"))

        assertTrue(CommissionCalculator.isValidUpi("alice.trader@okicici"))
        assertFalse(CommissionCalculator.isValidUpi("invalidupi"))
    }
}
