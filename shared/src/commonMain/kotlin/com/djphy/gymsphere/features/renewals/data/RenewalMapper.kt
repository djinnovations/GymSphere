package com.djphy.gymsphere.features.renewals.data

import com.djphy.gymsphere.features.renewals.RenewalMember

class RenewalMapper {

    fun toMember(dto: RenewalDto) = RenewalMember(
        id = dto.memberId,
        name = dto.name ?: "Unknown member",
        phone = dto.phone?.takeIf { it.isNotBlank() },
        email = dto.email?.takeIf { it.isNotBlank() },
        gymName = dto.gymName ?: "your gym",
        planType = dto.planType,
        trainingType = dto.trainingType,
        daysLeft = dto.daysLeft,
        expiryText = expiryText(dto.daysLeft)
    )

    private fun expiryText(daysLeft: Int): String = when {
        daysLeft == 0 -> "Expires today"
        daysLeft == 1 -> "Expires tomorrow"
        daysLeft > 1 -> "Expires in $daysLeft days"
        daysLeft == -1 -> "Expired yesterday"
        else -> "Expired ${-daysLeft} days ago"
    }
}
