package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorkOrder
import com.example.model.WorkOrderStatus
import com.example.ui.components.ReprogStatusPill
import com.example.ui.components.WorkOrderStatusBadge
import com.example.ui.components.WorkTypeBadge
import com.example.ui.components.workOrderStatusColors
import com.example.ui.components.workOrderStatusIcon
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle

@Composable
fun OrderDetailScreen(
    order: WorkOrder,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onEditOrder: () -> Unit,
    onDeleteOrder: () -> Unit,
    onToggleRealTttCompleted: () -> Unit,
    onStatusChange: (WorkOrderStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val ops = LocalOpsColors.current
    var showDeleteDialog by remember(order.id) { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar PTE ${order.pte} · OT ${order.ot}") },
            text = {
                Text("Esta acción eliminará permanentemente la orden de trabajo de la base de datos local Room.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteOrder()
                    },
                    modifier = Modifier.testTag("confirm_delete_order_button")
                ) {
                    Text("Eliminar", color = ops.critical, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("order_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ops.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (showBackButton) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("detail_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.back_content_description)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "PTE ${order.pte}",
                                    style = MonoCodeStyle,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = if (order.otHighlighted) ops.pendingContainer else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "OT ${order.ot.ifBlank { "--" }}",
                                    style = MonoCodeStyle,
                                    fontWeight = FontWeight.Bold,
                                    color = if (order.otHighlighted) ops.pending else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (order.ure.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "URE ${order.ure}",
                                        style = MonoCodeStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onEditOrder,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Editar orden",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar orden",
                                    tint = ops.critical
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorkOrderStatusBadge(
                            status = order.parsedStatus,
                            modifier = Modifier.testTag("detail_status_badge")
                        )
                        WorkTypeBadge(workType = order.parsedWorkType)
                        if (order.realTttCompleted) {
                            Surface(
                                color = ops.completedContainer,
                                contentColor = ops.completed,
                                shape = RoundedCornerShape(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "TTT Concluido",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = order.description,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = order.locationZone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Estado de la orden (Pendiente / En Progreso / Completada)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ops.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Estado de la orden",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorkOrderStatus.entries.forEach { statusOption ->
                            val selected = order.parsedStatus == statusOption
                            val (fg, bg) = workOrderStatusColors(statusOption)
                            FilterChip(
                                selected = selected,
                                onClick = { onStatusChange(statusOption) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_status_${statusOption.name.lowercase()}"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = workOrderStatusIcon(statusOption),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = bg,
                                    selectedLabelColor = fg,
                                    selectedLeadingIconColor = fg
                                ),
                                label = { Text(statusOption.label) }
                            )
                        }
                    }
                }
            }
        }

        // Programado Rev. 0 vs Real vs Pronóstico Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ops.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Control de hitos (Inicio · LPO · TTT)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    MilestoneSectionRow(
                        section = "Programado (Rev. 0)",
                        inicio = order.progInicio,
                        lpo = order.progLpo,
                        ttt = order.progTtt,
                        highlightLpo = false,
                        highlightTtt = false
                    )
                    HorizontalDivider(color = ops.subtleBorder)
                    MilestoneSectionRow(
                        section = "Real",
                        inicio = null,
                        lpo = order.realLpo,
                        ttt = order.realTtt,
                        highlightLpo = order.realLpoAlert,
                        highlightTtt = order.realTttCompleted,
                        tttGreen = order.realTttCompleted
                    )
                    HorizontalDivider(color = ops.subtleBorder)
                    MilestoneSectionRow(
                        section = "Pronóstico",
                        inicio = null,
                        lpo = order.pronLpo,
                        ttt = order.pronTtt,
                        highlightLpo = order.pronLpo != "-" && order.pronLpo.isNotBlank(),
                        highlightTtt = order.pronTtt != "-" && order.pronTtt.isNotBlank()
                    )

                    HorizontalDivider(color = ops.subtleBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Marcar TTT Real concluido",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Resalta en verde el hito Todo Trabajo Terminado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = order.realTttCompleted,
                            onCheckedChange = { onToggleRealTttCompleted() },
                            modifier = Modifier.testTag("toggle_ttt_switch")
                        )
                    }
                }
            }
        }

        // Reprogramaciones / Órdenes de Cambio Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ops.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Reprogramaciones / Órdenes de cambio",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val steps = listOf(
                        "Reprogramación 1" to order.reprog1,
                        "Reprogramación 2" to order.reprog2,
                        "Reprogramación 3" to order.reprog3,
                        "Reprogramación 4" to order.reprog4,
                        "Reprogramación 5" to order.reprog5
                    )

                    steps.forEach { (stepLabel, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stepLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (value.isNotBlank()) {
                                ReprogStatusPill(label = value)
                            } else {
                                Text(
                                    text = "—",
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun MilestoneSectionRow(
    section: String,
    inicio: String?,
    lpo: String,
    ttt: String,
    highlightLpo: Boolean,
    highlightTtt: Boolean,
    tttGreen: Boolean = false
) {
    val ops = LocalOpsColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = section,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (inicio != null) {
                MilestoneChip(
                    label = "Inicio",
                    value = inicio,
                    bg = MaterialTheme.colorScheme.surfaceVariant,
                    fg = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            MilestoneChip(
                label = "LPO",
                value = lpo.ifBlank { "-" },
                bg = if (highlightLpo) ops.pendingContainer else MaterialTheme.colorScheme.surfaceVariant,
                fg = if (highlightLpo) ops.pending else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            MilestoneChip(
                label = "TTT",
                value = ttt.ifBlank { "-" },
                bg = when {
                    tttGreen -> ops.completed
                    highlightTtt -> ops.pendingContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                fg = when {
                    tttGreen -> Color.White
                    highlightTtt -> ops.pending
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MilestoneChip(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.8f)
            )
            Text(
                text = value,
                style = MonoCodeStyle,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun EmptyDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PrecisionManufacturing,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.detail_select_prompt_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.detail_select_prompt_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
