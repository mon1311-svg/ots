package com.example.model

enum class WorkType(val label: String) {
    OLEOGASODUCTO("Oleogasoducto"),
    AMARRE("Amarre definitivo"),
    LINEA_DESCARGA("Línea de descarga"),
    INTERCONEXION("Interconexión"),
    MODIFICACION("Modificación"),
    CABEZAL("Cabezal / BN")
}

enum class WorkOrderStatus(val label: String) {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En Proceso"),
    POR_ENVIAR_RO("Por Enviar a RO"),
    EN_REVISION("En Revisión"),
    APROBADA("Aprobada"),
    ENTREGADA_RO("Entregada RO"),
    COMPLETADA("Completada")
}

enum class WorkOrderSort(val label: String) {
    PTE_ASC("PTE (001 → 049)"),
    OT_ASC("OT (001 → 042)"),
    URE_DESC("Mayor URE"),
    RECIENTES("Actualizadas")
}

data class WorkTypeMetric(
    val workType: WorkType,
    val count: Int
)

data class ReprogStatusMetric(
    val label: String,
    val count: Int
)

data class GlossaryEntry(
    val term: String,
    val definition: String
)

val SheetGlossary = listOf(
    GlossaryEntry("PTE", "Propuesta Técnica-Económica."),
    GlossaryEntry("OT", "Orden de Trabajo."),
    GlossaryEntry("URE", "Última Revisión Emitida."),
    GlossaryEntry("Programado", "Fecha planificada y aprobada en la línea base."),
    GlossaryEntry("Real", "Fecha exacta y verificada en la que se alcanzó un hito."),
    GlossaryEntry("Pronóstico", "Fecha estimada o proyectada para el alcance de un hito."),
    GlossaryEntry("Rev. 0", "Revisión 0; la primera formalización de la orden de trabajo."),
    GlossaryEntry("LPO", "Listo Para Operar."),
    GlossaryEntry("TTT", "Todo Trabajo Terminado."),
    GlossaryEntry(">", "Después del (fecha de referencia posterior).")
)
