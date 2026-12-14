package com.djphy.gymsphere.features.members

import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import kotlin.math.roundToInt

/**
 * Price of a program for a duration. Used by Add Member AND Renew,
 * so both always charge the same amount.
 *
 * If the gym didn't set a 3 / 6 / 12-month price, the member pays the full
 * monthly price for each month – the app never adds a discount on its own.
 */
fun ProgramDto.priceFor(plan: SubscriptionPlan): Double = when (plan) {
    SubscriptionPlan.MONTHLY -> monthly_rate
    SubscriptionPlan.THREE_MONTHS -> quarterly_rate ?: (monthly_rate * 3)
    SubscriptionPlan.SIX_MONTHS -> bi_annual_rate ?: (monthly_rate * 6)
    SubscriptionPlan.ANNUAL -> annual_rate ?: (monthly_rate * 12)
}

/**
 * How much the gym's own price saves compared with paying monthly, e.g.
 * monthly ₹1,500, 3 months ₹3,500 -> full ₹4,500 -> 22% off.
 * Returns null when there is no saving (price not set, or same / higher than monthly).
 */
fun ProgramDto.discountPercentFor(plan: SubscriptionPlan): Int? {
    if (plan == SubscriptionPlan.MONTHLY || monthly_rate <= 0.0) return null
    val fullPrice = monthly_rate * plan.months
    val price = priceFor(plan)
    if (price >= fullPrice) return null
    return ((fullPrice - price) / fullPrice * 100).roundToInt().takeIf { it > 0 }
}

/** 2500.0 -> "2500", 2499.5 -> "2499.5" – fills the editable amount field. */
fun Double.asAmountInput(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()

/** Keeps only digits and one dot, so "2,200" or "₹2200" become "2200". */
fun String.onlyAmount(): String {
    val cleaned = filter { it.isDigit() || it == '.' }
    val dot = cleaned.indexOf('.')
    return if (dot == -1) cleaned else cleaned.substring(0, dot + 1) + cleaned.substring(dot + 1).replace(".", "")
}

/** "3 Months" → SubscriptionPlan.THREE_MONTHS (defaults to Monthly). */
fun subscriptionPlanFromLabel(label: String?): SubscriptionPlan =
    SubscriptionPlan.entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
        ?: SubscriptionPlan.MONTHLY