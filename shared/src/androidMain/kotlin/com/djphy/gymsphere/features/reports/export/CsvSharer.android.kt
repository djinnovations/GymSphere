package com.djphy.gymsphere.features.reports.export

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
actual fun rememberCsvSharer(): CsvSharer {
    val context = LocalContext.current
    return remember(context) {
        CsvSharer { fileName, content ->
            // 1. Save the file in the app's private cache folder
            val folder = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(folder, fileName)
            file.writeText(content, Charsets.UTF_8)

            // 2. Give other apps temporary permission to read it
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",   // must match AndroidManifest
                file
            )

            // 3. Open the share sheet
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(send, "Export payments").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
