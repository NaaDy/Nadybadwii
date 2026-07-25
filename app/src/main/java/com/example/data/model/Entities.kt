package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "warehouses")
data class Warehouse(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val managerName: String,
    val capacityBoxes: Int = 5000,
    val isMainBranch: Boolean = false
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val name: String,
    val category: String, // e.g. رنجة فاخرة, بطارخ, خامات تعبئة, ملح
    val unit: String, // كيلو, صندوق, كرتونة
    val unitPrice: Double,
    val costPrice: Double,
    val stockQuantity: Int,
    val minStockThreshold: Int,
    val warehouseId: Int,
    val description: String = ""
)

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val roleTitle: String, // عامل تمليح, عامل تدخين, عامل تغليف, مشرف صالة
    val phone: String,
    val dailySalary: Double,
    val shiftType: String = "صباحية",
    val status: String = "نشط"
)

@Entity(tableName = "worker_tasks")
data class WorkerTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: Int,
    val workerName: String,
    val taskType: String, // تمليح, تدخين, تغليف, تنظيف, تعبئة صناديق
    val batchNumber: String,
    val quantity: Double,
    val unit: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "مكتملة", // قيد التنفيذ, مكتملة, مراجعة
    val notes: String = ""
)

@Entity(tableName = "sales_reps")
data class SalesRep(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val zone: String, // القليوبية, القاهرة, الجيزة, وجه بحري
    val totalSales: Double = 0.0,
    val commissionRate: Double = 2.5
)

@Entity(tableName = "shipments")
data class Shipment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trackingNumber: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val salesRepName: String,
    val itemsSummary: String, // JSON or descriptive summary
    val totalAmount: Double,
    val status: String, // تجهيز, جاري الشحن, تم التسليم, مرتجع
    val dateString: String,
    val notes: String = ""
)

@Entity(tableName = "returns")
data class ReturnOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val shipmentId: Int,
    val customerName: String,
    val productName: String,
    val quantity: Int,
    val reason: String, // تالف, تاريخ الصلاحية, خطأ في الطلب
    val refundAmount: Double,
    val dateString: String,
    val status: String = "تم الإرجاع للمخزن"
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val companyName: String = "",
    val phone: String,
    val email: String = "",
    val address: String,
    val category: String, // "VIP - دائمون", "عملاء جدد", "كبار التجار - جملة", "تجزئة ومطاعم"
    val preferredBoxSize: String = "صندوق 5 كجم",
    val preferredSaltingLevel: String = "رنجة دلعة (ملح 3.5%)",
    val deliverySchedule: String = "مرتان أسبوعياً",
    val balance: Double = 0.0, // positive = له, negative = عليه
    val rating: Float = 5.0f,
    val notes: String = ""
)

@Entity(tableName = "customer_interactions")
data class CustomerInteraction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val customerName: String,
    val interactionType: String, // مكالمة مبيعات, زيارة ميدانية, طلب أوردر جديد, شكوى جودة, متابعة رضى العميل
    val dateString: String,
    val summary: String,
    val salesRepName: String,
    val followUpRequired: Boolean = false
)

@Entity(tableName = "raw_material_intakes")
data class RawMaterialIntake(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchNumber: String, // e.g. RAW-FISH-2026-04, SALT-MAR-302, SPICE-MIX-101
    val materialName: String, // أسماك هيرينج نرويجي طازجة, ملح طعام بحري نقي, خلطة توابل مدخنة, صناديق خشابية 5 كجم
    val category: String, // أسماك خام, ملح طعام, بهارات وتوابل, مواد تغليف
    val supplierName: String, // شركة النور للاستيراد والتصدير, شركة النصر للملح
    val quantity: Double,
    val unit: String, // طن, كجم, شدة
    val receiveDate: String,
    val qualityGrade: String = "ممتاز A+", // ممتاز A+, درجة أولى A, مقبول B
    val notes: String = ""
)

@Entity(tableName = "production_batches")
data class ProductionBatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchCode: String, // BATCH-2026-809
    val targetProductName: String, // رنجة سوبر جامبو (بطارخ مرملة)
    val productionDate: String, // 2026-07-24
    val fishBatchRef: String, // RAW-FISH-2026-04
    val saltBatchRef: String, // SALT-MAR-302
    val spicesBatchRef: String, // SPICE-MIX-101
    val usedFishQty: Double, // e.g. 2.0 طن
    val usedSaltQty: Double, // e.g. 120.0 كجم
    val finishedQuantity: Int, // e.g. 380 صندوق
    val finishedUnit: String = "صندوق 5 كجم",
    val expectedYield: Double = 95.0, // 95%
    val actualYield: Double = 93.8, // 93.8%
    val overallEfficiency: Double = 96.5, // 96.5%
    val status: String = "تم الاعتماد والجودة" // قيد التشغيل, تم الاعتماد والجودة, تحت الفحص
)

@Entity(tableName = "production_stage_logs")
data class ProductionStageLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchCode: String, // BATCH-2026-809
    val stageName: String, // 1. استلام وفحص الخام, 2. التنظيف والجرف, 3. التمليح والكبس, 4. التدخين بفرن الحور, 5. التعبئة والتغليف
    val operatorName: String, // إبراهيم العربي, سيد حسن الجزار
    val startTime: String, // 08:00 ص
    val endTime: String, // 11:30 ص
    val inputQty: Double,
    val outputQty: Double,
    val stageEfficiency: Double, // 97.5%
    val lossPercent: Double, // 2.5%
    val temperature: Double = 0.0, // °C
    val saltingLevel: String = "دلعة (3.5%)",
    val status: String = "مطابقة للمواصفات", // مطابقة للمواصفات, هدر طفيف, تحتاج مراجعة
    val notes: String = ""
)

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val companyName: String,
    val phone: String,
    val address: String,
    val supplyType: String, // أسماك طازجة, ملح طعام, صناديق خشب, أكياس تفريغ
    val balance: Double = 0.0
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val invoiceType: String, // بيع لعميل, شراء من مورد
    val partyName: String,
    val partyPhone: String,
    val partyAddress: String,
    val dateString: String,
    val itemsJson: String,
    val subtotal: Double,
    val taxAmount: Double,
    val discountAmount: Double,
    val totalAmount: Double,
    val paymentMethod: String, // فوري, فودافون كاش, كارت بنكي, نقداً
    val isPaid: Boolean = true
)

@Entity(tableName = "financial_transactions")
data class FinancialTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // إيراد مبيعات, مصروف خامات, رواتب عمال, صيانة خطوط, تحصيل إلكتروني
    val amount: Double,
    val title: String,
    val dateString: String,
    val category: String,
    val paymentGateway: String = "نقداً"
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val type: String, // INVENTORY, FINANCE, SHIPMENT, TASK
    val dateString: String,
    val isRead: Boolean = false
)
