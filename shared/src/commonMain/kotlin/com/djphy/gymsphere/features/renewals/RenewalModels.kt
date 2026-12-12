package com.djphy.gymsphere.features.renewals

data class RenewalMember(
    val id: String,
    val name: String,
    val phone: String?,
    val email: String?,
    val gymName: String,
    val planType: String?,      // current duration, e.g. "3 Months"
    val trainingType: String?,  // current program name, e.g. "cardio"
    val daysLeft: Int,          // 0 = today, negative = already expired
    val expiryText: String      // "Expires tomorrow", "Expired 5 days ago"
) {
    val isExpired: Boolean get() = daysLeft < 0
}
