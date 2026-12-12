package com.djphy.gymsphere.features.reports.export

import com.djphy.gymsphere.features.reports.data.ExportPayment
import com.djphy.gymsphere.features.reports.data.ReportPeriod
import kotlin.math.round

/** A ready-to-share CSV file. */
data class CsvExport(val fileName: String, val content: String)

/** "payments_last_30_days.csv" */
fun csvFileName(period: ReportPeriod): String =
    "payments_" + period.label.lowercase().replace(" ", "_") + ".csv"

/**
 * Builds the CSV text. Opens correctly in Excel, Google Sheets and Numbers.
 * The ﻿ at the start tells Excel the file is UTF-8 (so Hindi/Tamil names show properly).
 */
fun buildPaymentsCsv(rows: List<ExportPayment>): String {
    val sb = StringBuilder("﻿")
    sb.appendRow("Date", "Time", "Member", "Phone", "Plan", "Type", "Amount (INR)", "Notes")

    rows.forEach { r ->
        sb.appendRow(
            r.date,
            r.time,
            r.memberName,
            PhoneCell(r.phone.orEmpty()),
            r.planType.orEmpty(),
            r.paymentType?.replaceFirstChar { it.uppercase() }.orEmpty(),  // "renewal" -> "Renewal"
            formatAmount(r.amount),
            r.notes.orEmpty()
        )
    }

    sb.appendRow("", "", "", "", "", "Total", formatAmount(rows.sumOf { it.amount }), "")
    return sb.toString()
}

/** Marks a phone number so it's written as ="+91..." – Excel then shows it as text, not 9.19E+11. */
private class PhoneCell(val number: String)

private fun StringBuilder.appendRow(vararg cells: Any) {
    append(cells.joinToString(",") { cell ->
        when {
            cell is PhoneCell && cell.number.isNotBlank() && cell.number.all { it.isDigit() || it in "+- " } ->
                "\"=\"\"${cell.number}\"\"\""
            cell is PhoneCell -> escapeCell(cell.number)
            else -> escapeCell(cell.toString())
        }
    })
    append("\r\n")
}

/**
 * - Wraps a cell in quotes if it has a comma, quote or new line.
 * - Puts ' in front of text starting with = + - @ so a name or note can never run as an Excel formula.
 */
private fun escapeCell(value: String): String {
    var v = value
    if (v.isNotEmpty() && v.first() in "=+-@") v = "'$v"
    return if (v.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"" + v.replace("\"", "\"\"") + "\""
    } else v
}

/** 1100.0 -> "1100", 1100.5 -> "1100.5" */
private fun formatAmount(amount: Double): String {
    val rounded = round(amount * 100) / 100
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}
