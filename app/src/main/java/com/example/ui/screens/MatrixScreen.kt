package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.WorkOrder
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle

@Composable
fun MatrixScreen(
    orders: List<WorkOrder>,
    selectedOrderId: Long?,
    onOrderClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    val horizontalScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("matrix_screen")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Desliza horizontalmente para ver Programado, Real, Pronóstico y Reprogramaciones · Toca una fila para editar",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScroll)
        ) {
            Column(modifier = Modifier.fillMaxHeight()) {
                // Group Header Row
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    HeaderCell(" ", width = 162.dp, bg = MaterialTheme.colorScheme.surface)
                    HeaderCell(" ", width = 320.dp, bg = MaterialTheme.colorScheme.surface)
                    HeaderCell("Programado Rev. 0", width = 276.dp, bg = MaterialTheme.colorScheme.surfaceVariant)
                    HeaderCell("Real", width = 184.dp, bg = MaterialTheme.colorScheme.surfaceVariant)
                    HeaderCell("Pronóstico", width = 184.dp, bg = MaterialTheme.colorScheme.surfaceVariant)
                    HeaderCell(
                        "REPROGRAMACIONES / ÓRDENES DE CAMBIO",
                        width = 650.dp,
                        bg = ops.completed,
                        fg = Color.White
                    )
                }

                // Column Header Row
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    HeaderCell("PTE", width = 54.dp)
                    HeaderCell("OT", width = 54.dp)
                    HeaderCell("URE", width = 54.dp)
                    HeaderCell("Descripción", width = 320.dp)
                    HeaderCell("Inicio", width = 92.dp)
                    HeaderCell("LPO", width = 92.dp)
                    HeaderCell("TTT", width = 92.dp)
                    HeaderCell("LPO", width = 92.dp)
                    HeaderCell("TTT", width = 92.dp)
                    HeaderCell("LPO", width = 92.dp)
                    HeaderCell("TTT", width = 92.dp)
                    HeaderCell("Reprog. 1", width = 130.dp)
                    HeaderCell("Reprog. 2", width = 130.dp)
                    HeaderCell("Reprog. 3", width = 130.dp)
                    HeaderCell("Reprog. 4", width = 130.dp)
                    HeaderCell("Reprog. 5", width = 130.dp)
                }

                HorizontalDivider(color = ops.subtleBorder)

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(
                        items = orders,
                        key = { "row_${it.id}" }
                    ) { order ->
                        MatrixDataRow(
                            order = order,
                            isSelected = selectedOrderId == order.id,
                            onClick = { onOrderClick(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(
    text: String,
    width: Dp,
    bg: Color = MaterialTheme.colorScheme.surfaceVariant,
    fg: Color = MaterialTheme.colorScheme.onSurface
) {
    val ops = LocalOpsColors.current
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(bg)
            .border(0.5.dp, ops.subtleBorder)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MatrixDataRow(
    order: WorkOrder,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val ops = LocalOpsColors.current
    val baseBg = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        order.isRowHighlighted -> ops.pendingContainer
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick)
            .testTag("matrix_row_${order.pte}_${order.ot}")
    ) {
        DataCell(order.pte, width = 54.dp, bg = baseBg, mono = true, bold = true)
        DataCell(
            text = order.ot,
            width = 54.dp,
            bg = if (order.otHighlighted) ops.pendingContainer else baseBg,
            fg = if (order.otHighlighted) ops.pending else MaterialTheme.colorScheme.onSurface,
            mono = true,
            bold = true
        )
        DataCell(order.ure, width = 54.dp, bg = baseBg, mono = true)
        DataCell(
            text = order.description,
            width = 320.dp,
            bg = baseBg,
            align = Alignment.CenterStart,
            maxLines = 3
        )
        DataCell(order.progInicio, width = 92.dp, bg = baseBg, mono = true)
        DataCell(order.progLpo, width = 92.dp, bg = baseBg, mono = true)
        DataCell(order.progTtt, width = 92.dp, bg = baseBg, mono = true)
        DataCell(
            text = order.realLpo,
            width = 92.dp,
            bg = if (order.realLpoAlert) ops.pendingContainer else baseBg,
            fg = if (order.realLpoAlert) ops.pending else MaterialTheme.colorScheme.onSurface,
            mono = true,
            bold = order.realLpoAlert
        )
        DataCell(
            text = order.realTtt,
            width = 92.dp,
            bg = if (order.realTttCompleted) ops.completed else baseBg,
            fg = if (order.realTttCompleted) Color.White else MaterialTheme.colorScheme.onSurface,
            mono = true,
            bold = order.realTttCompleted
        )
        DataCell(
            text = order.pronLpo,
            width = 92.dp,
            bg = if (order.pronLpo != "-" && order.pronLpo.isNotBlank()) ops.pendingContainer else baseBg,
            fg = if (order.pronLpo != "-" && order.pronLpo.isNotBlank()) ops.pending else MaterialTheme.colorScheme.onSurface,
            mono = true,
            bold = order.pronLpo != "-" && order.pronLpo.isNotBlank()
        )
        DataCell(
            text = order.pronTtt,
            width = 92.dp,
            bg = if (order.pronTtt != "-" && order.pronTtt.isNotBlank()) ops.pendingContainer else baseBg,
            fg = if (order.pronTtt != "-" && order.pronTtt.isNotBlank()) ops.pending else MaterialTheme.colorScheme.onSurface,
            mono = true,
            bold = order.pronTtt != "-" && order.pronTtt.isNotBlank()
        )
        DataCell(order.reprog1, width = 130.dp, bg = baseBg)
        DataCell(order.reprog2, width = 130.dp, bg = baseBg)
        DataCell(order.reprog3, width = 130.dp, bg = baseBg)
        DataCell(order.reprog4, width = 130.dp, bg = baseBg)
        DataCell(order.reprog5, width = 130.dp, bg = baseBg)
    }
}

@Composable
private fun DataCell(
    text: String,
    width: Dp,
    bg: Color,
    fg: Color = MaterialTheme.colorScheme.onSurface,
    mono: Boolean = false,
    bold: Boolean = false,
    align: Alignment = Alignment.Center,
    maxLines: Int = 2
) {
    val ops = LocalOpsColors.current
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(bg)
            .border(0.5.dp, ops.subtleBorder)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = align
    ) {
        Text(
            text = text,
            style = if (mono) MonoCodeStyle else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = fg,
            textAlign = if (align == Alignment.CenterStart) TextAlign.Start else TextAlign.Center,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}
