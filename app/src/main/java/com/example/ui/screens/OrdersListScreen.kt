package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.WorkOrderSort
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import com.example.ui.OrdersUiState
import com.example.ui.components.VoiceSearchDialog
import com.example.ui.components.WorkOrderCard
import com.example.ui.components.workOrderStatusColors
import com.example.ui.components.workOrderStatusIcon
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle

@Composable
fun OrdersListScreen(
    uiState: OrdersUiState,
    onSearchChange: (String) -> Unit,
    onStatusSelect: (WorkOrderStatus?) -> Unit,
    onWorkTypeSelect: (WorkType?) -> Unit,
    onToggleForecastFilter: () -> Unit,
    onSortChange: (WorkOrderSort) -> Unit,
    onClearFilters: () -> Unit,
    onOrderClick: (Long) -> Unit,
    onEnterSelectionMode: (Long?) -> Unit,
    onExitSelectionMode: () -> Unit,
    onToggleExportSelection: (Long) -> Unit,
    onSelectAllFilteredForExport: () -> Unit,
    onClearExportSelection: () -> Unit,
    onExportSelectedPdf: () -> Unit,
    onVoiceTranscript: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.selectionMode) {
        BackHandler(onBack = onExitSelectionMode)
    }

    val context = LocalContext.current
    val ops = LocalOpsColors.current
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showSecondaryFilters by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        showVoiceDialog = true
    }

    if (showVoiceDialog) {
        VoiceSearchDialog(
            onTranscriptRecognized = { transcript ->
                showVoiceDialog = false
                onVoiceTranscript(transcript)
            },
            onDismiss = { showVoiceDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.filter.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_orders_input"),
                placeholder = {
                    Text(
                        text = "Buscar por título, descripción, PTE u OT…",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = "Buscar")
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.filter.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Limpiar")
                            }
                        }
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    showVoiceDialog = true
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.voice_search_cd),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Unified Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = uiState.filter.selectedStatus == null &&
                        uiState.filter.selectedWorkType == null &&
                        !uiState.filter.onlyForecastOrHighlight,
                    onClick = { onStatusSelect(null) },
                    modifier = Modifier.testTag("filter_status_all"),
                    label = { Text("Todas (${uiState.allOrders.size})") }
                )

                WorkOrderStatus.entries.forEach { status ->
                    val count = uiState.statusCounts[status] ?: 0
                    val (fg, bg) = workOrderStatusColors(status)
                    val selected = uiState.filter.selectedStatus == status
                    FilterChip(
                        selected = selected,
                        onClick = { onStatusSelect(status) },
                        modifier = Modifier.testTag("filter_status_${status.name.lowercase()}"),
                        leadingIcon = {
                            Icon(
                                imageVector = workOrderStatusIcon(status),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = bg,
                            selectedLabelColor = fg,
                            selectedLeadingIconColor = fg
                        ),
                        label = { Text("${status.label} ($count)") }
                    )
                }
            }

            if (uiState.selectionMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_selection_bar")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${uiState.selectedForExportIds.size} órdenes señaladas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = onExitSelectionMode,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("exit_selection_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cancelar selección"
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onSelectAllFilteredForExport,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("select_all_export_button")
                            ) {
                                Text("Todas")
                            }
                            TextButton(
                                onClick = onClearExportSelection,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_all_export_button")
                            ) {
                                Text("Ninguna")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = onExportSelectedPdf,
                                enabled = uiState.selectedForExportIds.isNotEmpty(),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("export_selected_pdf_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Exportar PDF")
                            }
                        }
                    }
                }
            }

            // Secondary Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.filteredOrders.size} reg.",
                    style = MonoCodeStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!uiState.selectionMode) {
                        TextButton(
                            onClick = { onEnterSelectionMode(null) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("enter_selection_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Elegir",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    TextButton(
                        onClick = { showSecondaryFilters = !showSecondaryFilters },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_advanced_filters")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                uiState.filter.selectedWorkType != null -> uiState.filter.selectedWorkType.label
                                uiState.filter.onlyForecastOrHighlight -> "Pronóstico"
                                else -> "Tipo"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Box {
                        TextButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = uiState.filter.sortBy.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            WorkOrderSort.entries.forEach { sortOption ->
                                DropdownMenuItem(
                                    text = { Text(sortOption.label) },
                                    onClick = {
                                        onSortChange(sortOption)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showSecondaryFilters ||
                uiState.filter.selectedWorkType != null ||
                uiState.filter.onlyForecastOrHighlight
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.filter.onlyForecastOrHighlight,
                        onClick = onToggleForecastFilter,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ops.pendingContainer,
                            selectedLabelColor = ops.pending,
                            selectedLeadingIconColor = ops.pending
                        ),
                        label = { Text("Con pronóstico") }
                    )

                    WorkType.entries.forEach { type ->
                        FilterChip(
                            selected = uiState.filter.selectedWorkType == type,
                            onClick = { onWorkTypeSelect(type) },
                            label = { Text(type.label) }
                        )
                    }
                }
            }
        }

        if (uiState.filteredOrders.isEmpty() && !uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .width(220.dp)
                        .height(165.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_orders),
                        contentDescription = "Sin órdenes coincidentes",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.empty_orders_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.empty_orders_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onClearFilters,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(stringResource(R.string.clear_filters), fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("orders_lazy_column"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.filteredOrders,
                    key = { it.id }
                ) { order ->
                    val checked = order.id in uiState.selectedForExportIds
                    WorkOrderCard(
                        order = order,
                        isSelected = !uiState.selectionMode && uiState.selectedOrderId == order.id,
                        selectionMode = uiState.selectionMode,
                        isCheckedForExport = checked,
                        onClick = {
                            if (uiState.selectionMode) {
                                onToggleExportSelection(order.id)
                            } else {
                                onOrderClick(order.id)
                            }
                        },
                        onLongClick = {
                            if (!uiState.selectionMode) {
                                onEnterSelectionMode(order.id)
                            } else {
                                onToggleExportSelection(order.id)
                            }
                        }
                    )
                }
            }
        }
    }
}
