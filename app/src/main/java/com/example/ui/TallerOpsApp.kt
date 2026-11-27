package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.SheetGlossary
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.screens.CreateOrderSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmptyDetailPlaceholder
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersListScreen
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle
import com.example.util.CsvExporter
import com.example.util.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ExportFormat(val label: String) {
    PDF("PDF"),
    CSV("CSV")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TallerOpsApp(
    viewModel: WorkOrdersViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val workOrders by viewModel.workOrders.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val ops = LocalOpsColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showExportDialog by remember { mutableStateOf(false) }
    var showPdfPreview by remember { mutableStateOf(false) }
    var selectedExportFormat by remember { mutableStateOf(ExportFormat.PDF) }
    var exportTimestampMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val ordersForExport = if (uiState.selectedForExportIds.isNotEmpty()) {
        uiState.selectedExportOrders
    } else {
        uiState.filteredOrders
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { destinationUri ->
        if (destinationUri != null) {
            val exportSnapshot = ordersForExport
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { CsvExporter.writeCsvToUri(context, destinationUri, exportSnapshot) }
                }
                if (result.isSuccess) {
                    if (uiState.selectionMode) viewModel.exitSelectionMode()
                    snackbarHostState.showSnackbar(
                        "CSV guardado con ${exportSnapshot.size} órdenes."
                    )
                } else {
                    snackbarHostState.showSnackbar("No se pudo guardar el archivo CSV.")
                }
            }
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destinationUri ->
        if (destinationUri != null) {
            val exportSnapshot = ordersForExport
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { PdfExporter.writePdfToUri(context, destinationUri, exportSnapshot) }
                }
                if (result.isSuccess) {
                    if (uiState.selectionMode) viewModel.exitSelectionMode()
                    snackbarHostState.showSnackbar(
                        "PDF guardado con ${exportSnapshot.size} órdenes."
                    )
                } else {
                    snackbarHostState.showSnackbar("No se pudo guardar el archivo PDF.")
                }
            }
        }
    }

    if (showExportDialog) {
        val currentFileName = when (selectedExportFormat) {
            ExportFormat.PDF -> PdfExporter.generatePdfFileName(exportTimestampMillis)
            ExportFormat.CSV -> CsvExporter.generateExportFileName(exportTimestampMillis)
        }
        val usingManualSelection = uiState.selectedForExportIds.isNotEmpty()
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(stringResource(R.string.export_csv_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedExportFormat == ExportFormat.PDF,
                            onClick = { selectedExportFormat = ExportFormat.PDF },
                            modifier = Modifier.testTag("export_format_pdf"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("PDF") }
                        )
                        FilterChip(
                            selected = selectedExportFormat == ExportFormat.CSV,
                            onClick = { selectedExportFormat = ExportFormat.CSV },
                            modifier = Modifier.testTag("export_format_csv"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.TableView,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("CSV (Excel)") }
                        )
                    }

                    Text(
                        text = if (usingManualSelection) {
                            "Se incluirán ${ordersForExport.size} órdenes señaladas manualmente."
                        } else {
                            "Se incluirán ${ordersForExport.size} órdenes de la lista filtrada actual."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = currentFileName,
                        style = MonoCodeStyle,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (selectedExportFormat == ExportFormat.PDF) {
                        OutlinedButton(
                            onClick = {
                                showExportDialog = false
                                showPdfPreview = true
                            },
                            modifier = Modifier.testTag("open_pdf_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Vista previa PDF")
                        }
                    }

                    if (!usingManualSelection) {
                        TextButton(
                            onClick = {
                                showExportDialog = false
                                viewModel.enterSelectionMode()
                            },
                            modifier = Modifier.testTag("pick_orders_to_export_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Señalar cuáles órdenes incluir")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportDialog = false
                        val exportSnapshot = ordersForExport
                        val format = selectedExportFormat
                        val fileName = currentFileName
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    when (format) {
                                        ExportFormat.PDF -> {
                                            val (file, uri) = PdfExporter.writePdfToLocalFile(
                                                context = context,
                                                orders = exportSnapshot,
                                                fileName = fileName
                                            )
                                            file to PdfExporter.createSharePdfIntent(
                                                uri = uri,
                                                fileName = file.name,
                                                orderCount = exportSnapshot.size
                                            )
                                        }
                                        ExportFormat.CSV -> {
                                            val (file, uri) = CsvExporter.writeCsvToLocalFile(
                                                context = context,
                                                orders = exportSnapshot,
                                                fileName = fileName
                                            )
                                            file to CsvExporter.createShareCsvIntent(
                                                uri = uri,
                                                fileName = file.name,
                                                orderCount = exportSnapshot.size
                                            )
                                        }
                                    }
                                }
                            }
                            result.onSuccess { (file, shareIntent) ->
                                if (uiState.selectionMode) viewModel.exitSelectionMode()
                                runCatching { context.startActivity(shareIntent) }
                                    .onFailure {
                                        snackbarHostState.showSnackbar(
                                            "Archivo guardado (${file.name}), pero no hay app para compartir."
                                        )
                                    }
                            }.onFailure {
                                snackbarHostState.showSnackbar("Error al generar el archivo ${format.label}.")
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_share_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compartir ${selectedExportFormat.label}")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            when (selectedExportFormat) {
                                ExportFormat.PDF -> savePdfLauncher.launch(currentFileName)
                                ExportFormat.CSV -> saveCsvLauncher.launch(currentFileName)
                            }
                        },
                        modifier = Modifier.testTag("save_csv_device_button")
                    ) {
                        Text(stringResource(R.string.export_csv_save_button))
                    }
                    TextButton(onClick = { showExportDialog = false }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }

    if (showPdfPreview) {
        val previewFileName = PdfExporter.generatePdfFileName(exportTimestampMillis)
        val previewSnapshot = ordersForExport
        PdfPreviewDialog(
            orders = previewSnapshot,
            fileName = previewFileName,
            onDismiss = { showPdfPreview = false },
            onSavePdf = {
                showPdfPreview = false
                savePdfLauncher.launch(previewFileName)
            },
            onSharePdf = {
                showPdfPreview = false
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            val (file, uri) = PdfExporter.writePdfToLocalFile(
                                context = context,
                                orders = previewSnapshot,
                                fileName = previewFileName
                            )
                            file to PdfExporter.createSharePdfIntent(
                                uri = uri,
                                fileName = file.name,
                                orderCount = previewSnapshot.size
                            )
                        }
                    }
                    result.onSuccess { (file, shareIntent) ->
                        if (uiState.selectionMode) viewModel.exitSelectionMode()
                        runCatching { context.startActivity(shareIntent) }
                            .onFailure {
                                snackbarHostState.showSnackbar(
                                    "Archivo guardado (${file.name}), pero no hay app para compartir."
                                )
                            }
                    }.onFailure {
                        snackbarHostState.showSnackbar("Error al generar el archivo PDF.")
                    }
                }
            }
        )
    }

    if (uiState.showGlossaryDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setGlossaryVisible(false) },
            title = { Text("Glosario de siglas") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SheetGlossary.forEach { entry ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = entry.term,
                                style = MonoCodeStyle,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(86.dp)
                            )
                            Text(
                                text = entry.definition,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setGlossaryVisible(false) }) {
                    Text("Entendido")
                }
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp
        val useRail = maxWidth >= 600.dp

        val selectedOrder = uiState.selectedOrder
        val showingFullScreenDetail = !isWideScreen && activeTab == OpsTab.ORDERS && selectedOrder != null

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!showingFullScreenDetail) {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = when (activeTab) {
                                        OpsTab.ORDERS -> "Control PTE / OT"
                                        OpsTab.MATRIX -> "Matriz de Órdenes"
                                        OpsTab.DASHBOARD -> "Tablero Ejecutivo"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${workOrders.size} órdenes en Room",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    if (ordersForExport.isEmpty()) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "No hay órdenes para exportar."
                                            )
                                        }
                                    } else {
                                        exportTimestampMillis = System.currentTimeMillis()
                                        selectedExportFormat = ExportFormat.PDF
                                        showExportDialog = true
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("export_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FileDownload,
                                    contentDescription = stringResource(R.string.export_csv_action)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setGlossaryVisible(true) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("glossary_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                    contentDescription = "Ver glosario de siglas"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            bottomBar = {
                if (!useRail && !showingFullScreenDetail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        OpsTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!showingFullScreenDetail && !uiState.selectionMode) {
                    if (useRail) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.setCreateSheetVisible(true) },
                            modifier = Modifier.testTag("fab_new_order"),
                            icon = {
                                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                            },
                            text = { Text(stringResource(R.string.new_order_button)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        FloatingActionButton(
                            onClick = { viewModel.setCreateSheetVisible(true) },
                            modifier = Modifier.testTag("fab_new_order"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.new_order_button)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        OpsTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                    VerticalDivider(color = ops.subtleBorder)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = activeTab,
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            OpsTab.ORDERS -> {
                                if (isWideScreen) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        OrdersListScreen(
                                            uiState = uiState,
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onStatusSelect = viewModel::toggleStatusFilter,
                                            onWorkTypeSelect = viewModel::toggleWorkTypeFilter,
                                            onToggleForecastFilter = viewModel::toggleForecastOrHighlightFilter,
                                            onSortChange = viewModel::updateSort,
                                            onClearFilters = viewModel::clearFilters,
                                            onOrderClick = viewModel::selectOrder,
                                            onEnterSelectionMode = viewModel::enterSelectionMode,
                                            onExitSelectionMode = { viewModel.exitSelectionMode() },
                                            onToggleExportSelection = viewModel::toggleOrderExportSelection,
                                            onSelectAllFilteredForExport = viewModel::selectAllFilteredForExport,
                                            onClearExportSelection = viewModel::clearExportSelection,
                                            onExportSelectedPdf = {
                                                exportTimestampMillis = System.currentTimeMillis()
                                                selectedExportFormat = ExportFormat.PDF
                                                showPdfPreview = true
                                            },
                                            onVoiceTranscript = { transcript ->
                                                val parsed = viewModel.applyVoiceCommand(transcript)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Voz: \"${parsed.spokenText}\" → ${parsed.summaryFeedback}"
                                                    )
                                                }
                                            },
                                            modifier = Modifier.width(440.dp)
                                        )
                                        VerticalDivider(color = ops.subtleBorder)
                                        if (selectedOrder != null) {
                                            OrderDetailScreen(
                                                order = selectedOrder,
                                                showBackButton = false,
                                                onBack = { viewModel.selectOrder(null) },
                                                onEditOrder = { viewModel.startEditingOrder(selectedOrder) },
                                                onDeleteOrder = { viewModel.deleteOrder(selectedOrder.id) },
                                                onToggleRealTttCompleted = {
                                                    viewModel.toggleRealTttCompleted(selectedOrder.id)
                                                },
                                                onStatusChange = { status ->
                                                    viewModel.updateOrderStatus(selectedOrder.id, status)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            EmptyDetailPlaceholder(modifier = Modifier.weight(1f))
                                        }
                                    }
                                } else if (selectedOrder != null) {
                                    OrderDetailScreen(
                                        order = selectedOrder,
                                        showBackButton = true,
                                        onBack = { viewModel.selectOrder(null) },
                                        onEditOrder = { viewModel.startEditingOrder(selectedOrder) },
                                        onDeleteOrder = { viewModel.deleteOrder(selectedOrder.id) },
                                        onToggleRealTttCompleted = {
                                            viewModel.toggleRealTttCompleted(selectedOrder.id)
                                        },
                                        onStatusChange = { status ->
                                            viewModel.updateOrderStatus(selectedOrder.id, status)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    OrdersListScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onStatusSelect = viewModel::toggleStatusFilter,
                                        onWorkTypeSelect = viewModel::toggleWorkTypeFilter,
                                        onToggleForecastFilter = viewModel::toggleForecastOrHighlightFilter,
                                        onSortChange = viewModel::updateSort,
                                        onClearFilters = viewModel::clearFilters,
                                        onOrderClick = viewModel::selectOrder,
                                        onEnterSelectionMode = viewModel::enterSelectionMode,
                                        onExitSelectionMode = { viewModel.exitSelectionMode() },
                                        onToggleExportSelection = viewModel::toggleOrderExportSelection,
                                        onSelectAllFilteredForExport = viewModel::selectAllFilteredForExport,
                                        onClearExportSelection = viewModel::clearExportSelection,
                                        onExportSelectedPdf = {
                                            exportTimestampMillis = System.currentTimeMillis()
                                            selectedExportFormat = ExportFormat.PDF
                                            showPdfPreview = true
                                        },
                                        onVoiceTranscript = { transcript ->
                                            val parsed = viewModel.applyVoiceCommand(transcript)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Voz: \"${parsed.spokenText}\" → ${parsed.summaryFeedback}"
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            OpsTab.MATRIX -> {
                                MatrixScreen(
                                    orders = uiState.filteredOrders,
                                    selectedOrderId = uiState.selectedOrderId,
                                    onOrderClick = viewModel::openOrderFromExternalTab,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            OpsTab.DASHBOARD -> {
                                DashboardScreen(
                                    metrics = uiState.dashboardMetrics,
                                    selectedOrderId = uiState.selectedOrderId,
                                    onOrderClick = viewModel::openOrderFromExternalTab,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showCreateSheet) {
            CreateOrderSheet(
                initialOrder = uiState.editingOrder,
                onDismiss = viewModel::dismissOrderForm,
                onSubmit = viewModel::saveWorkOrder
            )
        }
    }
}

private fun tabIcon(tab: OpsTab, selected: Boolean): ImageVector = when (tab) {
    OpsTab.ORDERS -> if (selected) Icons.Rounded.Assignment else Icons.Outlined.Assignment
    OpsTab.MATRIX -> if (selected) Icons.Rounded.TableChart else Icons.Outlined.TableChart
    OpsTab.DASHBOARD -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
}
