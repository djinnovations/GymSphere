package com.djphy.gymsphere.features.reports.export

import androidx.compose.runtime.Composable

/** Opens the phone's share sheet with a CSV file (WhatsApp, Gmail, Drive, …). */
fun interface CsvSharer {
    fun share(fileName: String, content: String)
}

/** Android and iOS each provide their own version (see androidMain / iosMain). */
@Composable
expect fun rememberCsvSharer(): CsvSharer
