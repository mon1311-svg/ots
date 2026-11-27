package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.WorkOrderStatus
import com.example.model.WorkType

@Entity(tableName = "work_orders")
data class WorkOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pte: String,
    val ot: String,
    val otHighlighted: Boolean = false,
    val ure: String = "",
    val description: String,
    val status: String = WorkOrderStatus.PENDIENTE.name,
    val workType: String,
    val locationZone: String,
    val progInicio: String = "-",
    val progLpo: String = "-",
    val progTtt: String = "-",
    val realLpo: String = "-",
    val realLpoAlert: Boolean = false,
    val realTtt: String = "-",
    val realTttCompleted: Boolean = false,
    val pronLpo: String = "-",
    val pronTtt: String = "-",
    val reprog1: String = "",
    val reprog2: String = "",
    val reprog3: String = "",
    val reprog4: String = "",
    val reprog5: String = "",
    val isRowHighlighted: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val parsedStatus: WorkOrderStatus
        get() = runCatching { WorkOrderStatus.valueOf(status) }
            .getOrDefault(WorkOrderStatus.PENDIENTE)

    val parsedWorkType: WorkType
        get() = runCatching { WorkType.valueOf(workType) }.getOrDefault(WorkType.AMARRE)

    val reprogramaciones: List<String>
        get() = listOf(reprog1, reprog2, reprog3, reprog4, reprog5).filter { it.isNotBlank() }

    val latestReprogStatus: String
        get() = reprogramaciones.lastOrNull() ?: "SIN REPROGRAMACIÓN"

    val primaryReprogStatus: String
        get() = reprog1.ifBlank { "SIN DATOS" }

    val hasForecast: Boolean
        get() = (pronLpo.isNotBlank() && pronLpo != "-") || (pronTtt.isNotBlank() && pronTtt != "-")

    val hasRealTtt: Boolean
        get() = realTttCompleted || (realTtt.isNotBlank() && realTtt != "-")

    val hasRealLpo: Boolean
        get() = realLpo.isNotBlank() && realLpo != "-"
}
