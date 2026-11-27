package com.example.data

import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import kotlinx.coroutines.flow.Flow

class WorkOrderRepository(private val dao: WorkOrderDao) {

    val workOrders: Flow<List<WorkOrder>> = dao.getAllWorkOrders()

    fun observeWorkOrder(id: Long): Flow<WorkOrder?> = dao.observeWorkOrderById(id)

    suspend fun ensureSeeded() {
        WorkOrderSeedData.populateIfEmpty(dao)
    }

    suspend fun createWorkOrder(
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
    ): Long {
        return dao.insertWorkOrder(
            WorkOrder(
                pte = pte.trim().ifEmpty { "050" },
                ot = ot.trim(),
                otHighlighted = true,
                ure = ure.trim().ifEmpty { "0" },
                description = description.trim(),
                status = status.name,
                workType = workType.name,
                locationZone = locationZone.trim().ifEmpty { "Campo Ixachi / Perdiz" },
                progInicio = progInicio.trim().ifEmpty { "-" },
                progLpo = progLpo.trim().ifEmpty { "-" },
                progTtt = progTtt.trim().ifEmpty { "-" },
                realLpo = realLpo.trim().ifEmpty { "-" },
                realLpoAlert = false,
                realTtt = realTtt.trim().ifEmpty { "-" },
                realTttCompleted = realTttCompleted || status == WorkOrderStatus.COMPLETADA,
                pronLpo = pronLpo.trim().ifEmpty { "-" },
                pronTtt = pronTtt.trim().ifEmpty { "-" },
                reprog1 = reprog1.trim(),
                reprog2 = reprog2.trim(),
                reprog3 = reprog3.trim(),
                reprog4 = reprog4.trim(),
                reprog5 = reprog5.trim(),
                isRowHighlighted = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateWorkOrder(updated: WorkOrder) {
        dao.updateWorkOrder(updated.copy(updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun updateStatus(orderId: Long, newStatus: WorkOrderStatus) {
        val current = dao.getWorkOrderById(orderId) ?: return
        dao.updateWorkOrder(
            current.copy(
                status = newStatus.name,
                realTttCompleted = newStatus == WorkOrderStatus.COMPLETADA,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleRealTttCompleted(orderId: Long) {
        val current = dao.getWorkOrderById(orderId) ?: return
        val nextCompleted = !current.realTttCompleted
        val nextStatus = when {
            nextCompleted -> WorkOrderStatus.COMPLETADA.name
            current.hasRealLpo -> WorkOrderStatus.EN_PROCESO.name
            else -> WorkOrderStatus.PENDIENTE.name
        }
        dao.updateWorkOrder(
            current.copy(
                realTttCompleted = nextCompleted,
                status = nextStatus,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWorkOrder(orderId: Long) {
        dao.deleteWorkOrderById(orderId)
    }
}
