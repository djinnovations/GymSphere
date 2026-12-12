package com.djphy.gymsphere.features.members

import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto

/**
 * Price of a program for a duration. Used by Add Member AND Renew,
 * so both always charge the same amount.
 */
fun ProgramDto.priceFor(plan: SubscriptionPlan): Double = when (plan) {
    SubscriptionPlan.MONTHLY -> monthly_rate
    SubscriptionPlan.THREE_MONTHS -> quarterly_rate ?: (monthly_rate * 3 * 0.95)
    SubscriptionPlan.SIX_MONTHS -> bi_annual_rate ?: (monthly_rate * 6 * 0.90)
    SubscriptionPlan.ANNUAL -> annual_rate ?: (monthly_rate * 12 * 0.80)
}

/** "3 Months" → SubscriptionPlan.THREE_MONTHS (defaults to Monthly). */
fun subscriptionPlanFromLabel(label: String?): SubscriptionPlan =
    SubscriptionPlan.entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
        ?: SubscriptionPlan.MONTHLY
