package com.example

import com.example.data.WorkOrder
import com.example.data.WorkOrderDao
import com.example.data.WorkOrderRepository
import com.example.model.WorkOrderSort
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import com.example.ui.WorkOrdersViewModel
import com.example.util.CsvExporter
import com.example.util.PdfExporter
import com.example.util.VoiceCommandParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkOrderModelsTest {

    @Test
    fun `WorkOrder helpers compute reprogramaciones, forecast and TTT accurately`() {
        val order = WorkOrder(
            id = 1L,
            pte = "040",
            ot = "038",
            otHighlighted = true,
            ure = "1",
            description = "Construcción del amarre definitivo en 900# del pozo Ixachi 90",
            workType = WorkType.AMARRE.name,
            locationZone = "Macropera Perdiz 525",
            progInicio = "20-ago-26",
            progLpo = "22-jul-26",
            progTtt = "24-jul-26",
            realLpo = "31-ago-26",
            realLpoAlert = true,
            realTtt = "Completado",
            realTttCompleted = true,
            pronLpo = "-",
            pronTtt = "11-sep-26",
            reprog1 = "EN PROCESO",
            reprog2 = "PENDIENTE",
            reprog3 = "EN PROCEO PUE"
        )

        assertTrue(order.hasForecast)
        assertTrue(order.hasRealTtt)
        assertTrue(order.hasRealLpo)
        assertEquals(3, order.reprogramaciones.size)
        assertEquals("EN PROCEO PUE", order.latestReprogStatus)
        assertEquals(WorkType.AMARRE, order.parsedWorkType)
        assertEquals(WorkOrderStatus.PENDIENTE, order.parsedStatus)
        assertEquals(
            WorkOrderStatus.COMPLETADA,
            order.copy(status = WorkOrderStatus.COMPLETADA.name).parsedStatus
        )
    }

    @Test
    fun `viewModel workOrders StateFlow emits all 45 spreadsheet rows from Room`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val fakeDao = FakeWorkOrderDao()
                val repository = WorkOrderRepository(fakeDao)
                val viewModel = WorkOrdersViewModel(repository)

                val collectJob = launch { viewModel.workOrders.collect {} }
                advanceUntilIdle()

                val orders = viewModel.workOrders.first { it.isNotEmpty() }
                assertEquals(45, orders.size)
                assertEquals("001", orders.first().pte)
                assertEquals("049", orders.last().pte)
                assertEquals("042", orders.last().ot)

                collectJob.cancel()
                advanceTimeBy(6_000)
                advanceUntilIdle()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `searchQuery filters work orders by title and description in real time`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val fakeDao = FakeWorkOrderDao()
                val repository = WorkOrderRepository(fakeDao)
                val viewModel = WorkOrdersViewModel(repository)

                val collectJob = launch { viewModel.uiState.collect {} }
                advanceUntilIdle()

                val initial = viewModel.uiState.first { it.filteredOrders.size == 45 }
                assertEquals(45, initial.filteredOrders.size)

                // Multi-word & accent-insensitive search on description/title
                viewModel.updateSearchQuery("linea descarga proyecto ixachi 50")
                advanceUntilIdle()
                val filtered = viewModel.uiState.value.filteredOrders
                assertEquals(1, filtered.size)
                assertEquals("042", filtered.first().pte)
                assertEquals("036", filtered.first().ot)

                viewModel.updateSearchQuery("oleogasoducto platao tokal")
                advanceUntilIdle()
                val filtered2 = viewModel.uiState.value.filteredOrders
                assertEquals(1, filtered2.size)
                assertEquals("001", filtered2.first().pte)

                viewModel.updateSearchQuery("")
                advanceUntilIdle()
                assertEquals(45, viewModel.uiState.value.filteredOrders.size)

                collectJob.cancel()
                advanceTimeBy(6_000)
                advanceUntilIdle()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `unified status filter and updateOrderStatus emit updated counts and StateFlow`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val fakeDao = FakeWorkOrderDao()
                val repository = WorkOrderRepository(fakeDao)
                val viewModel = WorkOrdersViewModel(repository)

                val collectJob = launch { viewModel.uiState.collect {} }
                advanceUntilIdle()

                val counts = viewModel.uiState.value.statusCounts
                assertTrue((counts[WorkOrderStatus.COMPLETADA] ?: 0) > 0)
                assertTrue((counts[WorkOrderStatus.ENTREGADA_RO] ?: 0) > 0)
                assertTrue((counts[WorkOrderStatus.EN_PROCESO] ?: 0) > 0)
                assertTrue((counts[WorkOrderStatus.PENDIENTE] ?: 0) > 0)
                assertEquals(45, counts.values.sum())

                viewModel.toggleStatusFilter(WorkOrderStatus.PENDIENTE)
                advanceUntilIdle()
                val pendingOrders = viewModel.uiState.value.filteredOrders
                assertTrue(pendingOrders.isNotEmpty())
                assertTrue(pendingOrders.all { it.parsedStatus == WorkOrderStatus.PENDIENTE })

                val target = pendingOrders.first()
                viewModel.updateOrderStatus(target.id, WorkOrderStatus.EN_PROCESO)
                advanceUntilIdle()

                val updated = viewModel.uiState.value.allOrders.first { it.id == target.id }
                assertEquals(WorkOrderStatus.EN_PROCESO, updated.parsedStatus)

                collectJob.cancel()
                advanceTimeBy(6_000)
                advanceUntilIdle()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `CsvExporter exports filtered orders with UTF-8 BOM and proper RFC4180 escaping`() {
        val sample = listOf(
            WorkOrder(
                id = 1L,
                pte = "001",
                ot = "001",
                ure = "3",
                description = "Construcción de \"Oleogasoducto\", tramo 20\" Ø",
                status = WorkOrderStatus.ENTREGADA_RO.name,
                workType = WorkType.OLEOGASODUCTO.name,
                locationZone = "MP Platao 1, Tokal",
                progInicio = "16-may-24",
                progLpo = "29-nov-24",
                progTtt = "21-dic-24",
                realLpo = "15-ene-25",
                realTtt = "09-abr-25",
                realTttCompleted = true,
                pronLpo = "-",
                pronTtt = "-",
                reprog1 = "ENTREGADA RO",
                reprog2 = "EN PROCEO PUE"
            )
        )

        val csv = CsvExporter.buildWorkOrdersCsv(sample)
        assertTrue(csv.startsWith("\uFEFFPTE,OT,URE,Estatus"))
        val lines = csv.trimEnd().split("\r\n")
        assertEquals(2, lines.size)
        assertTrue(lines[1].contains("\"Construcción de \"\"Oleogasoducto\"\", tramo 20\"\" Ø\""))
        assertTrue(lines[1].contains("\"MP Platao 1, Tokal\""))
        assertTrue(lines[1].contains(",Entregada RO,Oleogasoducto,"))
        assertTrue(lines[1].contains(",Sí,"))

        val fileName = CsvExporter.generateExportFileName(1_700_000_000_000L)
        assertTrue(fileName.startsWith("reporte_ordenes_"))
        assertTrue(fileName.endsWith(".csv"))
    }

    @Test
    fun `selectionMode and PdfExporter helpers handle selected orders cleanly`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val fakeDao = FakeWorkOrderDao()
                val repository = WorkOrderRepository(fakeDao)
                val viewModel = WorkOrdersViewModel(repository)

                val collectJob = launch { viewModel.uiState.collect {} }
                advanceUntilIdle()

                val firstThree = viewModel.uiState.value.filteredOrders.take(3)
                assertEquals(3, firstThree.size)

                viewModel.enterSelectionMode(firstThree[0].id)
                viewModel.toggleOrderExportSelection(firstThree[1].id)
                viewModel.toggleOrderExportSelection(firstThree[2].id)
                advanceUntilIdle()

                assertTrue(viewModel.uiState.value.selectionMode)
                assertEquals(3, viewModel.uiState.value.selectedExportOrders.size)

                val summary = PdfExporter.formatStatusSummary(viewModel.uiState.value.selectedExportOrders)
                assertTrue(summary.isNotBlank())

                val pdfName = PdfExporter.generatePdfFileName(1_700_000_000_000L)
                assertTrue(pdfName.startsWith("reporte_ordenes_"))
                assertTrue(pdfName.endsWith(".pdf"))

                viewModel.exitSelectionMode()
                advanceUntilIdle()
                assertTrue(!viewModel.uiState.value.selectionMode)
                assertTrue(viewModel.uiState.value.selectedExportOrders.isEmpty())

                collectJob.cancel()
                advanceTimeBy(6_000)
                advanceUntilIdle()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `VoiceCommandParser parses Spanish status, workType, folio numbers, sort and clear commands`() {
        val statusCmd = VoiceCommandParser.parse("filtrar por en proceso")
        assertEquals(WorkOrderStatus.EN_PROCESO, statusCmd.statusFilter)
        assertEquals(null, statusCmd.searchQuery)

        val combinedCmd = VoiceCommandParser.parse("pendientes de oleogasoducto en ixachi")
        assertEquals(WorkOrderStatus.PENDIENTE, combinedCmd.statusFilter)
        assertEquals(WorkType.OLEOGASODUCTO, combinedCmd.workTypeFilter)
        assertEquals("ixachi", combinedCmd.searchQuery)

        val folioCmd = VoiceCommandParser.parse("buscar pte doce")
        assertEquals("pte 12", folioCmd.searchQuery)

        val otCmd = VoiceCommandParser.parse("ot cuarenta y dos")
        assertEquals("ot 42", otCmd.searchQuery)

        val sortCmd = VoiceCommandParser.parse("ordenar por mayor ure")
        assertEquals(WorkOrderSort.URE_DESC, sortCmd.sortBy)

        val forecastCmd = VoiceCommandParser.parse("mostrar órdenes con pronóstico")
        assertTrue(forecastCmd.forecastFilter)
        assertEquals(null, forecastCmd.searchQuery)

        val clearCmd = VoiceCommandParser.parse("limpiar filtros")
        assertTrue(clearCmd.clearAllFilters)
    }

    @Test
    fun `viewModel applyVoiceCommand filters orders by spoken status, folio and clear command`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val fakeDao = FakeWorkOrderDao()
                val repository = WorkOrderRepository(fakeDao)
                val viewModel = WorkOrdersViewModel(repository)

                val collectJob = launch { viewModel.uiState.collect {} }
                advanceUntilIdle()

                viewModel.applyVoiceCommand("mostrar pendientes")
                advanceUntilIdle()
                assertEquals(WorkOrderStatus.PENDIENTE, viewModel.uiState.value.filter.selectedStatus)
                assertTrue(viewModel.uiState.value.filteredOrders.isNotEmpty())
                assertTrue(
                    viewModel.uiState.value.filteredOrders.all {
                        it.parsedStatus == WorkOrderStatus.PENDIENTE
                    }
                )

                viewModel.applyVoiceCommand("buscar pte cuarenta y dos")
                advanceUntilIdle()
                assertEquals("pte 42", viewModel.uiState.value.filter.searchQuery)
                assertEquals(1, viewModel.uiState.value.filteredOrders.size)
                assertEquals("042", viewModel.uiState.value.filteredOrders.first().pte)

                viewModel.applyVoiceCommand("limpiar filtros")
                advanceUntilIdle()
                assertEquals(45, viewModel.uiState.value.filteredOrders.size)
                assertEquals(null, viewModel.uiState.value.filter.selectedStatus)
                assertEquals("", viewModel.uiState.value.filter.searchQuery)

                collectJob.cancel()
                advanceTimeBy(6_000)
                advanceUntilIdle()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeWorkOrderDao : WorkOrderDao {
        private val orders = MutableStateFlow<List<WorkOrder>>(emptyList())
        private var nextId = 1L

        override fun getAllWorkOrders(): Flow<List<WorkOrder>> = orders

        override fun observeWorkOrderById(id: Long): Flow<WorkOrder?> =
            orders.map { list -> list.firstOrNull { it.id == id } }

        override suspend fun getWorkOrderById(id: Long): WorkOrder? =
            orders.value.firstOrNull { it.id == id }

        override suspend fun getWorkOrderCount(): Int = orders.value.size

        override suspend fun insertWorkOrder(order: WorkOrder): Long {
            val assignedId = if (order.id == 0L) nextId++ else order.id
            val saved = order.copy(id = assignedId)
            orders.value = orders.value.filterNot { it.id == assignedId } + saved
            return assignedId
        }

        override suspend fun insertAllWorkOrders(orders: List<WorkOrder>) {
            orders.forEach { insertWorkOrder(it) }
        }

        override suspend fun updateWorkOrder(order: WorkOrder) {
            orders.value = orders.value.map { if (it.id == order.id) order else it }
        }

        override suspend fun deleteWorkOrder(order: WorkOrder) {
            deleteWorkOrderById(order.id)
        }

        override suspend fun deleteWorkOrderById(id: Long) {
            orders.value = orders.value.filterNot { it.id == id }
        }
    }
}
