package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.WorkOrder
import com.example.model.WorkOrderStatus
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object PdfExporter {

    private const val EXPORTS_DIR = "exports"
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 30f
    private const val MARGIN_TOP = 30f
    private const val MARGIN_BOTTOM = 38f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)

    fun generatePdfFileName(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        return "reporte_ordenes_${formatter.format(Date(nowMillis))}.pdf"
    }

    fun formatStatusSummary(orders: List<WorkOrder>): String {
        if (orders.isEmpty()) return "Sin órdenes"
        return WorkOrderStatus.entries
            .mapNotNull { status ->
                val count = orders.count { it.parsedStatus == status }
                if (count > 0) "${status.label}: $count" else null
            }
            .joinToString("  ·  ")
    }

    fun writePdfToLocalFile(
        context: Context,
        orders: List<WorkOrder>,
        fileName: String = generatePdfFileName()
    ): Pair<File, Uri> {
        val exportsDir = File(context.filesDir, EXPORTS_DIR).apply {
            if (!exists()) mkdirs()
        }
        val targetFile = File(exportsDir, fileName)
        targetFile.outputStream().use { stream ->
            writePdfToStream(stream, orders)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
        return targetFile to uri
    }

    fun writePdfToUri(context: Context, uri: Uri, orders: List<WorkOrder>) {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            writePdfToStream(stream, orders)
            stream.flush()
        } ?: error("No se pudo abrir el archivo destino para escribir el PDF.")
    }

    fun createSharePdfIntent(uri: Uri, fileName: String, orderCount: Int): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte PDF de Órdenes de Trabajo ($orderCount)")
            putExtra(
                Intent.EXTRA_TEXT,
                "Adjunto el reporte PDF ($fileName) con $orderCount órdenes de trabajo seleccionadas."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Compartir reporte PDF")
    }

    fun renderPdfPreviewPages(
        context: Context,
        orders: List<WorkOrder>,
        targetWidthPx: Int = 892
    ): List<Bitmap> {
        val previewFile = File(context.cacheDir, "preview_workorders_report.pdf")
        try {
            previewFile.outputStream().use { stream ->
                writePdfToStream(stream, orders)
            }
            val pfd = ParcelFileDescriptor.open(previewFile, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    return List(renderer.pageCount) { pageIndex ->
                        renderer.openPage(pageIndex).use { page ->
                            val aspectRatio = page.height.toFloat() / page.width.toFloat()
                            val targetHeightPx = (targetWidthPx * aspectRatio).roundToInt().coerceAtLeast(1)
                            Bitmap.createBitmap(targetWidthPx, targetHeightPx, Bitmap.Config.ARGB_8888).also { bitmap ->
                                bitmap.eraseColor(Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            }
                        }
                    }
                }
            }
        } finally {
            if (previewFile.exists()) {
                previewFile.delete()
            }
        }
    }

    fun writePdfToStream(outputStream: OutputStream, orders: List<WorkOrder>) {
        val document = PdfDocument()
        try {
            val timestamp = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            val summaryLine = formatStatusSummary(orders)

            val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
            }
            val headerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(203, 213, 225)
                textSize = 9.5f
            }
            val summaryBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(241, 245, 249)
            }
            val summaryTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(51, 65, 85)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
            }
            val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(226, 232, 240)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val codePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val workTypePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(71, 85, 105)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 41, 59)
                textSize = 9.2f
            }
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(71, 85, 105)
                textSize = 8.2f
            }
            val milestonePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(51, 65, 85)
                textSize = 8f
            }
            val reprogPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(37, 99, 235)
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(100, 116, 139)
                textSize = 8f
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(226, 232, 240)
                strokeWidth = 0.8f
            }

            var pageNumber = 1
            var page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            var canvas = page.canvas

            // Draw page 1 header banner
            val headerRect = RectF(MARGIN_X, MARGIN_TOP, PAGE_WIDTH - MARGIN_X, MARGIN_TOP + 54f)
            canvas.drawRoundRect(headerRect, 8f, 8f, headerBgPaint)
            canvas.drawText(
                "TallerOps · Reporte de Órdenes de Trabajo",
                MARGIN_X + 14f,
                MARGIN_TOP + 23f,
                headerTitlePaint
            )
            canvas.drawText(
                "Generado: $timestamp   ·   Total incluidas: ${orders.size}",
                MARGIN_X + 14f,
                MARGIN_TOP + 40f,
                headerSubPaint
            )

            var cursorY = MARGIN_TOP + 62f

            val summaryLayout = StaticLayout.Builder
                .obtain(summaryLine, 0, summaryLine.length, summaryTextPaint, (CONTENT_WIDTH - 20f).toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1f)
                .build()
            val summaryBoxHeight = summaryLayout.height + 12f
            canvas.drawRoundRect(
                RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + summaryBoxHeight),
                6f,
                6f,
                summaryBgPaint
            )
            canvas.save()
            canvas.translate(MARGIN_X + 10f, cursorY + 6f)
            summaryLayout.draw(canvas)
            canvas.restore()

            cursorY += summaryBoxHeight + 12f

            val maxBodyY = PAGE_HEIGHT - MARGIN_BOTTOM - 16f

            orders.forEach { order ->
                val textWidth = (CONTENT_WIDTH - 28f).toInt()
                val descLayout = StaticLayout.Builder
                    .obtain(order.description, 0, order.description.length, descPaint, textWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1f)
                    .build()

                val reprogText = if (order.reprogramaciones.isNotEmpty()) {
                    "Reprogramaciones: " + order.reprogramaciones
                        .mapIndexed { idx, value -> "R${idx + 1}: $value" }
                        .joinToString("  ·  ")
                } else {
                    ""
                }
                val reprogLayout = if (reprogText.isNotEmpty()) {
                    StaticLayout.Builder
                        .obtain(reprogText, 0, reprogText.length, reprogPaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setLineSpacing(1.5f, 1f)
                        .build()
                } else {
                    null
                }

                val cardHeight = 26f + // top code + status row
                    14f + // work type + zone
                    descLayout.height.toFloat() + 8f +
                    28f + // 2 milestone lines
                    (if (reprogLayout != null) reprogLayout.height.toFloat() + 6f else 0f) +
                    12f // bottom padding

                if (cursorY + cardHeight > maxBodyY) {
                    drawFooter(canvas, pageNumber, dividerPaint, footerPaint)
                    document.finishPage(page)

                    pageNumber += 1
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    )
                    canvas = page.canvas
                    cursorY = MARGIN_TOP
                }

                val cardRect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + cardHeight)
                canvas.drawRoundRect(cardRect, 7f, 7f, cardBgPaint)
                canvas.drawRoundRect(cardRect, 7f, 7f, cardBorderPaint)

                val (statusFg, statusBg) = statusPdfColors(order.parsedStatus)
                stripePaint.color = statusFg
                canvas.drawRoundRect(
                    RectF(MARGIN_X, cursorY, MARGIN_X + 4.5f, cursorY + cardHeight),
                    3f,
                    3f,
                    stripePaint
                )

                val contentLeft = MARGIN_X + 14f
                var y = cursorY + 18f

                val codeHeader = buildString {
                    append("PTE ${order.pte}   |   OT ${order.ot.ifBlank { "--" }}")
                    if (order.ure.isNotBlank()) append("   |   URE ${order.ure}")
                }
                canvas.drawText(codeHeader, contentLeft, y, codePaint)

                // Status pill on the right
                val statusLabel = order.parsedStatus.label
                val badgeTextWidth = badgeTextPaint.measureText(statusLabel)
                val badgeWidth = badgeTextWidth + 14f
                val badgeRight = PAGE_WIDTH - MARGIN_X - 10f
                val badgeLeft = badgeRight - badgeWidth
                badgeBgPaint.color = statusBg
                badgeTextPaint.color = statusFg
                canvas.drawRoundRect(
                    RectF(badgeLeft, y - 11f, badgeRight, y + 4f),
                    4f,
                    4f,
                    badgeBgPaint
                )
                canvas.drawText(statusLabel, badgeLeft + 7f, y - 0.5f, badgeTextPaint)

                y += 14f
                canvas.drawText(
                    "${order.parsedWorkType.label}   ·   ${order.locationZone}",
                    contentLeft,
                    y,
                    workTypePaint
                )

                y += 6f
                canvas.save()
                canvas.translate(contentLeft, y)
                descLayout.draw(canvas)
                canvas.restore()
                y += descLayout.height.toFloat() + 12f

                canvas.drawText(
                    "Prog. Rev. 0 -> Ini: ${order.progInicio}  |  LPO: ${order.progLpo}  |  TTT: ${order.progTtt}",
                    contentLeft,
                    y,
                    milestonePaint
                )
                y += 12f
                val realTttSuffix = if (order.realTttCompleted) " (Concluido)" else ""
                canvas.drawText(
                    "Real -> LPO: ${order.realLpo}  |  TTT: ${order.realTtt}$realTttSuffix     ·     Pronóstico -> LPO: ${order.pronLpo}  |  TTT: ${order.pronTtt}",
                    contentLeft,
                    y,
                    metaPaint
                )

                if (reprogLayout != null) {
                    y += 6f
                    canvas.save()
                    canvas.translate(contentLeft, y)
                    reprogLayout.draw(canvas)
                    canvas.restore()
                }

                cursorY += cardHeight + 9f
            }

            drawFooter(canvas, pageNumber, dividerPaint, footerPaint)
            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNumber: Int,
        dividerPaint: Paint,
        footerPaint: TextPaint
    ) {
        val lineY = PAGE_HEIGHT - MARGIN_BOTTOM
        canvas.drawLine(MARGIN_X, lineY, PAGE_WIDTH - MARGIN_X, lineY, dividerPaint)
        canvas.drawText(
            "TallerOps · Reporte generado localmente",
            MARGIN_X,
            lineY + 14f,
            footerPaint
        )
        val pageText = "Página $pageNumber"
        val pageTextWidth = footerPaint.measureText(pageText)
        canvas.drawText(
            pageText,
            PAGE_WIDTH - MARGIN_X - pageTextWidth,
            lineY + 14f,
            footerPaint
        )
    }

    private fun statusPdfColors(status: WorkOrderStatus): Pair<Int, Int> = when (status) {
        WorkOrderStatus.PENDIENTE -> Color.rgb(180, 83, 9) to Color.rgb(254, 243, 199)
        WorkOrderStatus.EN_PROCESO -> Color.rgb(29, 78, 216) to Color.rgb(219, 234, 254)
        WorkOrderStatus.POR_ENVIAR_RO -> Color.rgb(194, 65, 12) to Color.rgb(255, 237, 213)
        WorkOrderStatus.EN_REVISION -> Color.rgb(109, 40, 217) to Color.rgb(237, 233, 254)
        WorkOrderStatus.APROBADA -> Color.rgb(3, 105, 161) to Color.rgb(224, 242, 254)
        WorkOrderStatus.ENTREGADA_RO,
        WorkOrderStatus.COMPLETADA -> Color.rgb(21, 128, 61) to Color.rgb(220, 252, 231)
    }
}
