package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WorkOrder
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle

@Composable
fun reprogColors(status: String): Pair<Color, Color> {
    val ops = LocalOpsColors.current
    val upper = status.uppercase()
    return when {
        upper.contains("ENTREGADA") -> ops.completed to ops.completedContainer
        upper.contains("APROBADA") -> ops.inProgress to ops.inProgressContainer
        upper.contains("REVISIÓN") || upper.contains("REVISION") -> ops.inReview to ops.inReviewContainer
        upper.contains("POR ENVIAR") -> ops.blocked to ops.blockedContainer
        upper.contains("PENDIENTE") -> ops.pending to ops.pendingContainer
        upper.contains("PROCESO") || upper.contains("PROCEO") -> ops.medium to ops.mediumContainer
        else -> ops.low to ops.lowContainer
    }
}

fun workTypeIcon(workType: WorkType): ImageVector = when (workType) {
    WorkType.OLEOGASODUCTO -> Icons.Rounded.Route
    WorkType.AMARRE -> Icons.Rounded.LocalGasStation
    WorkType.LINEA_DESCARGA -> Icons.Rounded.Engineering
    WorkType.INTERCONEXION -> Icons.Rounded.AccountTree
    WorkType.MODIFICACION -> Icons.Rounded.Tune
    WorkType.CABEZAL -> Icons.Rounded.Build
}

@Composable
fun workOrderStatusColors(status: WorkOrderStatus): Pair<Color, Color> {
    val ops = LocalOpsColors.current
    return when (status) {
        WorkOrderStatus.PENDIENTE -> ops.pending to ops.pendingContainer
        WorkOrderStatus.EN_PROCESO -> ops.medium to ops.mediumContainer
        WorkOrderStatus.POR_ENVIAR_RO -> ops.blocked to ops.blockedContainer
        WorkOrderStatus.EN_REVISION -> ops.inReview to ops.inReviewContainer
        WorkOrderStatus.APROBADA -> ops.inProgress to ops.inProgressContainer
        WorkOrderStatus.ENTREGADA_RO -> ops.completed to ops.completedContainer
        WorkOrderStatus.COMPLETADA -> ops.completed to ops.completedContainer
    }
}

fun workOrderStatusIcon(status: WorkOrderStatus): ImageVector = when (status) {
    WorkOrderStatus.PENDIENTE -> Icons.Rounded.Schedule
    WorkOrderStatus.EN_PROCESO -> Icons.Rounded.PlayCircle
    WorkOrderStatus.POR_ENVIAR_RO -> Icons.AutoMirrored.Rounded.Send
    WorkOrderStatus.EN_REVISION -> Icons.Rounded.Visibility
    WorkOrderStatus.APROBADA -> Icons.Rounded.TaskAlt
    WorkOrderStatus.ENTREGADA_RO -> Icons.Rounded.DoneAll
    WorkOrderStatus.COMPLETADA -> Icons.Rounded.CheckCircle
}

@Composable
fun WorkOrderStatusBadge(
    status: WorkOrderStatus,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = workOrderStatusColors(status)
    Surface(
        modifier = modifier,
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = workOrderStatusIcon(status),
                contentDescription = null,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ReprogStatusPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = reprogColors(label)
    Surface(
        modifier = modifier,
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun WorkTypeBadge(
    workType: WorkType,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(7.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = workTypeIcon(workType),
                contentDescription = null,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = workType.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WorkOrderCard(
    order: WorkOrder,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectionMode: Boolean = false,
    isCheckedForExport: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val ops = LocalOpsColors.current
    val workType = order.parsedWorkType
    val stripColor = when {
        order.parsedStatus == WorkOrderStatus.COMPLETADA ||
            order.parsedStatus == WorkOrderStatus.ENTREGADA_RO ||
            order.realTttCompleted -> ops.completed
        order.parsedStatus == WorkOrderStatus.EN_REVISION -> ops.inReview
        order.hasForecast || order.otHighlighted || order.isRowHighlighted -> ops.pending
        else -> MaterialTheme.colorScheme.primary
    }

    val highlighted = isSelected || isCheckedForExport

    val containerColor by animateColorAsState(
        targetValue = when {
            highlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f)
            order.isRowHighlighted -> ops.pendingContainer.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "cardBg"
    )

    val borderStroke = if (highlighted) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, ops.subtleBorder)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_card_${order.pte}_${order.ot}")
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(stripColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header: PTE + OT + URE + Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selectionMode) {
                            Checkbox(
                                checked = isCheckedForExport,
                                onCheckedChange = { onClick() },
                                modifier = Modifier.testTag("export_checkbox_${order.pte}_${order.ot}")
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "PTE ${order.pte}",
                                style = MonoCodeStyle,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            color = if (order.otHighlighted) ops.pendingContainer else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "OT ${order.ot.ifBlank { "--" }}",
                                style = MonoCodeStyle,
                                fontWeight = FontWeight.Bold,
                                color = if (order.otHighlighted) ops.pending else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }

                        if (order.ure.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "URE ${order.ure}",
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    WorkOrderStatusBadge(
                        status = order.parsedStatus,
                        modifier = Modifier.testTag("status_badge_${order.pte}_${order.ot}")
                    )
                }

                // Work type subtitle row
                WorkTypeBadge(workType = workType)

                // Description
                Text(
                    text = order.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Milestone comparison strip (Programado Rev. 0 | Real | Pronóstico)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MilestoneMiniBlock(
                        title = "Prog. Rev. 0",
                        line1 = "Ini: ${order.progInicio}",
                        line2 = "LPO: ${order.progLpo} · TTT: ${order.progTtt}",
                        bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        fgColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1.15f)
                    )
                    MilestoneMiniBlock(
                        title = "Real",
                        line1 = "LPO: ${order.realLpo}",
                        line2 = "TTT: ${order.realTtt}",
                        bgColor = when {
                            order.realTttCompleted -> ops.completedContainer
                            order.realLpoAlert -> ops.pendingContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        fgColor = when {
                            order.realTttCompleted -> ops.completed
                            order.realLpoAlert -> ops.pending
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        icon = if (order.realTttCompleted) Icons.Rounded.CheckCircle else null,
                        modifier = Modifier.weight(1f)
                    )
                    MilestoneMiniBlock(
                        title = "Pronóstico",
                        line1 = "LPO: ${order.pronLpo}",
                        line2 = "TTT: ${order.pronTtt}",
                        bgColor = if (order.hasForecast) ops.pendingContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        fgColor = if (order.hasForecast) ops.pending else MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = if (order.hasForecast) Icons.Rounded.EventAvailable else null,
                        modifier = Modifier.weight(0.95f)
                    )
                }

                // Reprogramaciones row
                if (order.reprogramaciones.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        order.reprogramaciones.forEachIndexed { idx, step ->
                            ReprogStatusPill(label = "R${idx + 1}: $step")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneMiniBlock(
    title: String,
    line1: String,
    line2: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(11.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = fgColor,
                    maxLines = 1
                )
            }
            Text(
                text = line1,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = line2,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
