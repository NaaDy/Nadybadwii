package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.FactoryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab {
    DASHBOARD,
    INVENTORY,
    PRODUCTION_TRACKING,
    ACCOUNTING,
    INVOICES,
    WORKER_PORTAL,
    SHIPMENTS,
    CONTACTS,
    NOTIFICATIONS
}

data class InvoicePreviewState(
    val invoice: Invoice? = null,
    val showDialog: Boolean = false
)

data class PaymentGatewayState(
    val showModal: Boolean = false,
    val invoiceToPay: Invoice? = null,
    val selectedGateway: String = "فوري Fawry Pay", // فوري, فودافون كاش, كارت بنكي, كاش
    val referenceNumber: String = ""
)

class FactoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FactoryRepository

    val allWarehouses: StateFlow<List<Warehouse>>
    val allProducts: StateFlow<List<Product>>
    val lowStockProducts: StateFlow<List<Product>>
    val allWorkers: StateFlow<List<Worker>>
    val allWorkerTasks: StateFlow<List<WorkerTask>>
    val allSalesReps: StateFlow<List<SalesRep>>
    val allShipments: StateFlow<List<Shipment>>
    val allReturns: StateFlow<List<ReturnOrder>>
    val allCustomers: StateFlow<List<Customer>>
    val allCustomerInteractions: StateFlow<List<CustomerInteraction>>
    val allRawMaterialIntakes: StateFlow<List<RawMaterialIntake>>
    val allProductionBatches: StateFlow<List<ProductionBatch>>
    val allProductionStageLogs: StateFlow<List<ProductionStageLog>>
    val allSuppliers: StateFlow<List<Supplier>>
    val allInvoices: StateFlow<List<Invoice>>
    val allTransactions: StateFlow<List<FinancialTransaction>>
    val allNotifications: StateFlow<List<AppNotification>>

    // Navigation & App Settings State
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _userRole = MutableStateFlow("مدير المصنع") // مدير المصنع, محاسب, مندوب مبيعات, عامل مصنع
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _language = MutableStateFlow("AR") // AR, EN
    val language: StateFlow<String> = _language.asStateFlow()

    private val _selectedWarehouseId = MutableStateFlow(0) // 0 = All
    val selectedWarehouseId: StateFlow<Int> = _selectedWarehouseId.asStateFlow()

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("منذ لحظات")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Dialog & Flow States
    val invoicePreviewState = MutableStateFlow(InvoicePreviewState())
    val paymentGatewayState = MutableStateFlow(PaymentGatewayState())
    val toastMessage = MutableStateFlow<String?>(null)

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = FactoryRepository(database.factoryDao())

        allWarehouses = repository.allWarehouses.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        lowStockProducts = repository.lowStockProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allWorkers = repository.allWorkers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allWorkerTasks = repository.allWorkerTasks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allSalesReps = repository.allSalesReps.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allShipments = repository.allShipments.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allReturns = repository.allReturns.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allCustomers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allCustomerInteractions = repository.allCustomerInteractions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allRawMaterialIntakes = repository.allRawMaterialIntakes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allProductionBatches = repository.allProductionBatches.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allProductionStageLogs = repository.allProductionStageLogs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allSuppliers = repository.allSuppliers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allInvoices = repository.allInvoices.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allTransactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allNotifications = repository.allNotifications.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    }

    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setUserRole(role: String) {
        _userRole.value = role
        showToast("تم التبديل إلى دور: $role")
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun setSelectedWarehouse(id: Int) {
        _selectedWarehouseId.value = id
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun triggerCloudSync() {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            kotlinx.coroutines.delay(1200)
            _isCloudSyncing.value = false
            val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            _lastSyncTime.value = currentTime
            showToast("تمت المزامنة السحابية بنجاح ☁️")
        }
    }

    // Auto Inventory Audit
    fun runAutoInventoryCheck() {
        viewModelScope.launch {
            val lowStock = lowStockProducts.value
            if (lowStock.isEmpty()) {
                showToast("الجرد التلقائي: جميع المنتجات أعلى من الحد الأدنى ✅")
            } else {
                val count = lowStock.size
                val msg = "تم اكتشاف $count منتجات تحت الحد الأدنى للمخزون!"
                repository.addNotification(
                    AppNotification(
                        title = "نتائج الجرد التلقائي 📦",
                        message = msg,
                        type = "INVENTORY",
                        dateString = getCurrentTimeString()
                    )
                )
                showToast(msg)
            }
        }
    }

    // Add Product
    fun addProduct(name: String, category: String, unit: String, price: Double, cost: Double, stock: Int, threshold: Int, warehouseId: Int) {
        viewModelScope.launch {
            val code = "PRD-" + (100..999).random()
            val newProduct = Product(
                code = code,
                name = name,
                category = category,
                unit = unit,
                unitPrice = price,
                costPrice = cost,
                stockQuantity = stock,
                minStockThreshold = threshold,
                warehouseId = warehouseId
            )
            repository.addProduct(newProduct)
            showToast("تم إضافة المنتج ($name) للمخزون بنجاح")
        }
    }

    // Worker Log Task
    fun logWorkerTask(workerName: String, taskType: String, batchNumber: String, quantity: Double, unit: String, notes: String) {
        viewModelScope.launch {
            val task = WorkerTask(
                workerId = (1..10).random(),
                workerName = workerName,
                taskType = taskType,
                batchNumber = batchNumber,
                quantity = quantity,
                unit = unit,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            repository.addWorkerTask(task)
            repository.addNotification(
                AppNotification(
                    title = "تسجيل مهمة جديدة 👷",
                    message = "قام $workerName بإنهاء مهمة $taskType لدُفعة $batchNumber",
                    type = "TASK",
                    dateString = getCurrentTimeString()
                )
            )
            showToast("تم تسجيل المهمة اليومية بنجاح ✅")
        }
    }

    // Create Invoice
    fun createInvoice(
        type: String,
        partyName: String,
        phone: String,
        address: String,
        itemsJson: String,
        subtotal: Double,
        tax: Double,
        discount: Double,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            val invNumber = "INV-2026-" + (1000..9999).random()
            val total = subtotal + tax - discount
            val invoice = Invoice(
                invoiceNumber = invNumber,
                invoiceType = type,
                partyName = partyName,
                partyPhone = phone,
                partyAddress = address,
                dateString = getCurrentDateString(),
                itemsJson = itemsJson,
                subtotal = subtotal,
                taxAmount = tax,
                discountAmount = discount,
                totalAmount = total,
                paymentMethod = paymentMethod,
                isPaid = true
            )
            repository.addInvoice(invoice)

            // Auto record transaction
            val transType = if (type.contains("بيع")) "إيراد مبيعات" else "مصروف خامات"
            repository.addTransaction(
                FinancialTransaction(
                    type = transType,
                    amount = total,
                    title = "فاتورة $invNumber - $partyName",
                    dateString = getCurrentDateString(),
                    category = type,
                    paymentGateway = paymentMethod
                )
            )

            // Preview
            openInvoicePreview(invoice)
            showToast("تم إنشاء الفاتورة $invNumber بنجاح 🧾")
        }
    }

    // Open/Close Invoice Preview
    fun openInvoicePreview(invoice: Invoice) {
        invoicePreviewState.value = InvoicePreviewState(invoice = invoice, showDialog = true)
    }

    fun closeInvoicePreview() {
        invoicePreviewState.value = InvoicePreviewState(showDialog = false)
    }

    // Payment Gateway Collection
    fun openPaymentGatewayModal(invoice: Invoice) {
        paymentGatewayState.value = PaymentGatewayState(
            showModal = true,
            invoiceToPay = invoice,
            selectedGateway = "فوري Fawry Pay",
            referenceNumber = "PAY-" + System.currentTimeMillis().toString().takeLast(8)
        )
    }

    fun closePaymentGatewayModal() {
        paymentGatewayState.value = PaymentGatewayState(showModal = false)
    }

    fun confirmElectronicPayment(gatewayName: String, refNum: String) {
        viewModelScope.launch {
            val invoice = paymentGatewayState.value.invoiceToPay ?: return@launch
            // Mark invoice paid
            val updated = invoice.copy(isPaid = true, paymentMethod = gatewayName)
            repository.addInvoice(updated)

            // Add transaction
            repository.addTransaction(
                FinancialTransaction(
                    type = "تحصيل إلكتروني",
                    amount = invoice.totalAmount,
                    title = "تحصيل إلكتروني عبر $gatewayName - مرجع #$refNum",
                    dateString = getCurrentDateString(),
                    category = "تحصيل مبيعات",
                    paymentGateway = gatewayName
                )
            )

            // Add notification
            repository.addNotification(
                AppNotification(
                    title = "إشعار تحصيل مالي إلكتروني 💳",
                    message = "تم تحصيل مبلغ ${invoice.totalAmount} ج.م بنجاح عبر $gatewayName (رقم مرجعي: $refNum)",
                    type = "FINANCE",
                    dateString = getCurrentTimeString()
                )
            )

            closePaymentGatewayModal()
            showToast("تم التحصيل المالي الإلكتروني بنجاح عبر $gatewayName 🟢")
        }
    }

    // Add Financial Transaction
    fun addFinancialTransaction(type: String, title: String, amount: Double, category: String, gateway: String) {
        viewModelScope.launch {
            val transaction = FinancialTransaction(
                type = type,
                amount = amount,
                title = title,
                dateString = getCurrentDateString(),
                category = category,
                paymentGateway = gateway
            )
            repository.addTransaction(transaction)
            showToast("تم تسجيل معاملة ($title) بقيمة $amount ج.م")
        }
    }

    // Shipment Status Update
    fun updateShipmentStatus(shipment: Shipment, newStatus: String) {
        viewModelScope.launch {
            val updated = shipment.copy(status = newStatus)
            repository.updateShipment(updated)
            if (newStatus == "مرتجع") {
                // Log return order
                val ret = ReturnOrder(
                    shipmentId = shipment.id,
                    customerName = shipment.customerName,
                    productName = shipment.itemsSummary,
                    quantity = 1,
                    reason = "مرتجع شحنة من العميل",
                    refundAmount = shipment.totalAmount,
                    dateString = getCurrentDateString()
                )
                repository.addReturnOrder(ret)
            }
            repository.addNotification(
                AppNotification(
                    title = "تحديث حالة الشحنة 🚚",
                    message = "تغيرت حالة الشحنة ${shipment.trackingNumber} إلى ($newStatus)",
                    type = "SHIPMENT",
                    dateString = getCurrentTimeString()
                )
            )
            showToast("تم تحديث حالة الشحنة إلى: $newStatus")
        }
    }

    // Production Tracking Methods
    fun addRawMaterialIntake(
        batchNumber: String,
        materialName: String,
        category: String,
        supplierName: String,
        quantity: Double,
        unit: String,
        qualityGrade: String,
        notes: String
    ) {
        viewModelScope.launch {
            val intake = RawMaterialIntake(
                batchNumber = batchNumber,
                materialName = materialName,
                category = category,
                supplierName = supplierName,
                quantity = quantity,
                unit = unit,
                receiveDate = getCurrentDateString(),
                qualityGrade = qualityGrade,
                notes = notes
            )
            repository.addRawMaterialIntake(intake)
            repository.addNotification(
                AppNotification(
                    title = "استلام شحنة مواد خام 📦",
                    message = "تم تسجيل استلام $quantity $unit من ($materialName) - دفعة رقم $batchNumber",
                    type = "INVENTORY",
                    dateString = getCurrentTimeString()
                )
            )
            showToast("تم تسجيل استلام الشحنة الخام ($batchNumber) بنجاح")
        }
    }

    fun addProductionBatch(
        batchCode: String,
        targetProductName: String,
        fishBatchRef: String,
        saltBatchRef: String,
        spicesBatchRef: String,
        usedFishQty: Double,
        usedSaltQty: Double,
        finishedQuantity: Int,
        expectedYield: Double,
        actualYield: Double,
        overallEfficiency: Double
    ) {
        viewModelScope.launch {
            val batch = ProductionBatch(
                batchCode = batchCode,
                targetProductName = targetProductName,
                productionDate = getCurrentDateString(),
                fishBatchRef = fishBatchRef,
                saltBatchRef = saltBatchRef,
                spicesBatchRef = spicesBatchRef,
                usedFishQty = usedFishQty,
                usedSaltQty = usedSaltQty,
                finishedQuantity = finishedQuantity,
                expectedYield = expectedYield,
                actualYield = actualYield,
                overallEfficiency = overallEfficiency,
                status = "تم الاعتماد والجودة"
            )
            repository.addProductionBatch(batch)
            repository.addNotification(
                AppNotification(
                    title = "اعتماد دفعة إنتاج جديدة 🏭",
                    message = "تم اعتماد الدفعة $batchCode للمنتج ($targetProductName) بكفاءة $overallEfficiency%",
                    type = "TASK",
                    dateString = getCurrentTimeString()
                )
            )
            showToast("تم اعتماد دُفعة الإنتاج ($batchCode) بنجاح")
        }
    }

    fun addProductionStageLog(
        batchCode: String,
        stageName: String,
        operatorName: String,
        startTime: String,
        endTime: String,
        inputQty: Double,
        outputQty: Double,
        stageEfficiency: Double,
        lossPercent: Double,
        temperature: Double,
        saltingLevel: String,
        status: String,
        notes: String
    ) {
        viewModelScope.launch {
            val log = ProductionStageLog(
                batchCode = batchCode,
                stageName = stageName,
                operatorName = operatorName,
                startTime = startTime,
                endTime = endTime,
                inputQty = inputQty,
                outputQty = outputQty,
                stageEfficiency = stageEfficiency,
                lossPercent = lossPercent,
                temperature = temperature,
                saltingLevel = saltingLevel,
                status = status,
                notes = notes
            )
            repository.addProductionStageLog(log)
            showToast("تم تسجيل مرحلة ($stageName) للدفعة $batchCode بكفاءة $stageEfficiency%")
        }
    }

    // CRM Methods
    fun addCustomerCRM(
        name: String,
        companyName: String,
        phone: String,
        email: String,
        address: String,
        category: String,
        preferredBoxSize: String,
        preferredSaltingLevel: String,
        deliverySchedule: String,
        notes: String
    ) {
        viewModelScope.launch {
            val customer = Customer(
                name = name,
                companyName = companyName,
                phone = phone,
                email = email,
                address = address,
                category = category,
                preferredBoxSize = preferredBoxSize,
                preferredSaltingLevel = preferredSaltingLevel,
                deliverySchedule = deliverySchedule,
                notes = notes
            )
            repository.addCustomer(customer)
            showToast("تم إضافة ملف العميل ($name) إلى نظام الـ CRM 👤")
        }
    }

    fun updateCustomerPreferences(
        customer: Customer,
        category: String,
        preferredBoxSize: String,
        preferredSaltingLevel: String,
        deliverySchedule: String,
        notes: String
    ) {
        viewModelScope.launch {
            val updated = customer.copy(
                category = category,
                preferredBoxSize = preferredBoxSize,
                preferredSaltingLevel = preferredSaltingLevel,
                deliverySchedule = deliverySchedule,
                notes = notes
            )
            repository.updateCustomer(updated)
            showToast("تم تحديث تفضيلات العميل (${customer.name}) بنجاح")
        }
    }

    fun addCustomerInteraction(
        customerId: Int,
        customerName: String,
        interactionType: String,
        summary: String,
        salesRepName: String,
        followUpRequired: Boolean
    ) {
        viewModelScope.launch {
            val interaction = CustomerInteraction(
                customerId = customerId,
                customerName = customerName,
                interactionType = interactionType,
                dateString = "${getCurrentDateString()} ${getCurrentTimeString()}",
                summary = summary,
                salesRepName = salesRepName,
                followUpRequired = followUpRequired
            )
            repository.addCustomerInteraction(interaction)
            showToast("تم توثيق التفاعل ($interactionType) مع العميل $customerName")
        }
    }

    // Customers / Suppliers
    fun addCustomer(name: String, phone: String, address: String, category: String) {
        viewModelScope.launch {
            repository.addCustomer(Customer(name = name, phone = phone, address = address, category = category))
            showToast("تم إضافة العميل ($name) بنجاح")
        }
    }

    fun addSupplier(name: String, company: String, phone: String, address: String, supplyType: String) {
        viewModelScope.launch {
            repository.addSupplier(Supplier(name = name, companyName = company, phone = phone, address = address, supplyType = supplyType))
            showToast("تم إضافة المورد ($name) بنجاح")
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearToast() {
        toastMessage.value = null
    }

    private fun showToast(msg: String) {
        toastMessage.value = msg
    }

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getCurrentTimeString(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
}
