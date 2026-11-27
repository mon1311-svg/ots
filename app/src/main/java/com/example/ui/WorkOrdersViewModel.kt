package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.WorkOrder
import com.example.data.WorkOrderRepository
import com.example.model.ReprogStatusMetric
import com.example.model.WorkOrderSort
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import com.example.model.WorkTypeMetric
import com.example.util.VoiceCommandParser
import com.example.util.VoiceCommandResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer

enum class OpsTab(val label: String) {
    ORDERS("Órdenes"),
    MATRIX("Matriz"),
    DASHBOARD("Tablero")
}

data class OrdersFilterState(
    val searchQuery: String = "",
    val selectedStatus: WorkOrderStatus? = null,
    val selectedWorkType: WorkType? = null,
    val onlyForecastOrHighlight: Boolean = false,
    val sortBy: WorkOrderSort = WorkOrderSort.PTE_ASC
)

data class DashboardMetrics(
    val totalOrders: Int = 0,
    val withRealTttCount: Int = 0,
    val withRealLpoCount: Int = 0,
    val withForecastCount: Int = 0,
    val highlightedOtCount: Int = 0,
    val tttCompletionPercent: Int = 0,
    val reprogBreakdown: List<ReprogStatusMetric> = emptyList(),
    val workTypeBreakdown: List<WorkTypeMetric> = emptyList(),
    val priorityWatchlist: List<WorkOrder> = emptyList()
)

data class OrdersUiState(
    val isLoading: Boolean = true,
    val allOrders: List<WorkOrder> = emptyList(),
    val filteredOrders: List<WorkOrder> = emptyList(),
    val statusCounts: Map<WorkOrderStatus, Int> = emptyMap(),
    val filter: OrdersFilterState = OrdersFilterState(),
    val selectedOrderId: Long? = null,
    val dashboardMetrics: DashboardMetrics = DashboardMetrics(),
    val showCreateSheet: Boolean = false,
    val editingOrder: WorkOrder? = null,
    val showGlossaryDialog: Boolean = false,
    val selectionMode: Boolean = false,
    val selectedForExportIds: Set<Long> = emptySet()
) {
    val selectedOrder: WorkOrder?
        get() = allOrders.firstOrNull { it.id == selectedOrderId }

    val selectedExportOrders: List<WorkOrder>
        get() {
            if (selectedForExportIds.isEmpty()) return emptyList()
            val filteredMatches = filteredOrders.filter { it.id in selectedForExportIds }
            if (filteredMatches.size == selectedForExportIds.size) return filteredMatches
            val filteredIds = filteredMatches.mapTo(HashSet()) { it.id }
            return filteredMatches + allOrders.filter { it.id in selectedForExportIds && it.id !in filteredIds }
        }
}

