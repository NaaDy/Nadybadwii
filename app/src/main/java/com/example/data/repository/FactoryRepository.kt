package com.example.data.repository

import com.example.data.dao.FactoryDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class FactoryRepository(private val dao: FactoryDao) {

    val allWarehouses: Flow<List<Warehouse>> = dao.getAllWarehouses()
    val allProducts: Flow<List<Product>> = dao.getAllProducts()
    val lowStockProducts: Flow<List<Product>> = dao.getLowStockProducts()
    val allWorkers: Flow<List<Worker>> = dao.getAllWorkers()
    val allWorkerTasks: Flow<List<WorkerTask>> = dao.getAllWorkerTasks()
    val allSalesReps: Flow<List<SalesRep>> = dao.getAllSalesReps()
    val allShipments: Flow<List<Shipment>> = dao.getAllShipments()
    val allReturns: Flow<List<ReturnOrder>> = dao.getAllReturns()
    val allCustomers: Flow<List<Customer>> = dao.getAllCustomers()
    val allCustomerInteractions: Flow<List<CustomerInteraction>> = dao.getAllCustomerInteractions()
    val allRawMaterialIntakes: Flow<List<RawMaterialIntake>> = dao.getAllRawMaterialIntakes()
    val allProductionBatches: Flow<List<ProductionBatch>> = dao.getAllProductionBatches()
    val allProductionStageLogs: Flow<List<ProductionStageLog>> = dao.getAllProductionStageLogs()
    val allSuppliers: Flow<List<Supplier>> = dao.getAllSuppliers()
    val allInvoices: Flow<List<Invoice>> = dao.getAllInvoices()
    val allTransactions: Flow<List<FinancialTransaction>> = dao.getAllTransactions()
    val allNotifications: Flow<List<AppNotification>> = dao.getAllNotifications()

    suspend fun addWarehouse(warehouse: Warehouse) = dao.insertWarehouse(warehouse)

    suspend fun addProduct(product: Product) = dao.insertProduct(product)
    suspend fun updateProduct(product: Product) = dao.updateProduct(product)
    suspend fun deleteProduct(id: Int) = dao.deleteProductById(id)

    suspend fun addWorker(worker: Worker) = dao.insertWorker(worker)
    suspend fun addWorkerTask(task: WorkerTask) = dao.insertWorkerTask(task)

    suspend fun addSalesRep(salesRep: SalesRep) = dao.insertSalesRep(salesRep)

    suspend fun addShipment(shipment: Shipment) = dao.insertShipment(shipment)
    suspend fun updateShipment(shipment: Shipment) = dao.updateShipment(shipment)

    suspend fun addReturnOrder(returnOrder: ReturnOrder) = dao.insertReturn(returnOrder)

    suspend fun addCustomer(customer: Customer) = dao.insertCustomer(customer)
    suspend fun updateCustomer(customer: Customer) = dao.updateCustomer(customer)
    suspend fun addCustomerInteraction(interaction: CustomerInteraction) = dao.insertCustomerInteraction(interaction)

    suspend fun addRawMaterialIntake(intake: RawMaterialIntake) = dao.insertRawMaterialIntake(intake)
    suspend fun addProductionBatch(batch: ProductionBatch) = dao.insertProductionBatch(batch)
    suspend fun addProductionStageLog(log: ProductionStageLog) = dao.insertProductionStageLog(log)
    suspend fun addSupplier(supplier: Supplier) = dao.insertSupplier(supplier)

    suspend fun addInvoice(invoice: Invoice) = dao.insertInvoice(invoice)
    suspend fun addTransaction(transaction: FinancialTransaction) = dao.insertTransaction(transaction)

    suspend fun addNotification(notification: AppNotification) = dao.insertNotification(notification)
    suspend fun markNotificationAsRead(id: Int) = dao.markNotificationAsRead(id)
}
