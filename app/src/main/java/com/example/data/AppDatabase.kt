package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.WorkOrderStatus
import com.example.model.WorkType

@Database(
    entities = [WorkOrder::class],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workOrderDao(): WorkOrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tallerops_workorders.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object WorkOrderSeedData {
    suspend fun populateIfEmpty(dao: WorkOrderDao) {
        if (dao.getWorkOrderCount() > 0) return

        val now = System.currentTimeMillis()
        val orders = listOf(
            WorkOrder(
                pte = "001", ot = "001", ure = "3",
                description = "Construcción del Oleogasoducto de 20\" Ø x 6.00 Km de MP Platao 1 a Interconexión con Cabezal de Pozos Tokal.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Platao 1 / Tokal",
                progInicio = "16-may-24", progLpo = "29-nov-24", progTtt = "21-dic-24",
                realLpo = "15-ene-25", realTtt = "09-abr-25",
                reprog1 = "ENTREGADA RO", reprog2 = "ENTREGADA RO", reprog3 = "ENTREGADA RO", reprog4 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "002", ot = "002", ure = "1",
                description = "Construcción de los amarres definitivos de pozos Ixachi 54 de la MP Perdiz 509, pozo Ixachi 7 de la MP 1001, pozo Ixachi 32 en la MP Ixachi 30, y pozo Ixachi 60 en la MP Ixachi 34 con válvulas 900#. Incluye: suministro, montaje y desmontaje de andamios temporales para operación de válvulas y cerco perimetral.",
                workType = WorkType.AMARRE.name, locationZone = "MP Perdiz 509 / MP 1001 / Ixachi 30 y 34",
                progInicio = "03-jul-24", progLpo = "25-oct-24", progTtt = "09-nov-24",
                realLpo = "14-nov-24", realTtt = "04-mar-25",
                reprog1 = "APROBADA", reprog2 = "APROBADA", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "003", ot = "003", ure = "2",
                description = "Construcción del Oleogasoducto de 20\" Ø x 1.0 Km de la Macropera Ixachi 2001 a la Int. Ogd. 30\" Ø Ixachi 30 a MP Perdiz 35.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "Macropera Ixachi 2001 / Perdiz 35",
                progInicio = "31-jul-24", progLpo = "26-ene-25", progTtt = "26-ene-25",
                pronTtt = "06-nov-26",
                reprog1 = "APROBADA", reprog2 = "ENTREGADA RO", reprog3 = "EN PROCESO", reprog4 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "004", ot = "004", ure = "4",
                description = "Construcción del Oleogasoducto de 16\" Ø x 0.1 Km de la Macropera Mocarroca 1 a la Int. Ogd. 24\" Ø Ixachi 1 DEL a BS Perdiz.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "Macropera Mocarroca 1 / BS Perdiz",
                progInicio = "31-jul-24", progLpo = "28-sep-24", progTtt = "13-oct-24",
                realLpo = "16-mar-25", realTtt = "30-jun-25",
                reprog1 = "ENTREGADA RO", reprog2 = "ENTREGADA RO", reprog3 = "ENTREGADA RO", reprog4 = "ENTREGADA RO", reprog5 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "005", ot = "005", ure = "1",
                description = "Construcción del Oleogasoducto de 20\" Ø x 1.5 Km de la Macropera Perdiz 1 a la BS Perdiz.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "Macropera Perdiz 1 / BS Perdiz",
                progInicio = "03-jul-24", progLpo = "26-dic-24", progTtt = "08-ene-25",
                realLpo = "30-sep-24", realTtt = "30-sep-24",
                reprog1 = "APROBADA", reprog2 = "NA",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "006", ot = "006", ure = "2",
                description = "Construcción del Oleogasoducto de 16\" Ø x 0.5 Km de la MP Perdiz 39 a la Int. Ogd. 24\" Ø Ixachi 1 DEL a la BS Perdiz.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Perdiz 39 / BS Perdiz",
                progInicio = "31-jul-24", progLpo = "07-nov-24", progTtt = "22-nov-24",
                realLpo = "05-oct-25", realTtt = "20-nov-25",
                reprog1 = "EN PROCESO", reprog2 = "EN PROCESO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "007", ot = "007", ure = "3",
                description = "Construcción del Oleogasoducto de 16\" Ø x 0.5 Km de la MP Perdiz 509 a la Int. Ogd. 24\" Ø Ixachi 1 DEL a la BS Perdiz.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Perdiz 509 / BS Perdiz",
                progInicio = "31-jul-24", progLpo = "07-dic-24", progTtt = "22-dic-24",
                realLpo = "25-ago-25", realTtt = "17-oct-25",
                reprog1 = "ENTREGADA RO", reprog2 = "ENTREGADA RO", reprog3 = "ENTREGADA RO", reprog4 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "008", ot = "008", ure = "2",
                description = "Construcción del Oleogasoducto de 20\" Ø x 0.2 Km de la MP Perdiz 579 a la Int. Ogd. 30\" Ø Ixachi 30 a la MP Perdiz 35.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Perdiz 579 / MP Perdiz 35",
                progInicio = "31-jul-24", progLpo = "02-dic-24", progTtt = "17-dic-24",
                realLpo = "26-jun-26", realTtt = "30-jun-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "EN PROCESO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "009", ot = "009", ure = "2",
                description = "Construcción del Oleogasoducto de 16\" Ø x 1.6 Km de la MP Perdiz 525 a la Int. Ogd. 24\" Ø Ixachi 1 DEL a la BS Perdiz.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Perdiz 525 / BS Perdiz",
                progInicio = "31-jul-24", progLpo = "21-ene-25", progTtt = "05-feb-25",
                realLpo = "12-mar-26", realTtt = "31-mar-25",
                reprog1 = "EN REVISIÓN ST", reprog2 = "EN REVISIÓN ST", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "010", ot = "010", ure = "2",
                description = "Obra Complementaria de la Construcción del OGD 20\" Ø x 0.1 km de la MP Ixachi 34 a la Interconexión OGD 30\" Ixachi 30 a Perdiz 35.",
                workType = WorkType.OLEOGASODUCTO.name, locationZone = "MP Ixachi 34 / Perdiz 35",
                progInicio = "31-jul-24", progLpo = "13-oct-24", progTtt = "28-oct-24",
                realLpo = "13-feb-26", realTtt = "22-mar-26",
                pronTtt = "28-feb-26",
                reprog1 = "ENTREGADA RO", reprog2 = "EN PROCESO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "011", ot = "011", ure = "2",
                description = "Construcción de línea de BN de 4\" Ø x 10.5 KM de BS Los Soldados a Actul 1.",
                workType = WorkType.CABEZAL.name, locationZone = "BS Los Soldados / Actul 1",
                progInicio = "23-sep-24", progLpo = "17-mar-25", progTtt = "24-mar-25",
                pronLpo = "06-nov-26", pronTtt = "13-nov-26",
                reprog1 = "EN REVISIÓN SAME", reprog2 = "EN PROCESO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "012", ot = "012", ure = "1",
                description = "Construcción de Amarre definitivo de Ixachi 26 en la MP Ixachi 1 DEL con válvula de 900#. Incluye: suministro, montaje y desmontaje de andamios temporales para operación de válvulas, plataforma de operación de válvulas y cerco perimetral.",
                workType = WorkType.AMARRE.name, locationZone = "MP Ixachi 1 DEL · Pozo Ixachi 26",
                progInicio = "09-ago-24", progLpo = "30-sep-24", progTtt = "07-oct-24",
                realLpo = "14-ago-24", realTtt = "17-sep-24",
                reprog1 = "ENTREGADA RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "013", ot = "013", ure = "0",
                description = "Construcción del Amarre definitivo del pozo Ixachi 28 en la Macropera Ixachi-1 DEL, con válvulas 900#. Incluye: Suministro, Montaje y desmontaje de andamios temporales para operación de válvulas, Plataformas de Operación de Válvulas, cerco perimetral, colocación de Parrilla Irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi-1 DEL · Pozo Ixachi 28",
                progInicio = "28-abr-25", progLpo = "20-may-25", progTtt = "25-jul-25",
                realLpo = "04-may-25", realTtt = "31-may-25",
                reprog1 = "ENTREGADA RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "014", ot = "014", ure = "2",
                description = "Construcción de Interconexión en macropera Ixachi 1DEL, de trampa de envío de diablos al cabezal recolección de pozos; construcción de interconexión de trampa de recibo de diablos a cabezal de recolección de pozos dentro de la Batería de Separación Perdiz.",
                workType = WorkType.INTERCONEXION.name, locationZone = "Macropera Ixachi 1DEL / BS Perdiz",
                progInicio = "03-sep-24", progLpo = "15-oct-24", progTtt = "04-nov-24",
                realLpo = "03-jul-25", realTtt = "31-jul-25",
                reprog1 = "ENTREGADA RO", reprog2 = "ENTREGADA RO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "015", ot = "015", ure = "1",
                description = "Construcción del Amarre definitivo del pozo Ixachi 53 en 900#. con cabezal de recolección en la macropera Ixachi 1101.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 1101 · Pozo Ixachi 53",
                progInicio = "28-abr-25", progLpo = "20-jun-25", progTtt = "02-ago-25",
                realLpo = "02-ago-25", realTtt = "02-ago-25",
                reprog1 = "ENTREGADA RO", reprog2 = "NA",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "018", ot = "016", ure = "2",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 21 en la macropera Mocarroca 1, incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Mocarroca 1 · Pozo Ixachi 21",
                progInicio = "14-ago-25", progLpo = "25-sep-25", progTtt = "06-dic-25",
                realLpo = "05-sep-25", realTtt = "06-dic-25",
                reprog1 = "APROBADA", reprog2 = "ENTREGADA RO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "019", ot = "017", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 17 en la macropera Ixachi 34, incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 34 · Pozo Ixachi 17",
                progInicio = "14-ago-25", progLpo = "04-oct-25", progTtt = "06-dic-25",
                realLpo = "13-feb-26", realTtt = "30-abr-26",
                reprog1 = "ENTREGADA RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "020", ot = "018", ure = "2",
                description = "Construcción del amarre definitivo del pozo Ixachi 58 en la Macropera Perdiz 509, con válvulas 900#. Incluye: Suministro, Montaje y desmontaje de andamios temporales para operación de válvulas, Plataformas de Operación de Válvulas, cerco perimetral, colocación de Parrilla Irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 509 · Pozo Ixachi 58",
                progInicio = "08-ago-25", progLpo = "28-ago-25", progTtt = "30-nov-25",
                realLpo = "26-ago-25", realTtt = "30-nov-25",
                reprog1 = "ENTREGADA RO", reprog2 = "ENTREGADA RO", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "021", ot = "019", ure = "0",
                description = "Construcción de modificación en amarre de pozo Ixachi 27 en la Macropera Ixachi 1DEL.",
                workType = WorkType.MODIFICACION.name, locationZone = "Macropera Ixachi 1DEL · Pozo Ixachi 27",
                progInicio = "16-ago-25", progLpo = "25-ago-25", progTtt = "08-dic-25",
                realLpo = "20-ago-25", realTtt = "15-sep-25",
                reprog1 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "021", ot = "020", ure = "0",
                description = "Construcción de modificación en amarre de pozo Ixachi 26 en la Macropera Ixachi 1DEL.",
                workType = WorkType.MODIFICACION.name, locationZone = "Macropera Ixachi 1DEL · Pozo Ixachi 26",
                progInicio = "16-ago-25", progLpo = "08-sep-25", progTtt = "08-dic-25",
                realLpo = "11-sep-25", realTtt = "17-sep-25",
                reprog1 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "021", ot = "021", ure = "0",
                description = "Construcción de modificación en amarre de pozo Ixachi 54 en la Macropera Perdiz 509.",
                workType = WorkType.MODIFICACION.name, locationZone = "Macropera Perdiz 509 · Pozo Ixachi 54",
                progInicio = "16-ago-25", progLpo = "22-sep-25", progTtt = "08-dic-25",
                realLpo = "26-sep-25", realTtt = "29-nov-25",
                reprog1 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "022", ot = "022", ure = "0",
                description = "Construcción de Modificación Flujo Inverso para Pozo Ixachi 28, en MP Ixachi 1DEL.",
                workType = WorkType.MODIFICACION.name, locationZone = "MP Ixachi 1DEL · Pozo Ixachi 28",
                progInicio = "14-sep-25", progLpo = "13-oct-25", progTtt = "12-dic-25",
                realLpo = "19-sep-25", realTtt = "23-sep-25",
                reprog1 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "023", ot = "023", ure = "1",
                description = "Construcción línea de descarga del pozo Ixachi 45 en la macropera Ixachi 1DEL.",
                workType = WorkType.LINEA_DESCARGA.name, locationZone = "Macropera Ixachi 1DEL · Pozo Ixachi 45",
                progInicio = "14-sep-25", progLpo = "13-oct-25", progTtt = "11-ene-26",
                realLpo = "13-may-26", realTtt = "30-jun-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "024", ot = "024", ure = "1",
                description = "Construcción líneas de descarga de los pozos Ixachi 1103 e Ixachi 64 en la macropera Perdiz 580.",
                workType = WorkType.LINEA_DESCARGA.name, locationZone = "Macropera Perdiz 580 · Ixachi 1103 / 64",
                progInicio = "13-sep-25", progLpo = "12-oct-25", progTtt = "09-feb-26",
                realLpo = "06-abr-26", realTtt = "Completado", realTttCompleted = true,
                reprog1 = "EN PROCESO", reprog2 = "PENDIENTE", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "028", ot = "025", ure = "1",
                description = "Construcción de interconexiones por cambio de servicio del ducto de 16\" Ø x 14 km BS Perdiz - EMC Papan.",
                workType = WorkType.INTERCONEXION.name, locationZone = "BS Perdiz / EMC Papan",
                progInicio = "10-nov-25", progLpo = "09-ene-26", progTtt = "09-mar-26",
                realLpo = "21-ene-26", realTtt = "31-ene-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "NA",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "029", ot = "026", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 16 en la Macropera Ixachi 2001, Incluye válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 2001 · Pozo Ixachi 16",
                progInicio = "17-nov-25", progLpo = "26-dic-25", progTtt = "14-feb-26",
                realLpo = "16-abr-26", realTtt = "30-may-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "030", ot = "027", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 65 en la Macropera Perdiz 525, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 525 · Pozo Ixachi 65",
                progInicio = "17-nov-25", progLpo = "08-ene-26", progTtt = "27-feb-26",
                realLpo = "12-mar-26", realTtt = "30-abr-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "031", ot = "028", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 86 en la Macropera Ixachi 30, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 30 · Pozo Ixachi 86",
                progInicio = "17-nov-25", progLpo = "13-ene-26", progTtt = "14-feb-26",
                realLpo = "12-dic-25", realTtt = "14-feb-26",
                reprog1 = "POR ENVIAR A RO", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "032", ot = "029", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 59 en la Macropera Ixachi 1001, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 1001 · Pozo Ixachi 59",
                progInicio = "24-nov-25", progLpo = "22-ene-26", progTtt = "21-feb-26",
                realLpo = "13-dic-25", realTtt = "31-ene-26",
                reprog1 = "PENDIENTE", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "033", ot = "030", ure = "1",
                description = "Construcción de modificación de amarre flujo inverso Ixachi 26 (TR1 y TR2).",
                workType = WorkType.MODIFICACION.name, locationZone = "Pozo Ixachi 26 (TR1 y TR2)",
                progInicio = "20-ene-26", progLpo = "31-mar-26", progTtt = "11-abr-26",
                pronTtt = "22-dic-26",
                reprog1 = "PENDIENTE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "034", ot = "031", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 61 en la Macropera Perdiz 509. Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 509 · Pozo Ixachi 61",
                progInicio = "23-feb-26", progLpo = "08-abr-26", progTtt = "11-abr-26",
                realLpo = "27-feb-26", realTtt = "25-jun-26",
                reprog1 = "EN REVISIÓN ST", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "035", ot = "032", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 22 en la Macropera Mocarroca, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Mocarroca · Pozo Ixachi 22",
                progInicio = "23-feb-26", progLpo = "08-abr-26", progTtt = "11-abr-26",
                realLpo = "26-feb-25", realTtt = "25-jun-26",
                reprog1 = "EN REVISIÓN ST", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "037", ot = "033", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 69 en la Macropera Ixachi 1001, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 1001 · Pozo Ixachi 69",
                progInicio = "13-may-26", progLpo = "21-jun-26", progTtt = "26-jun-26",
                realLpo = "05-jun-26", realTtt = "28-jul-26", realTttCompleted = true,
                reprog1 = "EN REVISIÓN ST", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "038", ot = "034", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 87 en la Macropera Perdiz 509, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 509 · Pozo Ixachi 87",
                progInicio = "13-may-26", progLpo = "21-jun-26", progTtt = "26-jun-26",
                realLpo = "27-jul-26", realTtt = "Completado", realTttCompleted = true,
                reprog1 = "EN PROCESO", reprog2 = "PENDIENTE", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "039", ot = "035", ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 57 en la Macropera Mocarroca 1, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Mocarroca 1 · Pozo Ixachi 57",
                progInicio = "13-may-26", progLpo = "21-jun-26", progTtt = "26-jun-26",
                realLpo = "14-jul-26", realTtt = "Completado", realTttCompleted = true,
                reprog1 = "EN PROCESO", reprog2 = "PENDIENTE", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "042", ot = "036", otHighlighted = true, ure = "1",
                description = "Construcción de la Línea de Descarga para el proyecto pozo Ixachi 50 en la Macropera Ixachi 1 DEL.",
                workType = WorkType.LINEA_DESCARGA.name, locationZone = "Macropera Ixachi 1 DEL · Pozo Ixachi 50",
                progInicio = "22-jun-26", progLpo = "22-jul-26", progTtt = "24-jul-26",
                realLpo = "04-ago-26",
                pronTtt = "21-ago-26",
                reprog1 = "PENDIENTE", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "047", ot = "037", otHighlighted = true, ure = "1",
                description = "Construcción de la Línea de Descarga para el proyecto pozo Ixachi 51 en la Macropera Ixachi 1 DEL.",
                workType = WorkType.LINEA_DESCARGA.name, locationZone = "Macropera Ixachi 1 DEL · Pozo Ixachi 51",
                progInicio = "04-jul-26", progLpo = "22-jul-26", progTtt = "24-jul-26",
                realLpo = "04-ago-26",
                pronTtt = "21-ago-26",
                reprog1 = "PENDIENTE", reprog2 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "040", ot = "038", otHighlighted = true, ure = "1",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 90 en la Macropera Perdiz 525, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 525 · Pozo Ixachi 90",
                progInicio = "20-ago-26", progLpo = "22-jul-26", progTtt = "24-jul-26",
                realLpo = "31-ago-26", realLpoAlert = true, realTtt = "Completado", realTttCompleted = true,
                pronTtt = "11-sep-26",
                reprog1 = "EN PROCESO", reprog2 = "PENDIENTE", reprog3 = "EN PROCEO PUE",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "041", ot = "039", otHighlighted = true, ure = "",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 95 en la Macropera Ixachi 30, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 30 · Pozo Ixachi 95",
                progInicio = "14-oct-26", progLpo = "-", progTtt = "-",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "043", ot = "040", otHighlighted = true, ure = "",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 25 en la Macropera Mocarroca 1, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Mocarroca 1 · Pozo Ixachi 25",
                progInicio = ">22-06-26", progLpo = "-", progTtt = "-",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "044", ot = "040", otHighlighted = true, ure = "",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 71 en la Macropera Ixachi 34, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Ixachi 34 · Pozo Ixachi 71",
                progInicio = "14-oct-26", progLpo = "-", progTtt = "-",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "045", ot = "040", otHighlighted = true, ure = "",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 70 en la Macropera Perdiz 525, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 525 · Pozo Ixachi 70",
                progInicio = ">22-06-26", progLpo = "-", progTtt = "-",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "046", ot = "040", otHighlighted = true, ure = "",
                description = "Construcción del amarre definitivo en 900# del pozo Ixachi 62 en la Macropera Perdiz 39, Incluye: válvulas 900#, plataformas de operación de válvulas, colocación de parrilla irving y líneas de descarga.",
                workType = WorkType.AMARRE.name, locationZone = "Macropera Perdiz 39 · Pozo Ixachi 62",
                progInicio = ">22-06-26", progLpo = "-", progTtt = "-",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "048", ot = "041", otHighlighted = true, ure = "",
                description = "Construcción de un cabezal de 16\" Ø 900# en MP Ixachi 12, incluyendo la interconexión al ducto de 20\" Ø.",
                workType = WorkType.CABEZAL.name, locationZone = "MP Ixachi 12",
                progInicio = "01-oct-26", progLpo = "19-dic-26", progTtt = "29-dic-26",
                updatedAtMillis = now
            ),
            WorkOrder(
                pte = "049", ot = "042", otHighlighted = true, ure = "",
                description = "Construcción de interconexión al ducto de 16\" Ø 900# en MP Ixachi 30, incluyendo montaje de cabezal de 16\" Ø 900#.",
                workType = WorkType.INTERCONEXION.name, locationZone = "MP Ixachi 30",
                isRowHighlighted = true,
                updatedAtMillis = now
            )
        )

        val seededOrders = orders.map { order ->
            val r1 = order.reprog1.uppercase()
            val computedStatus = when {
                order.realTttCompleted -> WorkOrderStatus.COMPLETADA
                r1.contains("ENTREGADA") -> WorkOrderStatus.ENTREGADA_RO
                r1.contains("APROBADA") -> WorkOrderStatus.APROBADA
                r1.contains("POR ENVIAR") -> WorkOrderStatus.POR_ENVIAR_RO
                r1.contains("REVISIÓN") || r1.contains("REVISION") -> WorkOrderStatus.EN_REVISION
                r1.contains("PROCESO") || r1.contains("PROCEO") -> WorkOrderStatus.EN_PROCESO
                r1.contains("PENDIENTE") -> WorkOrderStatus.PENDIENTE
                order.hasRealTtt -> WorkOrderStatus.COMPLETADA
                order.hasRealLpo -> WorkOrderStatus.EN_PROCESO
                else -> WorkOrderStatus.PENDIENTE
            }
            order.copy(status = computedStatus.name)
        }

        dao.insertAllWorkOrders(seededOrders)
    }
}
