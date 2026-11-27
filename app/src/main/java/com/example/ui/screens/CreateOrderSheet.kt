package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.WorkOrder
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import com.example.ui.components.workOrderStatusColors
import com.example.ui.components.workOrderStatusIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrderSheet(
    initialOrder: WorkOrder? = null,
    onDismiss: () -> Unit,
    onSubmit: (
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
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = initialOrder != null

    var pte by remember(initialOrder?.id) { mutableStateOf(initialOrder?.pte ?: "") }
    var ot by remember(initialOrder?.id) { mutableStateOf(initialOrder?.ot ?: "") }
    var ure by remember(initialOrder?.id) { mutableStateOf(initialOrder?.ure ?: "0") }
    var description by remember(initialOrder?.id) { mutableStateOf(initialOrder?.description ?: "") }
    var status by remember(initialOrder?.id) { mutableStateOf(initialOrder?.parsedStatus ?: WorkOrderStatus.PENDIENTE) }
    var workType by remember(initialOrder?.id) { mutableStateOf(initialOrder?.parsedWorkType ?: WorkType.AMARRE) }
    var locationZone by remember(initialOrder?.id) { mutableStateOf(initialOrder?.locationZone ?: "") }
    var progInicio by remember(initialOrder?.id) { mutableStateOf(initialOrder?.progInicio ?: "") }
    var progLpo by remember(initialOrder?.id) { mutableStateOf(initialOrder?.progLpo ?: "") }
    var progTtt by remember(initialOrder?.id) { mutableStateOf(initialOrder?.progTtt ?: "") }
    var realLpo by remember(initialOrder?.id) { mutableStateOf(initialOrder?.realLpo ?: "-") }
    var realTtt by remember(initialOrder?.id) { mutableStateOf(initialOrder?.realTtt ?: "-") }
    var realTttCompleted by remember(initialOrder?.id) { mutableStateOf(initialOrder?.realTttCompleted ?: false) }
    var pronLpo by remember(initialOrder?.id) { mutableStateOf(initialOrder?.pronLpo ?: "-") }
    var pronTtt by remember(initialOrder?.id) { mutableStateOf(initialOrder?.pronTtt ?: "-") }
    var reprog1 by remember(initialOrder?.id) { mutableStateOf(initialOrder?.reprog1 ?: "PENDIENTE") }
    var reprog2 by remember(initialOrder?.id) { mutableStateOf(initialOrder?.reprog2 ?: "") }
    var reprog3 by remember(initialOrder?.id) { mutableStateOf(initialOrder?.reprog3 ?: "") }
    var reprog4 by remember(initialOrder?.id) { mutableStateOf(initialOrder?.reprog4 ?: "") }
    var reprog5 by remember(initialOrder?.id) { mutableStateOf(initialOrder?.reprog5 ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEditing) "Editar PTE ${initialOrder?.pte} · OT ${initialOrder?.ot}" else "Nueva orden de trabajo (PTE / OT)",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pte,
                    onValueChange = { pte = it },
                    label = { Text("PTE") },
                    placeholder = { Text("050") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ot,
                    onValueChange = { ot = it },
                    label = { Text("OT") },
                    placeholder = { Text("043") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ure,
                    onValueChange = { ure = it },
                    label = { Text("URE") },
                    placeholder = { Text("1") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción de la obra *") },
                placeholder = { Text("Construcción del amarre definitivo / oleogasoducto…") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_title_input")
            )

            OutlinedTextField(
                value = locationZone,
                onValueChange = { locationZone = it },
                label = { Text("Macropera / Tramo") },
                placeholder = { Text("MP Ixachi 30 / BS Perdiz") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Estado",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkOrderStatus.entries.forEach { statusOption ->
                    val (fg, bg) = workOrderStatusColors(statusOption)
                    FilterChip(
                        selected = status == statusOption,
                        onClick = { status = statusOption },
                        modifier = Modifier.testTag("form_status_${statusOption.name.lowercase()}"),
                        leadingIcon = {
                            Icon(
                                imageVector = workOrderStatusIcon(statusOption),
                                contentDescription = null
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

            Text(
                text = "Tipo de obra",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkType.entries.forEach { option ->
                    FilterChip(
                        selected = workType == option,
                        onClick = { workType = option },
                        label = { Text(option.label) }
                    )
                }
            }

            Text(
                text = "Programado (Rev. 0)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = progInicio,
                    onValueChange = { progInicio = it },
                    label = { Text("Inicio") },
                    placeholder = { Text("14-oct-26") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = progLpo,
                    onValueChange = { progLpo = it },
                    label = { Text("LPO") },
                    placeholder = { Text("20-nov-26") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = progTtt,
                    onValueChange = { progTtt = it },
                    label = { Text("TTT") },
                    placeholder = { Text("15-dic-26") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Real y Pronóstico",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = realLpo,
                    onValueChange = { realLpo = it },
                    label = { Text("Real LPO") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = realTtt,
                    onValueChange = { realTtt = it },
                    label = { Text("Real TTT") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pronLpo,
                    onValueChange = { pronLpo = it },
                    label = { Text("Pronóstico LPO") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pronTtt,
                    onValueChange = { pronTtt = it },
                    label = { Text("Pronóstico TTT") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = realTttCompleted,
                    onCheckedChange = { realTttCompleted = it }
                )
                Text(
                    text = "TTT Real concluido (marcar celda en verde)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Reprogramaciones / Órdenes de cambio",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = reprog1,
                    onValueChange = { reprog1 = it },
                    label = { Text("Reprog. 1") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reprog2,
                    onValueChange = { reprog2 = it },
                    label = { Text("Reprog. 2") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = reprog3,
                    onValueChange = { reprog3 = it },
                    label = { Text("Reprog. 3") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reprog4,
                    onValueChange = { reprog4 = it },
                    label = { Text("Reprog. 4") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reprog5,
                    onValueChange = { reprog5 = it },
                    label = { Text("Reprog. 5") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        onSubmit(
                            initialOrder,
                            pte,
                            ot,
                            ure,
                            description,
                            status,
                            workType,
                            locationZone,
                            progInicio,
                            progLpo,
                            progTtt,
                            realLpo,
                            realTtt,
                            realTttCompleted,
                            pronLpo,
                            pronTtt,
                            reprog1,
                            reprog2,
                            reprog3,
                            reprog4,
                            reprog5
                        )
                    },
                    enabled = description.isNotBlank(),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("submit_new_order_button")
                ) {
                    Text(if (isEditing) "Guardar cambios" else "Registrar orden")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
