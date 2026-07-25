package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FactoryDao {

    // Warehouses
    @Query("SELECT * FROM warehouses ORDER BY isMainBranch DESC, name ASC")
    fun getAllWarehouses(): Flow<List<Warehouse>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWarehouse(warehouse: Warehouse)

    // Products
    @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE stockQuantity <= minStockThreshold")
    fun getLowStockProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Int)

    // Workers
    @Query("SELECT * FROM workers ORDER BY name ASC")
    fun getAllWorkers(): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: Worker)

    // Worker Tasks
    @Query("SELECT * FROM worker_tasks ORDER BY timestamp DESC")
    fun getAllWorkerTasks(): Flow<List<WorkerTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkerTask(task: WorkerTask)

    // Sales Reps
    @Query("SELECT * FROM sales_reps ORDER BY name ASC")
    fun getAllSalesReps(): Flow<List<SalesRep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesRep(salesRep: SalesRep)

    // Shipments
    @Query("SELECT * FROM shipments ORDER BY id DESC")
    fun getAllShipments(): Flow<List<Shipment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShipment(shipment: Shipment)

    @Update
    suspend fun updateShipment(shipment: Shipment)

    // Returns
    @Query("SELECT * FROM returns ORDER BY id DESC")
    fun getAllReturns(): Flow<List<ReturnOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReturn(returnOrder: ReturnOrder)

    // Customers
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer)

    @Update
    suspend fun updateCustomer(customer: Customer)

    // Customer Interactions
    @Query("SELECT * FROM customer_interactions ORDER BY id DESC")
    fun getAllCustomerInteractions(): Flow<List<CustomerInteraction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerInteraction(interaction: CustomerInteraction)

    // Raw Material Intakes
    @Query("SELECT * FROM raw_material_intakes ORDER BY id DESC")
    fun getAllRawMaterialIntakes(): Flow<List<RawMaterialIntake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRawMaterialIntake(intake: RawMaterialIntake)

    // Production Batches
    @Query("SELECT * FROM production_batches ORDER BY id DESC")
    fun getAllProductionBatches(): Flow<List<ProductionBatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductionBatch(batch: ProductionBatch)

    // Production Stage Logs
    @Query("SELECT * FROM production_stage_logs ORDER BY id DESC")
    fun getAllProductionStageLogs(): Flow<List<ProductionStageLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductionStageLog(log: ProductionStageLog)

    // Suppliers
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<Supplier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: Supplier)

    // Invoices
    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    // Financial Transactions
    @Query("SELECT * FROM financial_transactions ORDER BY id DESC")
    fun getAllTransactions(): Flow<List<FinancialTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinancialTransaction)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Int)
}
