package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.WorkOrder
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private const val UTF8_BOM = "\uFEFF"
    private const val EXPORTS_DIR = "exports"

    private val CSV_HEADERS = listOf(
        "PTE",
        "OT",
        "URE",
        "Estatus",
        "Tipo de Obra",
        "Descripción",
        "Macropera / Tramo",
        "Prog. Inicio",
        "Prog. LPO",
        "Prog. TTT",
        "Real LPO",
        "Real TTT",
        "TTT Concluido",
        "Pronóstico LPO",
        "Pronóstico TTT",
        "Reprogramación 1",
        "Reprogramación 2",
        "Reprogramación 3",
        "Reprogramación 4",
        "Reprogramación 5"
    )

    fun generateExportFileName(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        return "reporte_ordenes_${formatter.format(Date(nowMillis))}.csv"
    }

    fun buildWorkOrdersCsv(orders: List<WorkOrder>): String {
        val sb = StringBuilder()
        sb.append(UTF8_BOM)
        sb.append(CSV_HEADERS.joinToString(",") { escapeCsvField(it) })
        sb.append("\r\n")

        orders.forEach { order ->
            val row = listOf(
                order.pte,
                order.ot,
                order.ure,
                order.parsedStatus.label,
                order.parsedWorkType.label,
                order.description,
                order.locationZone,
                order.progInicio,
                order.progLpo,
                order.progTtt,
                order.realLpo,
                order.realTtt,
                if (order.realTttCompleted) "Sí" else "No",
                order.pronLpo,
                order.pronTtt,
                order.reprog1,
                order.reprog2,
                order.reprog3,
                order.reprog4,
                order.reprog5
            )
            sb.append(row.joinToString(",") { escapeCsvField(it) })
            sb.append("\r\n")
        }
        return sb.toString()
    }

    internal fun escapeCsvField(value: String): String {
        val normalized = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val needsQuotes = normalized.contains(',') ||
            normalized.contains('"') ||
            normalized.contains('\n') ||
            normalized.contains('\r')
        return if (needsQuotes) {
            "\"${normalized.replace("\"", "\"\"")}\""
        } else {
            normalized
        }
    }

    fun writeCsvToLocalFile(
        context: Context,
        orders: List<WorkOrder>,
        fileName: String = generateExportFileName()
    ): Pair<File, Uri> {
        val exportsDir = File(context.filesDir, EXPORTS_DIR).apply {
            if (!exists()) mkdirs()
        }
        val targetFile = File(exportsDir, fileName)
        targetFile.writeText(buildWorkOrdersCsv(orders), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
        return targetFile to uri
    }

    fun writeCsvToUri(context: Context, uri: Uri, orders: List<WorkOrder>) {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(buildWorkOrdersCsv(orders).toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: error("No se pudo abrir el archivo destino para escribir el CSV.")
    }

    fun createShareCsvIntent(uri: Uri, fileName: String, orderCount: Int): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte de Órdenes de Trabajo ($orderCount)")
            putExtra(
                Intent.EXTRA_TEXT,
                "Adjunto el reporte CSV ($fileName) con $orderCount órdenes de trabajo filtradas."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Compartir reporte CSV")
    }
}