class WorkOrdersViewModel(
    private val repository: WorkOrderRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(OrdersFilterState())
    private val _selectedOrderId = MutableStateFlow<Long?>(null)
    private val _showCreateSheet = MutableStateFlow(false)
    private val _editingOrder = MutableStateFlow<WorkOrder?>(null)
    private val _showGlossaryDialog = MutableStateFlow(false)
    private val _isSeeded = MutableStateFlow(false)
    private val _selectionMode = MutableStateFlow(false)
    private val _selectedForExportIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _activeTab = MutableStateFlow(OpsTab.ORDERS)
    val activeTab: StateFlow<OpsTab> = _activeTab.asStateFlow()

    val workOrders: StateFlow<List<WorkOrder>> = repository.workOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private data class UiControls(
        val filter: OrdersFilterState,
        val selectedId: Long?,
        val showCreate: Boolean,
        val editingOrder: WorkOrder?,
        val showGlossary: Boolean,
        val seeded: Boolean,
        val selectionMode: Boolean,
        val selectedForExportIds: Set<Long>
    )

    private val selectionStateFlow = combine(_selectionMode, _selectedForExportIds) { mode, ids ->
        mode to ids
    }

    val uiState: StateFlow<OrdersUiState> = combine(
        workOrders,
        combine(
            _filterState,
            _selectedOrderId,
            _showCreateSheet,
            _editingOrder,
            _showGlossaryDialog,
            _isSeeded,
            selectionStateFlow
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val selectionPair = args[6] as Pair<Boolean, Set<Long>>
            UiControls(
                filter = args[0] as OrdersFilterState,
                selectedId = args[1] as Long?,
                showCreate = args[2] as Boolean,
                editingOrder = args[3] as WorkOrder?,
                showGlossary = args[4] as Boolean,
                seeded = args[5] as Boolean,
                selectionMode = selectionPair.first,
                selectedForExportIds = selectionPair.second
            )
        }
    ) { orders, controls ->
        val filtered = applyFiltersAndSort(orders, controls.filter)
        val metrics = computeDashboardMetrics(orders)
        val statusCounts = WorkOrderStatus.entries.associateWith { status ->
            orders.count { it.parsedStatus == status }
        }
        val validOrderIds = orders.mapTo(HashSet()) { it.id }
        val activeSelectedIds = controls.selectedForExportIds.filterTo(HashSet()) { it in validOrderIds }

        OrdersUiState(
            isLoading = !controls.seeded && orders.isEmpty(),
            allOrders = orders,
            filteredOrders = filtered,
            statusCounts = statusCounts,
            filter = controls.filter,
            selectedOrderId = controls.selectedId,
            dashboardMetrics = metrics,
            showCreateSheet = controls.showCreate,
            editingOrder = controls.editingOrder,
            showGlossaryDialog = controls.showGlossary,
            selectionMode = controls.selectionMode,
            selectedForExportIds = activeSelectedIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrdersUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    fun selectTab(tab: OpsTab) {
        _activeTab.value = tab
    }

    fun selectOrder(orderId: Long?) {
        _selectedOrderId.value = orderId
    }

    fun openOrderFromExternalTab(orderId: Long) {
        _selectedOrderId.value = orderId
        _activeTab.value = OpsTab.ORDERS
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun toggleStatusFilter(status: WorkOrderStatus?) {
        _filterState.update { current ->
            val next = if (current.selectedStatus == status) null else status
            current.copy(selectedStatus = next)
        }
    }

    fun toggleWorkTypeFilter(workType: WorkType?) {
        _filterState.update { current ->
            val next = if (current.selectedWorkType == workType) null else workType
            current.copy(selectedWorkType = next)
        }
    }

    fun toggleForecastOrHighlightFilter() {
        _filterState.update { it.copy(onlyForecastOrHighlight = !it.onlyForecastOrHighlight) }
    }

    fun updateSort(sort: WorkOrderSort) {
        _filterState.update { it.copy(sortBy = sort) }
    }

    fun clearFilters() {
        _filterState.value = OrdersFilterState(sortBy = _filterState.value.sortBy)
    }

    fun applyVoiceCommand(spokenText: String): VoiceCommandResult {
        val parsed = VoiceCommandParser.parse(spokenText)
        when {
            parsed.clearAllFilters -> {
                _filterState.value = OrdersFilterState(sortBy = _filterState.value.sortBy)
            }
            parsed.sortBy != null &&
                parsed.statusFilter == null &&
                parsed.workTypeFilter == null &&
                !parsed.forecastFilter &&
                parsed.searchQuery == null -> {
                _filterState.update { it.copy(sortBy = parsed.sortBy) }
            }
            else -> {
                _filterState.update { current ->
                    current.copy(
                        searchQuery = parsed.searchQuery ?: "",
                        selectedStatus = parsed.statusFilter,
                        selectedWorkType = parsed.workTypeFilter,
                        onlyForecastOrHighlight = parsed.forecastFilter,
                        sortBy = parsed.sortBy ?: current.sortBy
                    )
                }
            }
        }
        return parsed
    }

    fun setCreateSheetVisible(visible: Boolean) {
        _editingOrder.value = null
        _showCreateSheet.value = visible
    }

    fun startEditingOrder(order: WorkOrder) {
        _editingOrder.value = order
        _showCreateSheet.value = true
    }

    fun dismissOrderForm() {
        _showCreateSheet.value = false
        _editingOrder.value = null
    }

    fun setGlossaryVisible(visible: Boolean) {
        _showGlossaryDialog.value = visible
    }

    fun enterSelectionMode(initialOrderId: Long? = null) {
        _activeTab.value = OpsTab.ORDERS
        _selectionMode.value = true
        if (initialOrderId != null) {
            _selectedForExportIds.update { it + initialOrderId }
        }
    }

    fun exitSelectionMode(clearSelection: Boolean = true) {
        _selectionMode.value = false
        if (clearSelection) {
            _selectedForExportIds.value = emptySet()
        }
    }

    fun toggleOrderExportSelection(orderId: Long) {
        _selectedForExportIds.update { current ->
            if (orderId in current) current - orderId else current + orderId
        }
    }

    fun selectAllFilteredForExport() {
        val currentFiltered = uiState.value.filteredOrders.mapTo(HashSet()) { it.id }
        _selectedForExportIds.update { it + currentFiltered }
    }

    fun clearExportSelection() {
        _selectedForExportIds.value = emptySet()
    }

    fun toggleRealTttCompleted(orderId: Long) {
        viewModelScope.launch {
            repository.toggleRealTttCompleted(orderId)
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: WorkOrderStatus) {
        viewModelScope.launch {
            repository.updateStatus(orderId, newStatus)
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteWorkOrder(orderId)
            if (_selectedOrderId.value == orderId) {
                _selectedOrderId.value = null
            }
        }
    }

    fun saveWorkOrder(
        existingOrder: WorkOrder?,
        pte: String,
        ot: String,
        ure: String,
        description: String,
        status: WorkOrderStatus,
        workType: WorkType,
        locationZone: String,
        progInicio: String,
        progLpo: String,
        progTtt: String,
        realLpo: String,
        realTtt: String,
        realTttCompleted: Boolean,
        pronLpo: String,
        pronTtt: String,
        reprog1: String,
        reprog2: String,
        reprog3: String,
        reprog4: String,
        reprog5: String
    ) {
        viewModelScope.launch {
            val effectiveStatus = if (realTttCompleted) WorkOrderStatus.COMPLETADA else status
            if (existingOrder != null) {
                repository.updateWorkOrder(
                    existingOrder.copy(
                        pte = pte.trim().ifEmpty { existingOrder.pte },
                        ot = ot.trim().ifEmpty { existingOrder.ot },
                        ure = ure.trim(),
                        description = description.trim(),
                        status = effectiveStatus.name,
                        workType = workType.name,
                        locationZone = locationZone.trim().ifEmpty { existingOrder.locationZone },
                        progInicio = progInicio.trim().ifEmpty { "-" },
                        progLpo = progLpo.trim().ifEmpty { "-" },
                        progTtt = progTtt.trim().ifEmpty { "-" },
                        realLpo = realLpo.trim().ifEmpty { "-" },
                        realTtt = realTtt.trim().ifEmpty { "-" },
                        realTttCompleted = realTttCompleted || effectiveStatus == WorkOrderStatus.COMPLETADA,
                        pronLpo = pronLpo.trim().ifEmpty { "-" },
                        pronTtt = pronTtt.trim().ifEmpty { "-" },
                        reprog1 = reprog1.trim(),
                        reprog2 = reprog2.trim(),
                        reprog3 = reprog3.trim(),
                        reprog4 = reprog4.trim(),
                        reprog5 = reprog5.trim()
                    )
                )
            } else {
                val createdId = repository.createWorkOrder(
                    pte = pte,
                    ot = ot,
                    ure = ure,
                    description = description,
                    status = effectiveStatus,
                    workType = workType,
                    locationZone = locationZone,
                    progInicio = progInicio,
                    progLpo = progLpo,
                    progTtt = progTtt,
                    realLpo = realLpo,
                    realTtt = realTtt,
                    realTttCompleted = realTttCompleted,
                    pronLpo = pronLpo,
                    pronTtt = pronTtt,
                    reprog1 = reprog1,
                    reprog2 = reprog2,
                    reprog3 = reprog3,
                    reprog4 = reprog4,
                    reprog5 = reprog5
                )
                _selectedOrderId.value = createdId
                _activeTab.value = OpsTab.ORDERS
            }
            _showCreateSheet.value = false
            _editingOrder.value = null
        }
    }

    private fun applyFiltersAndSort(
        orders: List<WorkOrder>,
        filter: OrdersFilterState
    ): List<WorkOrder> {
        val rawTokens = normalizeForSearch(filter.searchQuery)
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        val pteQueries = mutableListOf<String>()
        val otQueries = mutableListOf<String>()
        val generalTokens = mutableListOf<String>()

        var idx = 0
        while (idx < rawTokens.size) {
            val token = rawTokens[idx]
            when {
                (token == "pte" || token == "ot") && idx + 1 < rawTokens.size && rawTokens[idx + 1].all { it.isDigit() } -> {
                    if (token == "pte") pteQueries.add(rawTokens[idx + 1]) else otQueries.add(rawTokens[idx + 1])
                    idx += 2
                }
                token.startsWith("pte") && token.length > 3 && token.drop(3).all { it.isDigit() } -> {
                    pteQueries.add(token.drop(3))
                    idx++
                }
                token.startsWith("ot") && token.length > 2 && token.drop(2).all { it.isDigit() } -> {
                    otQueries.add(token.drop(2))
                    idx++
                }
                else -> {
                    generalTokens.add(token)
                    idx++
                }
            }
        }

        val filtered = orders.filter { order ->
            val matchesPte = pteQueries.all { digits -> matchesFolioCode(order.pte, digits) }
            val matchesOt = otQueries.all { digits -> matchesFolioCode(order.ot, digits) }

            val searchableText = if (generalTokens.isEmpty()) {
                ""
            } else {
                normalizeForSearch(
                    listOf(
                        "pte ${order.pte}",
                        "ot ${order.ot}",
                        order.pte,
                        order.ot,
                        order.description,
                        order.locationZone,
                        order.parsedWorkType.label,
                        order.parsedStatus.label,
                        order.reprogramaciones.joinToString(" ")
                    ).joinToString(" ")
                )
            }

            val matchesQuery = matchesPte && matchesOt &&
                (generalTokens.isEmpty() || generalTokens.all { token -> searchableText.contains(token) })
            val matchesStatus = filter.selectedStatus == null || order.parsedStatus == filter.selectedStatus
            val matchesType = filter.selectedWorkType == null || order.parsedWorkType == filter.selectedWorkType
            val matchesHighlight = !filter.onlyForecastOrHighlight ||
                order.hasForecast || order.otHighlighted || order.isRowHighlighted

            matchesQuery && matchesStatus && matchesType && matchesHighlight
        }

        return when (filter.sortBy) {
            WorkOrderSort.PTE_ASC -> filtered.sortedBy { it.pte.toIntOrNull() ?: Int.MAX_VALUE }
            WorkOrderSort.OT_ASC -> filtered.sortedBy { it.ot.toIntOrNull() ?: Int.MAX_VALUE }
            WorkOrderSort.URE_DESC -> filtered.sortedByDescending { it.ure.toIntOrNull() ?: -1 }
            WorkOrderSort.RECIENTES -> filtered.sortedByDescending { it.updatedAtMillis }
        }
    }

    private fun matchesFolioCode(folio: String, queryDigits: String): Boolean {
        val cleanFolio = folio.trim()
        if (cleanFolio.equals(queryDigits, ignoreCase = true)) return true
        val folioNum = cleanFolio.toIntOrNull()
        val queryNum = queryDigits.toIntOrNull()
        if (folioNum != null && queryNum != null && folioNum == queryNum) return true
        return queryDigits.startsWith("0") && cleanFolio.startsWith(queryDigits)
    }

    private fun normalizeForSearch(text: String): String {
        val normalized = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(normalized, "")
    }

    private companion object {
        val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }

    private fun computeDashboardMetrics(orders: List<WorkOrder>): DashboardMetrics {
        if (orders.isEmpty()) return DashboardMetrics()
        val withRealTtt = orders.count { it.hasRealTtt }
        val withRealLpo = orders.count { it.hasRealLpo }
        val withForecast = orders.count { it.hasForecast }
        val highlightedOts = orders.count { it.otHighlighted }
        val pct = ((withRealTtt.toFloat() / orders.size.toFloat()) * 100f).toInt()

        val reprogGroups = listOf(
            "Entregada RO" to listOf("ENTREGADA RO"),
            "Aprobada" to listOf("APROBADA"),
            "En proceso" to listOf("EN PROCESO", "EN PROCEO"),
            "Por enviar RO" to listOf("POR ENVIAR"),
            "En revisión" to listOf("REVISIÓN", "REVISION"),
            "Pendiente" to listOf("PENDIENTE"),
            "Sin reprog." to emptyList()
        )

        val reprogBreakdown = reprogGroups.map { (label, keys) ->
            val count = if (keys.isEmpty()) {
                orders.count { it.reprog1.isBlank() }
            } else {
                orders.count { order ->
                    val status = order.reprog1.uppercase()
                    keys.any { status.contains(it) }
                }
            }
            ReprogStatusMetric(label = label, count = count)
        }.filter { it.count > 0 }

        val workTypeBreakdown = WorkType.entries.map { type ->
            WorkTypeMetric(workType = type, count = orders.count { it.parsedWorkType == type })
        }.sortedByDescending { it.count }

        val watchlist = orders.filter {
            it.hasForecast || it.otHighlighted || it.isRowHighlighted || it.realLpoAlert
        }.take(6)

        return DashboardMetrics(
            totalOrders = orders.size,
            withRealTttCount = withRealTtt,
            withRealLpoCount = withRealLpo,
            withForecastCount = withForecast,
            highlightedOtCount = highlightedOts,
            tttCompletionPercent = pct,
            reprogBreakdown = reprogBreakdown,
            workTypeBreakdown = workTypeBreakdown,
            priorityWatchlist = watchlist
        )
    }

    class Factory(private val repository: WorkOrderRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorkOrdersViewModel(repository) as T
        }
    }
}
