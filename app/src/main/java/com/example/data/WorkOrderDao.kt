package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkOrderDao {
    // --- READ ---
    @Query("SELECT * FROM work_orders ORDER BY id ASC")
    fun getAllWorkOrders(): Flow<List<WorkOrder>>

    @Query("SELECT * FROM work_orders WHERE id = :id LIMIT 1")
    fun observeWorkOrderById(id: Long): Flow<WorkOrder?>

    @Query("SELECT * FROM work_orders WHERE id = :id LIMIT 1")
    suspend fun getWorkOrderById(id: Long): WorkOrder?

    @Query("SELECT COUNT(*) FROM work_orders")
    suspend fun getWorkOrderCount(): Int

    // --- CREATE ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkOrder(order: WorkOrder): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkOrders(orders: List<WorkOrder>)

    // --- UPDATE ---
    @Update
    suspend fun updateWorkOrder(order: WorkOrder)

    // --- DELETE ---
    @Delete
    suspend fun deleteWorkOrder(order: WorkOrder)

    @Query("DELETE FROM work_orders WHERE id = :id")
    suspend fun deleteWorkOrderById(id: Long)
}
